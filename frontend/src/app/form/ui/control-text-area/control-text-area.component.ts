import {Component, Input} from '@angular/core';
import {FormFieldModel} from "../../data-access/model/form-field.model";
import {FormGroup, ReactiveFormsModule} from "@angular/forms";
import {MatInputModule} from "@angular/material/input";
import {IconComponent} from "../../../shared/ui/icon/icon.component";
import {FormErrorComponent} from "../form-error/form-error.component";

@Component({
  selector: 'app-control-text-area',
  imports: [
    MatInputModule,
    ReactiveFormsModule,
    IconComponent,
    FormErrorComponent
  ],
  templateUrl: './control-text-area.component.html',
  styleUrl: './control-text-area.component.css'
})
export class ControlTextAreaComponent {
  @Input() formGroup!: FormGroup;
  @Input() field!: FormFieldModel;
}
