import { Component, inject, OnDestroy, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router } from '@angular/router';
import { MatDialog } from '@angular/material/dialog';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatIconModule } from '@angular/material/icon';
import { Title } from '@angular/platform-browser';
import { Subject, takeUntil } from 'rxjs';

import { SearchService } from '../../data-access/search.service';
import { SearchGeneralResponseDto } from '../../data-access/model/search-general-response.dto';
import { GeneralResponseDto } from '../../data-access/model/general-response.dto';
import { SearchFilter } from '../../data-access/model/search-filter.model';
import { NavigationService } from '../../../shared/data-access/navigation.service';

import { PlaceSearchCardComponent } from '../../ui/place-search-card/place-search-card.component';
import { SearchFiltersComponent } from '../../ui/search-filters/search-filters.component';
import { SearchPreviewModalComponent } from '../../ui/search-preview-modal/search-preview-modal.component';
import { SearchInputComponent } from '../search-input/search-input.component';

/**
 * Places-specific search page with location-focused filters.
 */
@Component({
  selector: 'app-places-search',
  standalone: true,
  imports: [
    CommonModule,
    MatPaginatorModule,
    MatIconModule,
    PlaceSearchCardComponent,
    SearchFiltersComponent,
    SearchInputComponent
  ],
  templateUrl: './places-search.component.html',
  styleUrl: './places-search.component.css'
})
export class PlacesSearchComponent implements OnInit, OnDestroy {

  private destroy$ = new Subject<void>();
  private searchService = inject(SearchService);
  private titleService = inject(Title);
  private navigationService = inject(NavigationService);
  private dialog = inject(MatDialog);
  private router = inject(Router);

  searchResponse: SearchGeneralResponseDto = { results: [], totalHits: 0 };
  query: string = '';
  pageSize: number = 12;
  currentPage: number = 0;
  currentFilter: SearchFilter = { entityType: 'place' };
  isLoading = false;

  constructor(private route: ActivatedRoute) {}

  ngOnInit(): void {
    this.titleService.setTitle('Lugares ~ Wheres');
    
    this.route.queryParams.pipe(takeUntil(this.destroy$)).subscribe(params => {
      this.query = params['q'] || '';
      if (this.query) {
        this.executeSearch();
      }
    });
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  executeSearch(): void {
    if (!this.query.trim()) return;
    
    this.isLoading = true;
    this.searchService.searchPlaces(this.query, this.currentPage).subscribe({
      next: response => {
        this.searchResponse = response;
        this.isLoading = false;
      },
      error: () => {
        this.isLoading = false;
      }
    });
  }

  onSearch(query: string): void {
    this.query = query;
    this.currentPage = 0;
    this.router.navigate([], {
      queryParams: { q: query },
      queryParamsHandling: 'merge'
    });
    this.executeSearch();
  }

  onFilterChange(filter: SearchFilter): void {
    this.currentFilter = { ...filter, entityType: 'place' };
    this.currentPage = 0;
    this.executeSearch();
  }

  onPageChange(event: PageEvent): void {
    this.pageSize = event.pageSize;
    this.currentPage = event.pageIndex;
    this.executeSearch();
  }

  onCardClick(result: GeneralResponseDto): void {
    this.navigationService.navigate(result.aliasName);
  }

  onPreviewClick(result: GeneralResponseDto): void {
    const dialogRef = this.dialog.open(SearchPreviewModalComponent, {
      data: { result },
      maxWidth: '500px',
      width: '100%',
      panelClass: 'preview-dialog'
    });

    dialogRef.afterClosed().subscribe(data => {
      if (data?.action === 'navigate') {
        this.navigationService.navigate(data.aliasName);
      }
    });
  }
}
