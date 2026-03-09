import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from 'src/environments/environment';
import {
  CreateServiceProviderDto,
  ServiceProviderProfileResponse,
  UpdateServiceProviderDto
} from './model/service-provider.model';
import { ReviewResponseDto } from '../../review/data-access/model/review-response.dto';
import { PageModel } from '../../shared/data-access/page.model';

@Injectable({ providedIn: 'root' })
export class ServiceProviderApiService {

  private readonly url = environment.BASE_URL;
  private readonly http = inject(HttpClient);

  getByAliasName(aliasName: string): Observable<ServiceProviderProfileResponse> {
    return this.http.get<ServiceProviderProfileResponse>(
      `${this.url}/public/service-providers/${aliasName}`
    );
  }

  getMe(): Observable<ServiceProviderProfileResponse | null> {
    return this.http.get<ServiceProviderProfileResponse>(
      `${this.url}/service-providers/me`
    );
  }

  create(dto: CreateServiceProviderDto): Observable<ServiceProviderProfileResponse> {
    return this.http.post<ServiceProviderProfileResponse>(
      `${this.url}/service-providers`, dto
    );
  }

  update(aliasName: string, dto: UpdateServiceProviderDto): Observable<ServiceProviderProfileResponse> {
    return this.http.patch<ServiceProviderProfileResponse>(
      `${this.url}/service-providers/${aliasName}`, dto
    );
  }

  delete(aliasName: string): Observable<void> {
    return this.http.delete<void>(`${this.url}/service-providers/${aliasName}`);
  }
  uploadProfilePhoto(aliasName: string, file: File): Observable<ServiceProviderProfileResponse> {
    const formData = new FormData();
    formData.append('file', file);
    return this.http.post<ServiceProviderProfileResponse>(
      `${this.url}/service-providers/${aliasName}/photo`, formData
    );
  }

  uploadGalleryPhoto(aliasName: string, file: File): Observable<ServiceProviderProfileResponse> {
    const formData = new FormData();
    formData.append('file', file);
    return this.http.post<ServiceProviderProfileResponse>(
      `${this.url}/service-providers/${aliasName}/gallery`, formData
    );
  }

  reorderGallery(aliasName: string, order: number[]): Observable<ServiceProviderProfileResponse> {
    return this.http.patch<ServiceProviderProfileResponse>(
      `${this.url}/service-providers/${aliasName}/gallery/reorder`, { order }
    );
  }

  removeGalleryPhoto(aliasName: string, index: number): Observable<ServiceProviderProfileResponse> {
    return this.http.delete<ServiceProviderProfileResponse>(
      `${this.url}/service-providers/${aliasName}/gallery/${index}`
    );
  }


  getReviews(aliasName: string, page = 0, size = 10): Observable<PageModel<ReviewResponseDto>> {
    return this.http.get<PageModel<ReviewResponseDto>>(
      `${this.url}/public/service-providers/${aliasName}/reviews`,
      { params: { page, size } }
    );
  }

  getMyReview(aliasName: string): Observable<ReviewResponseDto | null> {
    return this.http.get<ReviewResponseDto | null>(
      `${this.url}/auth/service-providers/${aliasName}/review/me`
    );
  }

  saveReview(aliasName: string, reviewData: any): Observable<void> {
    return this.http.post<void>(`${this.url}/auth/service-providers/${aliasName}/review`, reviewData);
  }

  deleteReview(aliasName: string): Observable<void> {
    return this.http.delete<void>(`${this.url}/auth/service-providers/${aliasName}/review`);
  }
}
