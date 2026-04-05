import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';

export interface OwnerLinkableEntityOption {
    slug: string;
    name: string;
    photoUrl: string | null;
    type: 'SERVICE' | 'PRODUCT' | 'ANNOUNCEMENT' | 'ACTIVITY';
}

export interface OwnerLinkableEntitiesResponse {
    services: OwnerLinkableEntityOption[];
    products: OwnerLinkableEntityOption[];
    announcements: OwnerLinkableEntityOption[];
    activities: OwnerLinkableEntityOption[];
}

@Injectable({ providedIn: 'root' })
export class OwnerLinkableEntitiesService {
    private readonly http = inject(HttpClient);
    private readonly url = environment.BASE_URL;

    getMyLinkableEntities(size = 200): Observable<OwnerLinkableEntitiesResponse> {
        return this.http.get<OwnerLinkableEntitiesResponse>(`${this.url}/auth/accounts/me/linkable-entities`, {
            params: { size }
        });
    }
}
