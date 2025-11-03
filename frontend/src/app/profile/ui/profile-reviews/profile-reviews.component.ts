import { Component, EventEmitter, Input, Output } from '@angular/core';
import {ProfileStateService} from "../../data-access/profile-state.service";
import {ButtonComponent} from "../../../shared/ui/button/ui/button/button.component";
import {ReviewCardComponent} from "../../../review/ui/review-card/review-card.component";

@Component({
  selector: 'app-profile-reviews',
  imports: [
    ButtonComponent,
    ReviewCardComponent
  ],
  template: `
    <div class="review-panel-header">
      <h3>Avaliações</h3>
      @if (profileState.isLoggedIn()) {
        <app-button
          (action)="onOpenModal()"
          [appearance]="'default'"
          [text]="profileState.hasCurrentUserReview() ? 'Editar sua avaliação' : 'Deixe sua avaliação'">
        </app-button>
      }
    </div>

    @for (review of data.reviewSummary?.reviews; track review.id) {
      <app-review-card [review]="review"></app-review-card>
    } @empty {
      <p>Este local ainda não possui avaliações.</p>
    }
  `
})
export class ProfileReviewsComponent {
  @Input() data: any;
  @Output() openModal = new EventEmitter<void>();

  constructor(protected profileState: ProfileStateService) {}

  onOpenModal(): void {
    this.openModal.emit();
  }
}
