import {Component, inject, Input, OnInit} from '@angular/core';
import {FormGroup, FormsModule, ReactiveFormsModule} from "@angular/forms";
import {FormField} from "../../data-access/model/form-field";
import {MatFormField, MatHint, MatLabel} from "@angular/material/form-field";
import {MatInput} from "@angular/material/input";
import {debounceTime, distinctUntilChanged} from "rxjs";
import {SharedLanguageService} from "../../../language/data-access/shared-language.service";
import {IconComponent} from "../../../shared/ui/icon/icon.component";

@Component({
  selector: 'app-control-select',
  imports: [
    FormsModule,
    MatFormField,
    MatInput,
    MatLabel,
    ReactiveFormsModule,
    MatHint,
    IconComponent
  ],
  templateUrl: './form-select.component.html',
  styleUrl: './form-select.component.css'
})
export class FormSelectComponent implements OnInit {

  @Input() formGroup!: FormGroup;
  @Input() field!: FormField;

  public items: any[] = [];

  private sharedLanguageService = inject(SharedLanguageService);

  ngOnInit(): void {
    this.fetchItems();
    this.subscribeToLanguageChanges();
  }

  private fetchItems(): void {
    const dataSource = this.field.dataSource;

    if (!dataSource) {
      this.items = [];
      return;
    }

    switch (dataSource.type) {
      case 'static':
        this.items = dataSource.data;
        break;
      case 'remote':
        dataSource.load().subscribe(data => {
          this.items = data;
        });
        break;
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
