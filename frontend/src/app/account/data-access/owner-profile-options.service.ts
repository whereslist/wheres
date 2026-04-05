import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';

export interface OwnerProfileOption {
    aliasName: string;
    name: string;
    photoUrl: string | null;
    type: 'PERSON' | 'PLACE' | 'EVENT' | 'COMMUNITY' | 'SERVICE_PROVIDER';
}

export interface OwnerProfileOptionsResponse {
    person: OwnerProfileOption | null;
    places: OwnerProfileOption[];
    events: OwnerProfileOption[];
    communities: OwnerProfileOption[];
    serviceProviders: OwnerProfileOption[];
}

@Injectable({ providedIn: 'root' })
export class OwnerProfileOptionsService {
    private readonly http = inject(HttpClient);
    private readonly url = environment.BASE_URL;

    getMyOwnerOptions(): Observable<OwnerProfileOptionsResponse> {
        return this.http.get<OwnerProfileOptionsResponse>(`${this.url}/auth/accounts/me/owner-options`);
    }
}
