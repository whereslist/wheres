import { Component, EventEmitter, Output } from '@angular/core';
import { OpeningHour } from '../../data-access/model/opening-hour';
import { FormBuilder, FormGroup } from '@angular/forms';
import { MatCheckboxModule } from '@angular/material/checkbox';
import { OpeningHourFormComponent } from '../../ui/opening-hour-form/opening-hour-form.component';

@Component({
  selector: 'weekly-opening-hour',
  standalone: true,
  imports: [
    OpeningHourFormComponent,
    MatCheckboxModule
  ],
  templateUrl: './weekly-opening-hour.component.html',
  styleUrl: './weekly-opening-hour.component.css'
})
export class WeeklyOpeningHourComponent {
  closedDaysForm!: FormGroup;
  //openingHoursForm: FormGroup[] = [];
  openingHours: OpeningHour[] = [];

  @Output() addOpeningHour = new EventEmitter<OpeningHour>();

  constructor(private formBuilder: FormBuilder) {
    this.closedDaysForm = this.formBuilder.group({
      sunday: false,
      monday: false,
      tuesday: false,
      wednesday: false,
      thursday: false,
      friday: false,
      saturday: false
    });
  }

  onOpeningHourAdded(openingHourForm: FormGroup): void {
    if (openingHourForm.valid) {
      const openingHour: OpeningHour = {
        dayOfWeek: openingHourForm.value.dayOfWeek,
        openingTime: openingHourForm.value.openingTime,
        closingTime: openingHourForm.value.closingTime
      };
      this.openingHours.push(openingHour);
    }
  }

}