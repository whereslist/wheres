import {Component, inject, Input} from '@angular/core';
import {AvatarComponent} from '../../../core/ui/avatar/avatar.component';
import {ProfileConfigModel} from "../../data-access/model/profile-config.model";
import {SummaryReviewComponent} from "../../../review/ui/summary-review/summary-review.component";
import {ButtonComponent} from "../../../shared/ui/button/ui/button/button.component";
import {MatDialog} from "@angular/material/dialog";
import {
  CreateUpdateReviewModalComponent
} from "../../../review/feature/create-update-review-modal/create-update-review-modal.component";
import {ProfileStateService} from "../../data-access/profile-state.service";

@Component({
  selector: 'app-profile-face',
  imports: [
    AvatarComponent,
    SummaryReviewComponent,
    ButtonComponent
  ],
  templateUrl: './profile-face.component.html',
  styleUrl: './profile-face.component.css'
})
export class ProfileFaceComponent {

  @Input() config!: ProfileConfigModel;
  @Input() data: any;

  private profileState = inject(ProfileStateService);
  private dialog = inject(MatDialog);

  public openReviewModal(): void {
    const placeData = this.profileState.data();
    const currentReview = this.profileState.currentUserReview();

    if (!this.profileState.isLoggedIn() || !placeData) return;

    const dialogRef = this.dialog.open(CreateUpdateReviewModalComponent, {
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
