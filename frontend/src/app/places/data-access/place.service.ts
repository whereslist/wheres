import {HttpClient} from '@angular/common/http';
import {Injectable} from '@angular/core';
import {environment} from 'src/environments/environment';
import {PlaceRequest} from './place-request';
import {Observable} from 'rxjs';
import {PlaceResponse} from './place-response';
import {CategoryResponse} from '../../categories/model/category-response';

@Injectable({providedIn: 'root'})
export class PlaceService {

  private url = environment.BASE_URL;

  constructor(private httpClient: HttpClient) {
  }

  getPlacesByPlaceOwner(): Observable<any> {
    return this.httpClient.get<any>(`${this.url}/private/places`)
  }

  getCategoryByPlaceId(placeId: string): Observable<CategoryResponse> {
    return this.httpClient.get<CategoryResponse>(`${this.url}/auth/places/${placeId}/category`);
  }

  getPhotoUrlByPlaceId(placeId: string): Observable<string> {
    return this.httpClient.get<string>(`${this.url}/public/places/${placeId}/photo-url`, {responseType: 'text' as 'json'});
  }

  findByAliasName(aliasName: string): Observable<any> {
    return this.httpClient.get<any>(`${this.url}/public/places/by-alias/${aliasName}`);
  }

  findById(placeId: string): Observable<PlaceResponse> {
    return this.httpClient.get<PlaceResponse>(`${this.url}/public/places/${placeId}`);
  }

  create(record: PlaceRequest): Observable<PlaceRequest> {
    return this.httpClient.post<PlaceRequest>(`${this.url}/auth/places`, record);
  }

  patchName(data: any): Observable<any> {
    const placeId = data.placeId;
    return this.httpClient.patch<any>(`${this.url}/auth/places/${placeId}/patch-name`, data);
  }

  patchAliasName(data: any): Observable<any> {
    const placeId = data.placeId;
    return this.httpClient.patch<any>(`${this.url}/auth/places/${placeId}/patch-alias`, data);
  }

  patchFilter(data: any): Observable<any> {
    const placeId = data.placeId;
    return this.httpClient.patch<any>(`${this.url}/auth/places/${placeId}/patch-filter`, data);
  }

  patchCategory(data: any): Observable<any> {
    const placeId = data.placeId;
    const categoryId = data.id;
    return this.httpClient.patch<any>(`${this.url}/auth/places/${placeId}/patch-category`, {
      placeId: placeId,
      categoryId: categoryId
    });
  }

  uploadPhoto(placeId: number, file: File | null) {
    const formData = new FormData();
    if (file) {
      formData.append('file', file);
    } else {
      formData.append('file', new Blob(), 'removed');
    }
    return this.httpClient.patch<string>(
      `${this.url}/protected/places/${placeId}/upload-photo`,
      formData,
      {responseType: 'text' as 'json'}
    );
  }

}
