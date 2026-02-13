import { Component, inject, Input } from '@angular/core';
import { Router } from '@angular/router';
import { MatIconModule } from '@angular/material/icon';
import { AvatarComponent } from 'src/app/core/ui/avatar/avatar.component';

export interface ScheduleItem {
  id?: string | null;
  name: string;
  description?: string | null;
  startDateTime?: string | null;
  endDateTime?: string | null;
  orderIndex?: number | null;
  personAliasName?: string | null;
  personName?: string | null;
}

@Component({
  selector: 'app-schedule-card',
  imports: [MatIconModule, AvatarComponent],
  templateUrl: './schedule-card.component.html',
  styleUrls: ['./schedule-card.component.css']
})
export class ScheduleCardComponent {
  @Input() item!: ScheduleItem;
  @Input() index: number = 0;
  @Input() isLast: boolean = false;
  @Input() isDuplicateTime: boolean = false;

  private router = inject(Router);

  get hasTime(): boolean {
    return !!this.item.startDateTime;
  }

  get isLive(): boolean {
    if (!this.item.startDateTime || !this.item.endDateTime) return false;
    const now = new Date();
    const start = new Date(this.item.startDateTime);
    const end = new Date(this.item.endDateTime);
    return now >= start && now <= end;
  }

  get isPast(): boolean {
    if (!this.item.endDateTime) return false;
    return new Date() > new Date(this.item.endDateTime);
  }

  get isFuture(): boolean {
    if (!this.item.startDateTime) return false;
    return new Date() < new Date(this.item.startDateTime);
  }


  get formattedTimeRange(): string {
    if (!this.item.startDateTime) return '';
    const start = new Date(this.item.startDateTime);
    const startStr = start.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
    if (this.item.endDateTime) {
      const end = new Date(this.item.endDateTime);
      const endStr = end.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
      return `${startStr} - ${endStr}`;
    }
    return startStr;
  }

  get formattedDate(): string {
    if (!this.item.startDateTime) return '';
    const start = new Date(this.item.startDateTime);
    return start.toLocaleDateString([], { day: '2-digit', month: 'short' });
  }

  navigateToPerson(): void {
    if (this.item.personAliasName) {
      this.router.navigate(['/', this.item.personAliasName]);
    }
  }
}
