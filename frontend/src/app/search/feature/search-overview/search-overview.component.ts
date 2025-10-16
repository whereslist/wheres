import {Component, inject, OnDestroy, OnInit} from '@angular/core';
import {SharedResultService} from "../../data-access/shared-result.service";
import {ActivatedRoute} from "@angular/router";
import {SearchService} from "../../data-access/search.service";
import {SearchResultCardComponent} from "../../ui/search-result-card/search-result-card.component";
import {Title} from "@angular/platform-browser";
import {Subject, take, takeUntil} from "rxjs";
import {
  SearchFeaturedResultCardComponent
} from "../../ui/search-featured-result-card/search-featured-result-card.component";
import {NavigationService} from "../../../shared/data-access/navigation.service";
import {MatPaginatorModule, PageEvent} from "@angular/material/paginator";
import {SearchGeneralResponseDto} from "../../data-access/model/search-general-response.dto";

@Component({
  selector: 'search-overview',
  imports: [
    SearchResultCardComponent,
    SearchFeaturedResultCardComponent,
    MatPaginatorModule
  ],
  templateUrl: './search-overview.component.html',
  styleUrl: './search-overview.component.css'
})
export class SearchOverviewComponent implements OnInit, OnDestroy {

  private destroy$ = new Subject<void>();
  private searchService = inject(SearchService);
  private sharedResultService = inject(SharedResultService);
  private titleService = inject(Title);
  private navigationService = inject(NavigationService);

  searchResponse: SearchGeneralResponseDto = {results: [], totalHits: 0};
  query: string = '';
  pageSize: number = 15;
  currentPage: number = 0;

  constructor(private route: ActivatedRoute) {
  }

  ngOnInit(): void {
    this.route.queryParams.pipe(takeUntil(this.destroy$)).subscribe(params => {
      this.query = params['q'];

      if (!this.query) {
        this.navigationService.navigate('/');
        return;
      }

      this.titleService.setTitle(`${this.query} ~ Wheres`);

      if (this.sharedResultService.hasResults()) {
        this.sharedResultService.results$.pipe(take(1)).subscribe((data) => {
          if (data) {
            this.searchResponse = data;
          }
          this.sharedResultService.clearResults();
        });
      } else {
        this.executeSearch(this.query);
      }
    });
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  executeSearch(query: string) {
    this.searchService.autoSuggestionSearch(query, this.currentPage).subscribe(searchResponse => {
      this.searchResponse = searchResponse;
      this.titleService.setTitle(`${query} ~ Wheres`);
    });
  }

  onPageChange(event: PageEvent) {
    this.pageSize = event.pageSize;
    this.currentPage = event.pageIndex;
    if (this.searchResponse) {
      this.searchService.autoSuggestionSearch(this.query, this.currentPage)
        .subscribe(response => {
          this.searchResponse = response;
        });
    }
  }

}
