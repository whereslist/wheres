import { inject, signal, OnInit, Directive } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { NavigationService } from '../../../shared/data-access/navigation.service';
import { ReviewResponseDto } from '../../data-access/model/review-response.dto';
import { PageModel } from '../../../shared/data-access/page.model';
import { Observable } from 'rxjs';

/**
 * Shared base class for pages that list reviews. Extracts common logic
 * so `ReviewsPageComponent` and `ServiceReviewsPageComponent` avoid duplication.
 */
@Directive()
export abstract class ReviewsPageBase implements OnInit {

    protected route = inject(ActivatedRoute);
    protected router = inject(Router);
    protected navigationService = inject(NavigationService);

    reviews = signal<ReviewResponseDto[]>([]);
    totalElements = signal<number>(0);
    isLoading = signal<boolean>(false);
    currentPage = signal<number>(0);
    hasMore = signal<boolean>(false);
    currentSort = signal<string>('newest');
    currentRatingFilter = signal<number | null>(null);
    currentPriceRangeFilter = signal<string | null>(null);
    entityName = signal<string>('');

    protected readonly PAGE_SIZE = 10;

    ngOnInit(): void {
        const nav = this.router.getCurrentNavigation();
        const state = nav?.extras?.state ?? history.state;
        if (state?.['ratingFilter'] != null) {
            this.currentRatingFilter.set(state['ratingFilter']);
        }
        if (state?.['priceRangeFilter'] != null) {
            this.currentPriceRangeFilter.set(state['priceRangeFilter']);
        }
        if (state?.['entityName']) {
            this.entityName.set(state['entityName']);
        }

        // keep query param and state behavior consistent
        this.route.queryParams.subscribe(q => {
            const ratingParam = q['rating'];
            const priceRangeParam = q['priceRange'];
            if (ratingParam != null && ratingParam !== '') {
                const parsed = Number(ratingParam);
                this.currentRatingFilter.set(Number.isNaN(parsed) ? null : parsed);
            } else if (state?.['ratingFilter'] == null) {
                this.currentRatingFilter.set(null);
            }

            if (priceRangeParam != null && priceRangeParam !== '') {
                this.currentPriceRangeFilter.set(String(priceRangeParam));
            } else if (state?.['priceRangeFilter'] == null) {
                this.currentPriceRangeFilter.set(null);
            }

            this.currentPage.set(0);
            this.reviews.set([]);
            this.loadReviews();
        });

        this.route.params.subscribe(params => {
            this.handleParams(params);
            this.currentPage.set(0);
            this.reviews.set([]);
            this.loadReviews();
        });
    }

    onRatingFilterChange(star: number | null): void {
        this.currentRatingFilter.set(star);
        this.currentPage.set(0);
        this.reviews.set([]);
        const queryParams: Record<string, any> = {};
        if (star != null) queryParams['rating'] = star;
        if (this.currentPriceRangeFilter() != null) queryParams['priceRange'] = this.currentPriceRangeFilter();
        this.router.navigate([], { relativeTo: this.route, queryParams, replaceUrl: true });
        this.loadReviews();
    }

    onPriceRangeFilterChange(priceRange: string | null): void {
        this.currentPriceRangeFilter.set(priceRange);
        this.currentPage.set(0);
        this.reviews.set([]);
        const queryParams: Record<string, any> = {};
        if (this.currentRatingFilter() != null) queryParams['rating'] = this.currentRatingFilter();
        if (priceRange != null) queryParams['priceRange'] = priceRange;
        this.router.navigate([], { relativeTo: this.route, queryParams, replaceUrl: true });
        this.loadReviews();
    }

    loadReviews(): void {
        this.isLoading.set(true);
        if (!this.isReadyToLoad()) {
            // Subclass isn't ready (e.g. slug/alias not set yet) — skip calling API.
            this.isLoading.set(false);
            return;
        }

        this.fetchReviews(
            this.currentPage(),
            this.PAGE_SIZE,
            this.currentSort(),
            this.currentRatingFilter(),
            this.currentPriceRangeFilter()
        ).subscribe({
            next: (page) => {
                if (this.currentPage() === 0) {
                    this.reviews.set(page.content);
                } else {
                    this.reviews.update(existing => [...existing, ...page.content]);
                }
                this.totalElements.set(page.totalElements);
                this.hasMore.set(!page.last);
                this.isLoading.set(false);
            },
            error: () => {
                this.isLoading.set(false);
            }
        });
    }

    loadMore(): void {
        this.currentPage.update(p => p + 1);
        this.loadReviews();
    }

    onSortChange(sort: string): void {
        this.currentSort.set(sort);
        this.currentPage.set(0);
        this.reviews.set([]);
        this.loadReviews();
    }

    goBack(): void {
        this.navigationService.back();
    }

    /**
     * Subclasses must implement how to fetch reviews from the API.
     */
    protected abstract fetchReviews(
        page: number,
        size: number,
        sort: string,
        rating: number | null,
        priceRange: string | null
    ): Observable<PageModel<ReviewResponseDto>>;

    /**
     * Subclasses must implement how to handle route params (set slug/alias etc).
     */
    protected abstract handleParams(params: any): void;

    /**
     * Subclasses should indicate when they're ready to load reviews.
     * Useful to avoid calling the API before the subclass has set identifying params (slug/alias).
     */
    protected isReadyToLoad(): boolean {
        return true;
    }

}
