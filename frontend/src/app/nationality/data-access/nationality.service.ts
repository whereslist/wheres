import {HttpClient} from "@angular/common/http";
import {inject, Injectable} from "@angular/core";
import {Observable} from "rxjs";
import {environment} from "src/environments/environment";

@Injectable({providedIn: 'root'})
export class NationalityService {

  private url = environment.BASE_URL;
  private httpClient: HttpClient = inject(HttpClient);

  list(): Observable<any> {
    return this.httpClient.get<any>(`${this.url}/public/nationalities`);
  }
}
