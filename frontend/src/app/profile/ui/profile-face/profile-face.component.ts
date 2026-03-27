import { Component, inject, Input, OnInit, signal, ViewChild } from '@angular/core';
import { AvatarComponent } from '../../../core/ui/avatar/avatar.component';
import { ProfileConfigModel } from "../../data-access/model/profile-config.model";
import { SummaryReviewComponent } from "../../../review/ui/summary-review/summary-review.component";
import { ButtonComponent } from "../../../shared/ui/button/ui/button/button.component";
import { MatDialog } from "@angular/material/dialog";
import {
  CreateUpdateReviewModalComponent
} from "../../../review/feature/create-update-review-modal/create-update-review-modal.component";
import { ProfileStateService } from "../../data-access/profile-state.service";
import { ReviewResponseDto } from "../../../review/data-access/model/review-response.dto";
import { SharedAccountService } from "../../../account/data-access/shared-account.service";
import { PlaceService } from "../../../place/data-access/place.service";
import { catchError, of } from "rxjs";
import { MatIconModule } from '@angular/material/icon';
import { ProfileMiniMapComponent } from '../profile-mini-map/profile-mini-map.component';
import { TranslateModule } from "@ngx-translate/core";
import { LocaleDatePipe } from '../../../shared/pipes/locale-date.pipe';
import { RouterLink } from '@angular/router';
import { PhotoGalleryComponent } from '../../../shared/ui/photo-gallery/photo-gallery.component';
import { ProfileContactModalComponent } from '../profile-contact-modal/profile-contact-modal.component';

@Component({
  selector: 'app-profile-face',
  imports: [
    AvatarComponent,
    SummaryReviewComponent,
    ButtonComponent,
    MatIconModule,
    LocaleDatePipe,
    ProfileMiniMapComponent,
    TranslateModule,
    RouterLink,
    PhotoGalleryComponent,
  ],
  templateUrl: './profile-face.component.html',
  styleUrl: './profile-face.component.css'
})
export class ProfileFaceComponent implements OnInit {

  @Input() config!: ProfileConfigModel;
  @Input() data: any;

  @ViewChild('miniMap') miniMap?: ProfileMiniMapComponent;
  @ViewChild('photoGallery') photoGallery?: PhotoGalleryComponent;

  public readonly mapExpanded = signal(false);

  private profileState = inject(ProfileStateService);
  private dialog = inject(MatDialog);
  private placeService = inject(PlaceService);
  private sharedAccountService = inject(SharedAccountService);

  private readonly _currentUserReview = signal<ReviewResponseDto | null>(null);
  public readonly currentUserReview = this._currentUserReview.asReadonly();

  public readonly availabilityExpanded = signal(false);

  ngOnInit(): void {
    if (this.config.showReviews && this.sharedAccountService.isLoggedIn()) {
      this.loadCurrentUserReview();
    }
  }

  public openImageViewer(): void {
    if (!this.data?.profile?.photoUrl) return;
    this.photoGallery?.openAt(0);
  }

  private loadCurrentUserReview(): void {
    this.placeService.getReviewForCurrentUser(this.data.aliasName).pipe(
      catchError(() => of(null))
    ).subscribe(review => {
      this._currentUserReview.set(review);
    });
  }

  public onAddressClick(): void {
    this.miniMap?.toggle();
    this.mapExpanded.set(this.miniMap?.expanded() ?? false);
  }

  get hasPhones(): boolean {
    return (this.data.contactInfo?.phones?.length ?? 0) > 0;
  }

  get hasEmails(): boolean {
    return (this.data.contactInfo?.emails?.length ?? 0) > 0;
  }

  public openPhoneModal(): void {
    this.dialog.open(ProfileContactModalComponent, {
      data: {
        profileName: this.data.profileName,
        type: 'phone',
        values: this.data.contactInfo?.phones ?? [],
      },
    });
  }

  public openEmailModal(): void {
    this.dialog.open(ProfileContactModalComponent, {
      data: {
        profileName: this.data.profileName,
        type: 'email',
        values: this.data.contactInfo?.emails ?? [],
      },
    });
  }

  public openReviewModal(): void {
    const currentReview = this.currentUserReview();
    const isLoggedIn = this.sharedAccountService.isLoggedIn();

    if (!isLoggedIn || !this.data) return;

    const dialogRef = this.dialog.open(CreateUpdateReviewModalComponent, {
      data: {
        placeAliasName: this.data.aliasName,
        existingReview: currentReview
      },
    });

    dialogRef.afterClosed().subscribe(result => {
      if (result === true) {
        this.loadCurrentUserReview();
        this.profileState.reloadProfile();
      }
    });
  }

}
