import { Component, inject, signal, OnInit, effect } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { TranslateModule } from '@ngx-translate/core';
import { FeedService } from '../../data-access/feed.service';
import { FeedItemCardComponent } from '../../ui/feed-item-card/feed-item-card.component';
import { FeedItemDto } from '../../data-access/model/feed-item.dto';
import { PageModel } from '../../../shared/data-access/page.model';
import { LocationService } from '../../../shared/data-access/location.service';

export type FeedTab = 'following' | 'community';

@Component({
  selector: 'app-feed',
  imports: [
    CommonModule,
    TranslateModule,
    MatPaginatorModule,
    MatProgressSpinnerModule,
    MatButtonModule,
    MatIconModule,
    FeedItemCardComponent
  ],
  templateUrl: './feed.component.html',
  styleUrl: './feed.component.css'
})
export class FeedComponent implements OnInit {

  private readonly feedService = inject(FeedService);
  private readonly router = inject(Router);
  readonly locationService = inject(LocationService);

  readonly pageSize = 20;
  readonly loading = signal(false);
  readonly items = signal<FeedItemDto[]>([]);
  readonly totalElements = signal(0);
  readonly currentPage = signal(0);

  readonly activeTab = signal<FeedTab>('following');

  constructor() {
    // React to location changes — reload community feed when user picks a new location or radius
    effect(() => {
      const lat = this.locationService.latitude();
      const lon = this.locationService.longitude();
      const _radius = this.locationService.radiusKm();
      if (this.activeTab() === 'community' && lat !== null && lon !== null) {
        this.loadCommunityPage(0);
      }
    });
  }

  ngOnInit(): void {
    this.loadPage(0);
  }

  switchTab(tab: FeedTab): void {
    if (tab === this.activeTab()) return;
    this.activeTab.set(tab);
    this.items.set([]);
    this.totalElements.set(0);
    this.currentPage.set(0);

    if (tab === 'community') {
      if (this.locationService.hasLocation()) {
        this.loadCommunityPage(0);
      } else {
        // Auto-request browser location on first community tab switch
        this.locationService.requestBrowserLocation().then(() => {
          if (this.locationService.hasLocation()) {
            this.loadCommunityPage(0);
          }
        });
      }
    } else {
      this.loadPage(0);
    }
  }

  loadPage(page: number): void {
    if (this.activeTab() === 'community') {
      this.loadCommunityPage(page);
      return;
    }
    this.loading.set(true);
    this.feedService.getFeed(page, this.pageSize).subscribe({
      next: (result: PageModel<FeedItemDto>) => {
        this.items.set(result.content);
        this.totalElements.set(result.totalElements);
        this.currentPage.set(result.number);
        this.loading.set(false);
      },
      error: () => {
        this.loading.set(false);
      }
    });
  }

  onPageChange(event: PageEvent): void {
    this.loadPage(event.pageIndex);
  }

  goExplore(): void {
    this.router.navigate(['/search']);
  }

  // ── Community ──────────────────────────────────────

  private loadCommunityPage(page: number): void {
    const lat = this.locationService.latitude();
    const lon = this.locationService.longitude();
    if (lat === null || lon === null) return;

    this.loading.set(true);
    this.feedService.getCommunityFeed(lat, lon, page, this.pageSize, this.locationService.radiusKm()).subscribe({
      next: (result: PageModel<FeedItemDto>) => {
        this.items.set(result.content);
        this.totalElements.set(result.totalElements);
        this.currentPage.set(result.number);
        this.loading.set(false);
      },
      error: () => {
        this.loading.set(false);
      }
    });
  }
}
