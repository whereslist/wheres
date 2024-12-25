import {Component, Input, OnInit, Optional} from '@angular/core';
import {MatInputModule} from "@angular/material/input";
import {AbstractControl, ControlContainer, FormGroup, ReactiveFormsModule} from "@angular/forms";
import {MatIconModule} from "@angular/material/icon";

@Component({
  selector: 'form-text-input',
  standalone: true,
  imports: [
    MatInputModule,
    ReactiveFormsModule,
    MatIconModule
  ],
  templateUrl: './form-text-input.component.html',
  styleUrl: './form-text-input.component.css'
})
export class FormTextInputComponent implements OnInit {
  @Input() formGroup!: FormGroup;
  @Input() name!: string;
  @Input() label!: string;
  @Input() icon?: string;

  control: AbstractControl | null = null;

  constructor(@Optional() private controlContainer: ControlContainer) {
  }

  ngOnInit() {
    //if (this.controlContainer) {
    //this.control = this.controlContainer.control?.get(this.name) || null;
    // }
  }
}
