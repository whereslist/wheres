import { Component, Input } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { MatIconModule } from '@angular/material/icon';
import { TranslateModule } from '@ngx-translate/core';
import { AnnouncementCardData } from '../../data-access/model/announcement.model';
import { AvatarComponent } from '../../../core/ui/avatar/avatar.component';

@Component({
    selector: 'app-announcement-card',
    imports: [CommonModule, RouterModule, MatIconModule, TranslateModule, AvatarComponent],
    templateUrl: './announcement-card.component.html',
    styleUrl: './announcement-card.component.css'
})
export class AnnouncementCardComponent {
    @Input() announcement!: AnnouncementCardData;

    get photoUrl(): string | null {
        if ('photoUrl' in this.announcement && this.announcement.photoUrl) return this.announcement.photoUrl;
        if ('photoUrls' in this.announcement) return this.announcement.photoUrls?.[0] ?? null;
        return null;
    }

    get createdAtLabel(): string | null {
        const raw = ('createdAt' in this.announcement) ? this.announcement.createdAt : null;
        if (!raw) return null;
        const date = new Date(raw);
        const now = new Date();
        const diffMs = now.getTime() - date.getTime();
        const diffDays = Math.floor(diffMs / (1000 * 60 * 60 * 24));
        if (diffDays === 0) return 'Hoje';
        if (diffDays === 1) return 'Ontem';
        if (diffDays < 30) return `${diffDays}d atrás`;
        return date.toLocaleDateString('pt-BR', { day: '2-digit', month: 'short' });
    }

    get isResolved(): boolean {
        return this.announcement?.status === 'RESOLVED';
    }

    get isExpired(): boolean {
        return this.announcement?.status === 'EXPIRED';
    }

    get typeKey(): string {
        return 'announcement.type.' + (this.announcement?.announcementType?.toLowerCase() ?? 'neighborhood');
    }

    get typeIcon(): string {
        switch (this.announcement?.announcementType) {
            case 'LOOKING_FOR': return 'search';
            case 'OFFERING': return 'volunteer_activism';
            case 'LOST_AND_FOUND': return 'find_in_page';
            case 'NEIGHBORHOOD': return 'groups';
            default: return 'campaign';
        }
    }

    get neededDateLabel(): string | null {
        const from = ('neededFrom' in this.announcement) ? this.announcement.neededFrom : null;
        const until = ('neededUntil' in this.announcement) ? this.announcement.neededUntil : null;
        if (!from && !until) return null;
        const fmt = (d: string) => new Date(d).toLocaleDateString('pt-BR', { day: '2-digit', month: 'short' });
        if (from && until) return `${fmt(from)} – ${fmt(until)}`;
        if (from) return `A partir de ${fmt(from)}`;
        return `Até ${fmt(until!)}`;
    }
}
