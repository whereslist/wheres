import {Component, Input, OnInit} from '@angular/core';
import {AsyncPipe, CommonModule} from "@angular/common";
import {FormGroup, ReactiveFormsModule} from "@angular/forms";
import {MatAutocompleteModule, MatAutocompleteTrigger} from "@angular/material/autocomplete";
import {MatInputModule} from "@angular/material/input";
import {FormField} from "../../../data-access/model/form-field";
import {map, Observable, startWith} from "rxjs";

@Component({
  selector: 'form-autocomplete',
  standalone: true,
  imports: [
    CommonModule,
    AsyncPipe,
    MatAutocompleteModule,
    MatAutocompleteTrigger,
    MatInputModule,
    ReactiveFormsModule
  ],
  templateUrl: './form-autocomplete.component.html',
  styleUrl: './form-autocomplete.component.css'
})
export class FormAutocompleteComponent implements OnInit {

  @Input() formGroup!: FormGroup;
  @Input() field!: FormField;

  public items: any[] = [];
  public filteredItems: Observable<any[]> = new Observable<any[]>();

  ngOnInit() {
    this.filteredItems = this.formGroup.controls[this.field.name].valueChanges.pipe(
      startWith(''),
      map(value => this._filter(value.name || ''))
    );
  }

  private _filter(value: string): any[] {
    const filterValue = value.toLowerCase();
    if (this.field.items instanceof Array) {
      this.items = this.field.items;
    }
    return this.items.filter(item => item['name'].toLowerCase().includes(filterValue));
  }

  displayFn(data: any): string {
    return data && data.name ? data.name : '';
  }

  onOptionSelected(event: any): void {
    const item = event.option.value;
    this.formGroup.get(this.field.name)!.setValue(item.id);
  }
}
