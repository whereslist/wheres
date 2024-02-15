import { HttpClient } from "@angular/common/http";
import { Router } from "@angular/router";
import { Account } from "./account";
import { Observable } from "rxjs";
import { environment } from "src/environments/environment";
import { Injectable } from "@angular/core";

@Injectable({ providedIn: 'root' })
export class AccountService {
  private url = environment.BASE_URL;

  constructor(private router: Router, private httpClient: HttpClient) { }

  create(record: Account): Observable<Account> {
    return this.httpClient.post<Account>(`${this.url}/public/accounts`, record)
  }
}