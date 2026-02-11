import { inject, Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { FavoriteListDTO } from './model/favorite-list.dto';

@Injectable({ providedIn: 'root' })
export class FavoriteService {
    private url = environment.BASE_URL;
    private http = inject(HttpClient);

    favorite(targetType: string, targetId: string): Observable<any> {
        return this.http.post<any>(`${this.url}/public/favorites/${targetType}/${targetId}`, {});
    }

    unfavorite(targetType: string, targetId: string): Observable<void> {
        return this.http.delete<void>(`${this.url}/public/favorites/${targetType}/${targetId}`);
    }

    myFavorites(page: number = 0, size: number = 20): Observable<FavoriteListDTO[]> {
        const params = new HttpParams().set('page', String(page)).set('size', String(size));
        return this.http.get<FavoriteListDTO[]>(`${this.url}/public/favorites/me`, { params });
    }
}
