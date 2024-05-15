import { Component, EventEmitter, Output } from '@angular/core';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatCheckboxModule } from '@angular/material/checkbox';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIcon } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { DayOfWeek } from '../../data-access/model/day-of-week';
import { OpeningHour } from '../../data-access/model/opening-hour';

@Component({
  selector: 'opening-hour-form',
  standalone: true,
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
export class OpeningHourFormComponent {

  dayOfWeek!: DayOfWeek;
  openingHourForm: FormGroup;

  @Output() openingHourAdded = new EventEmitter<FormGroup>();

  constructor(private formBuilder: FormBuilder) {
    this.openingHourForm = this.formBuilder.group({
      dayOfWeek: ['', Validators.required],
      openingTime: ['', Validators.required],
      closingTime: ['', Validators.required]
    });
  
    this.openingHourForm.valueChanges.subscribe(() => {
      if (this.openingHourForm.valid) {
        this.openingHourAdded.emit(this.openingHourForm);
      }
    });
  }

}
