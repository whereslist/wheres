import { Component, inject, Input } from '@angular/core';
import { Router } from '@angular/router';
import { MatIconModule } from '@angular/material/icon';
import { AvatarComponent } from 'src/app/core/ui/avatar/avatar.component';
import { ScheduleItemResponse } from '../../data-access/model/event-profile-response';

@Component({
  selector: 'app-schedule-card',
  imports: [MatIconModule, AvatarComponent],
  templateUrl: './schedule-card.component.html',
  styleUrls: ['./schedule-card.component.css']
})
export class ScheduleCardComponent {
  @Input() item!: ScheduleItemResponse;
  @Input() index: number = 0;
  @Input() isLast: boolean = false;
  @Input() isDuplicateTime: boolean = false;
  @Input() showDate: boolean = false;

  private router = inject(Router);

  get hasTime(): boolean {
    return !!this.item.startDateTime;
  }

  get isLive(): boolean {
    return !!this.item.isLive;
  }

  get isPast(): boolean {
    return !!this.item.isPast;
  }

  get isFuture(): boolean {
    return this.hasTime && !this.isLive && !this.isPast;
  }

  get formattedTimeRange(): string {
    if (!this.item.startDateTime) return '';
    const start = new Date(this.item.startDateTime);
    return start.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
  }

  get formattedDate(): string {
    if (!this.item.startDateTime) return '';
    const start = new Date(this.item.startDateTime);
    return start.toLocaleDateString([], { day: '2-digit', month: 'short' });
  }

  get hasParticipants(): boolean {
    return !!this.item.participants && this.item.participants.length > 0;
  }

  navigateToPerson(aliasName: string): void {
    this.router.navigate(['/', aliasName]);
  }
}
