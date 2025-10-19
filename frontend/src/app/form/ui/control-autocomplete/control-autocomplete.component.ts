import {ChangeDetectionStrategy, Component, DestroyRef, inject, Input, OnInit} from '@angular/core';
import {AsyncPipe, CommonModule} from "@angular/common";
import {FormGroup, ReactiveFormsModule} from "@angular/forms";
import {MatAutocompleteModule, MatAutocompleteTrigger} from "@angular/material/autocomplete";
import {MatInputModule} from "@angular/material/input";
import {FormFieldModel} from "../../data-access/model/form-field.model";
import {catchError, debounceTime, distinctUntilChanged, Observable, of, startWith, switchMap} from "rxjs";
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

  /** An Observable stream of filtered items to be displayed in the autocomplete panel. */
  public filteredItems$!: Observable<any[]>;

  private destroyRef = inject(DestroyRef);
  private remoteData: any[] = [];
  private sharedLanguageService = inject(SharedLanguageService);

  /**
   * Initializes the component by setting up the reactive stream for filtering
   * and subscribing to language changes.
   */
  ngOnInit() {
    this.subscribeToLanguageChanges();
    const dataSource = this.field.dataSource;
    if (dataSource?.type === 'remote') {
      dataSource.load().pipe(
        takeUntilDestroyed(this.destroyRef)
      ).subscribe(data => {
        this.remoteData = data;
      });
    }
    this.filteredItems$ = this.formGroup.controls[this.field.name].valueChanges.pipe(
      startWith(''),
      debounceTime(300),
      distinctUntilChanged(),
      switchMap(value => {
        const query = typeof value === 'string' ? value : value?.name || '';

        if (dataSource) {
          switch (dataSource.type) {
            case 'remote-search':
              return query
                ? dataSource.search(query).pipe(catchError(() => of([])))
                : of([]);
            case 'static':
              const filterValue = query.toLowerCase();
              return of(dataSource.data.filter(item => item['name']?.toLowerCase().includes(filterValue)));
            case 'remote': {
              const filterValue = query.toLowerCase();
              const filteredData = this.remoteData.filter(item =>
                item[this.field.displayBy || 'name']?.toLowerCase().includes(filterValue)
              );
              return of(filteredData);
            }
          }
        }
        return of([]);
      })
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
    });
  }

}
