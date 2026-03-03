import { Component, inject, signal, computed, OnInit, effect } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { TranslateModule } from '@ngx-translate/core';
import { FeedService } from '../../data-access/feed.service';
import { FeedItemCardComponent } from '../../ui/feed-item-card/feed-item-card.component';
import { CommunityCardComponent } from '../../ui/community-card/community-card.component';
import { CommunityHeroCardComponent } from '../../ui/community-hero-card/community-hero-card.component';
import { FeedItemDto } from '../../data-access/model/feed-item.dto';
import { PageModel } from '../../../shared/data-access/page.model';
import { LocationService } from '../../../shared/data-access/location.service';

export type FeedTab = 'following' | 'community';

/** A category row in the community feed */
export interface CategoryRow {
  type: string;
  icon: string;
  color: string;
  route: string;
  items: FeedItemDto[];
}

const CATEGORY_META: Record<string, { icon: string; color: string; order: number; route: string }> = {
  'EVENT': { icon: 'event', color: '#7b1fa2', order: 0, route: '/events' },
  'SERVICE': { icon: 'explore', color: '#1976d2', order: 1, route: '/services' },
  'PRODUCT': { icon: 'inventory_2', color: '#f57c00', order: 2, route: '/market' },
};

@Component({
  selector: 'app-feed',
  imports: [
    CommonModule,
    TranslateModule,
    MatPaginatorModule,
    MatProgressSpinnerModule,
    MatButtonModule,
    MatIconModule,
    FeedItemCardComponent,
    CommunityCardComponent,
    CommunityHeroCardComponent
  ],
  templateUrl: './feed.component.html',
  styleUrl: './feed.component.css'
})
export class FeedComponent implements OnInit {

  private readonly feedService = inject(FeedService);
  private readonly router = inject(Router);
  readonly locationService = inject(LocationService);

  readonly pageSize = 20;
  readonly communityPageSize = 30;
  readonly loading = signal(false);
  readonly items = signal<FeedItemDto[]>([]);
  readonly totalElements = signal(0);
  readonly currentPage = signal(0);

  readonly activeTab = signal<FeedTab>('following');

  /** The first community item becomes the featured "postcard" */
  readonly featuredItem = computed<FeedItemDto | null>(() => {
    if (this.activeTab() !== 'community') return null;
    return this.items().length > 0 ? this.items()[0] : null;
  });

  /** Remaining items grouped by type into horizontal category rows */
  readonly categoryRows = computed<CategoryRow[]>(() => {
    if (this.activeTab() !== 'community') return [];
    const remaining = this.items().slice(1); // skip featured
    const grouped = new Map<string, FeedItemDto[]>();
    for (const item of remaining) {
      const list = grouped.get(item.type) ?? [];
      list.push(item);
      grouped.set(item.type, list);
    }
    return Array.from(grouped.entries())
      .filter(([type]) => CATEGORY_META[type])
      .map(([type, items]) => ({
        type,
        icon: CATEGORY_META[type].icon,
        color: CATEGORY_META[type].color,
        route: CATEGORY_META[type].route,
        items: items.slice(0, 8) // max 8 per row
      }))
      .sort((a, b) => (CATEGORY_META[a.type]?.order ?? 99) - (CATEGORY_META[b.type]?.order ?? 99));
  });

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

  /** Navigate to a category listing page with location context */
  seeMore(route: string): void {
    const params: Record<string, string> = {};
    const lat = this.locationService.latitude();
    const lon = this.locationService.longitude();
    if (lat !== null && lon !== null) {
      params['lat'] = lat.toFixed(6);
      params['lon'] = lon.toFixed(6);
      params['radiusKm'] = String(this.locationService.radiusKm());
    }
    this.router.navigate([route], { queryParams: params });
  }

  // ── Community ──────────────────────────────────────

  private loadCommunityPage(page: number): void {
    const lat = this.locationService.latitude();
    const lon = this.locationService.longitude();
    if (lat === null || lon === null) return;

    this.loading.set(true);
    this.feedService.getCommunityFeed(lat, lon, page, this.communityPageSize, this.locationService.radiusKm()).subscribe({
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
