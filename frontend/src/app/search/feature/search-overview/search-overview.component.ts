import { Component, inject, OnDestroy, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute } from '@angular/router';
import { MatDialog } from '@angular/material/dialog';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { Title } from '@angular/platform-browser';
import { TranslateModule } from '@ngx-translate/core';
import { Subject, take, takeUntil } from 'rxjs';

import { SharedResultService } from '../../data-access/shared-result.service';
import { SearchService } from '../../data-access/search.service';
import { SearchGeneralResponseDto } from '../../data-access/model/search-general-response.dto';
import { GeneralResponseDto } from '../../data-access/model/general-response.dto';
import { SearchFilter } from '../../data-access/model/search-filter.model';
import { NavigationService } from '../../../shared/data-access/navigation.service';
import { FollowStateService } from '../../../follow/data-access/follow-state.service';

import { SearchCardComponent } from '../../ui/search-card/search-card.component';
import { SearchFiltersComponent } from '../../ui/search-filters/search-filters.component';
import { SearchPreviewModalComponent } from '../../ui/search-preview-modal/search-preview-modal.component';
import { SearchFeaturedResultCardComponent } from '../../ui/search-featured-result-card/search-featured-result-card.component';

/**
 * Search overview page with Airbnb-style cards and filtering.
 * Implements clean architecture with separation of concerns.
 */
@Component({
  selector: 'search-overview',
  imports: [
    CommonModule,
    MatPaginatorModule,
    TranslateModule,
    SearchCardComponent,
    SearchFiltersComponent,
    SearchFeaturedResultCardComponent
  ],
  templateUrl: './search-overview.component.html',
  styleUrl: './search-overview.component.css'
})
export class SearchOverviewComponent implements OnInit, OnDestroy {

  private destroy$ = new Subject<void>();
  private searchService = inject(SearchService);
  private sharedResultService = inject(SharedResultService);
  private titleService = inject(Title);
  private navigationService = inject(NavigationService);
  private followStateService = inject(FollowStateService);
  private dialog = inject(MatDialog);

  searchResponse: SearchGeneralResponseDto = { results: [], totalHits: 0 };
  query: string = '';
  pageSize: number = 15;
  currentPage: number = 0;
  currentFilter: SearchFilter = {};

  constructor(private route: ActivatedRoute) { }

  ngOnInit(): void {
    this.route.queryParams.pipe(takeUntil(this.destroy$)).subscribe(params => {
      this.query = params['q'];
      const entityType = params['type'];

      if (!this.query) {
        this.navigationService.navigate('/');
        return;
      }

      this.titleService.setTitle(`${this.query} ~ Wheres`);

      // Apply entity type filter from URL if present
      if (entityType) {
        this.currentFilter = { ...this.currentFilter, entityType };
      }

      const cachedQuery = this.sharedResultService.getCachedQuery();
      if (this.sharedResultService.hasResults() && cachedQuery === this.query) {
        this.sharedResultService.results$.pipe(take(1)).subscribe((data) => {
          if (data) {
            this.searchResponse = data;
            // Load follow status for cached results too
            this.loadFollowStatusForResults(data.results);
          }
          this.sharedResultService.clearResults();
        });
      } else {
        this.sharedResultService.clearResults();
        this.executeSearch();
      }
    });
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  executeSearch(): void {
    const filter: SearchFilter = {
      ...this.currentFilter,
      query: this.query
    };
    this.searchService.searchWithFilters(filter, this.currentPage).subscribe(searchResponse => {
      this.searchResponse = searchResponse;
      this.titleService.setTitle(`${this.query} ~ Wheres`);

      // Load follow status for persons in batch
      this.loadFollowStatusForResults(searchResponse.results);
    });
  }

  private loadFollowStatusForResults(results: GeneralResponseDto[]): void {
    const personAliases = results
      .filter(r => r.type === 'person' || r.type === 'persons')
      .map(r => r.aliasName!);

    if (personAliases.length > 0) {
      this.followStateService.loadBatchFollowStatus('PERSON', personAliases);
    }
  }

  onFilterChange(filter: SearchFilter): void {
    this.currentFilter = filter;
    this.currentPage = 0;
    this.executeSearch();
  }

  onPageChange(event: PageEvent): void {
    this.pageSize = event.pageSize;
    this.currentPage = event.pageIndex;
    this.executeSearch();
  }

  onCardClick(result: GeneralResponseDto): void {
    const type = result.type?.toLowerCase();
    if (type === 'product' || type === 'products') {
      this.navigationService.navigate('/items', result.slug!);
    } else if (type === 'service' || type === 'services') {
      this.navigationService.navigate('/services', result.slug!);
    } else if (type === 'announcement' || type === 'announcements') {
      this.navigationService.navigate('/announcements', result.slug!);
    } else if (type === 'activity' || type === 'activities') {
      this.navigationService.navigate('/activities', result.slug!);
    } else {
      this.navigationService.navigate(result.aliasName!);
    }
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
        this.onCardClick(data.result);
      }
    });
  }

  getOtherResults(): GeneralResponseDto[] {
    if (this.currentPage === 0 && this.searchResponse.results.length > 1) {
      return this.searchResponse.results.slice(1);
    }
    return this.searchResponse.results;
  }
}
