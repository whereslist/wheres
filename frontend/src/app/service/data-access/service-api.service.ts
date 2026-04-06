import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from 'src/environments/environment';
import { PageModel } from '../../shared/data-access/page.model';
import { HttpParams } from '@angular/common/http';
import { CreateServiceDto, ServiceResponse, ServiceSummary, UpdateServiceDto } from './model/service.model';
import { ReviewResponseDto } from '../../review/data-access/model/review-response.dto';

@Injectable({ providedIn: 'root' })
export class ServiceApiService {

  private readonly url = environment.BASE_URL;
  private readonly http = inject(HttpClient);

  getBySlug(slug: string): Observable<ServiceResponse> {
    return this.http.get<ServiceResponse>(`${this.url}/public/services/${slug}`);
  }

  getByOwner(ownerAlias: string, page: number, size: number, filters?: any): Observable<PageModel<ServiceSummary>> {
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
    return this.http.get<PageModel<ServiceSummary>>(`${this.url}/public/services`, { params });
  }

  getMyServices(page: number, size: number): Observable<PageModel<ServiceResponse>> {
    return this.http.get<PageModel<ServiceResponse>>(
      `${this.url}/auth/services/mine?page=${page}&size=${size}`
    );
  }

  search(query: string, page: number, size: number): Observable<PageModel<ServiceSummary>> {
    const q = query ? `&q=${encodeURIComponent(query)}` : '';
    return this.http.get<PageModel<ServiceSummary>>(
      `${this.url}/public/services?page=${page}&size=${size}${q}`
    );
  }

  create(dto: CreateServiceDto): Observable<ServiceResponse> {
    return this.http.post<ServiceResponse>(`${this.url}/auth/services`, dto);
  }

  update(slug: string, dto: UpdateServiceDto): Observable<ServiceResponse> {
    return this.http.put<ServiceResponse>(`${this.url}/auth/services/${slug}`, dto);
  }

  delete(slug: string): Observable<void> {
    return this.http.delete<void>(`${this.url}/auth/services/${slug}`);
  }

  changeStatus(slug: string, status: 'ACTIVE' | 'PAUSED'): Observable<ServiceResponse> {
    return this.http.patch<ServiceResponse>(`${this.url}/auth/services/${slug}/status`, { status });
  }

  uploadPhoto(slug: string, file: File): Observable<ServiceResponse> {
    const formData = new FormData();
    formData.append('file', file);
    return this.http.post<ServiceResponse>(`${this.url}/auth/services/${slug}/photos`, formData);
  }

  reorderPhotos(slug: string, order: number[]): Observable<ServiceResponse> {
    return this.http.patch<ServiceResponse>(`${this.url}/auth/services/${slug}/photos/reorder`, { order });
  }

  removePhotoByIndex(slug: string, index: number): Observable<ServiceResponse> {
    return this.http.delete<ServiceResponse>(`${this.url}/auth/services/${slug}/photos/${index}`);
  }

  saveReview(slug: string, reviewData: any): Observable<void> {
    return this.http.post<void>(`${this.url}/auth/services/${slug}/review`, reviewData);
  }

  deleteReview(slug: string): Observable<void> {
    return this.http.delete<void>(`${this.url}/auth/services/${slug}/review`);
  }

  getMyReview(slug: string): Observable<ReviewResponseDto | null> {
    return this.http.get<ReviewResponseDto | null>(`${this.url}/auth/services/${slug}/my-review`);
  }

  getReviews(
    slug: string,
    page: number,
    size: number,
    sort: string = 'newest',
    rating?: number | null,
    priceRange?: string | null
  ): Observable<PageModel<ReviewResponseDto>> {
    let url = `${this.url}/public/services/${slug}/reviews?page=${page}&size=${size}&sort=${sort}`;
    if (rating != null) url += `&rating=${rating}`;
    if (priceRange != null) url += `&priceRange=${priceRange}`;
    return this.http.get<PageModel<ReviewResponseDto>>(url);
  }
}
