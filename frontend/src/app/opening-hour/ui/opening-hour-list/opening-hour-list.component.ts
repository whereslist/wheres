import {ChangeDetectionStrategy, Component} from '@angular/core';
import {CommonModule} from "@angular/common";
import {MatButtonModule} from "@angular/material/button";
import {MatDialogModule} from "@angular/material/dialog";
import {MatIconModule} from "@angular/material/icon";

@Component({
  selector: 'opening-hour-list',
  standalone: true,
  imports: [
    CommonModule,
    MatDialogModule,
    MatButtonModule,
    MatIconModule
  ],
  templateUrl: './opening-hour-list.component.html',
  styleUrl: './opening-hour-list.component.css',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class OpeningHourListComponent {
  openingHours = [
    {day: 'segunda-feira', hours: []},
    {day: 'terça-feira', hours: ['09:00 - 12:00', '13:00 - 17:00']},
    {day: 'quarta-feira', hours: ['09:00 - 12:00', '13:00 - 17:00']},
    {day: 'quinta-feira', hours: []},
    {day: 'sexta-feira', hours: ['09:00 - 12:00', '13:00 - 17:00']},
    {day: 'sábado', hours: ['10:00 - 14:00']},
    {day: 'domingo', hours: []}
  ];

}
