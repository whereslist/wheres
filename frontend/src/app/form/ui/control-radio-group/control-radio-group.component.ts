import {ChangeDetectionStrategy, Component, Input} from '@angular/core';
import {MatRadioModule} from "@angular/material/radio";
import {FormGroup, ReactiveFormsModule} from "@angular/forms";
import {FormFieldModel} from "../../data-access/model/form-field.model";

@Component({
  selector: 'app-control-radio-group',
  imports: [
    MatRadioModule,
    ReactiveFormsModule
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
