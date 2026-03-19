import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from 'src/environments/environment';
import { NeighborhoodAlertDto, CreateNeighborhoodAlertDto, UpdateNeighborhoodAlertDto, VoteType } from './model/neighborhood-alert.model';

@Injectable({ providedIn: 'root' })
export class NeighborhoodAlertService {

  private readonly url = environment.BASE_URL;
  private readonly http = inject(HttpClient);

  create(dto: CreateNeighborhoodAlertDto): Observable<NeighborhoodAlertDto> {
    return this.http.post<NeighborhoodAlertDto>(`${this.url}/auth/alerts`, dto);
  }

  getNearby(lat: number, lon: number, radiusKm?: number): Observable<NeighborhoodAlertDto[]> {
    let params = new HttpParams().set('lat', lat).set('lon', lon);
    if (radiusKm != null) params = params.set('radiusKm', radiusKm);
    return this.http.get<NeighborhoodAlertDto[]>(`${this.url}/public/alerts/nearby`, { params });
  }

  getBySlug(slug: string): Observable<NeighborhoodAlertDto> {
    return this.http.get<NeighborhoodAlertDto>(`${this.url}/public/alerts/${slug}`);
  }

  vote(slug: string, voteType: VoteType): Observable<void> {
    return this.http.post<void>(`${this.url}/auth/alerts/${slug}/vote`, null, {
      params: new HttpParams().set('voteType', voteType)
    });
  }

  getMine(): Observable<NeighborhoodAlertDto[]> {
    return this.http.get<NeighborhoodAlertDto[]>(`${this.url}/auth/alerts/mine`);
  }

  update(slug: string, dto: UpdateNeighborhoodAlertDto): Observable<NeighborhoodAlertDto> {
    return this.http.patch<NeighborhoodAlertDto>(`${this.url}/auth/alerts/${slug}`, dto);
  }

  uploadPhoto(slug: string, file: File): Observable<{ photoUrl: string }> {
    const form = new FormData();
    form.append('file', file);
    return this.http.post<{ photoUrl: string }>(`${this.url}/auth/alerts/${slug}/photo`, form);
  }

  delete(slug: string): Observable<void> {
    return this.http.delete<void>(`${this.url}/auth/alerts/${slug}`);
  }
}
