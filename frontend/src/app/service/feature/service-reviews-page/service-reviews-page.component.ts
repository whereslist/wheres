import { Component, inject, OnInit, signal } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { MatIconModule } from '@angular/material/icon';
import { TranslateModule } from '@ngx-translate/core';
import { ServiceApiService } from '../../data-access/service-api.service';
import { ReviewResponseDto } from '../../../review/data-access/model/review-response.dto';
import { ReviewCardComponent } from '../../../review/ui/review-card/review-card.component';
import { NavigationService } from '../../../shared/data-access/navigation.service';

@Component({
  selector: 'app-service-reviews-page',
  imports: [ReviewCardComponent, MatIconModule, TranslateModule],
  templateUrl: './service-reviews-page.component.html',
  styleUrl: './service-reviews-page.component.css'
})
export class ServiceReviewsPageComponent implements OnInit {

  private route = inject(ActivatedRoute);
  private serviceApiService = inject(ServiceApiService);
  private navigationService = inject(NavigationService);

  reviews = signal<ReviewResponseDto[]>([]);
  totalElements = signal<number>(0);
  isLoading = signal<boolean>(false);
  hasMore = signal<boolean>(false);
  currentPage = signal<number>(0);
  slug = '';

  private readonly PAGE_SIZE = 10;

  ngOnInit(): void {
    this.route.params.subscribe(params => {
      this.slug = params['slug'];
      this.loadReviews();
    });
  }

  loadReviews(): void {
    this.isLoading.set(true);
    this.serviceApiService.getReviews(this.slug, this.currentPage(), this.PAGE_SIZE).subscribe({
      next: (page) => {
        this.reviews.update(existing => [...existing, ...page.content]);
        this.totalElements.set(page.totalElements);
        this.currentPage.set(page.number + 1);
        this.hasMore.set(!page.last);
        this.isLoading.set(false);
      },
      error: () => {
        this.isLoading.set(false);
      }
    });
  }

  goBack(): void {
    this.navigationService.back();
  }
}
