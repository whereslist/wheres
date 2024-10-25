import {Injectable} from "@angular/core";
import {Observable, Subject} from "rxjs";

@Injectable({
  providedIn: 'root'
})
export class SharedLanguageService {

  private languageChanged = new Subject<string>();

  changeLanguage(lang: string) {
    this.languageChanged.next(lang);
  }

  getLanguageChange(): Observable<string> {
    return this.languageChanged.asObservable();
  }
}
