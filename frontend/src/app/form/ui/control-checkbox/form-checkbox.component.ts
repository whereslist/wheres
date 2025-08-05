import {Component, Input} from '@angular/core';
import {MatCheckboxModule} from "@angular/material/checkbox";
import {FormGroup, ReactiveFormsModule} from "@angular/forms";
import {FormField} from "../../data-access/model/form-field";

@Component({
  selector: 'app-control-checkbox',
  standalone: true,
  imports: [
    MatCheckboxModule,
    ReactiveFormsModule
  ],
  templateUrl: './form-checkbox.component.html',
  styleUrl: './form-checkbox.component.css'
})
export class FormCheckboxComponent {
  @Input() formGroup!: FormGroup;
  @Input() field!: FormField;
}
