import {Component, inject, Input} from '@angular/core';
import {DocumentResponse} from "../../data-access/model/document-response";
import {NavigationService} from "../../../shared/data-access/navigation.service";

@Component({
  selector: 'search-overview-card',
  standalone: true,
  imports: [],
  templateUrl: './search-overview-card.component.html',
  styleUrl: './search-overview-card.component.css'
})
export class SearchOverviewCardComponent {

  @Input() result!: DocumentResponse | undefined;

  private navigationService = inject(NavigationService);

  onClick(): void {
    this.navigationService.navigate(this.result?.alias as string);
  }
}
