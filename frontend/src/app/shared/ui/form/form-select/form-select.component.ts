import {Component, inject, Input, OnInit} from '@angular/core';
import {FormGroup, FormsModule, ReactiveFormsModule} from "@angular/forms";
import {FormField} from "../../../data-access/model/form-field";
import {MatFormField, MatLabel} from "@angular/material/form-field";
import {MatInput} from "@angular/material/input";
import {debounceTime, distinctUntilChanged} from "rxjs";
import {SharedLanguageService} from "../../../data-access/shared-language.service";

@Component({
  selector: 'form-select',
  standalone: true,
  imports: [
    FormsModule,
    MatFormField,
    MatInput,
    MatLabel,
    ReactiveFormsModule
  ],
  templateUrl: './form-select.component.html',
  styleUrl: './form-select.component.css'
})
export class FormSelectComponent implements OnInit {

  @Input() formGroup!: FormGroup;
  @Input() field!: FormField;

  private sharedLanguageService = inject(SharedLanguageService);

  public items: any[] = [];

  ngOnInit(): void {
    this.fetchItems();
    this.subscribeToLanguageChanges();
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
