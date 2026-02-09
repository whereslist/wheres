import {ChangeDetectionStrategy, Component, Input, OnInit} from '@angular/core';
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
export class ControlTextInputComponent implements OnInit {
  @Input() formGroup!: FormGroup;
  @Input() field!: FormFieldModel;

  public min?: number;

  ngOnInit(): void {
    const minValidator = this.field.validators?.find(v => v.type === 'min');
    if (minValidator) {
      this.min = minValidator.value;
    }
  }
}
