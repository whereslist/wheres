import { Component, Input, inject } from '@angular/core';
import { CommonModule, CurrencyPipe, DatePipe } from '@angular/common';
import { Router } from '@angular/router';
import { TranslateModule, TranslateService } from '@ngx-translate/core';
import { MatIconModule } from '@angular/material/icon';
import { FeedItemDto } from '../../data-access/model/feed-item.dto';
import { AvatarComponent } from '../avatar/avatar.component';

@Component({
  selector: 'app-feed-item-card',
  imports: [CommonModule, CurrencyPipe, DatePipe, TranslateModule, MatIconModule, AvatarComponent],
  templateUrl: './feed-item-card.component.html',
  styleUrl: './feed-item-card.component.css'
})
export class FeedItemCardComponent {
  @Input() item!: FeedItemDto;

  private readonly router = inject(Router);
  private readonly translate = inject(TranslateService);

  get typeIcon(): string {
    switch (this.item.type) {
      case 'PRODUCT': return 'inventory_2';
      case 'SERVICE': return ' room_service ';
      case 'EVENT': return 'event';
      case 'AGENDA_ITEM': return 'calendar_today';
      case 'ANNOUNCEMENT': return 'campaign';
      case 'POST': return 'article';
      case 'COMMUNITY_POST': return 'forum';
      default: return 'circle';
    }
  }

  get typeColor(): string {
    switch (this.item.type) {
      case 'PRODUCT': return '#f57c00';
      case 'SERVICE': return '#4a90e2';
      case 'EVENT': return '#7b1fa2';
      case 'AGENDA_ITEM': return '#43a047';
      case 'ANNOUNCEMENT': return '#e67e22';
      case 'POST': return '#5c6bc0';
      case 'COMMUNITY_POST': return '#26a69a';
      default: return '#757575';
    }
  }

  get placeholderGradient(): string {
    switch (this.item.type) {
      case 'PRODUCT': return 'linear-gradient(135deg, #fff3e0, #ffe0b2)';
      case 'SERVICE': return 'linear-gradient(135deg, #e3f2fd, #bbdefb)';
      case 'EVENT': return 'linear-gradient(135deg, #f3e5f5, #e1bee7)';
      case 'AGENDA_ITEM': return 'linear-gradient(135deg, #e8f5e9, #c8e6c9)';
      case 'ANNOUNCEMENT': return 'linear-gradient(135deg, #fff3e0, #ffe0b2)';
      case 'POST': return 'linear-gradient(135deg, #e8eaf6, #c5cae9)';
      case 'COMMUNITY_POST': return 'linear-gradient(135deg, #e0f2f1, #b2dfdb)';
      default: return 'linear-gradient(135deg, #f5f5f5, #eeeeee)';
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
        this.router.navigate(['/items', this.item.slug]); break;
      case 'SERVICE':
        this.router.navigate(['/services', this.item.slug]); break;
      case 'EVENT':
      case 'AGENDA_ITEM':
        this.router.navigate(['/', this.item.slug]); break;
      case 'ANNOUNCEMENT':
        this.router.navigate(['/announcements', this.item.slug]); break;
      case 'POST':
        this.router.navigate(['/post', this.item.slug]); break;
      case 'COMMUNITY_POST':
        this.router.navigate(['/', this.item.ownerAliasName]); break;
    }
  }

  navigateToAlias(event: MouseEvent): void {
    event.stopPropagation();
    this.router.navigate(['/', this.item.ownerAliasName]);
  }
}
