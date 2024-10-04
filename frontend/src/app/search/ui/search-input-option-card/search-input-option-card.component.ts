import {Component, Input} from '@angular/core';
import {DocumentResponse} from "../../data-access/model/document-response";
import {MatIcon} from "@angular/material/icon";

@Component({
  selector: 'search-input-option-card',
  standalone: true,
  imports: [
    MatIcon
  ],
  templateUrl: './search-input-option-card.component.html',
  styleUrl: './search-input-option-card.component.css'
})
export class SearchInputOptionCardComponent {
  @Input() result!: DocumentResponse | undefined;

}
