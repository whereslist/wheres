import {Component, Input} from '@angular/core';
import {FormFieldModel} from "../../data-access/model/form-field.model";
import {FormGroup, ReactiveFormsModule} from "@angular/forms";
import {FormErrorComponent} from "../form-error/form-error.component";
import {MatFormFieldModule} from "@angular/material/form-field";
import {MatSliderModule} from "@angular/material/slider";

@Component({
  selector: 'app-control-slider',
  imports: [
    ReactiveFormsModule,
    MatSliderModule,
    MatFormFieldModule,
    FormErrorComponent
  ],
  templateUrl: './control-slider.component.html',
  styleUrl: './control-slider.component.css'
})
export class ControlSliderComponent {
  @Input() formGroup!: FormGroup;
  @Input() field!: FormFieldModel;

  public defaultDisplayWith = (value: number) => String(value);
}
