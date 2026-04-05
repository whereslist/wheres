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
import { LocationService } from '../../../shared/data-access/location.service';
import { AnnouncementSearchCardComponent } from '../../ui/announcement-search-card/announcement-search-card.component';
import { SearchFiltersComponent } from '../../ui/search-filters/search-filters.component';

@Component({
    selector: 'app-announcements-search',
    imports: [
        CommonModule,
        MatPaginatorModule,
        MatIconModule,
        MatInputModule,
        MatButtonModule,
        FormsModule,
        TranslateModule,
        AnnouncementSearchCardComponent,
        SearchFiltersComponent
    ],
    templateUrl: './announcements-search.component.html',
    styleUrl: './announcements-search.component.css'
})
export class AnnouncementsSearchComponent implements OnInit, OnDestroy {

    private destroy$ = new Subject<void>();
    private searchService = inject(SearchService);
    private titleService = inject(Title);
    private navigationService = inject(NavigationService);
    private locationService = inject(LocationService);
    private translate = inject(TranslateService);
    private router = inject(Router);

    searchResponse: SearchGeneralResponseDto = { results: [], totalHits: 0 };
    query = '';
    pageSize = 12;
    currentPage = 0;
    currentFilter: SearchFilter = { entityType: 'announcement' };
    isLoading = false;

    constructor(private route: ActivatedRoute) { }

    ngOnInit(): void {
        this.titleService.setTitle(this.translate.instant('nav.announcements') + ' ~ Wheres');

        this.route.queryParams.pipe(takeUntil(this.destroy$)).subscribe(params => {
            this.query = params['q'] || '';
            this.applyLocationToFilter(params);
            this.executeSearch();
        });
    }

    private applyLocationToFilter(params: Record<string, string>): void {
        if (params['lat'] && params['lon']) {
            this.currentFilter = { ...this.currentFilter, lat: +params['lat'], lon: +params['lon'], radiusKm: params['radiusKm'] ? +params['radiusKm'] : undefined };
        } else if (this.locationService.hasLocation()) {
            this.currentFilter = { ...this.currentFilter, lat: this.locationService.latitude()!, lon: this.locationService.longitude()!, radiusKm: this.locationService.radiusKm() };
        }
    }

    ngOnDestroy(): void {
        this.destroy$.next();
        this.destroy$.complete();
    }

    onFilterChange(filter: SearchFilter): void {
        this.currentFilter = { ...filter, entityType: 'announcement' };
        this.currentPage = 0;
        this.executeSearch();
    }

    executeSearch(): void {
        this.isLoading = true;
        this.searchService.searchWithFilters({ ...this.currentFilter, query: this.query || '' }, this.currentPage).subscribe({
            next: response => {
                this.searchResponse = response;
                this.isLoading = false;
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

    onPageChange(event: PageEvent): void {
        this.pageSize = event.pageSize;
        this.currentPage = event.pageIndex;
        this.executeSearch();
    }

    onCardClick(result: GeneralResponseDto): void {
        this.navigationService.navigate('/announcements', result.slug!);
    }
}
