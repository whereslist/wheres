import {Component, inject, OnInit} from '@angular/core';
import {DocumentResponse} from "../../data-access/model/document-response";
import {AsyncPipe} from "@angular/common";
import {SharedResultService} from "../../../shared/data-access/shared-result.service";
import {ActivatedRoute, Router} from "@angular/router";
import {SearchService} from "../../data-access/search.service";
import {SearchOverviewCardComponent} from "../../ui/search-overview-card/search-overview-card.component";
import {Title} from "@angular/platform-browser";

@Component({
  selector: 'search-overview',
  standalone: true,
  imports: [
    AsyncPipe,
    SearchOverviewCardComponent
  ],
  templateUrl: './search-overview.component.html',
  styleUrl: './search-overview.component.css'
})
export class SearchOverviewComponent implements OnInit {
  results: DocumentResponse[] | null = null;
  private sharedResultService = inject(SharedResultService);
  private searchService = inject(SearchService);

  constructor(private route: ActivatedRoute,
              private router: Router,
              private titleService: Title) {
  }

  ngOnInit(): void {
    this.route.queryParams.subscribe(params => {
      const query = params['q'];
      if (!query) {
        this.router.navigate(['/']);
      } else {
        this.titleService.setTitle(`${query} / Wheres`);
        this.sharedResultService.results$.subscribe(
          (data) => {
            this.results = data;
          }
        );
        if (!this.results) {
          this.executeSearch(query);
        }
      }
    });
  }

  executeSearch(query: string) {
    this.searchService.searchWithAutoSuggestion(query).subscribe(results => {
      this.results = results;
    });
  }
}
