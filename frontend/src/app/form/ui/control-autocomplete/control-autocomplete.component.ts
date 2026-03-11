import {ChangeDetectionStrategy, Component, DestroyRef, inject, Input, OnInit} from '@angular/core';
import { AsyncPipe, CommonModule } from "@angular/common";
import {AbstractControl, FormGroup, ReactiveFormsModule} from "@angular/forms";
import {MatAutocompleteModule, MatAutocompleteTrigger} from "@angular/material/autocomplete";
import {MatInputModule} from "@angular/material/input";
import {FormFieldModel, RemoteDataSource, SearchDataSource} from "../../data-access/model/form-field.model";
import {
  BehaviorSubject,
  catchError,
  combineLatest,
  distinctUntilChanged,
  map,
  Observable,
  of,
  startWith,
  switchMap,
  tap
} from "rxjs";
import {SharedLanguageService} from "../../../language/data-access/shared-language.service";
import {IconComponent} from "../../../shared/ui/icon/icon.component";
import {takeUntilDestroyed} from "@angular/core/rxjs-interop";

/**
 * Renders a reactive Material Autocomplete input field.
 * It filters and displays options based on user input and supports multiple
 * data source strategies: static, remote (client-side filtering), and remote-search (server-side filtering).
 */
@Component({
  selector: 'app-control-autocomplete',
  imports: [
    CommonModule,
    AsyncPipe,
    MatAutocompleteModule,
    MatAutocompleteTrigger,
    MatInputModule,
    ReactiveFormsModule,
    IconComponent
  ],
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './control-autocomplete.component.html',
  styleUrl: './control-autocomplete.component.css'
})
export class ControlAutocompleteComponent implements OnInit {
  /** The parent FormGroup instance. */
  @Input() formGroup!: FormGroup;
  /** The configuration object for this specific field. */
  @Input() field!: FormFieldModel;

  private dependentDataList$ = new BehaviorSubject<any[]>([]);
  private nonDependentDataList$ = new BehaviorSubject<any[]>([]);
  private destroyRef = inject(DestroyRef);
  private sharedLanguageService = inject(SharedLanguageService);
  private myControl!: AbstractControl;

  /** An Observable stream of filtered items to be displayed in the autocomplete panel. */
  public filteredItems$!: Observable<any[]>;

  // Armazena os nomes das dependências para uso posterior
  private dependencyNames: string[] = [];

  /**
   * Initializes the component by setting up the reactive stream for filtering
   * and subscribing to language changes.
   */
  ngOnInit() {
    this.subscribeToLanguageChanges();
    const dataSource = this.field.dataSource;
    const isRemoteSearchDataSource = dataSource?.type === 'remote-search';
    this.myControl = this.formGroup.controls[this.field.name];

    this.dependencyNames = this.field.dependsOn
      ? (Array.isArray(this.field.dependsOn) ? this.field.dependsOn : [this.field.dependsOn])
      : [];

    const query$ = this.myControl.valueChanges.pipe(
      startWith(this.myControl.value || ''),
      tap(query => console.log(`Query changed for ${this.field.name}:`, query))
    );

    let dependency$: Observable<{ [key: string]: any } | null>;

    if (this.dependencyNames.length > 0) {
      const dependencyStreams$ = this.dependencyNames.map(depName => {
        const control = this.formGroup.get(depName);
        if (!control) {
          return of(null);
        }
        return control.valueChanges.pipe(startWith(control.value));
      });

      const dependencyState$ = combineLatest(dependencyStreams$).pipe(
        map(values => {
          const depValueMap: { [key: string]: any } = {};
          let allDependenciesMet = true;

          values.forEach((value, index) => {
            const name = this.dependencyNames[index];
            depValueMap[name] = value;
            if (!value) {
              allDependenciesMet = false;
            }
          });

          return {map: depValueMap, allMet: allDependenciesMet};
        }),
        distinctUntilChanged((prev, curr) => JSON.stringify(prev.map) === JSON.stringify(curr.map)),
        tap(depState => {
          // For remote-search fields, dependencies are optional filters:
          // keep control enabled and pass partial dependency map to the search callback.
          if (depState.allMet || isRemoteSearchDataSource) {
            this.myControl.enable({emitEvent: false});
          } else {
            this.myControl.disable({emitEvent: false});
            this.myControl.setValue('', {emitEvent: false});
          }
        })
      );

      if (dataSource?.type === 'remote') {
        dependencyState$.pipe(
          takeUntilDestroyed(this.destroyRef),
          switchMap(depState => {
            if (depState.allMet) {
              return (dataSource as RemoteDataSource).load(depState.map).pipe(
                catchError(() => {
                  return of([]);
                })
              );
            } else {
              return of([]);
            }
          })
        ).subscribe(data => {
          this.dependentDataList$.next(data);
        });
      }

      dependency$ = dependencyState$.pipe(map(state => state.map));

    } else {
      this.myControl.enable({emitEvent: false});
      dependency$ = of(null);

      if (dataSource?.type === 'remote') {
        (dataSource as RemoteDataSource).load().pipe(
          takeUntilDestroyed(this.destroyRef),
          catchError(() => {
            return of([]);
          })
        ).subscribe(data => {
          this.nonDependentDataList$.next(data);
        });
      } else if (dataSource?.type === 'static') {
        this.nonDependentDataList$.next(dataSource.data);
      }
    }

    this.filteredItems$ = combineLatest([
      query$,
      dependency$,
      this.dependencyNames.length > 0 && dataSource?.type === 'remote'
        ? this.dependentDataList$
        : this.nonDependentDataList$
    ]).pipe(
      tap(([query, dependencyValueMap, dataList]) => {
        if (typeof query === 'string' && query && typeof this.myControl.value === 'string') {
          const displayKey = this.field.displayBy || 'name';
          const matchingItem = dataList.find(item =>
            item && typeof item[displayKey] === 'string'
            && item[displayKey].toLowerCase() === query.toLowerCase()
          );

          if (matchingItem) {
            this.myControl.setValue(matchingItem, {emitEvent: false});
            this.myControl.markAsDirty();
          }
        }
      }),
      switchMap(([query, dependencyValueMap, dataList]) => {
        const currentQueryValue = this.myControl.value;
        const queryString = (typeof currentQueryValue === 'object' && currentQueryValue !== null)
          ? currentQueryValue[this.field.displayBy || 'name'] || ''
          : currentQueryValue || '';

        if (dataSource?.type === 'remote-search') {
          const searchResult$ = (dataSource as SearchDataSource).search(queryString, dependencyValueMap ?? undefined);

          return searchResult$.pipe(
            tap(results => console.log(`Remote search results (${this.field.name}):`, results)),
            catchError(() => {
              return of([]);
            })
          );
        } else {
          const filterValue = (queryString || '').toLowerCase();
          if (!filterValue) {
            return of(dataList);
          }

          const displayKey = this.field.displayBy || 'name';
          const filtered = dataList.filter(item =>
            item && typeof item[displayKey] === 'string'
            && item[displayKey].toLowerCase().includes(filterValue)
          );
          return of(filtered);
        }
      }),
      tap(finalList => console.log(`Final list to template (${this.field.name}):`, finalList))
    );
  }

  /**
   * A function passed to the mat-autocomplete `[displayWith]` input.
   * It determines the string value to display in the input field once an object is selected.
   * @param data The selected item object.
   * @returns The string to display.
   */
  public displayFn = (data: any): string => {
    if (!data) {
      return '';
    }
    if (typeof data === 'string') {
      return data;
    }
    const displayKey = this.field.displayBy || 'name';
    return data[displayKey] || '';
  }

  /**
   * Subscribes to language changes and re-triggers the valueChanges observable
   * to re-filter the list with potentially new translated data.
   */
  private subscribeToLanguageChanges(): void {
    this.sharedLanguageService.getLanguageChange().pipe(
      takeUntilDestroyed(this.destroyRef),
      distinctUntilChanged()
    ).subscribe(() => {
      const control = this.formGroup.controls[this.field.name];
      control.setValue(control.value);

      if (this.dependencyNames.length > 0 && this.field.dataSource?.type === 'remote') {
        const depValueMap: { [key: string]: any } = {};
        let allDepsMet = true;

        this.dependencyNames.forEach(depName => {
          const depControl = this.formGroup.get(depName);
          const value = depControl?.value;
          if (!depControl || !value) {
            allDepsMet = false;
          }
          depValueMap[depName] = value;
        });

        if (allDepsMet) {
          (this.field.dataSource as RemoteDataSource).load(depValueMap).pipe(
            catchError(() => of([]))
          ).subscribe(data => this.dependentDataList$.next(data));
        } else {
          this.dependentDataList$.next([]);
        }
      } else if (this.dependencyNames.length === 0 && this.field.dataSource?.type === 'remote') {
        (this.field.dataSource as RemoteDataSource).load().pipe(
          catchError(() => of([]))
        ).subscribe(data => this.nonDependentDataList$.next(data));
      }
    });
  }
}
