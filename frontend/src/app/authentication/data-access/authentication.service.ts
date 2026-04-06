import { HttpClient } from "@angular/common/http";
import { environment } from "../../../environments/environment";
import { inject, Injectable } from "@angular/core";
import { AuthenticationStatusDto } from "./model/authentication-status-dto";
import { LoginRequestDto } from "./model/login-request.dto";
import { Observable, tap, shareReplay } from "rxjs";

@Injectable({ providedIn: 'root' })
export class AuthenticationService {

  private static readonly AUTH_STATUS_TTL_MS = 30_000;

  private readonly url = environment.BASE_URL;
  private readonly http: HttpClient = inject(HttpClient);
  private authStatusCache$: Observable<AuthenticationStatusDto> | null = null;
  private authStatusCachedAt = 0;

  private isAuthStatusCacheValid(): boolean {
    return !!this.authStatusCache$ && (Date.now() - this.authStatusCachedAt) < AuthenticationService.AUTH_STATUS_TTL_MS;
  }

  private invalidateAuthStatusCache(): void {
    this.authStatusCache$ = null;
    this.authStatusCachedAt = 0;
  }

  getAuthStatus() {
    if (this.isAuthStatusCacheValid()) {
      return this.authStatusCache$ as Observable<AuthenticationStatusDto>;
    }

    const request$ = this.http.get<AuthenticationStatusDto>(`${this.url}/public/status`).pipe(
      tap(() => {
        this.authStatusCachedAt = Date.now();
      }),
      shareReplay({ bufferSize: 1, refCount: false })
    );

    this.authStatusCache$ = request$;
    return request$;
  }

  login(dto: LoginRequestDto) {
    this.invalidateAuthStatusCache();
    return this.http.post<void>(`${this.url}/public/login`, dto);
  }

  logout() {
    this.invalidateAuthStatusCache();
    return this.http.post<void>(`${this.url}/auth/logout`, {}).pipe(
      tap(() => this.invalidateAuthStatusCache())
    );
  }

}
