import {Component, inject, Input, OnInit} from '@angular/core';
import {AsyncPipe, CommonModule} from "@angular/common";
import {FormGroup, ReactiveFormsModule} from "@angular/forms";
import {MatAutocompleteModule, MatAutocompleteTrigger} from "@angular/material/autocomplete";
import {MatInputModule} from "@angular/material/input";
import {FormField} from "../../data-access/model/form-field";
import {debounceTime, distinctUntilChanged, map, Observable, startWith, take} from "rxjs";
import {SharedLanguageService} from "../../../language/data-access/shared-language.service";

@Component({
    selector: 'app-control-autocomplete',
    imports: [
        CommonModule,
        AsyncPipe,
        MatAutocompleteModule,
        MatAutocompleteTrigger,
        MatInputModule,
        ReactiveFormsModule
    ],
    templateUrl: './control-autocomplete.component.html',
    styleUrl: './control-autocomplete.component.css'
})
export class ControlAutocompleteComponent implements OnInit {

  @Input() formGroup!: FormGroup;
  @Input() field!: FormField;

  public items: any[] = [];
  public filteredItems: Observable<any[]> = new Observable<any[]>();

  private sharedLanguageService = inject(SharedLanguageService);

  ngOnInit() {
    this.fetchItems();
    this.subscribeToLanguageChanges();
    this.filteredItems = this.formGroup.controls[this.field.name].valueChanges.pipe(
      startWith(''),
      map(value => this._filter(value.name || ''))
    );
  }

  displayFn(data: any): string {
    return data && data.name ? data.name : '';
  }

  onOptionSelected(event: any): void {
    const item = event.option.value;
    this.formGroup.get(this.field.name)!.setValue(item);
  }

  private _filter(value: string): any[] {
    const filterValue = value.toLowerCase();
    return this.items.filter(item => item['name'].toLowerCase().includes(filterValue));
  }

  private fetchItems(): void {
    if (this.field.items instanceof Array) {
      this.items = this.field.items;
    } else if (typeof this.field.items === 'function') {
      this.field.items().subscribe(data => {
        this.items = data;
      });
    }
  }

  private subscribeToLanguageChanges(): void {
    this.sharedLanguageService.getLanguageChange().pipe(
      debounceTime(300),
      distinctUntilChanged()
    ).subscribe(() => {
      this.fetchItems();
    });
  }

}
