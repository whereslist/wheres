import { Component, inject } from '@angular/core';
import { PlaceService } from '../../data-access/place.service';
import { ReviewCardComponent } from '../../../review/ui/review-card/review-card.component';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonToggleModule } from '@angular/material/button-toggle';
import { TranslateModule } from '@ngx-translate/core';
import { ReviewsPageBase } from '../../../review/ui/reviews-page/reviews-page.base';

@Component({
  selector: 'app-place-reviews-page',
  imports: [
    ReviewCardComponent,
    MatIconModule,
    MatButtonToggleModule,
    TranslateModule
  ],
  templateUrl: '../../../review/ui/reviews-page/reviews-page.component.html',
  styleUrls: ['../../../review/ui/reviews-page/reviews-page.component.css']
})
export class PlaceReviewsPageComponent extends ReviewsPageBase {

  private placeService = inject(PlaceService);
  aliasName = '';

  protected override fetchReviews(page: number, size: number, sort: string, rating: number | null, priceRange: string | null) {
    return this.placeService.getReviewsByAliasName(this.aliasName, page, size, sort, rating, priceRange);
  }

  protected override handleParams(params: any): void {
    this.aliasName = params['aliasName'];
  }

  override ngOnInit(): void {
    super.ngOnInit();
  }

  protected override isReadyToLoad(): boolean {
    return !!this.aliasName && this.aliasName.length > 0;
  }
}
