import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { environment } from 'src/environments/environment';
import { NewPlaceDto } from './new-place.dto';
import { map, Observable } from 'rxjs';
import { ReviewResponseDto } from "../../review/data-access/model/review-response.dto";
import { PlaceResponse } from './place-response';
import { NewAddressDto } from "../../address/data-access/model/new-address.dto";
import { PageModel } from "../../shared/data-access/page.model"; // Import PageModel


/**
 * Response from photo upload endpoint
 */
export interface PhotoUploadResponse {
  photoUrl: string;
}

@Injectable({ providedIn: 'root' })
export class PlaceService {

  private url = environment.BASE_URL;

  constructor(private httpClient: HttpClient) {
  }

  getPlacesByPlaceOwner(): Observable<PlaceResponse[]> {
    return this.httpClient.get<PlaceResponse[]>(`${this.url}/private/places`)
  }

  findByAliasName(aliasName: string): Observable<PlaceResponse> {
    return this.httpClient.get<PlaceResponse>(`${this.url}/public/places/by-alias/${aliasName}`);
  }

  /**
   * Search places by query (for parent place selection)
   */
  search(query: string): Observable<PlaceSearchResult[]> {
    return this.httpClient.get<{ results: PlaceSearchResult[], totalHits: number }>(`${this.url}/public/places`, {
      params: { q: query }
    }).pipe(
      map(response => response.results)
    );
  }

  create(record: NewPlaceDto): Observable<NewPlaceDto> {
    return this.httpClient.post<NewPlaceDto>(`${this.url}/auth/places`, record);
  }

  uploadPhoto(data: any) {
    const aliasName = data.aliasName;
    const file = data.file as File | null;

    return this.httpClient.patch<string>(
      `${this.url}/protected/places/${aliasName}/upload-photo`,
      file,
      { responseType: 'text' as 'json' }
    );
  }

  /**
   * Upload photo using multipart form data (proper format for backend)
   */
  uploadPhotoMultipart(aliasName: string, file: File): Observable<PlaceResponse> {
    const formData = new FormData();
    formData.append('file', file);
    return this.httpClient.patch<PlaceResponse>(
      `${this.url}/protected/places/${aliasName}/upload-photo`,
      formData
    );
  }

  removePhoto() {
    return this.httpClient.delete<string>(`${this.url}/auth/places/me/photo`);
  }

  saveReview(aliasName: string, reviewData: any): Observable<void> {
    return this.httpClient.post<void>(`${this.url}/auth/places/${aliasName}/review`, reviewData);
  }

  deleteReview(aliasName: string): Observable<void> {
    return this.httpClient.delete<void>(`${this.url}/auth/places/${aliasName}/review`);
  }

  getReviewForCurrentUser(aliasName: string): Observable<ReviewResponseDto | null> {
    return this.httpClient.get<ReviewResponseDto | null>(`${this.url}/auth/places/${aliasName}/my-review`);
  }

  getReviewsByAliasName(aliasName: string, page: number = 0, size: number = 10, sort: string = 'newest', rating?: number | null): Observable<PageModel<ReviewResponseDto>> {
    let url = `${this.url}/public/places/${aliasName}/reviews?page=${page}&size=${size}&sort=${sort}`;
    if (rating != null) url += `&rating=${rating}`;
    return this.httpClient.get<PageModel<ReviewResponseDto>>(url);
  }

  /**
   * Update place details (name, description, category, characteristics)
   */
  updateDetails(aliasName: string, data: UpdatePlaceDetailsDto): Observable<void> {
    return this.httpClient.patch<void>(`${this.url}/protected/places/${aliasName}/patch-name`, data);
  }

  /**
   * Update place opening hours
   */
  updateOpeningHours(aliasName: string, openingHours: OpeningHourDto[]): Observable<void> {
    return this.httpClient.put<void>(`${this.url}/protected/places/${aliasName}/opening-hours`, openingHours);
  }

  /**
   * Update place address using NewAddressDTO
   */
  updateAddress(aliasName: string, address: NewAddressDto): Observable<PlaceResponse> {
    return this.httpClient.patch<PlaceResponse>(`${this.url}/protected/places/${aliasName}/address`, address);
  }

}

/**
 * DTO for updating place details
 */
export interface UpdatePlaceDetailsDto {
  name?: string;
  description?: string;
  aliasName?: string;
  category?: string;
  addressFormatted?: string;
  isCommercial?: boolean;
  isMobile?: boolean;
  isNature?: boolean;
  isResidence?: boolean;
  isPublicSpace?: boolean;
  categoryId?: number;
}

/**
 * DTO for opening hour
 */
export interface OpeningHourDto {
  dayOfWeek: number;
  openingTime: string;
  closingTime: string;
}

/**
 * Search result for place autocomplete
 */
export interface PlaceSearchResult {
  aliasName: string;
  name: string;
  description?: string;
  address?: string;
  photoUrl?: string;
}
