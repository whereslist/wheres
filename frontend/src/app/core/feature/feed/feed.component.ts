import { Component, inject, signal, computed, OnInit, effect } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatBottomSheet } from '@angular/material/bottom-sheet';
import { TranslateModule } from '@ngx-translate/core';
import { FeedService } from '../../data-access/feed.service';
import { FeedItemCardComponent } from '../../ui/feed-item-card/feed-item-card.component';
import { NeighborhoodCardComponent } from '../../ui/neighborhood-card/neighborhood-card.component';
import { NeighborhoodHeroCardComponent } from '../../ui/neighborhood-hero-card/neighborhood-hero-card.component';
import { FeedItemDto, NeighborhoodSectionDto } from '../../data-access/model/feed-item.dto';
import { FeedTab } from '../../data-access/feed.service';
import { PageModel } from '../../../shared/data-access/page.model';
import { LocationService } from '../../../shared/data-access/location.service';
import { AlertCreateComponent } from '../../../neighborhood-alert/feature/alert-create/alert-create.component';

export type NeighborhoodView = 'mural' | 'feed';

/** Section metadata for rendering icons and routes */
const SECTION_META: Record<string, { icon: string; color: string; route: string | null }> = {
  'happening_now': { icon: 'sensors', color: '#d32f2f', route: null },
  'new_nearby': { icon: 'new_releases', color: '#4a90e2', route: null },
  'trending': { icon: 'trending_up', color: '#f57c00', route: null },
  'local_favorites': { icon: 'favorite', color: '#c62828', route: '/places' },
  'EVENT': { icon: 'event', color: '#7b1fa2', route: '/events' },
  'SERVICE': { icon: ' explore_outlined ', color: '#4a90e2', route: '/services' },
  'PRODUCT': { icon: 'inventory_2', color: '#f57c00', route: '/market' },
  'ANNOUNCEMENT': { icon: 'campaign', color: '#e67e22', route: '/announcements' },
  'alerts_nearby': { icon: 'warning', color: '#E53935', route: null }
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
    NeighborhoodCardComponent,
    NeighborhoodHeroCardComponent
  ],
  templateUrl: './feed.component.html',
  styleUrl: './feed.component.css'
})
export class FeedComponent implements OnInit {

  private readonly feedService = inject(FeedService);
  private readonly router = inject(Router);
  private readonly bottomSheet = inject(MatBottomSheet);
  readonly locationService = inject(LocationService);

  readonly pageSize = 20;
  readonly loading = signal(false);
  readonly items = signal<FeedItemDto[]>([]);
  readonly totalElements = signal(0);
  readonly currentPage = signal(0);

  readonly activeTab = this.feedService.activeTab;

  // ── Neighborhood view toggle (mural vs feed) ─────────
  readonly neighborhoodView = signal<NeighborhoodView>('mural');

  // ── Sectioned neighborhood feed ──────────────────────
  readonly heroItem = signal<FeedItemDto | null>(null);
  readonly sections = signal<NeighborhoodSectionDto[]>([]);

  // ── Flat neighborhood feed ───────────────────────────
  readonly neighborhoodFeedItems = signal<FeedItemDto[]>([]);
  readonly neighborhoodFeedTotal = signal(0);
  readonly neighborhoodFeedPage = signal(0);

  /** Get section metadata (icon, color, route) */
  sectionMeta(key: string) {
    return SECTION_META[key] ?? { icon: 'category', color: '#757575', route: null };
  }

  constructor() {
    // React to location changes — reload neighborhood feed
    effect(() => {
      const lat = this.locationService.latitude();
      const lon = this.locationService.longitude();
      const _radius = this.locationService.radiusKm();
      if (this.activeTab() === 'neighborhood' && lat !== null && lon !== null) {
        if (this.neighborhoodView() === 'mural') {
          this.loadNeighborhoodSections();
        } else {
          this.loadNeighborhoodFeed(0);
        }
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
    this.heroItem.set(null);
    this.sections.set([]);
    this.neighborhoodView.set('mural');
    this.neighborhoodFeedItems.set([]);
    this.neighborhoodFeedTotal.set(0);
    this.neighborhoodFeedPage.set(0);

    if (tab === 'neighborhood') {
      if (this.locationService.hasLocation()) {
        this.loadNeighborhoodSections();
      } else {
        this.locationService.requestBrowserLocation().then(() => {
          if (this.locationService.hasLocation()) {
            this.loadNeighborhoodSections();
          }
        });
      }
    } else {
      this.loadPage(0);
    }
  }

  loadPage(page: number): void {
    if (this.activeTab() === 'neighborhood') {
      this.loadNeighborhoodSections();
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

  /** Navigate to a listing page with location context */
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

  // ── Neighborhood View Toggle ────────────────────────────

  switchNeighborhoodView(view: NeighborhoodView): void {
    if (view === this.neighborhoodView()) return;
    this.neighborhoodView.set(view);
    this.neighborhoodFeedItems.set([]);
    this.neighborhoodFeedTotal.set(0);
    this.neighborhoodFeedPage.set(0);
    this.heroItem.set(null);
    this.sections.set([]);
    if (this.locationService.hasLocation()) {
      if (view === 'feed') {
        this.loadNeighborhoodFeed(0);
      } else {
        this.loadNeighborhoodSections();
      }
    }
  }

  loadNeighborhoodFeed(page: number): void {
    const lat = this.locationService.latitude();
    const lon = this.locationService.longitude();
    if (lat === null || lon === null) return;
    this.loading.set(true);
    this.feedService.getNeighborhoodFeed(lat, lon, page, this.pageSize, this.locationService.radiusKm()).subscribe({
      next: (result) => {
        this.neighborhoodFeedItems.set(result.content);
        this.neighborhoodFeedTotal.set(result.totalElements);
        this.neighborhoodFeedPage.set(result.number);
        this.loading.set(false);
      },
      error: () => { this.loading.set(false); }
    });
  }

  onNeighborhoodFeedPageChange(event: PageEvent): void {
    this.loadNeighborhoodFeed(event.pageIndex);
  }

  openCreatePost(): void {
    this.router.navigate(['/create/post']);
  }

  openCreateAlert(): void {
    this.bottomSheet.open(AlertCreateComponent);
  }

  // ── Neighborhood Sections ──────────────────────────────

  private loadNeighborhoodSections(): void {
    const lat = this.locationService.latitude();
    const lon = this.locationService.longitude();
    if (lat === null || lon === null) return;

    this.loading.set(true);
    this.feedService.getNeighborhoodSections(lat, lon, this.locationService.radiusKm()).subscribe({
      next: (result) => {
        this.heroItem.set(result.hero);
        this.sections.set(result.sections);
        this.loading.set(false);
      },
      error: () => {
        this.loading.set(false);
      }
    });
  }
}
