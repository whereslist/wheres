import { Component, inject, signal, computed, OnInit, effect, untracked } from '@angular/core';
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
import { FeedItemDto, NeighborhoodSectionDto, DiscoverySectionDto } from '../../data-access/model/feed-item.dto';
import { FeedTab } from '../../data-access/feed.service';
import { PageModel } from '../../../shared/data-access/page.model';
import { LocationService } from '../../../shared/data-access/location.service';
import { AlertCreateComponent } from '../../../neighborhood-alert/feature/alert-create/alert-create.component';

export type NeighborhoodView = 'mural' | 'feed';

/** Section metadata for rendering icons and routes */
const SECTION_META: Record<string, { icon: string; color: string; route: string | null }> = {
  'happening_now': { icon: 'sensors', color: '#d32f2f', route: null },
  'open_now': { icon: 'storefront', color: '#8E8580', route: '/places' },
  'new_nearby': { icon: 'new_releases', color: '#4a90e2', route: null },
  'trending': { icon: 'trending_up', color: '#f57c00', route: null },
  'local_favorites': { icon: 'favorite', color: '#c62828', route: '/places' },
  'EVENT': { icon: 'event', color: '#7b1fa2', route: '/events' },
  'SERVICE': { icon: 'room_service', color: '#4a90e2', route: '/services' },
  'PRODUCT': { icon: 'inventory_2', color: '#f57c00', route: '/market' },
  'ANNOUNCEMENT': { icon: 'campaign', color: '#e67e22', route: '/announcements' },
  'ACTIVITY': { icon: 'event_repeat', color: '#f99c57', route: null },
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

  // ── Discovery feed ─────────────────────────────────
  readonly discoverySections = signal<DiscoverySectionDto[]>([]);

  /** Get section metadata (icon, color, route) */
  sectionMeta(key: string) {
    return SECTION_META[key] ?? { icon: 'category', color: '#757575', route: null };
  }

  // ── Discovery helpers ───────────────────────────────

  /** Navigate a discovery item based on its type */
  navigateDiscoveryItem(item: FeedItemDto): void {
    switch (item.type) {
      case 'ACTIVITY': this.router.navigate(['/activities', item.slug]); break;
      case 'EVENT': this.router.navigate(['/', item.slug]); break;
      case 'PLACE': this.router.navigate(['/', item.slug]); break;
      case 'PRODUCT': this.router.navigate(['/items', item.slug]); break;
      case 'SERVICE': this.router.navigate(['/services', item.slug]); break;
      case 'ANNOUNCEMENT': this.router.navigate(['/announcements', item.slug]); break;
      default: this.router.navigate(['/', item.slug]); break;
    }
  }

  /** Extract clock time from evidenceDetail like "Starts at 15:00" or "Começa às 15:00" */
  extractTime(item: FeedItemDto): string | null {
    if (!item.evidenceDetail) return null;
    const match = item.evidenceDetail.match(/(\d{1,2}:\d{2})/);
    return match ? match[1] : null;
  }

  /** Icon for item type in discovery cards */
  discoveryTypeIcon(type: string): string {
    switch (type) {
      case 'ACTIVITY': return 'event_repeat';
      case 'EVENT': return 'event';
      case 'PLACE': return 'storefront';
      case 'PRODUCT': return 'inventory_2';
      case 'SERVICE': return 'local_activity';
      default: return 'circle';
    }
  }

  /** Get the "now" section */
  get nowSection(): DiscoverySectionDto | null {
    return this.discoverySections().find(s => s.key === 'now') ?? null;
  }

  /** Get the "later_today" section */
  get laterTodaySection(): DiscoverySectionDto | null {
    return this.discoverySections().find(s => s.key === 'later_today') ?? null;
  }

  /** Get the "this_week" section */
  get thisWeekSection(): DiscoverySectionDto | null {
    return this.discoverySections().find(s => s.key === 'this_week') ?? null;
  }

  /** Group "this_week" items by day label from evidenceDetail */
  get thisWeekGrouped(): { day: string; items: FeedItemDto[] }[] {
    const section = this.thisWeekSection;
    if (!section) return [];
    const groups: Map<string, FeedItemDto[]> = new Map();
    for (const item of section.items) {
      // evidenceDetail is like "Wed 19:00" or "Qua 19:00" — extract day part
      const day = item.evidenceDetail?.split(/\s/)[0] ?? '?';
      const capitalized = day.charAt(0).toUpperCase() + day.slice(1);
      if (!groups.has(capitalized)) groups.set(capitalized, []);
      groups.get(capitalized)!.push(item);
    }
    return Array.from(groups.entries()).map(([day, items]) => ({ day, items }));
  }

  constructor() {
    // React to location changes only — reload current tab's feed
    effect(() => {
      const lat = this.locationService.latitude();
      const lon = this.locationService.longitude();
      const _radius = this.locationService.radiusKm();
      if (lat !== null && lon !== null) {
        untracked(() => {
          if (this.activeTab() === 'neighborhood') {
            if (this.neighborhoodView() === 'mural') {
              this.loadNeighborhoodSections();
            } else {
              this.loadNeighborhoodFeed(0);
            }
          } else if (this.activeTab() === 'discover') {
            this.loadDiscoveryFeed();
          }
        });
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
    this.discoverySections.set([]);

    if (tab === 'neighborhood' || tab === 'discover') {
      const loadFn = tab === 'discover'
        ? () => this.loadDiscoveryFeed()
        : () => this.loadNeighborhoodSections();
      if (this.locationService.hasLocation()) {
        loadFn();
      } else {
        this.locationService.requestBrowserLocation().then(() => {
          if (this.locationService.hasLocation()) {
            loadFn();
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

  // ── Discovery Feed ────────────────────────────────────

  private loadDiscoveryFeed(): void {
    const lat = this.locationService.latitude();
    const lon = this.locationService.longitude();
    if (lat === null || lon === null) return;

    this.loading.set(true);
    this.feedService.getDiscoveryFeed(lat, lon, this.locationService.radiusKm()).subscribe({
      next: (result) => {
        this.discoverySections.set(result.sections);
        this.loading.set(false);
      },
      error: () => {
        this.loading.set(false);
      }
    });
  }

  openCreateActivity(): void {
    this.router.navigate(['/create/activity']);
  }
}
