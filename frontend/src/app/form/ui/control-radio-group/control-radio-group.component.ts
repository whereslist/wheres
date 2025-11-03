import {ChangeDetectionStrategy, Component, Input} from '@angular/core';
import {MatRadioModule} from "@angular/material/radio";
import {FormGroup, ReactiveFormsModule} from "@angular/forms";
import {FormFieldModel} from "../../data-access/model/form-field.model";
import {FormErrorComponent} from "../form-error/form-error.component";
import {MatHint, MatLabel} from "@angular/material/form-field";

@Component({
  selector: 'app-control-radio-group',
  imports: [
    MatRadioModule,
    ReactiveFormsModule,
    MatHint,
    MatLabel,
    FormErrorComponent
  ],
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './control-radio-group.component.html',
  styleUrl: './control-radio-group.component.css'
})
export class ControlRadioGroupComponent {
  @Input() formGroup!: FormGroup;
  @Input() field!: FormFieldModel;
  @Input() options: { value: any; label: string }[] = [];

}
