import { Component, inject, Input } from '@angular/core';
import { GeneralResponseDto } from "../../data-access/model/general-response.dto";
import { NavigationService } from "../../../shared/data-access/navigation.service";
import { AvatarComponent } from "../../../core/ui/avatar/avatar.component";
import { NgOptimizedImage } from "@angular/common";

@Component({
  selector: 'app-search-result-card',
  imports: [
    AvatarComponent,
    NgOptimizedImage
  ],
  templateUrl: './search-result-card.component.html',
  styleUrl: './search-result-card.component.css'
})
export class SearchResultCardComponent {

  @Input() result!: GeneralResponseDto | undefined;

  private navigationService = inject(NavigationService);

  onClick(): void {
    const type = this.result?.type?.toLowerCase();
    if (type === 'product' || type === 'products') {
      this.navigationService.navigate('/items', this.result!.slug!);
    } else if (type === 'service' || type === 'services') {
      this.navigationService.navigate('/services', this.result!.slug!);
    } else if (type === 'announcement' || type === 'announcements') {
      this.navigationService.navigate('/announcements', this.result!.slug!);
    } else {
      this.navigationService.navigate(this.result!.aliasName!);
    }
  }
}
