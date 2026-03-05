import { Component, Input } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { MatIconModule } from '@angular/material/icon';
import { TranslateModule } from '@ngx-translate/core';
import { AnnouncementResponse } from '../../data-access/model/announcement.model';
import { AvatarComponent } from '../../../core/ui/avatar/avatar.component';

@Component({
    selector: 'app-announcement-card',
    imports: [CommonModule, RouterModule, MatIconModule, TranslateModule, AvatarComponent],
    templateUrl: './announcement-card.component.html',
    styleUrl: './announcement-card.component.css'
})
export class AnnouncementCardComponent {
    @Input() announcement!: AnnouncementResponse;

    get photoUrl(): string | null {
        return this.announcement?.photoUrls?.[0] ?? null;
    }

    get isResolved(): boolean {
        return this.announcement?.status === 'RESOLVED';
    }

    get isExpired(): boolean {
        return this.announcement?.status === 'EXPIRED';
    }

    get typeKey(): string {
        return 'announcement.type.' + (this.announcement?.announcementType?.toLowerCase() ?? 'community');
    }

    get typeIcon(): string {
        switch (this.announcement?.announcementType) {
            case 'LOOKING_FOR': return 'search';
            case 'OFFERING': return 'volunteer_activism';
            case 'LOST_AND_FOUND': return 'find_in_page';
            case 'COMMUNITY': return 'groups';
            default: return 'campaign';
        }
    }
}
