import {HttpClient} from '@angular/common/http';
import {Injectable} from '@angular/core';
import {environment} from 'src/environments/environment';
import {NewPlaceDto} from './new-place.dto';
import {Observable} from 'rxjs';
import {CategoryResponse} from '../../category/model/category-response';

@Injectable({providedIn: 'root'})
export class PlaceService {

  private url = environment.BASE_URL;

  constructor(private httpClient: HttpClient) {
  }

  getPlacesByPlaceOwner(): Observable<any> {
    return this.httpClient.get<any>(`${this.url}/private/places`)
  }

  getCategoryByPlace(aliasName: string): Observable<CategoryResponse> {
    return this.httpClient.get<CategoryResponse>(`${this.url}/protected/places/${aliasName}/category`);
  }

  getPhotoUrlByPlace(aliasName: string): Observable<string> {
    return this.httpClient.get<string>(`${this.url}/protected/places/${aliasName}/photo-url`, {responseType: 'text' as 'json'});
  }

  findByAliasName(aliasName: string): Observable<any> {
    return this.httpClient.get<any>(`${this.url}/public/places/by-alias/${aliasName}`);
  }

  create(record: NewPlaceDto): Observable<NewPlaceDto> {
    return this.httpClient.post<NewPlaceDto>(`${this.url}/auth/places`, record);
  }

  patchName(data: any): Observable<any> {
    const aliasName = data.aliasName;
    return this.httpClient.patch<any>(`${this.url}/protected/places/${aliasName}/patch-name`, data);
  }

  patchDescription(data: any): Observable<any> {
    const aliasName = data.aliasName;
    return this.httpClient.patch<any>(`${this.url}/protected/places/${aliasName}/patch-description`, data);
  }

  patchAliasName(data: any): Observable<any> {
    const aliasName = data.aliasNameCurrent;
    return this.httpClient.patch<any>(`${this.url}/protected/places/${aliasName}/patch-alias`, data);
  }

  patchFilter(data: any): Observable<any> {
    const aliasName = data.aliasName;
    return this.httpClient.patch<any>(`${this.url}/protected/places/${aliasName}/patch-filter`, data);
  }

  patchCategory(data: any): Observable<any> {
    const aliasName = data.aliasName;
    const categoryId = data.id;
    return this.httpClient.patch<any>(`${this.url}/protected/places/${aliasName}/patch-category`, {
      aliasName: aliasName,
      categoryId: categoryId
    });
  }

  uploadPhoto(data: any) {
    const aliasName = data.aliasName;
    const file = data.file as File | null;

    return this.httpClient.patch<string>(
      `${this.url}/protected/places/${aliasName}/upload-photo`,
      file,
      {responseType: 'text' as 'json'}
    );
  }

  removePhoto() {
    return this.httpClient.delete<string>(`${this.url}/auth/places/me/photo`);
  }

}
