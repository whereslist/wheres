import {Component, Input} from '@angular/core';
import {MatRadioModule} from "@angular/material/radio";
import {FormGroup, ReactiveFormsModule} from "@angular/forms";
import {FormField} from "../../data-access/model/form-field";

@Component({
  selector: 'app-control-radio-group',
  standalone: true,
  imports: [
    MatRadioModule,
    ReactiveFormsModule
  ],
  templateUrl: './form-radio-group.component.html',
  styleUrl: './form-radio-group.component.css'
})
export class FormRadioGroupComponent  {
  @Input() formGroup!: FormGroup;
  @Input() field!: FormField;
  @Input() options: { value: any; label: string }[] = [];

}
