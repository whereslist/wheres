import { Component, EventEmitter, Input, Output } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatChipsModule } from '@angular/material/chips';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { MatMenuModule } from '@angular/material/menu';
import { EntityType } from '../../data-access/model/general-response.dto';
import { SearchFilter, SearchSortOption, PriceRange } from '../../data-access/model/search-filter.model';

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
  standalone: true,
  imports: [
    CommonModule,
    MatChipsModule,
    MatIconModule,
    MatButtonModule,
    MatMenuModule
  ],
  templateUrl: './search-filters.component.html',
  styleUrl: './search-filters.component.css'
})
export class SearchFiltersComponent {
  @Input() currentFilter: SearchFilter = {};
  @Input() showEntityTypeFilter = true;
  @Input() categories: string[] = [];

  @Output() filterChange = new EventEmitter<SearchFilter>();

  entityTypes: FilterOption[] = [
    { label: 'Todos', value: '', icon: 'apps' },
    { label: 'Lugares', value: 'place', icon: 'location_on' },
    { label: 'Eventos', value: 'event', icon: 'event' },
    { label: 'Pessoas', value: 'person', icon: 'person' }
  ];

  sortOptions: FilterOption[] = [
    { label: 'Relevância', value: 'relevance' },
    { label: 'Nome', value: 'name' },
    { label: 'Avaliação', value: 'rating' },
    { label: 'Data', value: 'date' }
  ];

  // Rating filter uses 1-5 scale; show stars separately for styling
  ratingOptions: FilterOption[] = [
    { label: 'Qualquer', value: '' },
    { label: '1+', value: '1', stars: '★' },
    { label: '2+', value: '2', stars: '★★' },
    { label: '3+', value: '3', stars: '★★★' },
    { label: '4+', value: '4', stars: '★★★★' },
    { label: '5', value: '5', stars: '★★★★★' }
  ];

  priceRangeOptions: FilterOption[] = [
    { label: 'Qualquer', value: '' },
    { label: 'Barato', value: 'CHEAP' },
    { label: 'Econômico', value: 'ECONOMICAL' },
    { label: 'Médio', value: 'MODERATE' },
    { label: 'Elevado', value: 'ELEVATED' },
    { label: 'Caro', value: 'EXPENSIVE' }
  ];

  onEntityTypeChange(type: string): void {
    const newFilter: SearchFilter = {
      ...this.currentFilter,
      entityType: type === '' ? undefined : type as EntityType
    };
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

  hasPlaceTypeFilters(): boolean {
    return !!(
      this.currentFilter.isCommercial ||
      this.currentFilter.isNature ||
      this.currentFilter.isPublicSpace
    );
  }

  getPlaceTypeLabel(): string {
    const active: string[] = [];
    if (this.currentFilter.isCommercial) active.push('Comercial');
    if (this.currentFilter.isNature) active.push('Natureza');
    if (this.currentFilter.isPublicSpace) active.push('Espaço Público');
    return active.length > 0 ? active.join(', ') : 'Tipo de lugar';
  }

  clearFilters(): void {
    this.filterChange.emit({});
  }

  hasActiveFilters(): boolean {
    return !!(
      this.currentFilter.entityType ||
      this.currentFilter.category ||
      this.currentFilter.sortBy ||
      this.currentFilter.isOpen !== undefined ||
      this.currentFilter.minRating !== undefined ||
      this.currentFilter.priceRange ||
      this.currentFilter.isCommercial !== undefined ||
      this.currentFilter.isNature !== undefined ||
      this.currentFilter.isPublicSpace !== undefined
    );
  }

  getSelectedEntityLabel(): string {
    const selected = this.entityTypes.find(t => t.value === (this.currentFilter.entityType || ''));
    return selected?.label || 'Todos';
  }

  getSelectedSortLabel(): string {
    const selected = this.sortOptions.find(s => s.value === this.currentFilter.sortBy);
    return selected?.label || 'Relevância';
  }

  getSelectedRatingLabel(): string {
    if (this.currentFilter.minRating === undefined) return 'Avaliação';
    const selected = this.ratingOptions.find(r => r.value === this.currentFilter.minRating?.toString());
    if (!selected) return 'Avaliação';
    return selected.stars ? `${selected.label} ${selected.stars}` : selected.label;
  }

  getSelectedPriceLabel(): string {
    if (!this.currentFilter.priceRange) return 'Preço';
    const selected = this.priceRangeOptions.find(p => p.value === this.currentFilter.priceRange);
    return selected?.label || 'Preço';
  }
}
