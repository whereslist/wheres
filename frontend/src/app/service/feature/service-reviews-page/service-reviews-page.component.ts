import { Component, inject } from '@angular/core';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonToggleModule } from '@angular/material/button-toggle';
import { TranslateModule } from '@ngx-translate/core';
import { ServiceApiService } from '../../data-access/service-api.service';
import { ReviewCardComponent } from '../../../review/ui/review-card/review-card.component';
import { ReviewsPageBase } from '../../../review/ui/reviews-page/reviews-page.base';

@Component({
  selector: 'app-service-reviews-page',
  imports: [ReviewCardComponent, MatIconModule, MatButtonToggleModule, TranslateModule],
  templateUrl: '../../../review/ui/reviews-page/reviews-page.component.html',
  styleUrls: ['../../../review/ui/reviews-page/reviews-page.component.css']
})
export class ServiceReviewsPageComponent extends ReviewsPageBase {

  private serviceApiService = inject(ServiceApiService);
  slug = '';

  protected override fetchReviews(page: number, size: number, sort: string, rating: number | null, priceRange: string | null) {
    return this.serviceApiService.getReviews(this.slug, page, size, sort, rating, priceRange);
  }

  protected override handleParams(params: any): void {
    this.slug = params['slug'];
  }

  override ngOnInit(): void {
    super.ngOnInit();
  }

  protected override isReadyToLoad(): boolean {
    return !!this.slug && this.slug.length > 0;
  }
}
