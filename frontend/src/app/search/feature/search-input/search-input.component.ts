import { Component, EventEmitter, inject, Input, OnInit, Output } from '@angular/core';
import { FormGroup, FormsModule, NonNullableFormBuilder, ReactiveFormsModule } from '@angular/forms';
import { MatIconModule } from '@angular/material/icon';
import { SearchService } from '../../data-access/search.service';
import { GeneralResponseDto } from '../../data-access/model/general-response.dto';
import { distinctUntilChanged, of, switchMap } from 'rxjs';
import { MatAutocompleteModule } from '@angular/material/autocomplete';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { SearchSuggestionCardComponent } from '../../ui/search-suggestion-card/search-suggestion-card.component';
import { SharedResultService } from '../../data-access/shared-result.service';
import { Router } from '@angular/router';
import { SearchGeneralResponseDto } from '../../data-access/model/search-general-response.dto';
import { TranslateModule } from '@ngx-translate/core';

/**
 * Search input component with autocomplete suggestions.
 * Can emit search events for parent components or navigate directly.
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

  searchResponse: SearchGeneralResponseDto = { results: [], totalHits: 0 };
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
        if (value.length > 0 && !value.startsWith(' ')) {
          return this.searchService.autoSuggestionSearch(value, 0);
        } else {
          this.sharedResultService.clearResults();
          return of(null);
        }
      })
    ).subscribe(results => {
      if (results) {
        this.searchResponse = results;
      }
    });
  }

  displaySearch(data: GeneralResponseDto | string): string {
    if (typeof data === 'string') {
      return data;
    }
    return data && data.name ? data.name : '';
  }

  private updateSharedResults(): void {
    this.sharedResultService.setResults(this.searchResponse);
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
        this.updateSharedResults();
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
