import {Injectable} from '@angular/core';
import {BehaviorSubject} from "rxjs";
import {SearchGeneralResponseDto} from "./model/search-general-response.dto";

@Injectable({
  providedIn: 'root'
})
export class SharedResultService {

  private resultsSubject = new BehaviorSubject<SearchGeneralResponseDto | null>(null);
  private cachedQuery: string | null = null;

  results$ = this.resultsSubject.asObservable();

  setResults(query: string, results: SearchGeneralResponseDto) {
    this.cachedQuery = query;
    this.resultsSubject.next(results);
  }

  clearResults() {
    this.resultsSubject.next(null);
    this.cachedQuery = null;
  }

  hasResults(): boolean {
    const results = this.resultsSubject.getValue();
    return results !== null && results.totalHits > 0;
  }

  getCachedQuery(): string | null {
    return this.cachedQuery;
  }

}
