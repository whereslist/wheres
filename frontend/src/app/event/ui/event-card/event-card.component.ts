import { Component, Input } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { TranslateModule } from '@ngx-translate/core';
import { AvatarComponent } from '../../../core/ui/avatar/avatar.component';
import { EventSummary } from '../../data-access/model/event.model';

@Component({
    selector: 'app-event-card',
    imports: [CommonModule, RouterModule, TranslateModule, AvatarComponent],
    templateUrl: './event-card.component.html',
    styleUrl: './event-card.component.css'
})
export class EventCardComponent {
    @Input() event!: EventSummary;
    @Input() compact: boolean = false;

    get posterUrl(): string | null {
        return this.event.photoUrl ?? null;
    }

    get startDate(): string | null {
        return this.event.startDate ?? null;
    }

    get day(): string {
        try {
            if (!this.startDate) return '';
            const d = new Date(this.startDate);
            return d.getDate().toString().padStart(2, '0');
        } catch {
            return '';
        }
    }

    get month(): string {
        try {
            if (!this.startDate) return '';
            const d = new Date(this.startDate);
            return d.toLocaleString(undefined, { month: 'short' });
        } catch {
            return '';
        }
    }

    get formattedRange(): string {
        if (!this.startDate) return '';
        const start = new Date(this.startDate);
        const opts: Intl.DateTimeFormatOptions = { weekday: 'short', day: '2-digit', month: 'short' };
        return start.toLocaleDateString(undefined, opts as any);
    }
}
