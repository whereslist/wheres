import { Component, DestroyRef, effect, inject, OnInit, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { ActivatedRoute, Router } from "@angular/router";
import { finalize, Observable } from 'rxjs';

import { PlaceService } from '../../../place/data-access/place.service';
import { ReviewResponseDto } from '../../../review/data-access/model/review-response.dto';
import { ProfileConfigModel } from "../../data-access/model/profile-config.model";
import { ProfileData } from "../../data-access/model/profile-data";
import { ProfileTooth } from "../../data-access/model/profile-tooth.enum";
import { ProfileStateService } from "../../data-access/profile-state.service";
import { PageModel } from '../../../shared/data-access/page.model';
import { ProductService } from '../../../product/data-access/product.service';
import { ProductSummary } from '../../../product/data-access/model/product.model';
import { ProductCardComponent } from '../../../product/ui/product-card/product-card.component';
import { ServiceApiService } from '../../../service/data-access/service-api.service';
import { ServiceSummary } from '../../../service/data-access/model/service.model';
import { ServiceCardComponent } from '../../../service/ui/service-card/service-card.component';
import { AnnouncementService } from '../../../announcement/data-access/announcement.service';
import { AnnouncementSummary } from '../../../announcement/data-access/model/announcement.model';
import { AnnouncementCardComponent } from '../../../announcement/ui/announcement-card/announcement-card.component';
import { EventService } from '../../../event/data-access/event.service';
import { EventSummary } from '../../../event/data-access/model/event.model';
import { EventCardComponent } from '../../../event/ui/event-card/event-card.component';
import { ActivityService } from '../../../activity/data-access/activity.service';
import { ActivitySummary } from '../../../activity/data-access/model/activity.model';

import { ProfileComponent } from "../../ui/profile/profile.component";
import { ProfilePanelLoaderComponent } from "../../ui/profile-panel-loader/profile-panel-loader.component";
import { ReviewCardComponent } from '../../../review/ui/review-card/review-card.component';
import { RatingSnippetComponent } from '../../../review/ui/rating-snippet/rating-snippet.component';
import { TranslateModule } from '@ngx-translate/core';
import { RouterLink } from '@angular/router';
import { TagListComponent } from '../../../shared/ui/tag-list/tag-list.component';
import { MatIcon, MatIconModule } from "@angular/material/icon";

@Component({
  selector: 'app-profile-place',
  imports: [
    ProfileComponent,
    ProfilePanelLoaderComponent,
    EventCardComponent,
    ReviewCardComponent,
    RatingSnippetComponent,
    ProductCardComponent,
    ServiceCardComponent,
    AnnouncementCardComponent,
    TranslateModule,
    TagListComponent,
    RouterLink,
    MatIconModule
  ],
  templateUrl: './profile-place.component.html',
  styleUrl: './profile-place.component.css'
})
export class ProfilePlaceComponent implements OnInit {

  protected profileState = inject(ProfileStateService);
  private placeService = inject(PlaceService);
  private productService = inject(ProductService);
  private serviceApi = inject(ServiceApiService);
  private announcementService = inject(AnnouncementService);
  private eventService = inject(EventService);
  private activityService = inject(ActivityService);
  private route = inject(ActivatedRoute);
  private router = inject(Router);
  private destroyRef = inject(DestroyRef);
  public ProfileTooth = ProfileTooth;
  private aliasName!: string;

  readonly REVIEW_PREVIEW_COUNT = 3;
  previewReviews = signal<ReviewResponseDto[]>([]);
  totalReviews = signal<number>(0);
  reviewsLoading = signal<boolean>(false);
  hasLoadedReviewPreview = signal<boolean>(false);

  constructor() {
    effect(() => {
      if (this.profileState.activePanel() === ProfileTooth.Review) {
        this.onReviewPanelActivated();
      }
    });
  }

  profileConfig: ProfileConfigModel = {
    panels: [ProfileTooth.Review, ProfileTooth.Activity, ProfileTooth.Service, ProfileTooth.Item, ProfileTooth.Event, ProfileTooth.Announcement, ProfileTooth.Info],
    showTabs: true,
    showBackButton: true,
    showFollowButton: true,
    showReviews: true,
    showPriceRange: true,
    showOpeningHours: true,
    showAddress: true,
    showIsOpen: true,
    showStatus: false,
    showCategory: true,
    tagStyle: 'chip'
  };

  fetchData: ProfileData = {
    loadByAliasName: (aliasName: string) => this.placeService.findByAliasName(aliasName),
  }

  ngOnInit(): void {
    this.route.paramMap.pipe(takeUntilDestroyed(this.destroyRef)).subscribe(params => {
      if (this.route.snapshot.data['aliasType'] !== 'PLACE') {
        return;
      }

      const aliasName = params.get('aliasName');
      if (!aliasName) {
        return;
      }

      this.aliasName = aliasName;
      this.previewReviews.set([]);
      this.totalReviews.set(0);
      this.reviewsLoading.set(false);
      this.hasLoadedReviewPreview.set(false);
      this.profileState.loadProfile(this.aliasName, this.fetchData);
    });
  }

  loadPreviewReviews(): void {
    this.reviewsLoading.set(true);
    this.placeService.getReviewsByAliasName(this.aliasName)
      .pipe(
        finalize(() => {
          this.reviewsLoading.set(false);
          this.hasLoadedReviewPreview.set(true);
        })
      )
      .subscribe({
        next: (page) => {
          this.previewReviews.set(page.content.slice(0, this.REVIEW_PREVIEW_COUNT));
          this.totalReviews.set(page.totalElements);
        }
      });
  }

  onReviewPanelActivated(): void {
    if (!this.hasLoadedReviewPreview() && !this.reviewsLoading()) {
      this.loadPreviewReviews();
    }
  }

  navigateToAllReviews(): void {
    this.router.navigate(['/', this.aliasName, 'reviews'], {
      state: { entityName: this.profileState.data()?.displayName ?? this.aliasName }
    });
  }

  navigateToReviewsWithFilter(star: number): void {
    this.router.navigate(['/', this.aliasName, 'reviews'], {
      state: { ratingFilter: star, entityName: this.profileState.data()?.displayName ?? this.aliasName }
    });
  }

  navigateToReviewsByPriceRange(priceRange: string): void {
    this.router.navigate(['/', this.aliasName, 'reviews'], {
      state: { priceRangeFilter: priceRange, entityName: this.profileState.data()?.displayName ?? this.aliasName }
    });
  }

  fetchReviewsFn = (page: number, size: number): Observable<PageModel<ReviewResponseDto>> => {
    return this.placeService.getReviewsByAliasName(this.aliasName);
  }

  fetchProductsFn = (page: number, size: number): Observable<PageModel<ProductSummary>> => {
    return this.productService.getByOwner(this.aliasName, page, size);
  }

  fetchEventsFn = (page: number, size: number): Observable<PageModel<EventSummary>> => {
    return this.eventService.getByOwner(this.aliasName, page, size);
  }

  fetchServicesFn = (page: number, size: number): Observable<PageModel<ServiceSummary>> => {
    return this.serviceApi.getByOwner(this.aliasName, page, size);
  }

  fetchAnnouncementsFn = (page: number, size: number): Observable<PageModel<AnnouncementSummary>> => {
    return this.announcementService.getByOwner(this.aliasName, page, size);
  }

  fetchActivitiesFn = (page: number, size: number): Observable<PageModel<ActivitySummary>> => {
    return this.activityService.getByOwner(this.aliasName, page, size);
  }
}
