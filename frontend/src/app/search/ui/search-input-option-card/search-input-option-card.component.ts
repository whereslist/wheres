import {Component, Input} from '@angular/core';
import {DocumentResponse} from "../../data-access/model/document-response";
import {MatIcon} from "@angular/material/icon";
import {NgOptimizedImage} from "@angular/common";

@Component({
    selector: 'app-search-input-option-card',
  imports: [
    MatIcon,
    NgOptimizedImage
  ],
    templateUrl: './search-input-option-card.component.html',
    styleUrl: './search-input-option-card.component.css'
})
export class SearchInputOptionCardComponent {
  @Input() result!: DocumentResponse | undefined;

}
