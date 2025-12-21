import {inject, Injectable} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {Observable} from 'rxjs';
import {environment} from "../../../environments/environment";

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
}
