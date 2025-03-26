import {Component, Input} from '@angular/core';
import {CommonModule} from "@angular/common";

@Component({
  selector: 'opening-hour-list',
  standalone: true,
  imports: [
    CommonModule
  ],
  templateUrl: './opening-hour-list.component.html',
  styleUrl: './opening-hour-list.component.css'
})
export class OpeningHourListComponent {

  @Input() openingHoursByDay: any;

  daysOfWeek = [
    'domingo',
    'segunda-feira',
    'terça-feira',
    'quarta-feira',
    'quinta-feira',
    'sexta-feira',
    'sábado'
  ];

  get formattedOpeningHours() {
    return this.daysOfWeek.map((day, index) => {
      const dayNumber = index + 1;
      const hours = this.openingHoursByDay?.[dayNumber]?.map(
        (hour: any) => `${hour.openingTime} - ${hour.closingTime}`
      ) || [];
      return { day, hours };
    });
  }
}
