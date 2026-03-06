import { Component, inject, OnInit, signal } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonToggleModule } from '@angular/material/button-toggle';
import { TranslateModule } from '@ngx-translate/core';
import { ServiceApiService } from '../../data-access/service-api.service';
import { ReviewResponseDto } from '../../../review/data-access/model/review-response.dto';
import { ReviewCardComponent } from '../../../review/ui/review-card/review-card.component';
import { NavigationService } from '../../../shared/data-access/navigation.service';

@Component({
  selector: 'app-service-reviews-page',
  imports: [ReviewCardComponent, MatIconModule, MatButtonToggleModule, TranslateModule],
  templateUrl: '../../../review/feature/reviews-page/reviews-page.component.html',
  styleUrl: '../../../review/feature/reviews-page/reviews-page.component.css'
})
export class ServiceReviewsPageComponent implements OnInit {

  private route = inject(ActivatedRoute);
  private router = inject(Router);
  private serviceApiService = inject(ServiceApiService);
  private navigationService = inject(NavigationService);

  reviews = signal<ReviewResponseDto[]>([]);
  totalElements = signal<number>(0);
  isLoading = signal<boolean>(false);
  hasMore = signal<boolean>(false);
  currentPage = signal<number>(0);
  currentSort = signal<string>('newest');
  currentRatingFilter = signal<number | null>(null);
  entityName = signal<string>('');
  slug = '';

  private readonly PAGE_SIZE = 10;

  ngOnInit(): void {
    const nav = this.router.getCurrentNavigation();
    const state = nav?.extras?.state ?? history.state;
    if (state?.['ratingFilter'] != null) {
      this.currentRatingFilter.set(state['ratingFilter']);
    }
    if (state?.['entityName']) {
      this.entityName.set(state['entityName']);
    }
    this.route.params.subscribe(params => {
      this.slug = params['slug'];
      this.loadReviews();
    });
  }

  onRatingFilterChange(star: number | null): void {
    this.currentRatingFilter.set(star);
    this.currentPage.set(0);
    this.reviews.set([]);
    this.loadReviews();
  }

  loadReviews(): void {
    this.isLoading.set(true);
    this.serviceApiService.getReviews(this.slug, this.currentPage(), this.PAGE_SIZE, this.currentSort(), this.currentRatingFilter()).subscribe({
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
}
