import { Component, inject, OnDestroy, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router } from '@angular/router';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { FormsModule } from '@angular/forms';
import { Title } from '@angular/platform-browser';
import { TranslateModule, TranslateService } from '@ngx-translate/core';
import { Subject, takeUntil } from 'rxjs';

import { SearchService } from '../../data-access/search.service';
import { SearchGeneralResponseDto } from '../../data-access/model/search-general-response.dto';
import { GeneralResponseDto } from '../../data-access/model/general-response.dto';
import { SearchFilter } from '../../data-access/model/search-filter.model';
import { NavigationService } from '../../../shared/data-access/navigation.service';
import { FollowStateService } from '../../../follow/data-access/follow-state.service';

import { PersonSearchCardComponent } from '../../ui/person-search-card/person-search-card.component';
import { SearchFiltersComponent } from '../../ui/search-filters/search-filters.component';

/**
 * Persons-specific search page with compact search input.
 * Uses the searchPersons endpoint for entity-specific results.
 */
@Component({
  selector: 'app-persons-search',
  standalone: true,
  imports: [
    CommonModule,
    MatPaginatorModule,
    MatIconModule,
    MatInputModule,
    MatButtonModule,
    FormsModule,
    TranslateModule,
    PersonSearchCardComponent,
    SearchFiltersComponent
  ],
  templateUrl: './persons-search.component.html',
  styleUrl: './persons-search.component.css'
})
export class PersonsSearchComponent implements OnInit, OnDestroy {

  private destroy$ = new Subject<void>();
  private searchService = inject(SearchService);
  private titleService = inject(Title);
  private navigationService = inject(NavigationService);
  private followStateService = inject(FollowStateService);
  private translate = inject(TranslateService);
  private router = inject(Router);

  searchResponse: SearchGeneralResponseDto = { results: [], totalHits: 0 };
  query: string = '';
  pageSize: number = 12;
  currentPage: number = 0;
  currentFilter: SearchFilter = { entityType: 'person' };
  isLoading = false;

  constructor(private route: ActivatedRoute) { }

  ngOnInit(): void {
    this.titleService.setTitle(this.translate.instant('nav.people') + ' ~ Wheres');

    this.route.queryParams.pipe(takeUntil(this.destroy$)).subscribe(params => {
      this.query = params['q'] || '';
      this.executeSearch();
    });
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  executeSearch(): void {
    this.isLoading = true;

    this.searchService.searchPersons(this.query || '', this.currentPage).subscribe({
      next: response => {
        this.searchResponse = response;
        this.isLoading = false;

        // Load follow status for all persons in batch (single API call)
        const aliases = response.results.map(r => r.aliasName);
        this.followStateService.loadBatchFollowStatus('PERSON', aliases);
      },
      error: () => {
        this.searchResponse = { results: [], totalHits: 0 };
        this.isLoading = false;
      }
    });
  }

  onSearch(): void {
    this.currentPage = 0;
    this.router.navigate([], {
      queryParams: { q: this.query || null },
      queryParamsHandling: 'merge'
    });
    this.executeSearch();
  }

  clearSearch(): void {
    this.query = '';
    this.onSearch();
  }

  onFilterChange(filter: SearchFilter): void {
    this.currentFilter = { ...filter, entityType: 'person' };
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
}
