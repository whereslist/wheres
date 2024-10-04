import {Component, Input} from '@angular/core';
import {DocumentResponse} from "../../data-access/model/document-response";

@Component({
  selector: 'search-overview-card',
  standalone: true,
  imports: [],
  templateUrl: './search-overview-card.component.html',
  styleUrl: './search-overview-card.component.css'
})
export class SearchOverviewCardComponent {
  @Input() result!: DocumentResponse | undefined;
}
