import { Component, Input, inject } from '@angular/core';
import { CommonModule, CurrencyPipe } from '@angular/common';
import { Router } from '@angular/router';
import { TranslateModule, TranslateService } from '@ngx-translate/core';
import { MatIconModule } from '@angular/material/icon';
import { FeedItemDto } from '../../data-access/model/feed-item.dto';

@Component({
    selector: 'app-community-hero-card',
    imports: [CommonModule, CurrencyPipe, TranslateModule, MatIconModule],
    templateUrl: './community-hero-card.component.html',
    styleUrl: './community-hero-card.component.css'
})
export class CommunityHeroCardComponent {
    @Input() item!: FeedItemDto;

    private readonly router = inject(Router);
    private readonly translate = inject(TranslateService);

    get typeLabel(): string {
        return this.translate.instant('feed.type.' + this.item.type);
    }

    get typeIcon(): string {
        switch (this.item.type) {
            case 'PRODUCT': return 'inventory_2';
            case 'SERVICE': return 'explore';
            case 'EVENT': return 'event';
            case 'REVIEW': return 'star';
            case 'AGENDA_ITEM': return 'calendar_today';
            default: return 'circle';
        }
    }

    get typeColor(): string {
        switch (this.item.type) {
            case 'PRODUCT': return '#f57c00';
            case 'SERVICE': return '#1976d2';
            case 'EVENT': return '#7b1fa2';
            case 'REVIEW': return '#f9a825';
            case 'AGENDA_ITEM': return '#43a047';
            default: return '#757575';
        }
    }

    get placeholderGradient(): string {
        switch (this.item.type) {
            case 'PRODUCT': return 'linear-gradient(135deg, #fff3e0 0%, #ffe0b2 50%, #ffcc80 100%)';
            case 'SERVICE': return 'linear-gradient(135deg, #e3f2fd 0%, #bbdefb 50%, #90caf9 100%)';
            case 'EVENT': return 'linear-gradient(135deg, #f3e5f5 0%, #e1bee7 50%, #ce93d8 100%)';
            case 'REVIEW': return 'linear-gradient(135deg, #fffde7 0%, #fff9c4 50%, #fff59d 100%)';
            case 'AGENDA_ITEM': return 'linear-gradient(135deg, #e8f5e9 0%, #c8e6c9 50%, #a5d6a7 100%)';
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

    navigate(): void {
        switch (this.item.type) {
            case 'PRODUCT':
                this.router.navigate(['/p', this.item.slug]); break;
            case 'SERVICE':
                this.router.navigate(['/s', this.item.slug]); break;
            case 'EVENT':
            case 'AGENDA_ITEM':
            case 'REVIEW':
                this.router.navigate(['/', this.item.slug]); break;
        }
    }
}
