import {Component, Input} from '@angular/core';
import {MatCheckboxModule} from "@angular/material/checkbox";
import {FormGroup, ReactiveFormsModule} from "@angular/forms";
import {FormField} from "../../data-access/model/form-field";
import {FormErrorComponent} from "../form-error/form-error.component";
import {IconComponent} from "../../../shared/ui/icon/icon.component";

@Component({
  selector: 'app-control-checkbox',
  imports: [
    MatCheckboxModule,
    ReactiveFormsModule,
    FormErrorComponent,
    IconComponent,
  ],
  templateUrl: './form-checkbox.component.html',
  styleUrl: './form-checkbox.component.css'
})
export class FormCheckboxComponent {
  @Input() formGroup!: FormGroup;
  @Input() field!: FormField;
}
