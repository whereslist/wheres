import { Component, inject, OnInit, signal, ViewChild } from '@angular/core';
import { CommonModule, CurrencyPipe, DatePipe } from '@angular/common';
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
import { ReviewResponseDto } from '../../../review/data-access/model/review-response.dto';
import { SharedAccountService } from '../../../account/data-access/shared-account.service';
import { CreateUpdateReviewModalComponent } from '../../../review/feature/create-update-review-modal/create-update-review-modal.component';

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
    DatePipe,
    ButtonComponent,
    ProfileMiniMapComponent,
    SummaryReviewComponent,
    RatingSnippetComponent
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

  @ViewChild('miniMap') miniMap?: ProfileMiniMapComponent;

  service = signal<ServiceResponse | null>(null);
  isLoading = signal(true);
  activePhotoIndex = signal(0);
  myReview = signal<ReviewResponseDto | null>(null);
  private slug = '';

  isLoggedIn = this.sharedAccountService.isLoggedIn;

  ngOnInit(): void {
    this.slug = this.route.snapshot.paramMap.get('slug') ?? '';
    this.serviceApiService.getBySlug(this.slug).subscribe({
      next: (s) => {
        this.service.set(s);
        this.isLoading.set(false);
        if (this.isLoggedIn()) {
          this.loadMyReview();
        }
      },
      error: () => {
        this.isLoading.set(false);
      }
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
      }
    });
    ref.afterClosed().subscribe(saved => {
      if (saved) {
        this.loadMyReview();
        this.serviceApiService.getBySlug(this.slug).subscribe(s => this.service.set(s));
      }
    });
  }

  navigateToReviews(): void {
    this.router.navigate(['/s', this.slug, 'reviews']);
  }

  goBack(): void {
    this.navigationService.back();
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
}
