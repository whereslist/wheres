import {Component, Input} from '@angular/core';
import {GeneralResponseDto} from "../../data-access/model/general-response.dto";
import {MatIcon} from "@angular/material/icon";
import {NgOptimizedImage} from "@angular/common";

@Component({
    selector: 'app-search-suggestion-card',
  imports: [
    MatIcon,
    NgOptimizedImage
  ],
    templateUrl: './search-suggestion-card.component.html',
    styleUrl: './search-suggestion-card.component.css'
})
export class SearchSuggestionCardComponent {
  @Input() result!: GeneralResponseDto | undefined;

}
