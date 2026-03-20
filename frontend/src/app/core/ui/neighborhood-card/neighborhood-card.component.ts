import { Component, Input, inject } from '@angular/core';
import { CommonModule, CurrencyPipe, DatePipe } from '@angular/common';
import { Router } from '@angular/router';
import { TranslateModule, TranslateService } from '@ngx-translate/core';
import { MatIconModule } from '@angular/material/icon';
import { FeedItemDto } from '../../data-access/model/feed-item.dto';

@Component({
    selector: 'app-neighborhood-card',
    imports: [CommonModule, CurrencyPipe, DatePipe, TranslateModule, MatIconModule],
    templateUrl: './neighborhood-card.component.html',
    styleUrl: './neighborhood-card.component.css'
})
export class NeighborhoodCardComponent {
    @Input() item!: FeedItemDto;

    private readonly router = inject(Router);
    private readonly translate = inject(TranslateService);

    get typeIcon(): string {
        switch (this.item.type) {
            case 'PRODUCT': return 'inventory_2';
            case 'SERVICE': return ' explore_outlined ';
            case 'EVENT': return 'event';
            case 'PLACE': return 'place';
            case 'REVIEW': return 'star';
            case 'AGENDA_ITEM': return 'calendar_today';
            case 'ANNOUNCEMENT': return 'campaign';
            case 'NEIGHBORHOOD_ALERT': return 'warning';
            case 'ACTIVITY': return 'event_repeat';
            default: return 'circle';
        }
    }

    get typeColor(): string {
        switch (this.item.type) {
            case 'PRODUCT': return '#f57c00';
            case 'SERVICE': return '#4a90e2';
            case 'EVENT': return '#7b1fa2';
            case 'PLACE': return '#2e7d32';
            case 'REVIEW': return '#f9a825';
            case 'AGENDA_ITEM': return '#43a047';
            case 'ANNOUNCEMENT': return '#c62828';
            case 'NEIGHBORHOOD_ALERT': return '#E53935';
            case 'ACTIVITY': return '#00897b';
            default: return '#757575';
        }
    }

    get placeholderGradient(): string {
        switch (this.item.type) {
            case 'PRODUCT': return 'linear-gradient(135deg, #fff3e0, #ffe0b2)';
            case 'SERVICE': return 'linear-gradient(135deg, #e8f0fb, #c8d8f5)';
            case 'EVENT': return 'linear-gradient(135deg, #f3e5f5, #e1bee7)';
            case 'PLACE': return 'linear-gradient(135deg, #e8f5e9, #c8e6c9)';
            case 'REVIEW': return 'linear-gradient(135deg, #fffde7, #fff9c4)';
            case 'AGENDA_ITEM': return 'linear-gradient(135deg, #e8f5e9, #c8e6c9)';
            case 'ANNOUNCEMENT': return 'linear-gradient(135deg, #ffebee, #ffcdd2)';
            case 'NEIGHBORHOOD_ALERT': return 'linear-gradient(135deg, #ffebee, #ffcdd2)';
            case 'ACTIVITY': return 'linear-gradient(135deg, #e0f2f1, #b2dfdb)';
            default: return 'linear-gradient(135deg, #f5f5f5, #eeeeee)';
        }
    }

    get cardTitle(): string {
        if (this.item.type === 'NEIGHBORHOOD_ALERT') {
            return this.translate.instant(this.item.title);
        }
        return this.item.title;
    }

    get timeAgo(): string {
        if (!this.item.createdAt) return '';
        const diff = Date.now() - new Date(this.item.createdAt).getTime();
        const mins = Math.floor(diff / 60_000);
        const hours = Math.floor(diff / 3_600_000);
        const days = Math.floor(diff / 86_400_000);
        if (mins < 1) return this.translate.instant('feed.time.now');
        if (mins < 60) return this.translate.instant('feed.time.minutes', { count: mins });
        if (hours < 24) return this.translate.instant('feed.time.hours', { count: hours });
        return this.translate.instant('feed.time.days', { count: days });
    }

    get evidenceIcon(): string | null {
        switch (this.item.evidenceTag) {
            case 'happening_now': return 'sensors';
            case 'open_now': return 'storefront';
            case 'new': return 'new_releases';
            case 'trending': return 'trending_up';
            case 'local_favorite': return 'favorite';
            default: return null;
        }
    }

    get evidenceColor(): string {
        switch (this.item.evidenceTag) {
            case 'happening_now': return '#d32f2f';
            case 'open_now': return '#2e7d32';
            case 'new': return '#4a90e2';
            case 'trending': return '#f57c00';
            case 'local_favorite': return '#c62828';
            default: return '#757575';
        }
    }

    navigate(): void {
        switch (this.item.type) {
            case 'PRODUCT':
                this.router.navigate(['/p', this.item.slug]); break;
            case 'SERVICE':
                this.router.navigate(['/s', this.item.slug]); break;
            case 'PLACE':
                this.router.navigate(['/', this.item.slug]); break;
            case 'EVENT':
            case 'AGENDA_ITEM':
            case 'REVIEW':
                this.router.navigate(['/', this.item.slug]); break;
            case 'ANNOUNCEMENT':
                this.router.navigate(['/a', this.item.slug]); break;
            case 'NEIGHBORHOOD_ALERT':
                this.router.navigate(['/alert', this.item.slug]); break;
            case 'ACTIVITY':
                this.router.navigate(['/act', this.item.slug]); break;
            default:
                // No route, do nothing or show a message
                break;
        }
    }
}
