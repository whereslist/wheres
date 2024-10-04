import {Injectable} from '@angular/core';
import {BehaviorSubject} from "rxjs";
import {SearchResponse} from "../../search/data-access/model/search-response";

@Injectable({
  providedIn: 'root'
})
export class SharedResultService {

  private resultsSubject = new BehaviorSubject<SearchResponse | null>(null);

  results$ = this.resultsSubject.asObservable();

  setResults(results: SearchResponse) {
    this.resultsSubject.next(results);
  }

  clearResults() {
    this.resultsSubject.next(null);
  }

  hasResults(): boolean {
    const results = this.resultsSubject.getValue();
    return results !== null && results.totalHits > 0;
  }

}
