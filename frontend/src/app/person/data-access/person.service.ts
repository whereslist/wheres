import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from 'src/environments/environment';
import { PersonProfileDto } from "./model/person-profile.dto";
import { UpdatePersonDetailsRequestDto } from "./model/update-person-details-request.dto";
import { AgendaEntry, CreateAgendaItemDto } from "../../agenda/data-access/model/agenda-entry.model";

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

  uploadPhoto(file: File | null) {
    const formData = new FormData();
    if (file) {
      formData.append('file', file);
    }
    return this.httpClient.patch<string>(
      `${this.url}/auth/persons/me/photo`,
      formData,
      { responseType: 'text' as 'json' }
    );
  }

  removePhoto() {
    return this.httpClient.delete<string>(`${this.url}/auth/persons/me/photo`);
  }

  getAgenda(aliasName: string, past = false): Observable<AgendaEntry[]> {
    const d = new Date();
    const pad = (n: number) => String(n).padStart(2, '0');
    const referenceDate = `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}`;
    const params = `?referenceDate=${referenceDate}${past ? '&past=true' : ''}`;
    return this.httpClient.get<AgendaEntry[]>(`${this.url}/public/persons/${aliasName}/agenda${params}`);
  }

  getMyAgenda(past = false): Observable<AgendaEntry[]> {
    const d = new Date();
    const pad = (n: number) => String(n).padStart(2, '0');
    const referenceDate = `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}`;
    const params = `?referenceDate=${referenceDate}${past ? '&past=true' : ''}`;
    return this.httpClient.get<AgendaEntry[]>(`${this.url}/auth/persons/me/agenda${params}`);
  }

  addAgendaItem(dto: CreateAgendaItemDto): Observable<void> {
    return this.httpClient.post<void>(`${this.url}/auth/persons/me/agenda`, dto);
  }

  removeAgendaItem(id: string): Observable<void> {
    return this.httpClient.delete<void>(`${this.url}/auth/persons/me/agenda/${id}`);
  }

}
