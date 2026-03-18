import { Component, effect, inject, OnInit, signal } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { finalize, map, Observable } from 'rxjs';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { ServiceProviderApiService } from '../../../service-provider/data-access/service-provider-api.service';
import { ServiceApiService } from '../../../service/data-access/service-api.service';
import { ServiceSummary } from '../../../service/data-access/model/service.model';
import { ServiceCardComponent } from '../../../service/ui/service-card/service-card.component';
import { TranslateModule } from '@ngx-translate/core';
import { ProfileComponent } from '../../ui/profile/profile.component';
import { ProfilePanelLoaderComponent } from '../../ui/profile-panel-loader/profile-panel-loader.component';
import { ProfileStateService } from '../../data-access/profile-state.service';
import { ProfileData } from '../../data-access/model/profile-data';
import { ProfileConfigModel } from '../../data-access/model/profile-config.model';
import { ProfileTooth } from '../../data-access/model/profile-tooth.enum';
import { PageModel } from '../../../shared/data-access/page.model';
import { ReviewCardComponent } from '../../../review/ui/review-card/review-card.component';
import { RatingSnippetComponent } from '../../../review/ui/rating-snippet/rating-snippet.component';
import { MatDialog, MatDialogModule } from '@angular/material/dialog';
import { CreateUpdateReviewModalComponent } from '../../../review/feature/create-update-review-modal/create-update-review-modal.component';
import { ReviewResponseDto } from '../../../review/data-access/model/review-response.dto';
import { ProfileNeckComponent } from '../../ui/profile-neck/profile-neck.component';
import { ViewChild } from '@angular/core';
import { PhotoGalleryComponent } from '../../../shared/ui/photo-gallery/photo-gallery.component';

@Component({
  selector: 'app-profile-service-provider',
  imports: [
    ProfileComponent, ProfilePanelLoaderComponent, ServiceCardComponent,
    TranslateModule, RouterLink, MatIconModule,
    ReviewCardComponent, RatingSnippetComponent, ProfileNeckComponent, MatDialogModule, MatButtonModule,
    PhotoGalleryComponent
  ],
  templateUrl: './profile-service-provider.component.html',
  styleUrl: './profile-service-provider.component.css'
})
export class ProfileServiceProviderComponent implements OnInit {

  public profileState = inject(ProfileStateService);
  private route = inject(ActivatedRoute);
  private router = inject(Router);
  private serviceProviderApi = inject(ServiceProviderApiService);
  private serviceApi = inject(ServiceApiService);
  private dialog = inject(MatDialog);
  @ViewChild('portfolioGallery') portfolioGallery?: PhotoGalleryComponent;
  public ProfileTooth = ProfileTooth;

  isOwner = signal<boolean>(false);
  private aliasName!: string;

  readonly REVIEW_PREVIEW_COUNT = 3;
  previewReviews = signal<ReviewResponseDto[]>([]);
  totalReviews = signal<number>(0);
  reviewsLoading = signal<boolean>(false);
  hasLoadedReviewPreview = signal<boolean>(false);
  private readonly _currentUserReview = signal<ReviewResponseDto | null>(null);
  public readonly currentUserReview = this._currentUserReview.asReadonly();

  constructor() {
    effect(() => {
      if (this.profileState.activePanel() === ProfileTooth.Review) {
        this.onReviewPanelActivated();
      }
    });
  }

  profileConfig: ProfileConfigModel = {
    panels: [ProfileTooth.Review, ProfileTooth.Service, ProfileTooth.Info],
    showTabs: true,
    showBackButton: true,
    showFollowButton: true,
    showReviews: false,
    showRatingSnippet: true,
    showAddress: true,
    tagStyle: 'check',
  };

  fetchData: ProfileData = {
    loadByAliasName: (aliasName: string) =>
      this.serviceProviderApi.getByAliasName(aliasName).pipe(
        map(p => ({
          aliasName: p.aliasName,
          profile: {
            name: p.name,
            description: p.description ?? null,
            photoUrl: p.photoUrl ?? null,
          },
          isFollowing: p.isFollowing,
          isFavorite: p.isFavorite,
          followersCount: p.followersCount,
          reviewSummary: p.reviewSummary,
          tags: p.tags,
          contactPhone: p.contactPhone,
          contactEmail: p.contactEmail,
          addressFormatted: p.address?.formattedAddress ?? null,
          address: (p.address?.latitude && p.address?.longitude) ? { latitude: Number(p.address.latitude), longitude: Number(p.address.longitude) } : null,
          galleryUrls: p.galleryUrls ?? [],
          startingPrice: p.startingPrice ?? null,
          about: p.about ?? null,
          availabilityNote: p.availabilityNote ?? null,
          responseTimeNote: p.responseTimeNote ?? null,
        }))
      )
  };

  ngOnInit(): void {
    this.route.data.subscribe(data => {
      if (data['aliasType'] !== 'SERVICE_PROVIDER') return;
      const aliasName = this.route.snapshot.paramMap.get('aliasName');
      if (!aliasName) return;
      this.aliasName = aliasName;
      this.profileState.setTargetType('SERVICE_PROVIDER');
      this.profileState.loadProfile(aliasName, this.fetchData);
      this.checkOwnership();
    });
  }

  private checkOwnership(): void {
    this.serviceProviderApi.getMe().subscribe({
      next: (me) => {
        const isOwner = me?.aliasName === this.aliasName;
        this.isOwner.set(isOwner);
        this.profileState.setOwnerOverride(isOwner);
      },
      error: () => {
        this.isOwner.set(false);
        this.profileState.setOwnerOverride(false);
      }
    });
  }

  onReviewPanelActivated(): void {
    if (this.hasLoadedReviewPreview()) return;
    this.reviewsLoading.set(true);
    this.serviceProviderApi.getReviews(this.aliasName, 0, this.REVIEW_PREVIEW_COUNT)
      .pipe(finalize(() => this.reviewsLoading.set(false)))
      .subscribe(page => {
        this.previewReviews.set(page.content);
        this.totalReviews.set(page.totalElements);
        this.hasLoadedReviewPreview.set(true);
        if (this.profileState.isLoggedIn()) {
          this.loadCurrentUserReview();
        }
      });
  }

  private loadCurrentUserReview(): void {
    this.serviceProviderApi.getMyReview(this.aliasName).subscribe({
      next: (r) => this._currentUserReview.set(r),
      error: () => this._currentUserReview.set(null)
    });
  }

  openReviewModal(): void {
    if (!this.profileState.isLoggedIn() || !this.profileState.data()) return;
    const dialogRef = this.dialog.open(CreateUpdateReviewModalComponent, {
      data: {
        existingReview: this.currentUserReview(),
        saveFn: (payload: any) => this.serviceProviderApi.saveReview(this.aliasName, payload),
        deleteFn: () => this.serviceProviderApi.deleteReview(this.aliasName)
      }
    });

    dialogRef.afterClosed().subscribe(saved => {
      if (saved) {
        this.loadCurrentUserReview();
        this.profileState.reloadProfile();
      }
    });
  }

  navigateToAllReviews(): void {
    this.router.navigate(['/', this.aliasName, 'reviews']);
  }

  openGallery(index: number): void {
    this.portfolioGallery?.openAt(index);
  }

  navigateToReviewsWithFilter(star: number): void {
    this.router.navigate(['/', this.aliasName, 'reviews'], { queryParams: { rating: star } });
  }

  fetchServicesFn = (page: number, size: number): Observable<PageModel<ServiceSummary>> =>
    this.serviceApi.getByOwner(this.aliasName ?? '', page, size);
}
