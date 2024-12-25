import {Component, Input} from '@angular/core';
import {FormTextInputComponent} from "../form-text-input/form-text-input.component";
import {FormRadioGroupComponent} from "../form-radio-group/form-radio-group.component";
import {AbstractControl, FormGroup, ReactiveFormsModule} from "@angular/forms";
import {FormField} from "../../../data-access/model/form-field";

@Component({
  selector: 'form-field',
  standalone: true,
  imports: [
    FormTextInputComponent,
    FormRadioGroupComponent,
    ReactiveFormsModule
  ],
  templateUrl: './form-field.component.html',
  styleUrl: './form-field.component.css'
})
export class FormFieldComponent {
  @Input() field!: FormField;
  @Input() formGroup!: FormGroup;
  @Input() control!: AbstractControl | null;
}
