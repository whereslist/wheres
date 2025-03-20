import {Component, Input} from '@angular/core';
import {FormTextInputComponent} from "../form-text-input/form-text-input.component";
import {FormRadioGroupComponent} from "../form-radio-group/form-radio-group.component";
import {FormGroup, ReactiveFormsModule} from "@angular/forms";
import {FormField} from "../../../data-access/model/form-field";
import {FormAutocompleteComponent} from "../form-autocomplete/form-autocomplete.component";
import {FormSelectComponent} from "../form-select/form-select.component";
import {FormPasswordComponent} from "../form-password/form-password.component";
import {FormCheckboxComponent} from "../form-checkbox/form-checkbox.component";

@Component({
  selector: 'form-field',
  standalone: true,
  imports: [
    FormTextInputComponent,
    FormPasswordComponent,
    FormRadioGroupComponent,
    FormSelectComponent,
    FormAutocompleteComponent,
    ReactiveFormsModule,
    FormCheckboxComponent
  ],
  templateUrl: './form-field.component.html',
  styleUrl: './form-field.component.css'
})
export class FormFieldComponent {
  @Input() field!: FormField;
  @Input() formGroup!: FormGroup;
}
