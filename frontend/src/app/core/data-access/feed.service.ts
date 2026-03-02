import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from 'src/environments/environment';
import { PageModel } from '../../shared/data-access/page.model';
import { FeedItemDto } from './model/feed-item.dto';

@Injectable({ providedIn: 'root' })
export class FeedService {

  private readonly url = environment.BASE_URL;
  private readonly http = inject(HttpClient);

  getFeed(page: number, size: number): Observable<PageModel<FeedItemDto>> {
    return this.http.get<PageModel<FeedItemDto>>(
      `${this.url}/auth/feed?page=${page}&size=${size}`
    );
  }
}
