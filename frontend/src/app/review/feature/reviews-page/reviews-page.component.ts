import { Component, inject, OnInit, signal } from '@angular/core';
import { ActivatedRoute } from '@angular/router';

import { PlaceService } from '../../../place/data-access/place.service';
import { ReviewResponseDto } from '../../data-access/model/review-response.dto';
import { NavigationService } from '../../../shared/data-access/navigation.service';
import { ReviewCardComponent } from '../../ui/review-card/review-card.component';
import { MatIconModule } from '@angular/material/icon';
import { TranslateModule } from '@ngx-translate/core';

@Component({
  selector: 'app-reviews-page',
  standalone: true,
  imports: [
    ReviewCardComponent,
    MatIconModule,
    TranslateModule
  ],
  templateUrl: './reviews-page.component.html',
  styleUrls: ['./reviews-page.component.css']
})
export class ReviewsPageComponent implements OnInit {

  private route = inject(ActivatedRoute);
  private placeService = inject(PlaceService);
  private navigationService = inject(NavigationService);

  reviews = signal<ReviewResponseDto[]>([]);
  totalElements = signal<number>(0);
  isLoading = signal<boolean>(false);
  currentPage = signal<number>(0);
  hasMore = signal<boolean>(false);
  aliasName = '';

  private readonly PAGE_SIZE = 10;

  ngOnInit(): void {
    this.route.params.subscribe(params => {
      this.aliasName = params['aliasName'];
      this.loadReviews();
    });
  }

  loadReviews(): void {
    this.isLoading.set(true);
    this.placeService.getReviewsByAliasName(this.aliasName).subscribe({
      next: (page) => {
        this.reviews.set(page.content);
        this.totalElements.set(page.totalElements);
        this.currentPage.set(page.number);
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
