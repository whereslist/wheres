import { Component, Input } from '@angular/core';
import { NgOptimizedImage } from '@angular/common';
import { SuggestionResultDto } from '../../data-access/model/suggestion-result.dto';
import { getEntityColor } from '../../../shared/util/entity-style.util';

@Component({
  selector: 'app-search-suggestion-card',
  imports: [NgOptimizedImage],
  templateUrl: './search-suggestion-card.component.html',
  styleUrl: './search-suggestion-card.component.css'
})
export class SearchSuggestionCardComponent {
  @Input() result!: SuggestionResultDto;

  getDotColor(): string {
    return getEntityColor(this.result?.type);
  }

  hasAliasName(): boolean {
    return !!this.result?.aliasName;
  }
}
