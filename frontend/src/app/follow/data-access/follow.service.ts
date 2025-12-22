import {inject, Injectable} from '@angular/core';
import {HttpClient, HttpParams} from '@angular/common/http';
import {Observable} from 'rxjs';
import {environment} from "../../../environments/environment";
import {FollowingDTO} from "./model/following.dto";

@Injectable({providedIn: 'root'})
export class FollowService {
  private url = environment.BASE_URL;
  private http = inject(HttpClient);

  follow(targetType: string, aliasName: string): Observable<void> {
    return this.http.post<void>(`${this.url}/public/follows/${targetType}/${aliasName}`, {});
  }

  unfollow(targetType: string, aliasName: string): Observable<void> {
    return this.http.delete<void>(`${this.url}/public/follows/${targetType}/${aliasName}`);
  }

  getFollowing(page: number = 0, size: number = 20): Observable<FollowingDTO[]> {
    const params = new HttpParams().set('page', page).set('size', size);
    return this.http.get<FollowingDTO[]>(`${this.url}/private/follows/following`, { params });
  }
}
