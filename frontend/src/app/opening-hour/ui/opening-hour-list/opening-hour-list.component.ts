import {Component, inject, Input} from '@angular/core';
import {TranslateModule, TranslateService} from '@ngx-translate/core';

@Component({
    selector: 'app-opening-hour-list',
    imports: [TranslateModule],
    templateUrl: './opening-hour-list.component.html',
    styleUrl: './opening-hour-list.component.css'
})
export class OpeningHourListComponent {

  @Input() openingHoursByDay: any;

  private translate = inject(TranslateService);

  private dayKeys = [
    'openingHours.days.sunday',
    'openingHours.days.monday',
    'openingHours.days.tuesday',
    'openingHours.days.wednesday',
    'openingHours.days.thursday',
    'openingHours.days.friday',
    'openingHours.days.saturday'
  ];

  get formattedOpeningHours() {
    const today = new Date().getDay(); // 0=Sunday, 1=Monday, ...
    return this.dayKeys.map((dayKey, index) => {
      const dayNumber = index + 1;
      const hours = this.openingHoursByDay?.[dayNumber]?.map(
        (hour: any) => `${hour.openingTime} - ${hour.closingTime}`
      ) || [];
      return {day: this.translate.instant(dayKey), hours, isToday: index === today};
    });
  }
}
