import {Injectable} from '@angular/core';
import {BehaviorSubject} from "rxjs";
import {SearchGeneralResponseDto} from "./model/search-general-response.dto";

@Injectable({
  providedIn: 'root'
})
export class SharedResultService {

  private resultsSubject = new BehaviorSubject<SearchGeneralResponseDto | null>(null);

  results$ = this.resultsSubject.asObservable();

  setResults(results: SearchGeneralResponseDto) {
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
