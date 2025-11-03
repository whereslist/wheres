import {Component, inject, Input} from '@angular/core';
import {AvatarComponent} from '../../../core/ui/avatar/avatar.component';
import {ProfileConfig} from "../../data-access/profile-config";
import {SummaryReviewComponent} from "../../../review/ui/summary-review/summary-review.component";
import {ButtonComponent} from "../../../shared/ui/button/ui/button/button.component";
import {MatDialog} from "@angular/material/dialog";
import {ReviewModalComponent} from "../../../review/feature/review-modal/review-modal.component";
import {ProfileStateService} from "../../data-access/profile-state.service";

@Component({
  selector: 'app-profile-body',
  imports: [
    AvatarComponent,
    SummaryReviewComponent,
    ButtonComponent
  ],
  templateUrl: './profile-body.component.html',
  styleUrl: './profile-body.component.css'
})
export class ProfileBodyComponent {
  @Input() config!: ProfileConfig;
  @Input() data: any;

  private profileState = inject(ProfileStateService);
  private dialog = inject(MatDialog);

  public openReviewModal(): void {
    const placeData = this.profileState.data();
    const currentReview = this.profileState.currentUserReview();

    if (!this.profileState.isLoggedIn() || !placeData) return;

    const dialogRef = this.dialog.open(ReviewModalComponent, {
      width: '500px',
      data: {
        placeAliasName: placeData.aliasName,
        existingReview: currentReview
      },
      backdropClass: 'mat-dialog-container'
    });

    dialogRef.afterClosed().subscribe(result => {
      if (result === true) {
        this.profileState.reloadProfile();
      }
    });
  }

}
