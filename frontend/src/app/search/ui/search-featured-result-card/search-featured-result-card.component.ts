import {Component, inject, Input} from '@angular/core';
import {GeneralResponseDto} from "../../data-access/model/general-response.dto";
import {NavigationService} from "../../../shared/data-access/navigation.service";
import {AvatarComponent} from "../../../core/ui/avatar/avatar.component";
import {NgOptimizedImage} from "@angular/common";

@Component({
    selector: 'app-search-featured-result-card',
  imports: [
    AvatarComponent,
    NgOptimizedImage
  ],
    templateUrl: './search-featured-result-card.component.html',
    styleUrl: './search-featured-result-card.component.css'
})
export class SearchFeaturedResultCardComponent {

  @Input() result!: GeneralResponseDto | undefined;

  private navigationService = inject(NavigationService);

  onClick(): void {
    this.navigationService.navigate(this.result?.aliasName as string);
  }
}
