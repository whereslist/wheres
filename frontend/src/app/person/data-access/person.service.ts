import {HttpClient} from '@angular/common/http';
import {inject, Injectable} from '@angular/core';
import {Observable} from 'rxjs';
import {environment} from 'src/environments/environment';
import {PersonProfileDto} from "./model/person-profile.dto";
import {UpdatePersonDetailsRequestDto} from "./model/update-person-details-request.dto";

@Injectable({
  providedIn: 'root'
})
export class PersonService {

  private readonly url = environment.BASE_URL;
  private readonly httpClient: HttpClient = inject(HttpClient);

  findByAliasName(aliasName: string): Observable<PersonProfileDto> {
    return this.httpClient.get<PersonProfileDto>(`${this.url}/public/persons/by-alias/${aliasName}`);
  }

  getCurrentPerson(): Observable<PersonProfileDto> {
    return this.httpClient.get<PersonProfileDto>(`${this.url}/auth/persons/me`);
  }

  patchAccountDetails(dto: UpdatePersonDetailsRequestDto): Observable<void> {
    return this.httpClient.patch<void>(`${this.url}/auth/persons/me/details`, dto);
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
