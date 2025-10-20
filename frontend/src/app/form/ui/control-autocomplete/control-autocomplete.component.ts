import {ChangeDetectionStrategy, Component, DestroyRef, inject, Input, OnInit} from '@angular/core';
import {AsyncPipe, CommonModule} from "@angular/common";
import {AbstractControl, FormGroup, ReactiveFormsModule} from "@angular/forms";
import {MatAutocompleteModule, MatAutocompleteTrigger} from "@angular/material/autocomplete";
import {MatInputModule} from "@angular/material/input";
import {FormFieldModel, RemoteDataSource, SearchDataSource} from "../../data-access/model/form-field.model";
import {
  BehaviorSubject,
  catchError,
  combineLatest,
  distinctUntilChanged,
  Observable,
  of,
  startWith,
  switchMap,
  tap
} from "rxjs";
import {SharedLanguageService} from "../../../language/data-access/shared-language.service";
import {IconComponent} from "../../../shared/ui/icon/icon.component";
import {takeUntilDestroyed} from "@angular/core/rxjs-interop";
import {filter} from "rxjs/operators";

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

  /** An Observable stream of filtered items to be displayed in the autocomplete panel. */
  public filteredItems$!: Observable<any[]>;
  private dependentDataList$ = new BehaviorSubject<any[]>([]);
  private nonDependentDataList$ = new BehaviorSubject<any[]>([]);
  private destroyRef = inject(DestroyRef);
  private sharedLanguageService = inject(SharedLanguageService);
  private myControl!: AbstractControl;

  /**
   * Initializes the component by setting up the reactive stream for filtering
   * and subscribing to language changes.
   */
  ngOnInit() {
    this.subscribeToLanguageChanges();
    const dataSource = this.field.dataSource;
    this.myControl = this.formGroup.controls[this.field.name];

    // --- Stream Setup ---
    const query$ = this.myControl.valueChanges.pipe(
      startWith(this.myControl.value || ''),
      // Log query changes
      tap(query => console.log(`Query changed for ${this.field.name}:`, query))
    );

    let dependency$: Observable<any> = of(null); // Default: no dependency

    // --- Dependency Handling ---
    if (this.field.dependsOn) {
      const dependencyControl = this.formGroup.get(this.field.dependsOn);
      if (dependencyControl) {
        dependency$ = dependencyControl.valueChanges.pipe(
          startWith(dependencyControl.value),
          distinctUntilChanged(), // Avoid unnecessary reloads if value doesn't change
          tap(depValue => console.log(`Dependency ${this.field.dependsOn} changed for ${this.field.name}:`, depValue)),
          // Clear current field when dependency changes
          tap(() => this.myControl.setValue('', {emitEvent: false}))
        );

        // Enable/Disable based on dependency
        dependency$.pipe(takeUntilDestroyed(this.destroyRef)).subscribe(depValue => {
          if (depValue) this.myControl.enable({emitEvent: false});
          else this.myControl.disable({emitEvent: false});
        });

        // Load dependent data (ONLY for 'remote' type)
        if (dataSource?.type === 'remote') {
          dependency$.pipe(
            takeUntilDestroyed(this.destroyRef),
            // Only proceed if dependency has a value
            filter(depValue => !!depValue),
            switchMap(depValue => {
              console.log(`Loading dependent remote data for ${this.field.name} with depValue:`, depValue);
              return (dataSource as RemoteDataSource).load(depValue).pipe(
                catchError((err) => {
                  console.error(`Error loading dependent remote data for ${this.field.name}:`, err);
                  return of([]); // Return empty on error
                })
              );
            })
          ).subscribe(data => {
            console.log(`Loaded dependent data for ${this.field.name}:`, data);
            this.dependentDataList$.next(data); // Update the BehaviorSubject
          });
        }
      } else { /* ... warning ... */
      }
    } else {
      // No dependency: Enable field and load non-dependent data
      this.myControl.enable({emitEvent: false});
      if (dataSource?.type === 'remote') {
        (dataSource as RemoteDataSource).load().pipe(
          takeUntilDestroyed(this.destroyRef),
          catchError((err) => {
            console.error(`Error loading non-dependent remote data for ${this.field.name}:`, err);
            return of([]);
          })
        ).subscribe(data => {
          console.log(`Loaded non-dependent remote data for ${this.field.name}:`, data);
          this.nonDependentDataList$.next(data); // Update the BehaviorSubject
        });
      } else if (dataSource?.type === 'static') {
        // Handle static data immediately
        this.nonDependentDataList$.next(dataSource.data);
      }
    }

    // --- Filtering Logic ---
    this.filteredItems$ = combineLatest([
      query$,
      dependency$, // Include dependency$ to trigger pipeline on its change
      // Choose the correct data source based on dependency and type
      this.field.dependsOn && dataSource?.type === 'remote'
        ? this.dependentDataList$
        : this.nonDependentDataList$ // Handles non-dependent 'remote' and 'static'
    ]).pipe(
      // Removed distinctUntilChanged for debugging, might be needed later
      // distinctUntilChanged((prev, curr) => JSON.stringify(prev) === JSON.stringify(curr)),

      // Log the combined values before filtering/searching
      tap(([query, dependencyValue, dataList]) => console.log(`Pipeline Triggered (${this.field.name}) - Query:`, query, `Dependency:`, dependencyValue, `Current DataList:`, dataList)),

      // --- SwitchMap for Data Fetching (remote-search) or Local Filtering ---
      switchMap(([query, dependencyValue, dataList]) => {
        const queryString = (typeof query === 'object' && query !== null)
          ? query[this.field.displayBy || 'name'] || ''
          : query || '';

        // Handle remote-search first (network call)
        if (dataSource?.type === 'remote-search') {
          console.log(`Executing remote search (${this.field.name}) - Query: '${queryString}', Dependency:`, dependencyValue);
          const searchResult$ = this.field.dependsOn
            ? (dataSource as SearchDataSource).search(queryString, dependencyValue)
            : (dataSource as SearchDataSource).search(queryString);

          return searchResult$.pipe(
            tap(results => console.log(`Remote search results (${this.field.name}):`, results)),
            catchError((err) => {
              console.error(`Remote search error (${this.field.name}):`, err);
              return of([]);
            })
          );
        }
        // Handle local filtering for 'static' and 'remote'
        else {
          const filterValue = (queryString || '').toLowerCase();
          if (!filterValue) {
            console.log(`Local filter (${this.field.name}): Empty query, returning full list:`, dataList);
            return of(dataList); // Return full list if query is empty
          }

          const displayKey = this.field.displayBy || 'name';
          const filtered = dataList.filter(item =>
            item && typeof item[displayKey] === 'string' && item[displayKey].toLowerCase().includes(filterValue)
          );
          console.log(`Local filter result (${this.field.name}) for '${filterValue}':`, filtered);
          return of(filtered);
        }
      }),
      // Final log before hitting the template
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
      // Reload data or re-trigger filtering if language affects options
      console.log(`Language change detected for ${this.field.name}, re-triggering value.`);
      // Re-emitting the value might be necessary if options change based on language
      const control = this.formGroup.controls[this.field.name];
      control.setValue(control.value);

      // Consider reloading data if 'remote' or 'remote-search' is language-dependent
      // Example for dependent remote:
      if (this.field.dependsOn && this.field.dataSource?.type === 'remote') {
        const depControl = this.formGroup.get(this.field.dependsOn);
        if (depControl?.value) {
          (this.field.dataSource as RemoteDataSource).load(depControl.value).pipe(
            catchError(() => of([]))
          ).subscribe(data => this.dependentDataList$.next(data));
        }
      }
      // Add similar logic for non-dependent remote if needed
    });
  }

}
