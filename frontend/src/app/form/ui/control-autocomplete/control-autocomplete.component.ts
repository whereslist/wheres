import {ChangeDetectionStrategy, Component, DestroyRef, inject, Input, OnInit} from '@angular/core';
import {AsyncPipe, CommonModule} from "@angular/common";
import {FormGroup, ReactiveFormsModule} from "@angular/forms";
import {MatAutocompleteModule, MatAutocompleteTrigger} from "@angular/material/autocomplete";
import {MatInputModule} from "@angular/material/input";
import {FormField} from "../../data-access/model/form-field";
import {catchError, debounceTime, distinctUntilChanged, Observable, of, startWith, switchMap} from "rxjs";
import {SharedLanguageService} from "../../../language/data-access/shared-language.service";
import {IconComponent} from "../../../shared/ui/icon/icon.component";
import {takeUntilDestroyed} from "@angular/core/rxjs-interop";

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

  @Input() formGroup!: FormGroup;
  @Input() field!: FormField;

  public filteredItems$!: Observable<any[]>;
  private destroyRef = inject(DestroyRef);
  private remoteData: any[] = [];
  private sharedLanguageService = inject(SharedLanguageService);

  ngOnInit() {
    this.subscribeToLanguageChanges();
    const dataSource = this.field.dataSource;
    if (this.field.dataSource?.type === 'remote') {
      this.field.dataSource.load().subscribe(data => {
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
            case 'search':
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

  public displayFn = (data: any): string => {
    if (!data) {
      return '';
    }
    const displayKey = this.field.displayBy || 'name';
    return data[displayKey] || '';
  }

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
