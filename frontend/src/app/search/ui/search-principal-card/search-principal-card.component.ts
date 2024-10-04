import {Component, Input} from '@angular/core';
import {DocumentResponse} from "../../data-access/model/document-response";

@Component({
  selector: 'search-principal-card',
  standalone: true,
  imports: [],
  templateUrl: './search-principal-card.component.html',
  styleUrl: './search-principal-card.component.css'
})
export class SearchPrincipalCardComponent {
  @Input() result!: DocumentResponse | undefined;
}
