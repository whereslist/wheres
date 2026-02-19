import { Component, inject, Input, OnInit, signal, ViewChild } from '@angular/core';
import { AvatarComponent } from '../../../core/ui/avatar/avatar.component';
import { ProfileImageModalComponent } from '../../feature/profile-image-modal/profile-image-modal.component';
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
import { DatePipe, LowerCasePipe } from '@angular/common';
import { MatIconModule } from '@angular/material/icon';
import { ProfileMiniMapComponent } from '../profile-mini-map/profile-mini-map.component';
import { TranslateModule } from "@ngx-translate/core";
import { LocaleDatePipe } from '../../../shared/pipes/locale-date.pipe';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-profile-face',
  imports: [
    AvatarComponent,
    SummaryReviewComponent,
    ButtonComponent,
    MatIconModule,
    LowerCasePipe,
    LocaleDatePipe,
    ProfileMiniMapComponent,
    TranslateModule,
    RouterLink
  ],
  templateUrl: './profile-face.component.html',
  styleUrl: './profile-face.component.css'
})
export class ProfileFaceComponent implements OnInit {

  @Input() config!: ProfileConfigModel;
  @Input() data: any;

  @ViewChild('miniMap') miniMap?: ProfileMiniMapComponent;

  public readonly mapExpanded = signal(false);

  private profileState = inject(ProfileStateService);
  private dialog = inject(MatDialog);
  private placeService = inject(PlaceService);
  private sharedAccountService = inject(SharedAccountService);

  private readonly _currentUserReview = signal<ReviewResponseDto | null>(null);
  public readonly currentUserReview = this._currentUserReview.asReadonly();

  ngOnInit(): void {
    if (this.config.showReviews && this.sharedAccountService.isLoggedIn()) {
      this.loadCurrentUserReview();
    }
  }

  public openImageViewer(): void {
    const url = this.data?.profile?.photoUrl;
    if (!url) return;
    const ref = this.dialog.open(ProfileImageModalComponent, {
      data: { photoUrl: url },
      maxWidth: '95vw',
      maxHeight: '95vh',
      panelClass: 'profile-image-dialog',
      backdropClass: 'profile-image-backdrop'
    });

    // block body scroll while modal is open
    document.body.classList.add('profile-image-open');
    ref.afterClosed().subscribe(() => {
      document.body.classList.remove('profile-image-open');
    });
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

  public openReviewModal(): void {
    const currentReview = this.currentUserReview();
    const isLoggedIn = this.sharedAccountService.isLoggedIn();

    if (!isLoggedIn || !this.data) return;

    const dialogRef = this.dialog.open(CreateUpdateReviewModalComponent, {
      width: '500px',
      data: {
        placeAliasName: this.data.aliasName,
        existingReview: currentReview
      },
      backdropClass: 'mat-dialog-container'
    });

    dialogRef.afterClosed().subscribe(result => {
      if (result === true) {
        this.loadCurrentUserReview();
        this.profileState.reloadProfile();
      }
    });
  }

}
