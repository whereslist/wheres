import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from 'src/environments/environment';
import { MapItemDto, MapTimeFilter } from './model/map-item.dto';

@Injectable({ providedIn: 'root' })
export class MapService {

  private readonly url = environment.BASE_URL;
  private readonly http = inject(HttpClient);

  getLiveItems(swLat: number, swLon: number, neLat: number, neLon: number, timeFilter: MapTimeFilter = 'NOW'): Observable<MapItemDto[]> {
    const params = new HttpParams()
      .set('swLat', swLat.toString())
      .set('swLon', swLon.toString())
      .set('neLat', neLat.toString())
      .set('neLon', neLon.toString())
      .set('timeFilter', timeFilter);
    return this.http.get<MapItemDto[]>(`${this.url}/auth/map/live`, { params });
  }
}
