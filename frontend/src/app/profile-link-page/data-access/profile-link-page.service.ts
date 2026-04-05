import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import {
    ProfileLinkPageDto,
    UpsertProfileLinkPageRequestDto
} from './model/profile-link-page.model';

@Injectable({
    providedIn: 'root'
})
export class ProfileLinkPageService {

    private readonly url = environment.BASE_URL;
    private readonly http = inject(HttpClient);

    getPublic(aliasName: string): Observable<ProfileLinkPageDto> {
        return this.http.get<ProfileLinkPageDto>(`${this.url}/public/profiles/${aliasName}/me`);
    }

    getEditable(aliasName: string): Observable<ProfileLinkPageDto> {
        return this.http.get<ProfileLinkPageDto>(`${this.url}/auth/profiles/${aliasName}/link-page`);
    }

    upsert(aliasName: string, dto: UpsertProfileLinkPageRequestDto): Observable<ProfileLinkPageDto> {
        return this.http.patch<ProfileLinkPageDto>(`${this.url}/auth/profiles/${aliasName}/link-page`, dto);
    }
}
