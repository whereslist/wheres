import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable, signal } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from 'src/environments/environment';
import { PageModel } from '../../shared/data-access/page.model';
import { FeedItemDto, NeighborhoodSectionsDto, DiscoveryFeedDto } from './model/feed-item.dto';

export type FeedTab = 'following' | 'neighborhood' | 'discover';

@Injectable({ providedIn: 'root' })
export class FeedService {

  private readonly url = environment.BASE_URL;
  private readonly http = inject(HttpClient);

  /** Active feed tab — shared across components */
  readonly activeTab = signal<FeedTab>('following');

  getFeed(page: number, size: number): Observable<PageModel<FeedItemDto>> {
    return this.http.get<PageModel<FeedItemDto>>(
      `${this.url}/auth/feed?page=${page}&size=${size}`
    );
  }

  getNeighborhoodFeed(
    lat: number, lon: number,
    page: number, size: number,
    radiusKm?: number, maxAgeDays?: number
  ): Observable<PageModel<FeedItemDto>> {
    let params = new HttpParams()
      .set('lat', lat.toString())
      .set('lon', lon.toString())
      .set('page', page.toString())
      .set('size', size.toString());
    if (radiusKm) params = params.set('radiusKm', radiusKm.toString());
    if (maxAgeDays) params = params.set('maxAgeDays', maxAgeDays.toString());
    return this.http.get<PageModel<FeedItemDto>>(
      `${this.url}/auth/feed/neighborhood`, { params }
    );
  }

  getNeighborhoodSections(
    lat: number, lon: number,
    radiusKm?: number, maxAgeDays?: number
  ): Observable<NeighborhoodSectionsDto> {
    let params = new HttpParams()
      .set('lat', lat.toString())
      .set('lon', lon.toString());
    if (radiusKm) params = params.set('radiusKm', radiusKm.toString());
    if (maxAgeDays) params = params.set('maxAgeDays', maxAgeDays.toString());
    return this.http.get<NeighborhoodSectionsDto>(
      `${this.url}/auth/feed/neighborhood/sections`, { params }
    );
  }

  getDiscoveryFeed(
    lat: number, lon: number,
    radiusKm?: number
  ): Observable<DiscoveryFeedDto> {
    let params = new HttpParams()
      .set('lat', lat.toString())
      .set('lon', lon.toString());
    if (radiusKm) params = params.set('radiusKm', radiusKm.toString());
    return this.http.get<DiscoveryFeedDto>(
      `${this.url}/auth/feed/discover`, { params }
    );
  }

  getCommunityFeed(aliasName: string, page: number, size: number): Observable<PageModel<FeedItemDto>> {
    const params = new HttpParams().set('page', page.toString()).set('size', size.toString());
    return this.http.get<PageModel<FeedItemDto>>(
      `${this.url}/public/communities/${aliasName}/feed`, { params }
    );
  }
}
