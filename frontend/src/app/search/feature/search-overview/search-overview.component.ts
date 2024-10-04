import {Component, inject, OnInit} from '@angular/core';
import {AsyncPipe} from "@angular/common";
import {SharedResultService} from "../../../shared/data-access/shared-result.service";
import {ActivatedRoute, Router} from "@angular/router";
import {SearchService} from "../../data-access/search.service";
import {SearchOverviewCardComponent} from "../../ui/search-overview-card/search-overview-card.component";
import {Title} from "@angular/platform-browser";
import {take} from "rxjs";
import {SearchPrincipalCardComponent} from "../../ui/search-principal-card/search-principal-card.component";
import {NavigationService} from "../../../shared/data-access/navigation.service";
import {MatPaginatorModule, PageEvent} from "@angular/material/paginator";
import {SearchResponse} from "../../data-access/model/search-response";

@Component({
  selector: 'search-overview',
  standalone: true,
  imports: [
    AsyncPipe,
    SearchOverviewCardComponent,
    SearchPrincipalCardComponent,
    MatPaginatorModule
  ],
  templateUrl: './search-overview.component.html',
  styleUrl: './search-overview.component.css'
})
export class SearchOverviewComponent implements OnInit {

  private searchService = inject(SearchService);
  private sharedResultService = inject(SharedResultService);
  private titleService = inject(Title);
  private navigationService = inject(NavigationService);

  query: string = '';
  pageSize: number = 15;
  currentPage: number = 0;
  searchResponse: SearchResponse = { results: [], totalHits: 0 };

  constructor(private route: ActivatedRoute) {
  }

  ngOnInit(): void {
    this.route.queryParams.subscribe(params => {
      this.query = params['q'];

      if (!this.query) {
        this.navigationService.navigate('/');
        return;
      }

      this.titleService.setTitle(`${this.query} / Wheres`);

      if (this.sharedResultService.hasResults()) {
        this.sharedResultService.results$.pipe(take(1)).subscribe((data) => {
          if(data) {
            this.searchResponse = data;
          }
          this.sharedResultService.clearResults();
        });
      } else {
        this.executeSearch(this.query);
      }
    });
  }

  executeSearch(query: string) {
    this.searchService.autoSuggestionSearch(query, this.currentPage).subscribe(searchResponse => {
      this.searchResponse = searchResponse;
      this.titleService.setTitle(`${query} / Wheres`);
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
