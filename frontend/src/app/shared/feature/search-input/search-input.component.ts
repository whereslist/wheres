import {Component, EventEmitter, inject, Input, OnChanges, OnInit, Output, SimpleChanges} from '@angular/core';
import {
  FormGroup,
  FormsModule,
  NonNullableFormBuilder,
  ReactiveFormsModule,
} from '@angular/forms';
import {MatIconModule} from '@angular/material/icon';
import {SearchService} from "../../../search/data-access/search.service";
import {DocumentResponse} from "../../../search/data-access/model/document-response";
import {distinctUntilChanged, Observable, of, shareReplay, switchMap} from "rxjs";
import {AsyncPipe, NgOptimizedImage} from "@angular/common";
import {MatAutocompleteModule} from "@angular/material/autocomplete";
import {MatFormFieldModule} from "@angular/material/form-field";
import {MatInputModule} from "@angular/material/input";
import {MatButtonModule} from "@angular/material/button";
import {
  SearchInputOptionCardComponent
} from "../../../search/ui/search-input-option-card/search-input-option-card.component";
import {SharedResultService} from "../../data-access/shared-result.service";
import {Router} from "@angular/router";

@Component({
  selector: 'search-input',
  standalone: true,
  imports: [
    FormsModule,
    ReactiveFormsModule,
    MatFormFieldModule,
    MatInputModule,
    MatIconModule,
    MatAutocompleteModule,
    AsyncPipe,
    MatButtonModule,
    NgOptimizedImage,
    SearchInputOptionCardComponent
  ],
  templateUrl: './search-input.component.html',
  styleUrl: './search-input.component.css'
})
export class SearchInputComponent implements OnInit {
  form!: FormGroup;
  results: Observable<DocumentResponse[]> = new Observable<DocumentResponse[]>();
  private sharedResultService = inject(SharedResultService);
  private searchService = inject(SearchService);
  @Input() query: string ='';

  constructor(private formBuilder: NonNullableFormBuilder,
              private router: Router) {
  }

  ngOnInit(): void {

    this.form = this.formBuilder.group({
      partialString: []
    });

    if (this.query && this.query !== '' && !this.form.controls['partialString'].value) {
      this.form.controls['partialString'].setValue(this.query);
    }

    this.results = this.form.controls['partialString'].valueChanges.pipe(
      distinctUntilChanged(),
      switchMap(value => {
        if (value.length > 0 && !value.startsWith(' ')) {
          return this.searchService.searchWithAutoSuggestion(value);
        } else {
          this.sharedResultService.clearResults();
          return of([]);
        }
      }),
      shareReplay(1));
  }

  enableAutocomplete() {
    this.form.controls['partialString'].enable();
  }

  displaySearch(data: DocumentResponse | string): string {
    if (typeof data === 'string') {
      return data;
    }
    return data && data.name ? data.name : '';
  }

  private updateSharedResults(): void {
    this.results.subscribe(results => {
      this.sharedResultService.setResults(results);
    });
  }

  onSearch() {
    this.handleSearch(this.form.controls['partialString'].value);
  }

  onOptionSelected(event: any): void {
    this.handleSearch(event.option.value);
  }

  handleSearch(result: any): void {
    const query = this.correctQuery(result);
    if (query && !query.startsWith(' ')) {
      this.updateSharedResults();
      this.router.navigate(['/search'], {queryParams: {q: query}});
    }
  }

  correctQuery(result: any): string {
    if (result && typeof result === 'object') {
      return result.name || '';
    }
    return result || '';
  }

}
