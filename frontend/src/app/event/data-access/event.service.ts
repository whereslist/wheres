import {HttpClient} from '@angular/common/http';
import {Injectable} from '@angular/core';
import {Observable} from 'rxjs';
import {environment} from '../../../environments/environment';
import {EventProfileResponse} from './model/event-profile-response';
import {NewEventDto} from './model/new-event.dto';

@Injectable({providedIn: 'root'})
export class EventService {

  private url = environment.BASE_URL;

  constructor(private httpClient: HttpClient) {
  }

  findByAliasName(aliasName: string): Observable<EventProfileResponse> {
    return this.httpClient.get<EventProfileResponse>(`${this.url}/public/events/by-alias/${aliasName}`);
  }

  create(record: NewEventDto): Observable<void> {
    return this.httpClient.post<void>(`${this.url}/auth/events`, record);
  }

  confirmParticipation(aliasName: string): Observable<void> {
    return this.httpClient.post<void>(`${this.url}/auth/events/${aliasName}/confirm`, {});
  }

  cancelParticipation(aliasName: string): Observable<void> {
    return this.httpClient.delete<void>(`${this.url}/auth/events/${aliasName}/confirm`);
  }

}
