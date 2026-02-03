import { Component, EventEmitter, Input, Output } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatChipsModule } from '@angular/material/chips';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { MatMenuModule } from '@angular/material/menu';
import { EntityType } from '../../data-access/model/general-response.dto';
import { SearchFilter, SearchSortOption } from '../../data-access/model/search-filter.model';

interface FilterOption {
  label: string;
  value: string;
  icon?: string;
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

  clearFilters(): void {
    this.filterChange.emit({});
  }

  hasActiveFilters(): boolean {
    return !!(
      this.currentFilter.entityType ||
      this.currentFilter.category ||
      this.currentFilter.sortBy ||
      this.currentFilter.isOpen !== undefined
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
}
