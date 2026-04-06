import { Component, inject, OnInit, signal, ViewChild } from '@angular/core';
import { CommonModule, CurrencyPipe } from '@angular/common';
import { ActivatedRoute, Router, RouterModule } from '@angular/router';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatDialog } from '@angular/material/dialog';
import { TranslateModule } from '@ngx-translate/core';
import { NavigationService } from 'src/app/shared/data-access/navigation.service';
import { ServiceApiService } from '../../data-access/service-api.service';
import { ServiceResponse } from '../../data-access/model/service.model';
import { ButtonComponent } from '../../../shared/ui/button/ui/button/button.component';
import { ProfileMiniMapComponent } from '../../../profile/ui/profile-mini-map/profile-mini-map.component';
import { SummaryReviewComponent } from '../../../review/ui/summary-review/summary-review.component';
import { RatingSnippetComponent } from '../../../review/ui/rating-snippet/rating-snippet.component';
import { ReviewCardComponent } from '../../../review/ui/review-card/review-card.component';
import { DetailBentoGalleryComponent } from '../../../shared/ui/detail-bento-gallery/detail-bento-gallery.component';
import { ReviewResponseDto } from '../../../review/data-access/model/review-response.dto';
import { SharedAccountService } from '../../../account/data-access/shared-account.service';
import { CreateUpdateReviewModalComponent } from '../../../review/feature/create-update-review-modal/create-update-review-modal.component';
import { AvailabilityBadgesComponent } from '../../../shared/ui/availability-badges/availability-badges.component';
import { ProfileContactModalComponent } from '../../../profile/ui/profile-contact-modal/profile-contact-modal.component';
import { Title } from '@angular/platform-browser';

@Component({
  selector: 'app-service-detail',
  imports: [
    CommonModule,
    RouterModule,
    MatIconModule,
    MatButtonModule,
    MatProgressSpinnerModule,
    TranslateModule,
    CurrencyPipe,
    ButtonComponent,
    ProfileMiniMapComponent,
    DetailBentoGalleryComponent,
    SummaryReviewComponent,
    RatingSnippetComponent,
    ReviewCardComponent,
    AvailabilityBadgesComponent
  ],
  templateUrl: './service-detail.component.html',
  styleUrl: './service-detail.component.css'
})
export class ServiceDetailComponent implements OnInit {
  private serviceApiService = inject(ServiceApiService);
  private sharedAccountService = inject(SharedAccountService);
  private dialog = inject(MatDialog);
  private route = inject(ActivatedRoute);
  private router = inject(Router);
  private navigationService = inject(NavigationService);
  private titleService = inject(Title);

  @ViewChild('miniMap') miniMap?: ProfileMiniMapComponent;

  service = signal<ServiceResponse | null>(null);
  isLoading = signal(true);
  myReview = signal<ReviewResponseDto | null>(null);
  inlineReviews = signal<ReviewResponseDto[]>([]);
  private slug = '';

  isLoggedIn = this.sharedAccountService.isLoggedIn;

  ngOnInit(): void {
    this.slug = this.route.snapshot.paramMap.get('slug') ?? '';
    this.serviceApiService.getBySlug(this.slug).subscribe({
      next: (s) => {
        this.service.set(s);
        this.titleService.setTitle(`${s?.title} ~ Wheres`);
        this.isLoading.set(false);
        this.loadInlineReviews();
        if (this.isLoggedIn()) {
          this.loadMyReview();
        }
      },
      error: () => {
        this.isLoading.set(false);
      }
    });
  }

  private loadInlineReviews(): void {
    if (!this.service()?.reviewSummary?.reviewsQuantity) return;
    this.serviceApiService.getReviews(this.slug, 0, 3, 'newest').subscribe({
      next: (page) => this.inlineReviews.set(page.content),
      error: () => { }
    });
  }

  private loadMyReview(): void {
    this.serviceApiService.getMyReview(this.slug).subscribe({
      next: (review) => this.myReview.set(review),
      error: () => this.myReview.set(null)
    });
  }

  openReviewModal(): void {
    const ref = this.dialog.open(CreateUpdateReviewModalComponent, {
      data: {
        existingReview: this.myReview(),
        saveFn: (payload: any) => this.serviceApiService.saveReview(this.slug, payload),
        deleteFn: () => this.serviceApiService.deleteReview(this.slug),
      },
    });
    ref.afterClosed().subscribe(saved => {
      if (saved) {
        this.loadMyReview();
        this.serviceApiService.getBySlug(this.slug).subscribe(s => this.service.set(s));
      }
    });
  }

  navigateToReviews(ratingFilter?: number): void {
    const state: Record<string, any> = { entityName: this.service()?.title ?? '' };
    if (ratingFilter != null) state['ratingFilter'] = ratingFilter;
    this.router.navigate(['/services', this.slug, 'reviews'], { state });
  }

  navigateToReviewsByPriceRange(priceRangeFilter: string): void {
    const state: Record<string, any> = { entityName: this.service()?.title ?? '' };
    if (priceRangeFilter) state['priceRangeFilter'] = priceRangeFilter;
    this.router.navigate(['/services', this.slug, 'reviews'], { state });
  }

  goBack(): void {
    this.navigationService.back();
  }


  openContactModal(): void {
    const s = this.service();
    if (!s) return;
    this.dialog.open(ProfileContactModalComponent, {
      data: {
        profileName: s.title,
        type: 'combined',
        phones: s.contactInfo?.phones ?? [],
        emails: s.contactInfo?.emails ?? [],
      },
    });
  }

  toggleMap(): void {
    this.miniMap?.toggle();
  }

  get priceUnitKey(): string {
    return 'service.priceUnit.' + (this.service()?.priceUnit?.toLowerCase().replace('_', '') ?? 'hourly');
  }

  get modeKey(): string {
    return 'service.mode.' + (this.service()?.mode?.toLowerCase().replace('_', '') ?? 'onsite');
  }

  get isModeRemote(): boolean {
    return this.service()?.mode === 'REMOTE';
  }

  get isModeInPerson(): boolean {
    return this.service()?.mode === 'ON_SITE';
  }

  get hasAvailabilityRules(): boolean {
    return (this.service()?.availabilityRules ?? []).length > 0;
  }
}
