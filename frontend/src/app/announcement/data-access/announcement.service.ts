import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from 'src/environments/environment';
import { PageModel } from '../../shared/data-access/page.model';
import { AnnouncementResponse, AnnouncementStatus, AnnouncementSummary, CreateAnnouncementDto, UpdateAnnouncementDto } from './model/announcement.model';

@Injectable({ providedIn: 'root' })
export class AnnouncementService {

    private readonly url = environment.BASE_URL;
    private readonly http = inject(HttpClient);

    getBySlug(slug: string): Observable<AnnouncementResponse> {
        return this.http.get<AnnouncementResponse>(`${this.url}/public/announcements/${slug}`);
    }

    getByOwner(ownerAlias: string, page: number, size: number): Observable<PageModel<AnnouncementSummary>> {
        return this.http.get<PageModel<AnnouncementSummary>>(
            `${this.url}/public/announcements?ownerAlias=${ownerAlias}&page=${page}&size=${size}`
        );
    }

    getMyAnnouncements(page: number, size: number): Observable<PageModel<AnnouncementResponse>> {
        return this.http.get<PageModel<AnnouncementResponse>>(
            `${this.url}/auth/announcements/mine?page=${page}&size=${size}`
        );
    }

    search(query: string, page: number, size: number): Observable<PageModel<AnnouncementSummary>> {
        const q = query ? `&q=${encodeURIComponent(query)}` : '';
        return this.http.get<PageModel<AnnouncementSummary>>(
            `${this.url}/public/announcements?page=${page}&size=${size}${q}`
        );
    }

    create(dto: CreateAnnouncementDto): Observable<AnnouncementResponse> {
        return this.http.post<AnnouncementResponse>(`${this.url}/auth/announcements`, dto);
    }

    update(slug: string, dto: UpdateAnnouncementDto): Observable<AnnouncementResponse> {
        return this.http.put<AnnouncementResponse>(`${this.url}/auth/announcements/${slug}`, dto);
    }

    delete(slug: string): Observable<void> {
        return this.http.delete<void>(`${this.url}/auth/announcements/${slug}`);
    }

    changeStatus(slug: string, status: AnnouncementStatus): Observable<AnnouncementResponse> {
        return this.http.patch<AnnouncementResponse>(`${this.url}/auth/announcements/${slug}/status`, { status });
    }

    uploadPhoto(slug: string, file: File): Observable<AnnouncementResponse> {
        const formData = new FormData();
        formData.append('file', file);
        return this.http.post<AnnouncementResponse>(`${this.url}/auth/announcements/${slug}/photos`, formData);
    }

    reorderPhotos(slug: string, order: number[]): Observable<AnnouncementResponse> {
        return this.http.patch<AnnouncementResponse>(`${this.url}/auth/announcements/${slug}/photos/reorder`, { order });
    }

    removePhotoByIndex(slug: string, index: number): Observable<AnnouncementResponse> {
        return this.http.delete<AnnouncementResponse>(`${this.url}/auth/announcements/${slug}/photos/${index}`);
    }

    incrementView(slug: string): Observable<void> {
        return this.http.post<void>(`${this.url}/public/announcements/${slug}/view`, null);
    }
}
