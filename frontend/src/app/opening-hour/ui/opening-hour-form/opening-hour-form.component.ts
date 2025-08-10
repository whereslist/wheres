import {Component, EventEmitter, Input, OnInit, Output} from '@angular/core';
import {FormBuilder, FormGroup, ReactiveFormsModule, Validators} from '@angular/forms';
import {MatButtonModule} from '@angular/material/button';
import {MatCheckboxModule} from '@angular/material/checkbox';
import {MatFormFieldModule} from '@angular/material/form-field';
import {MatIcon} from '@angular/material/icon';
import {MatInputModule} from '@angular/material/input';

@Component({
    selector: 'opening-hour-form',
    imports: [
        MatButtonModule,
        MatInputModule,
        MatIcon,
        MatCheckboxModule,
        MatFormFieldModule,
        ReactiveFormsModule
    ],
    templateUrl: './opening-hour-form.component.html',
    styleUrl: './opening-hour-form.component.css'
})
export class OpeningHourFormComponent implements OnInit {

  @Output() openingHourSubmit = new EventEmitter<FormGroup>();
  @Input() dayOfWeek!: number;

  openingHourForm!: FormGroup;

  constructor(private formBuilder: FormBuilder) {
  }

  ngOnInit(): void {
    this.openingHourForm = this.formBuilder.group(
      {
        dayOfWeek: [this.dayOfWeek, Validators.required],
        openingTime: ['', Validators.required],
        closingTime: ['', Validators.required]
      }
    );

    this.openingHourForm.valueChanges.subscribe(
      () => {
        if (this.openingHourForm.valid) {
          this.openingHourSubmit.emit(this.openingHourForm);
        }
      }
    );
  }

}
