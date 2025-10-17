import {ChangeDetectionStrategy, Component, Input} from '@angular/core';
import {MatInputModule} from "@angular/material/input";
import {FormGroup, ReactiveFormsModule} from "@angular/forms";
import {MatIconModule} from "@angular/material/icon";
import {FormErrorComponent} from "../form-error/form-error.component";
import {FormFieldModel} from "../../data-access/model/form-field.model";
import {IconComponent} from "../../../shared/ui/icon/icon.component";

@Component({
  selector: 'app-control-text-input',
  imports: [
    MatInputModule,
    ReactiveFormsModule,
    IconComponent,
    FormErrorComponent
  ],
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './control-text-input.component.html',
  styleUrl: './control-text-input.component.css'
})
export class ControlTextInputComponent {
  @Input() formGroup!: FormGroup;
  @Input() field!: FormFieldModel;
}
