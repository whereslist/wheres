import { inject, Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { map, Observable } from 'rxjs';
import { environment } from "../../../environments/environment";
import { FollowingDTO } from "./model/following.dto";

@Injectable({ providedIn: 'root' })
export class FollowService {
  private url = environment.BASE_URL;
  private http = inject(HttpClient);

  follow(targetType: string, aliasName: string): Observable<void> {
    return this.http.post<void>(`${this.url}/public/follows/${targetType}/${aliasName}`, {});
  }

  unfollow(targetType: string, aliasName: string): Observable<void> {
    return this.http.delete<void>(`${this.url}/public/follows/${targetType}/${aliasName}`);
  }

  checkFollowStatus(targetType: string, aliasName: string): Observable<boolean> {
    return this.http.get<{ isFollowing: boolean }>(`${this.url}/private/follows/${targetType}/${aliasName}/status`)
      .pipe(map(response => response.isFollowing));
  }

  /**
   * Check follow status for multiple aliases in a single request (batch).
   * More efficient than calling checkFollowStatus multiple times.
   */
  checkBatchFollowStatus(targetType: string, aliases: string[]): Observable<Record<string, boolean>> {
    const params = new HttpParams().set('aliases', aliases.join(','));
    return this.http.get<Record<string, boolean>>(`${this.url}/private/follows/${targetType}/batch-status`, { params });
  }

  getFollowing(page: number = 0, size: number = 20): Observable<FollowingDTO[]> {
    const params = new HttpParams().set('page', page).set('size', size);
    return this.http.get<FollowingDTO[]>(`${this.url}/private/follows/following`, { params });
  }
}
