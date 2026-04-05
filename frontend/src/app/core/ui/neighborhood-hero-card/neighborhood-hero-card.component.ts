import { Component, Input, inject } from '@angular/core';
import { CommonModule, CurrencyPipe } from '@angular/common';
import { Router } from '@angular/router';
import { TranslateModule, TranslateService } from '@ngx-translate/core';
import { MatIconModule } from '@angular/material/icon';
import { FeedItemDto } from '../../data-access/model/feed-item.dto';

@Component({
    selector: 'app-neighborhood-hero-card',
    imports: [CommonModule, CurrencyPipe, TranslateModule, MatIconModule],
    templateUrl: './neighborhood-hero-card.component.html',
    styleUrl: './neighborhood-hero-card.component.css'
})
export class NeighborhoodHeroCardComponent {
    @Input() item!: FeedItemDto;

    private readonly router = inject(Router);
    private readonly translate = inject(TranslateService);

    get typeLabel(): string {
        return this.translate.instant('feed.type.' + this.item.type);
    }

    get heroTitle(): string {
        if (this.item.type === 'NEIGHBORHOOD_ALERT') {
            return this.translate.instant(this.item.title);
        }
        return this.item.title;
    }

    get typeIcon(): string {
        switch (this.item.type) {
            case 'PRODUCT': return 'inventory_2';
            case 'SERVICE': return ' room_service ';
            case 'EVENT': return 'event';
            case 'PLACE': return 'place';
            case 'AGENDA_ITEM': return 'calendar_today';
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
            case 'AGENDA_ITEM': return '#43a047';
            case 'NEIGHBORHOOD_ALERT': return '#E53935';
            case 'ACTIVITY': return '#00897b';
            default: return '#757575';
        }
    }

    get placeholderGradient(): string {
        switch (this.item.type) {
            case 'PRODUCT': return 'linear-gradient(135deg, #fff3e0 0%, #ffe0b2 50%, #ffcc80 100%)';
            case 'SERVICE': return 'linear-gradient(135deg, #e3f2fd 0%, #bbdefb 50%, #90caf9 100%)';
            case 'EVENT': return 'linear-gradient(135deg, #f3e5f5 0%, #e1bee7 50%, #ce93d8 100%)';
            case 'PLACE': return 'linear-gradient(135deg, #e8f5e9 0%, #c8e6c9 50%, #a5d6a7 100%)';
            case 'AGENDA_ITEM': return 'linear-gradient(135deg, #e8f5e9 0%, #c8e6c9 50%, #a5d6a7 100%)';
            case 'NEIGHBORHOOD_ALERT': return 'linear-gradient(135deg, #ffebee 0%, #ffcdd2 50%, #ef9a9a 100%)';
            case 'ACTIVITY': return 'linear-gradient(135deg, #e0f2f1 0%, #b2dfdb 50%, #80cbc4 100%)';
            default: return 'linear-gradient(135deg, #f5f5f5 0%, #eeeeee 50%, #e0e0e0 100%)';
        }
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
            case 'urgent': return 'warning';
            default: return null;
        }
    }

    get evidenceColor(): string {
        switch (this.item.evidenceTag) {
            case 'happening_now': return '#d32f2f';
            case 'open_now': return '#2e7d32';
            case 'new': return '#1976d2';
            case 'trending': return '#f57c00';
            case 'local_favorite': return '#c62828';
            case 'urgent': return '#E53935';
            default: return '#757575';
        }
    }

    navigate(): void {
        switch (this.item.type) {
            case 'PRODUCT':
                this.router.navigate(['/items', this.item.slug]); break;
            case 'SERVICE':
                this.router.navigate(['/services', this.item.slug]); break;
            case 'PLACE':
                this.router.navigate(['/', this.item.slug]); break;
            case 'EVENT':
            case 'AGENDA_ITEM':
                this.router.navigate(['/', this.item.slug]); break;
            case 'NEIGHBORHOOD_ALERT':
                this.router.navigate(['/alert', this.item.slug]); break;
            case 'ACTIVITY':
                this.router.navigate(['/activities', this.item.slug]); break;
        }
    }
}
