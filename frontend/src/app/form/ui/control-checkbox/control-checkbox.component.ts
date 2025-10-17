import {ChangeDetectionStrategy, Component, Input} from '@angular/core';
import {MatCheckboxModule} from "@angular/material/checkbox";
import {FormGroup, ReactiveFormsModule} from "@angular/forms";
import {FormFieldModel} from "../../data-access/model/form-field.model";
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
  templateUrl: './control-checkbox.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
  styleUrl: './control-checkbox.component.css'
})
export class ControlCheckboxComponent {
  @Input() formGroup!: FormGroup;
  @Input() field!: FormFieldModel;
}
