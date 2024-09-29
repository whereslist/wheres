import {Component, inject, OnInit} from '@angular/core';
import {DocumentResponse} from "../../data-access/model/document-response";
import {AsyncPipe} from "@angular/common";
import {SharedResultService} from "../../../shared/data-access/shared-result.service";
import {ActivatedRoute, Router} from "@angular/router";
import {SearchService} from "../../data-access/search.service";
import {SearchOverviewCardComponent} from "../../ui/search-overview-card/search-overview-card.component";
import {Title} from "@angular/platform-browser";
import {take} from "rxjs";
import {SearchPrincipalCardComponent} from "../../ui/search-principal-card/search-principal-card.component";
import {NavigationService} from "../../../shared/data-access/navigation.service";
// Se for só 1 resultado, mostrar resultado principal
// Se for mais de um resultado e houver correspondência exata, mostrar resultado principal, outros resultados corresponedentes e resultados semelhantes
// Se for mais de um resultado e não houver correspondência, mostrar outros resultados corresponedentes e resultados semelhantes
@Component({
  selector: 'search-overview',
  standalone: true,
  imports: [
    AsyncPipe,
    SearchOverviewCardComponent,
    SearchPrincipalCardComponent
  ],
  templateUrl: './search-overview.component.html',
  styleUrl: './search-overview.component.css'
})
export class SearchOverviewComponent implements OnInit {
  results: DocumentResponse[] = [];
  query: string = '';
  private searchService = inject(SearchService);
  private sharedResultService = inject(SharedResultService);
  private titleService = inject(Title);
  private navigationService = inject(NavigationService);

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
          this.results = data;
          this.sharedResultService.clearResults();
        });
      } else {
        this.executeSearch(this.query);
      }
    });
  }

  executeSearch(query: string) {
    this.searchService.searchWithAutoSuggestion(query).subscribe(results => {
      this.results = results;
      this.titleService.setTitle(`${query} / Wheres`);
    });
  }
}
