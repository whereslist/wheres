import {HttpClient} from '@angular/common/http';
import {inject, Injectable} from '@angular/core';
import {Observable} from 'rxjs';
import {environment} from 'src/environments/environment';
import {PersonResponse} from "./person-response";

@Injectable({
  providedIn: 'root'
})
export class PersonService {

  private readonly url = environment.BASE_URL;
  private readonly httpClient: HttpClient = inject(HttpClient);

  findByAliasName(aliasName: string): Observable<any> {
    return this.httpClient.get<any>(`${this.url}/public/persons/by-alias/${aliasName}`);
  }

  isAliasNameExists(aliasName: string): Observable<boolean> {
    return this.httpClient.get<boolean>(`${this.url}/public/persons/${aliasName}`);
  }

  getCurrentPerson(): Observable<PersonResponse> {
    return this.httpClient.get<PersonResponse>(`${this.url}/auth/persons/current`);
  }

  getPosts(aliasName: string): Observable<any[]> {
    return this.httpClient.get<any>(`${this.url}/public/persons/${aliasName}/posts`);
  }

  getResponses(aliasName: string): Observable<any[]> {
    return this.httpClient.get<any>(`${this.url}/public/persons/${aliasName}/responses`);
  }

  getShared(aliasName: string): Observable<any[]> {
    return this.httpClient.get<any>(`${this.url}/public/persons/${aliasName}/shared`);
  }

  patchPublicName(record: string): Observable<void> {
    return this.httpClient.patch<void>(`${this.url}/auth/persons/patch-public-name`, record);
  }

  patchDescription(record: string): Observable<void> {
    return this.httpClient.patch<void>(`${this.url}/auth/persons/patch-description`, record);
  }

  patchAliasName(record: string): Observable<void> {
    return this.httpClient.patch<void>(`${this.url}/auth/persons/patch-alias`, record);
  }

  uploadPhoto(aliasName: string, file: File | null) {
    const formData = new FormData();
    if (file) {
      formData.append('file', file);
    } else {
      formData.append('file', new Blob(), 'removed');
    }
    return this.httpClient.patch<string>(
      `${this.url}/protected/persons/${aliasName}/upload-photo`,
      formData,
      {responseType: 'text' as 'json'}
    );
  }

}
