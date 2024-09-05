import {Component, inject, OnInit} from '@angular/core';
import {
  FormGroup,
  FormsModule,
  NonNullableFormBuilder,
  ReactiveFormsModule,
} from '@angular/forms';
import {MatIconModule} from '@angular/material/icon';
import {SearchService} from "../../../search/data-access/search.service";
import {DocumentResponse} from "../../../search/data-access/model/document-response";
import {distinctUntilChanged, map, Observable, of, startWith, switchMap, tap} from "rxjs";
import {AsyncPipe, NgOptimizedImage} from "@angular/common";
import {MatAutocompleteModule} from "@angular/material/autocomplete";
import {MatFormFieldModule} from "@angular/material/form-field";
import {MatInputModule} from "@angular/material/input";
import {MatButtonModule } from "@angular/material/button";
import {SearchCardComponent} from "../../../search/ui/search-card/search-card.component";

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
    SearchCardComponent
  ],
  templateUrl: './search-input.component.html',
  styleUrl: './search-input.component.css'
})
export class SearchInputComponent implements OnInit {
  form!: FormGroup;
  results: Observable<DocumentResponse[]> = new Observable<DocumentResponse[]>();
  private searchService = inject(SearchService);

  constructor(private formBuilder: NonNullableFormBuilder) {
  }

  ngOnInit(): void {

    this.form = this.formBuilder.group({
      partialString: []
    });

    this.results = this.form.controls['partialString'].valueChanges.pipe(
      distinctUntilChanged(),
      switchMap(value => {
          if (value) {
            return this.searchService.searchWithAutoSuggestion(value);
          } else {
            return of([]);
          }
        }
      )
    );
  }

  displaySearch(data: DocumentResponse): string {
    return data && data.name ? data.name : '';
  }

}
