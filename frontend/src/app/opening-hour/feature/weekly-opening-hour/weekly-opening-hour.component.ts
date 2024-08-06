import { Component, EventEmitter, OnInit, Output } from '@angular/core';
import { OpeningHourRequest } from '../../data-access/model/opening-hour-request';
import { FormBuilder, FormGroup, ReactiveFormsModule } from '@angular/forms';
import { MatCheckboxModule } from '@angular/material/checkbox';
import { OpeningHourFormComponent } from '../../ui/opening-hour-form/opening-hour-form.component';
import { ClosedDayRequest } from '../../data-access/model/closed-day-request';

@Component({
  selector: 'weekly-opening-hour',
  standalone: true,
  imports: [
    OpeningHourFormComponent,
    ReactiveFormsModule,
    MatCheckboxModule
  ],
  templateUrl: './weekly-opening-hour.component.html',
  styleUrl: './weekly-opening-hour.component.css'
})
export class WeeklyOpeningHourComponent implements OnInit {
  closedDaysForm!: FormGroup;
  openingHours: OpeningHourRequest[] = [];
  closedDays: ClosedDayRequest[] = [];
  daysMap: { [key: string]: number } = {
    sunday: 1,
    monday: 2,
    tuesday: 3,
    wednesday: 4,
    thursday: 5,
    friday: 6,
    saturday: 7
  };
  @Output() weeklyOpeningHoursSubmit = new EventEmitter<OpeningHourRequest[]>(); // emite a lista de opening hours para o componente pai
  @Output() closedDaysSubmit = new EventEmitter<{ dayOfWeek: number }[]>(); // emite closed days para o componente pai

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

  ngOnInit(): void {
    this.closedDaysForm.valueChanges.subscribe(() => {
      this.updateClosedDays();
    });
  }

  updateClosedDays(): void {
    this.closedDays = [];
    for (const day in this.closedDaysForm.controls) {
      if (this.closedDaysForm.get(day)?.value) {
        this.closedDays.push({ dayOfWeek: this.daysMap[day] });
      }
    }
    this.closedDaysSubmit.emit(this.closedDays);
  }

  onOpeningHourAdded(openingHourForm: FormGroup): void {
    if (openingHourForm.valid) {
      console.log(openingHourForm.value.dayOfWeek);
      const openingHour: OpeningHourRequest = {
        dayOfWeek: openingHourForm.value.dayOfWeek,
        openingTime: openingHourForm.value.openingTime,
        closingTime: openingHourForm.value.closingTime
      };
      const index = this.openingHours.findIndex(oh => oh.dayOfWeek === openingHour.dayOfWeek);
      if (index !== -1) {
        this.openingHours[index] = openingHour;
      } else {
        this.openingHours.push(openingHour);
      }
      this.weeklyOpeningHoursSubmit.emit(this.openingHours);
    }
  }

}