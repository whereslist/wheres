import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { EventParticipant, EventProfileResponse, ScheduleItemResponse } from './model/event-profile-response';
import { EventSummary } from './model/event.model';
import { NewEventDto } from './model/new-event.dto';
import { NewAddressDto } from "../../address/data-access/model/new-address.dto";
import { PageModel } from '../../shared/data-access/page.model';

/**
 * DTO for updating event details
 */
export interface UpdateEventDetailsDto {
  name?: string;
  description?: string;
  aliasName?: string;
  ownerAliasName?: string;
  addressFormatted?: string;
  startDate?: string;
  endDate?: string;
  capacity?: number;
  externalUrl?: string;
  schedule?: Array<{
    name?: string;
    description?: string | null;
    startDateTime?: string | null;
    endDateTime?: string | null;
    orderIndex?: number | null;
    participants?: Array<{
      personAliasName?: string | null;
      personName?: string | null;
    }>;
  }>;
  tags?: string[];
}

/**
 * DTO for updating event address/location
 */
export interface UpdateEventAddressDto {
  placeId?: string;
  placeAliasName?: string;
  address?: NewAddressDto;
}

@Injectable({ providedIn: 'root' })
export class EventService {

  private url = environment.BASE_URL;

  constructor(private httpClient: HttpClient) {
  }

  /**
   * Public listing of events owned by a particular alias (person/place/service provider)
   */
  getByOwner(ownerAlias: string, page: number, size: number, filters?: any): Observable<PageModel<EventSummary>> {
    let params = new HttpParams()
      .set('ownerAlias', ownerAlias)
      .set('page', String(page))
      .set('size', String(size));
    if (filters) {
      Object.keys(filters).forEach(key => {
        const val = filters[key];
        if (val !== undefined && val !== null && val !== '') {
          params = params.set(key, String(val));
        }
      });
    }
    return this.httpClient.get<PageModel<EventSummary>>(`${this.url}/public/events`, { params });
  }

  /**
   * Get events owned by the current user
   */
  getEventsByOwner(): Observable<EventProfileResponse[]> {
    return this.httpClient.get<EventProfileResponse[]>(`${this.url}/private/events`);
  }

  findByAliasName(aliasName: string): Observable<EventProfileResponse> {
    return this.httpClient.get<EventProfileResponse>(`${this.url}/public/events/by-alias/${aliasName}`);
  }

  getSchedule(aliasName: string): Observable<ScheduleItemResponse[]> {
    return this.httpClient.get<ScheduleItemResponse[]>(`${this.url}/public/events/${aliasName}/schedule`);
  }

  create(record: NewEventDto): Observable<void> {
    return this.httpClient.post<void>(`${this.url}/auth/events`, record);
  }

  /**
   * Update event details
   */
  updateDetails(aliasName: string, data: UpdateEventDetailsDto): Observable<void> {
    return this.httpClient.patch<void>(`${this.url}/protected/events/${aliasName}/patch-details`, data);
  }

  /**
   * Upload event photo
   */
  uploadPhoto(aliasName: string, file: File): Observable<EventProfileResponse> {
    const formData = new FormData();
    formData.append('file', file);
    return this.httpClient.patch<EventProfileResponse>(
      `${this.url}/protected/events/${aliasName}/upload-photo`,
      formData
    );
  }

  confirmParticipation(aliasName: string): Observable<void> {
    return this.httpClient.post<void>(`${this.url}/auth/events/${aliasName}/confirm`, {});
  }

  cancelParticipation(aliasName: string): Observable<void> {
    return this.httpClient.delete<void>(`${this.url}/auth/events/${aliasName}/confirm`);
  }

  /** Returns the confirmed attendees of an event with their public profile info. */
  getParticipants(aliasName: string): Observable<EventParticipant[]> {
    return this.httpClient.get<EventParticipant[]>(`${this.url}/public/events/${aliasName}/participants`);
  }

  /**
   * Update event address/location
   * Can either link to an existing place or set a standalone address
   */
  updateAddress(aliasName: string, addressDto: UpdateEventAddressDto): Observable<EventProfileResponse> {
    return this.httpClient.patch<EventProfileResponse>(
      `${this.url}/protected/events/${aliasName}/address`,
      addressDto
    );
  }

}
