import {HttpClient} from "@angular/common/http";
import {environment} from "../../../environments/environment";
import {inject, Injectable} from "@angular/core";
import {AuthenticationStatusDto} from "./model/authentication-status-dto";
import {LoginRequestDto} from "./model/login-request.dto";

@Injectable({providedIn: 'root'})
export class AuthenticationService {

  private readonly url = environment.BASE_URL;
  private readonly http: HttpClient = inject(HttpClient);

  getAuthStatus() {
    return this.http.get<AuthenticationStatusDto>(`${this.url}/public/status`);
  }

  login(dto: LoginRequestDto) {
    return this.http.post<void>(`${this.url}/public/login`, dto);
  }

  logout() {
    return this.http.post<void>(`${this.url}/auth/logout`, {});
  }

}
