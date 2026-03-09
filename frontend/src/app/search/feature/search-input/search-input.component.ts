import { Component, EventEmitter, inject, Input, OnInit, Output } from '@angular/core';
import { FormGroup, FormsModule, NonNullableFormBuilder, ReactiveFormsModule } from '@angular/forms';
import { MatIconModule } from '@angular/material/icon';
import { SearchService } from '../../data-access/search.service';
import { distinctUntilChanged, of, switchMap } from 'rxjs';
import { MatAutocompleteModule } from '@angular/material/autocomplete';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { SearchSuggestionCardComponent } from '../../ui/search-suggestion-card/search-suggestion-card.component';
import { SharedResultService } from '../../data-access/shared-result.service';
import { Router } from '@angular/router';
import { TranslateModule, TranslateService } from '@ngx-translate/core';
import { SuggestionResponseDto, SuggestionResultDto } from '../../data-access/model/suggestion-result.dto';
import { GeoLocationService } from '../../../shared/data-access/geo-location.service';

interface SuggestionGroup {
  type: string;
  label: string;
  results: SuggestionResultDto[];
}

/**
 * Search input component with grouped autocomplete suggestions.
 * Uses the dedicated /suggest endpoint for fast, minimal results.
 */
@Component({
  selector: 'app-search-input',
  imports: [
    FormsModule,
    ReactiveFormsModule,
    MatFormFieldModule,
    MatInputModule,
    MatIconModule,
    TranslateModule,
    MatAutocompleteModule,
    MatButtonModule,
    SearchSuggestionCardComponent
  ],
  templateUrl: './search-input.component.html',
  styleUrl: './search-input.component.css'
})
export class SearchInputComponent implements OnInit {

  @Input() query: string = '';
  @Input() navigateOnSearch: boolean = true;

  @Output() search = new EventEmitter<string>();

  private sharedResultService = inject(SharedResultService);
  private searchService = inject(SearchService);
  private geoLocationService = inject(GeoLocationService);
  private translate = inject(TranslateService);

  suggestionResponse: SuggestionResponseDto = { results: [] };
  form!: FormGroup;

  constructor(
    private formBuilder: NonNullableFormBuilder,
    private router: Router
  ) { }

  ngOnInit(): void {
    this.form = this.formBuilder.group({
      partialString: []
    });

    if (this.query && this.query !== '' && !this.form.controls['partialString'].value) {
      this.form.controls['partialString'].setValue(this.query);
    }

    this.form.controls['partialString'].valueChanges.pipe(
      distinctUntilChanged(),
      switchMap(value => {
        if (value && value.length > 0 && !value.startsWith(' ')) {
          const coords = this.geoLocationService.coords();
          return this.searchService.suggestSearch(value, coords?.lat, coords?.lon);
        } else {
          this.sharedResultService.clearResults();
          return of(null);
        }
      })
    ).subscribe(response => {
      if (response) {
        this.suggestionResponse = response;
      }
    });
  }

  get groupedSuggestions(): SuggestionGroup[] {
    const groups = new Map<string, SuggestionResultDto[]>();
    for (const r of this.suggestionResponse.results) {
      const t = r.type ?? 'other';
      if (!groups.has(t)) groups.set(t, []);
      groups.get(t)!.push(r);
    }
    return Array.from(groups.entries()).map(([type, results]) => ({
      type,
      label: this.translate.instant('search.card.type.' + type),
      results
    }));
  }

  displaySearch(data: SuggestionResultDto | string): string {
    if (typeof data === 'string') return data;
    return data?.name ?? '';
  }

  onSearch(): void {
    this.handleSearch(this.form.controls['partialString'].value);
  }

  onOptionSelected(event: any): void {
    const selected = event.option.value;
    this.handleSearch(selected);
  }

  handleSearch(result: any): void {
    const query = this.correctQuery(result);
    if (query && !query.startsWith(' ')) {
      this.search.emit(query);
      if (this.navigateOnSearch) {
        this.router.navigate(['/search'], { queryParams: { q: query } });
      }
    }
  }

  correctQuery(result: any): string {
    if (result && typeof result === 'object') {
      return result.name || '';
    }
    return result || '';
  }
}
