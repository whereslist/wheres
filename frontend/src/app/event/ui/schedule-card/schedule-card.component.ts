import { Component, inject, Input } from '@angular/core';
import { Router } from '@angular/router';
import { TranslateModule, TranslateService } from '@ngx-translate/core';
import { MatIconModule } from '@angular/material/icon';
import { AvatarComponent } from 'src/app/core/ui/avatar/avatar.component';
import { ScheduleItemResponse } from '../../data-access/model/event-profile-response';

@Component({
  selector: 'app-schedule-card',
  imports: [MatIconModule, AvatarComponent, TranslateModule],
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
  private translate = inject(TranslateService);

  // ── Status getters ────────────────────────────────────────────────────────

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

  // ── Hierarchy getters ─────────────────────────────────────────────────────

  /**
   * True when this schedule item links to a child event.
   * The card renders in "event-link" mode with the child event's name and photo.
   */
  get isChildEventLink(): boolean {
    return !!this.item.childEventAliasName;
  }

  /** Display name: child event name when available, falls back to item name. */
  get displayName(): string {
    return (this.isChildEventLink && this.item.childEventName)
      ? this.item.childEventName
      : this.item.name;
  }

  // ── Format helpers ────────────────────────────────────────────────────────

  get formattedTimeRange(): string {
    if (!this.item.startDateTime) return '';
    const start = new Date(this.item.startDateTime);
    return start.toLocaleTimeString(this.translate.currentLang, { hour: '2-digit', minute: '2-digit' });
  }

  get formattedDate(): string {
    if (!this.item.startDateTime) return '';
    const start = new Date(this.item.startDateTime);
    return start.toLocaleDateString(this.translate.currentLang, { weekday: 'short', day: '2-digit', month: 'short' });
  }

  get hasParticipants(): boolean {
    return !!this.item.participants && this.item.participants.length > 0;
  }

  get hasLocation(): boolean {
    return !!this.item.locationName || !!this.item.location?.formattedAddress;
  }

  get locationLabel(): string {
    return this.item.locationName ?? this.item.location?.formattedAddress ?? '';
  }

  // ── Navigation ────────────────────────────────────────────────────────────

  navigateToPerson(aliasName: string | null | undefined): void {
    if (aliasName) {
      this.router.navigate(['/', aliasName]);
    }
  }

  /**
   * Navigates to a participant's profile while stopping event propagation
   * so the parent child-event card click handler does not fire.
   */
  navigateToParticipant(event: MouseEvent, aliasName: string | null | undefined): void {
    if (aliasName) {
      event.stopPropagation();
      this.router.navigate(['/', aliasName]);
    }
  }

  navigateToChildEvent(): void {
    if (this.item.childEventAliasName) {
      this.router.navigate(['/', this.item.childEventAliasName]);
    }
  }
}
