import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { PersonBasicInformation } from 'src/app/accounts/data-access/model/person-basic-information';
import { environment } from 'src/environments/environment';

@Injectable({
  providedIn: 'root'
})
export class PersonService {
  private url = environment.BASE_URL;

  constructor(private httpClient: HttpClient) { }

  findByAliasName(aliasName: string): Observable<any> {
    return this.httpClient.get<any>(`${this.url}/public/persons/by-alias/${aliasName}`);
  }

  getCurrentPerson(): Observable<any> {
    return this.httpClient.get<any>(`${this.url}/auth/persons/current`);
  }

  isAliasNameExists(aliasName: string): Observable<boolean> {
    return this.httpClient.get<boolean>(`${this.url}/public/persons/${aliasName}`);
  }

  patchBasicInformation(record: PersonBasicInformation): Observable<void> {
    return this.httpClient.patch<void>(`${this.url}/auth/persons/patch-basic-information`, record);
  }

  patchAliasName(record: string): Observable<void> {
    return this.httpClient.patch<void>(`${this.url}/auth/persons/patch-alias`, record);
  }

}
