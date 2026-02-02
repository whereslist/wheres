import {Component, inject, OnInit} from '@angular/core';
import {MatButtonModule} from '@angular/material/button';
import {MatIconModule} from '@angular/material/icon';
import {MatTableModule} from '@angular/material/table';
import {EventProfileResponse} from '../../../event/data-access/model/event-profile-response';
import {EventService} from '../../../event/data-access/event.service';
import {NavigationService} from 'src/app/shared/data-access/navigation.service';
import {MatRipple} from "@angular/material/core";
import {ButtonComponent} from "../../../shared/ui/button/ui/button/button.component";

@Component({
  selector: 'app-my-events',
  imports: [
    MatTableModule,
    MatButtonModule,
    MatIconModule,
    MatRipple,
    ButtonComponent
  ],
  templateUrl: './my-events.component.html',
  styleUrl: './my-events.component.css'
})
export class MyEventsComponent implements OnInit {

  public displayedColumns: string[] = ['name'];
  public eventResponse: EventProfileResponse[] = [];
  public isLoading = true;

  private navigationService = inject(NavigationService);
  private eventService = inject(EventService);

  ngOnInit(): void {
    this.eventService.getEventsByOwner().subscribe({
      next: (events: EventProfileResponse[]) => {
        this.eventResponse = events;
        this.isLoading = false;
      },
      error: () => {
        this.isLoading = false;
      }
    });
  }

  editEvent(event: EventProfileResponse): void {
    const aliasName = event.aliasName;
    this.navigationService.navigate('/my-creations/events', aliasName);
  }

  goBack(): void {
    return this.navigationService.back();
  }

}
