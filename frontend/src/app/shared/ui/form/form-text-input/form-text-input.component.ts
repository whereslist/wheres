import {Component, Input, OnInit, Optional} from '@angular/core';
import {MatInputModule} from "@angular/material/input";
import {AbstractControl, ControlContainer, FormGroup, ReactiveFormsModule} from "@angular/forms";
import {MatIconModule} from "@angular/material/icon";
import {FormErrorComponent} from "../form-error/form-error.component";
import {FormField} from "../../../data-access/model/form-field";

@Component({
  selector: 'form-text-input',
  standalone: true,
  imports: [
    MatInputModule,
    ReactiveFormsModule,
    MatIconModule,
    FormErrorComponent
  ],
  templateUrl: './form-text-input.component.html',
  styleUrl: './form-text-input.component.css'
})
export class FormTextInputComponent {
  @Input() formGroup!: FormGroup;
  @Input() field!: FormField;
}
