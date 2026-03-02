import { Component, Input, inject } from '@angular/core';
import { CommonModule, CurrencyPipe } from '@angular/common';
import { Router } from '@angular/router';
import { TranslateModule } from '@ngx-translate/core';
import { MatIconModule } from '@angular/material/icon';
import { FeedItemDto } from '../../data-access/model/feed-item.dto';
import { AvatarComponent } from '../avatar/avatar.component';

@Component({
  selector: 'app-feed-item-card',
  imports: [CommonModule, CurrencyPipe, TranslateModule, MatIconModule, AvatarComponent],
  templateUrl: './feed-item-card.component.html',
  styleUrl: './feed-item-card.component.css'
})
export class FeedItemCardComponent {
  @Input() item!: FeedItemDto;

  private readonly router = inject(Router);

  get typeIcon(): string {
    switch (this.item.type) {
      case 'PRODUCT': return 'inventory_2';
      case 'SERVICE': return 'explore';
      case 'EVENT':   return 'event';
    }
  }

  get typeColor(): string {
    switch (this.item.type) {
      case 'PRODUCT': return '#f57c00';
      case 'SERVICE': return '#1976d2';
      case 'EVENT':   return '#7b1fa2';
    }
  }

  get placeholderGradient(): string {
    switch (this.item.type) {
      case 'PRODUCT': return 'linear-gradient(135deg, #fff3e0, #ffe0b2)';
      case 'SERVICE': return 'linear-gradient(135deg, #e3f2fd, #bbdefb)';
      case 'EVENT':   return 'linear-gradient(135deg, #f3e5f5, #e1bee7)';
    }
  }

  get timeAgo(): string {
    if (!this.item.createdAt) return '';
    const diff = Date.now() - new Date(this.item.createdAt).getTime();
    const mins  = Math.floor(diff / 60_000);
    const hours = Math.floor(diff / 3_600_000);
    const days  = Math.floor(diff / 86_400_000);
    if (mins  <  1) return 'agora';
    if (mins  < 60) return `${mins}m`;
    if (hours < 24) return `${hours}h`;
    return `${days}d`;
  }

  navigate(): void {
    switch (this.item.type) {
      case 'PRODUCT': this.router.navigate(['/p', this.item.slug]); break;
      case 'SERVICE': this.router.navigate(['/s', this.item.slug]); break;
      case 'EVENT':   this.router.navigate(['/', this.item.ownerAliasName]); break;
    }
  }

  navigateToAlias(event: MouseEvent): void {
    event.stopPropagation();
    this.router.navigate(['/', this.item.ownerAliasName]);
  }
}
