import { Component, EventEmitter, inject, Input, Output } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatChipsModule } from '@angular/material/chips';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { MatMenuModule } from '@angular/material/menu';
import { EntityType } from '../../data-access/model/general-response.dto';
import { SearchFilter, SearchSortOption, PriceRange } from '../../data-access/model/search-filter.model';
import { TranslateModule, TranslateService } from "@ngx-translate/core";
import { LocationService } from '../../../shared/data-access/location.service';

interface FilterOption {
  label: string;
  value: string;
  icon?: string;
  stars?: string;
}

/**
 * Search filters component with chips for filtering search results.
 * Implements Single Responsibility Principle - handles only filter UI logic.
 */
@Component({
  selector: 'app-search-filters',
  imports: [
    CommonModule,
    TranslateModule,
    MatChipsModule,
    MatIconModule,
    MatButtonModule,
    MatMenuModule,
  ],
  templateUrl: './search-filters.component.html',
  styleUrl: './search-filters.component.css'
})
export class SearchFiltersComponent {
  @Input() currentFilter: SearchFilter = {};
  @Input() showEntityTypeFilter = true;
  @Input() categories: string[] = [];

  @Output() filterChange = new EventEmitter<SearchFilter>();

  private translate = inject(TranslateService);
  private locationService = inject(LocationService);

  readonly radiusOptions = [5, 10, 25, 50, 100];

  get nearMeActive(): boolean {
    return this.currentFilter.lat !== undefined;
  }

  onNearMeToggle(): void {
    if (this.nearMeActive) {
      const { lat, lon, radiusKm, ...rest } = this.currentFilter;
      this.filterChange.emit(rest);
      return;
    }
    const coordinates = this.getAvailableCoordinates();
    if (coordinates) {
      this.filterChange.emit({
        ...this.currentFilter,
        lat: coordinates.lat,
        lon: coordinates.lon,
        radiusKm: this.currentFilter.radiusKm ?? this.locationService.radiusKm()
      });
    } else {
      // No location yet — request browser permission and activate when resolved
      this.locationService.requestBrowserLocation().then(() => {
        const freshCoordinates = this.getAvailableCoordinates();
        if (freshCoordinates) {
          this.filterChange.emit({
            ...this.currentFilter,
            lat: freshCoordinates.lat,
            lon: freshCoordinates.lon,
            radiusKm: this.currentFilter.radiusKm ?? this.locationService.radiusKm()
          });
          return;
        }

        // If permission was denied or unavailable, still trigger refresh so parent executes search flow.
        this.filterChange.emit({ ...this.currentFilter });
      });
    }
  }

  onRadiusChange(km: number): void {
    const coordinates = this.getAvailableCoordinates();
    if (!coordinates) return;
    this.locationService.setRadius(km);
    this.filterChange.emit({
      ...this.currentFilter,
      lat: coordinates.lat,
      lon: coordinates.lon,
      radiusKm: km
    });
  }

  get entityTypes(): FilterOption[] {
    return [
      { label: this.translate.instant('search.filters.all'), value: '', icon: 'apps' },
      { label: this.translate.instant('search.filters.places'), value: 'place', icon: 'location_on' },
      { label: this.translate.instant('search.filters.events'), value: 'event', icon: 'event' },
      { label: this.translate.instant('search.filters.activities'), value: 'activity', icon: 'local_activity' },
      { label: this.translate.instant('search.filters.people'), value: 'person', icon: 'person' },
      { label: this.translate.instant('search.filters.products'), value: 'product', icon: 'storefront' },
      { label: this.translate.instant('search.filters.services'), value: 'service', icon: 'star' },
      { label: this.translate.instant('search.filters.announcements'), value: 'announcement', icon: 'campaign' },
      { label: this.translate.instant('search.filters.providers'), value: 'service_provider', icon: 'handshake' }
    ];
  }

  get sortOptions(): FilterOption[] {
    return [
      { label: this.translate.instant('search.filters.relevance'), value: 'relevance' },
      { label: this.translate.instant('search.filters.name'), value: 'name' },
      { label: this.translate.instant('search.filters.rating'), value: 'rating' },
      { label: this.translate.instant('search.filters.date'), value: 'date' }
    ];
  }

  get eventTypeOptions(): FilterOption[] {
    return [
      { label: this.translate.instant('search.filters.eventType.online'), value: 'ONLINE', icon: 'videocam' },
      { label: this.translate.instant('search.filters.eventType.presential'), value: 'PRESENTIAL', icon: 'place' },
      { label: this.translate.instant('search.filters.eventType.hybrid'), value: 'HYBRID', icon: 'swap_horiz' }
    ];
  }

  get timeFilterOptions(): FilterOption[] {
    return [
      { label: this.translate.instant('search.filters.time.upcoming'), value: 'upcoming', icon: 'event_available' },
      { label: this.translate.instant('search.filters.time.past'), value: 'past', icon: 'event_busy' }
    ];
  }

  // Rating filter uses 1-5 scale; show stars separately for styling
  get ratingOptions(): FilterOption[] {
    return [
      { label: this.translate.instant('search.filters.any'), value: '' },
      { label: '1+', value: '1', stars: '★' },
      { label: '2+', value: '2', stars: '★★' },
      { label: '3+', value: '3', stars: '★★★' },
      { label: '4+', value: '4', stars: '★★★★' },
      { label: '5', value: '5', stars: '★★★★★' }
    ];
  }

  get priceRangeOptions(): FilterOption[] {
    return [
      { label: this.translate.instant('search.filters.any'), value: '' },
      { label: this.translate.instant('review.priceRange.cheap'), value: 'CHEAP' },
      { label: this.translate.instant('review.priceRange.economical'), value: 'ECONOMICAL' },
      { label: this.translate.instant('review.priceRange.moderate'), value: 'MODERATE' },
      { label: this.translate.instant('review.priceRange.elevated'), value: 'ELEVATED' },
      { label: this.translate.instant('review.priceRange.expensive'), value: 'EXPENSIVE' }
    ];
  }

  onEntityTypeChange(type: string): void {
    const newFilter: SearchFilter = {
      ...this.currentFilter,
      entityType: type === '' ? undefined : type as EntityType
    };
    // Auto-activate near me when filtering by type, if coordinates are available
    if (type !== '' && !this.nearMeActive && this.locationService.hasLocation()) {
      newFilter.lat = this.locationService.latitude()!;
      newFilter.lon = this.locationService.longitude()!;
      newFilter.radiusKm = newFilter.radiusKm ?? this.locationService.radiusKm();
    }
    this.filterChange.emit(newFilter);
  }

  onCategoryChange(category: string): void {
    const newFilter: SearchFilter = {
      ...this.currentFilter,
      category: category === '' ? undefined : category
    };
    this.filterChange.emit(newFilter);
  }

  onSortChange(sort: string): void {
    const newFilter: SearchFilter = {
      ...this.currentFilter,
      sortBy: sort as SearchSortOption
    };
    this.filterChange.emit(newFilter);
  }

  onOpenStatusChange(isOpen: boolean | undefined): void {
    const newFilter: SearchFilter = {
      ...this.currentFilter,
      isOpen
    };
    this.filterChange.emit(newFilter);
  }

  onMinRatingChange(rating: string): void {
    const newFilter: SearchFilter = {
      ...this.currentFilter,
      minRating: rating === '' ? undefined : parseInt(rating, 10)
    };
    this.filterChange.emit(newFilter);
  }

  onPriceRangeChange(priceRange: string): void {
    const newFilter: SearchFilter = {
      ...this.currentFilter,
      priceRange: priceRange === '' ? undefined : priceRange as PriceRange
    };
    this.filterChange.emit(newFilter);
  }

  onPlaceTypeToggle(key: 'isCommercial' | 'isNature' | 'isPublicSpace'): void {
    const newFilter: SearchFilter = {
      ...this.currentFilter,
      [key]: this.currentFilter[key] ? undefined : true
    };
    this.filterChange.emit(newFilter);
  }

  onEventTypeChange(eventType: string): void {
    const newFilter: SearchFilter = {
      ...this.currentFilter,
      eventType: eventType === '' ? undefined : eventType as 'ONLINE' | 'PRESENTIAL' | 'HYBRID'
    };
    this.filterChange.emit(newFilter);
  }

  onTimeFilterChange(timeFilter: string): void {
    const newFilter: SearchFilter = {
      ...this.currentFilter,
      timeFilter: timeFilter === '' ? undefined : timeFilter as 'upcoming' | 'past'
    };
    this.filterChange.emit(newFilter);
  }

  get productTypeOptions(): FilterOption[] {
    return [
      { label: this.translate.instant('product.type.sale'), value: 'SALE', icon: 'sell' },
      { label: this.translate.instant('product.type.rent'), value: 'RENT', icon: 'key' },
      { label: this.translate.instant('product.type.offer'), value: 'OFFER', icon: 'redeem' }
    ];
  }

  get conditionOptions(): FilterOption[] {
    return [
      { label: this.translate.instant('product.condition.new'), value: 'NEW' },
      { label: this.translate.instant('product.condition.used'), value: 'USED' }
    ];
  }

  onProductTypeChange(productType: string): void {
    const newFilter: SearchFilter = {
      ...this.currentFilter,
      productType: productType === '' ? undefined : productType as 'SALE' | 'RENT' | 'OFFER'
    };
    this.filterChange.emit(newFilter);
  }

  onConditionChange(condition: string): void {
    const newFilter: SearchFilter = {
      ...this.currentFilter,
      condition: condition === '' ? undefined : condition as 'NEW' | 'USED'
    };
    this.filterChange.emit(newFilter);
  }

  getSelectedProductTypeLabel(): string {
    if (!this.currentFilter.productType) return this.translate.instant('search.filters.productType');
    const selected = this.productTypeOptions.find(o => o.value === this.currentFilter.productType);
    return selected?.label || this.translate.instant('search.filters.productType');
  }

  getSelectedConditionLabel(): string {
    if (!this.currentFilter.condition) return this.translate.instant('search.filters.condition');
    const selected = this.conditionOptions.find(o => o.value === this.currentFilter.condition);
    return selected?.label || this.translate.instant('search.filters.condition');
  }

  private static readonly SYMBOL_MAP: Record<string, string> = {
    BRL: 'R$', USD: '$', EUR: '€', GBP: '£',
    JPY: '¥', ARS: '$', CLP: '$', COP: '$',
    MXN: '$', PEN: 'S/', UYU: '$U', CAD: 'C$', AUD: 'A$', CHF: 'Fr',
  };

  getCurrencySymbol(code: string): string {
    if (!code) return '';
    if (SearchFiltersComponent.SYMBOL_MAP[code]) return SearchFiltersComponent.SYMBOL_MAP[code];
    try {
      const parts = new Intl.NumberFormat(undefined, {
        style: 'currency', currency: code, currencyDisplay: 'narrowSymbol'
      }).formatToParts(1);
      const sym = parts.find(p => p.type === 'currency');
      if (sym?.value) return sym.value;
    } catch { /* fallback */ }
    return code;
  }

  readonly priceFilterCurrencies = ['USD', 'BRL', 'EUR', 'GBP', 'ARS', 'COP'];
  tempMinPrice: number | null = null;
  tempMaxPrice: number | null = null;
  tempCurrency = 'USD';

  onOpenPriceMenu(): void {
    this.tempMinPrice = this.currentFilter.minPrice ?? null;
    this.tempMaxPrice = this.currentFilter.maxPrice ?? null;
    this.tempCurrency = this.currentFilter.currency ?? 'USD';
  }

  onMinPriceInput(event: Event): void {
    const val = (event.target as HTMLInputElement).value;
    this.tempMinPrice = val !== '' ? parseFloat(val) : null;
  }

  onMaxPriceInput(event: Event): void {
    const val = (event.target as HTMLInputElement).value;
    this.tempMaxPrice = val !== '' ? parseFloat(val) : null;
  }

  onApplyPriceFilter(): void {
    const newFilter: SearchFilter = {
      ...this.currentFilter,
      minPrice: this.tempMinPrice != null ? this.tempMinPrice : undefined,
      maxPrice: this.tempMaxPrice != null ? this.tempMaxPrice : undefined,
      currency: this.tempCurrency
    };
    this.filterChange.emit(newFilter);
  }

  onClearPriceFilter(): void {
    this.tempMinPrice = null;
    this.tempMaxPrice = null;
    const newFilter: SearchFilter = {
      ...this.currentFilter,
      minPrice: undefined,
      maxPrice: undefined,
      currency: undefined
    };
    this.filterChange.emit(newFilter);
  }

  hasPriceFilter(): boolean {
    return this.currentFilter.minPrice !== undefined || this.currentFilter.maxPrice !== undefined;
  }

  tempDateFrom = '';
  tempDateTo = '';

  onOpenDateMenu(): void {
    this.tempDateFrom = this.currentFilter.dateFrom
      ? this.currentFilter.dateFrom.toISOString().substring(0, 10)
      : '';
    this.tempDateTo = this.currentFilter.dateTo
      ? this.currentFilter.dateTo.toISOString().substring(0, 10)
      : '';
  }

  onDateFromInput(event: Event): void {
    this.tempDateFrom = (event.target as HTMLInputElement).value;
  }

  onDateToInput(event: Event): void {
    this.tempDateTo = (event.target as HTMLInputElement).value;
  }

  onApplyDateFilter(): void {
    const newFilter: SearchFilter = {
      ...this.currentFilter,
      dateFrom: this.tempDateFrom ? new Date(this.tempDateFrom) : undefined,
      dateTo: this.tempDateTo ? new Date(this.tempDateTo) : undefined
    };
    this.filterChange.emit(newFilter);
  }

  onClearDateFilter(): void {
    this.tempDateFrom = '';
    this.tempDateTo = '';
    const newFilter: SearchFilter = {
      ...this.currentFilter,
      dateFrom: undefined,
      dateTo: undefined
    };
    this.filterChange.emit(newFilter);
  }

  hasDateFilter(): boolean {
    return !!(this.currentFilter.dateFrom || this.currentFilter.dateTo);
  }

  getDateFilterLabel(): string {
    if (!this.hasDateFilter()) return this.translate.instant('search.filters.dateRange.label');
    const from = this.currentFilter.dateFrom?.toLocaleDateString();
    const to = this.currentFilter.dateTo?.toLocaleDateString();
    if (from && to) return `${from} – ${to}`;
    if (from) return `≥ ${from}`;
    return `≤ ${to}`;
  }

  getPriceFilterLabel(): string {
    if (!this.hasPriceFilter()) return this.translate.instant('search.filters.priceRange.label');
    const cur = this.currentFilter.currency ?? '';
    const min = this.currentFilter.minPrice;
    const max = this.currentFilter.maxPrice;
    if (min !== undefined && max !== undefined) return `${cur} ${min}–${max}`;
    if (min !== undefined) return `${cur} ≥ ${min}`;
    return `${cur} ≤ ${max}`;
  }

  hasPlaceTypeFilters(): boolean {
    return !!(
      this.currentFilter.isCommercial ||
      this.currentFilter.isNature ||
      this.currentFilter.isPublicSpace
    );
  }

  getPlaceTypeLabel(): string {
    const active: string[] = [];
    if (this.currentFilter.isCommercial) active.push(this.translate.instant('search.filters.commercial'));
    if (this.currentFilter.isNature) active.push(this.translate.instant('profile.header.nature'));
    if (this.currentFilter.isPublicSpace) active.push(this.translate.instant('profile.header.publicSpace'));
    return active.length > 0 ? active.join(', ') : this.translate.instant('search.filters.placeType');
  }

  clearFilters(): void {
    if (this.currentFilter.lat !== undefined && this.currentFilter.lon !== undefined) {
      this.filterChange.emit({
        lat: this.currentFilter.lat,
        lon: this.currentFilter.lon,
        radiusKm: this.currentFilter.radiusKm
      });
      return;
    }
    this.filterChange.emit({});
  }

  hasActiveFilters(): boolean {
    return !!(
      this.currentFilter.category ||
      this.currentFilter.sortBy ||
      this.currentFilter.isOpen !== undefined ||
      this.currentFilter.minRating !== undefined ||
      this.currentFilter.priceRange ||
      this.currentFilter.isCommercial !== undefined ||
      this.currentFilter.isNature !== undefined ||
      this.currentFilter.isPublicSpace !== undefined ||
      this.currentFilter.eventType ||
      this.currentFilter.timeFilter ||
      this.currentFilter.productType ||
      this.currentFilter.condition ||
      this.currentFilter.serviceMode ||
      this.currentFilter.announcementType ||
      this.currentFilter.minPrice !== undefined ||
      this.currentFilter.maxPrice !== undefined ||
      this.currentFilter.dateFrom !== undefined ||
      this.currentFilter.dateTo !== undefined
    );
  }

  getSelectedEntityLabel(): string {
    const selected = this.entityTypes.find(t => t.value === (this.currentFilter.entityType || ''));
    return selected?.label || this.translate.instant('search.filters.all');
  }

  getSelectedSortLabel(): string {
    const selected = this.sortOptions.find(s => s.value === this.currentFilter.sortBy);
    return selected?.label || this.translate.instant('search.filters.relevance');
  }

  getSelectedRatingLabel(): string {
    if (this.currentFilter.minRating === undefined) return this.translate.instant('search.filters.rating');
    const selected = this.ratingOptions.find(r => r.value === this.currentFilter.minRating?.toString());
    if (!selected) return this.translate.instant('search.filters.rating');
    return selected.stars ? `${selected.label} ${selected.stars}` : selected.label;
  }

  getSelectedPriceLabel(): string {
    if (!this.currentFilter.priceRange) return this.translate.instant('search.filters.price');
    const selected = this.priceRangeOptions.find(p => p.value === this.currentFilter.priceRange);
    return selected?.label || this.translate.instant('search.filters.price');
  }

  getSelectedEventTypeLabel(): string {
    if (!this.currentFilter.eventType) return this.translate.instant('search.filters.eventType.label');
    const selected = this.eventTypeOptions.find(o => o.value === this.currentFilter.eventType);
    return selected?.label || this.translate.instant('search.filters.eventType.label');
  }

  getSelectedTimeFilterLabel(): string {
    if (!this.currentFilter.timeFilter) return this.translate.instant('search.filters.time.label');
    const selected = this.timeFilterOptions.find(o => o.value === this.currentFilter.timeFilter);
    return selected?.label || this.translate.instant('search.filters.time.label');
  }

  get serviceModeOptions(): FilterOption[] {
    return [
      { label: this.translate.instant('service.mode.remote'), value: 'REMOTE', icon: 'videocam' },
      { label: this.translate.instant('service.mode.onsite'), value: 'ON_SITE', icon: 'place' },
      { label: this.translate.instant('service.mode.both'), value: 'BOTH', icon: 'swap_horiz' }
    ];
  }

  onServiceModeChange(mode: string): void {
    const newFilter: SearchFilter = {
      ...this.currentFilter,
      serviceMode: mode === '' ? undefined : mode as 'REMOTE' | 'ON_SITE' | 'BOTH'
    };
    this.filterChange.emit(newFilter);
  }

  getSelectedServiceModeLabel(): string {
    if (!this.currentFilter.serviceMode) return this.translate.instant('search.filters.serviceMode');
    const selected = this.serviceModeOptions.find(o => o.value === this.currentFilter.serviceMode);
    return selected?.label || this.translate.instant('search.filters.serviceMode');
  }

  get announcementTypeOptions(): FilterOption[] {
    return [
      { label: this.translate.instant('announcement.type.looking_for'), value: 'LOOKING_FOR', icon: 'search' },
      { label: this.translate.instant('announcement.type.offering'), value: 'OFFERING', icon: 'volunteer_activism' },
      { label: this.translate.instant('announcement.type.lost_and_found'), value: 'LOST_AND_FOUND', icon: 'find_in_page' },
      { label: this.translate.instant('announcement.type.neighborhood'), value: 'NEIGHBORHOOD', icon: 'groups' }
    ];
  }

  onAnnouncementTypeChange(announcementType: string): void {
    const newFilter: SearchFilter = {
      ...this.currentFilter,
      announcementType: announcementType === '' ? undefined : announcementType as 'LOOKING_FOR' | 'OFFERING' | 'LOST_AND_FOUND' | 'NEIGHBORHOOD'
    };
    this.filterChange.emit(newFilter);
  }

  getSelectedAnnouncementTypeLabel(): string {
    if (!this.currentFilter.announcementType) return this.translate.instant('search.filters.announcementType');
    const selected = this.announcementTypeOptions.find(o => o.value === this.currentFilter.announcementType);
    return selected?.label || this.translate.instant('search.filters.announcementType');
  }

  private getAvailableCoordinates(): { lat: number; lon: number } | null {
    if (this.currentFilter.lat !== undefined && this.currentFilter.lon !== undefined) {
      return { lat: this.currentFilter.lat, lon: this.currentFilter.lon };
    }

    if (this.locationService.hasLocation()) {
      return {
        lat: this.locationService.latitude()!,
        lon: this.locationService.longitude()!
      };
    }

    return null;
  }
}
