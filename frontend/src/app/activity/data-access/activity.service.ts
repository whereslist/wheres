import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable, of } from 'rxjs';
import { catchError } from 'rxjs/operators';
import { environment } from 'src/environments/environment';
import { PageModel } from '../../shared/data-access/page.model';
import { ActivityResponse, ActivitySummary, CreateActivityDto, UpdateActivityDto } from './model/activity.model';

@Injectable({ providedIn: 'root' })
export class ActivityService {

  private readonly url = environment.BASE_URL;
  private readonly http = inject(HttpClient);

  getBySlug(slug: string): Observable<ActivityResponse> {
    return this.http.get<ActivityResponse>(`${this.url}/public/activities/${slug}`);
  }

  getByOwner(ownerAlias: string, page: number, size: number): Observable<PageModel<ActivitySummary>> {
    return this.http.get<PageModel<ActivitySummary>>(
      `${this.url}/public/activities?ownerAlias=${ownerAlias}&page=${page}&size=${size}`
    );
  }

  getMyActivities(page: number, size: number): Observable<PageModel<ActivityResponse>> {
    return this.http.get<PageModel<ActivityResponse>>(
      `${this.url}/auth/activities/mine?page=${page}&size=${size}`
    );
  }

  create(dto: CreateActivityDto): Observable<ActivityResponse> {
    return this.http.post<ActivityResponse>(`${this.url}/auth/activities`, dto);
  }

  update(slug: string, dto: UpdateActivityDto): Observable<ActivityResponse> {
    return this.http.put<ActivityResponse>(`${this.url}/auth/activities/${slug}`, dto);
  }

  delete(slug: string): Observable<void> {
    return this.http.delete<void>(`${this.url}/auth/activities/${slug}`);
  }

  join(slug: string): Observable<void> {
    return this.http.post<void>(`${this.url}/auth/activities/${slug}/join`, null);
  }

  leave(slug: string): Observable<void> {
    return this.http.delete<void>(`${this.url}/auth/activities/${slug}/leave`);
  }

  getMyParticipation(slug: string): Observable<string | null> {
    return this.http.get<string>(`${this.url}/auth/activities/${slug}/my-participation`).pipe(
      catchError(() => of(null))
    );
  }

  uploadPhoto(slug: string, file: File): Observable<ActivityResponse> {
    const formData = new FormData();
    formData.append('file', file);
    return this.http.post<ActivityResponse>(`${this.url}/auth/activities/${slug}/photos`, formData);
  }
}
