import {Component, Input, OnInit, Optional} from '@angular/core';
import {MatRadioModule} from "@angular/material/radio";
import {AbstractControl, ControlContainer, FormGroup, ReactiveFormsModule} from "@angular/forms";

@Component({
  selector: 'form-radio-group',
  standalone: true,
  imports: [
    MatRadioModule,
    ReactiveFormsModule
  ],
  templateUrl: './form-radio-group.component.html',
  styleUrl: './form-radio-group.component.css'
})
export class FormRadioGroupComponent implements OnInit {
  @Input() formGroup!: FormGroup;
  @Input() name!: string;
  @Input() options: { value: any; label: string }[] = [];

  control: AbstractControl | null = null;

  constructor(@Optional() private controlContainer: ControlContainer) {
  }

  ngOnInit() {
    if (this.controlContainer.control && this.name) {
      this.control = this.controlContainer.control?.get(this.name) || null;
    }
  }
}
