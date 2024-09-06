import {Injectable} from '@angular/core';
import {BehaviorSubject} from "rxjs";
import {DocumentResponse} from "../../search/data-access/model/document-response";

@Injectable({
  providedIn: 'root'
})
export class SharedResultService {
  private resultsSubject = new BehaviorSubject<DocumentResponse[] | null>(null);
  results$ = this.resultsSubject.asObservable();

  setResults(results: DocumentResponse[]) {
    this.resultsSubject.next(results);
  }

  clearResults() {
    this.resultsSubject.next(null);
  }

  hasResults(): boolean {
    const results = this.resultsSubject.getValue();
    return Array.isArray(results) && results.length > 0;
  }

}
