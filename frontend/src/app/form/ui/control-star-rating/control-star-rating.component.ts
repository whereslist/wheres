import {Component, Input} from '@angular/core';
import {FormFieldModel} from "../../data-access/model/form-field.model";
import {FormGroup, ReactiveFormsModule} from "@angular/forms";
import {FormErrorComponent} from "../form-error/form-error.component";
import {MatLabel} from "@angular/material/form-field";
import {StarRatingInputComponent} from "../star-rating-input/star-rating-input.component";

@Component({
  selector: 'app-control-star-rating',
  imports: [
    MatLabel,
    FormErrorComponent,
    StarRatingInputComponent,
    ReactiveFormsModule
  ],
  templateUrl: './control-star-rating.component.html',
  styleUrl: './control-star-rating.component.css'
})
export class ControlStarRatingComponent {
  @Input() formGroup!: FormGroup;
  @Input() field!: FormFieldModel;
}
