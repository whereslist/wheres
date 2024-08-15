import { Injectable } from "@angular/core";
import { BehaviorSubject } from "rxjs";
import { AccountResponse } from "src/app/accounts/data-access/model/account-response";

@Injectable({
    providedIn: 'root'
})
export class SharedAccountService {
    private accountSubject = new BehaviorSubject<AccountResponse | null>(null);
    account$ = this.accountSubject.asObservable();

    setAccount(account: AccountResponse) {
        this.accountSubject.next(account);
    }

    clearAccount() {
        this.accountSubject.next(null);
    }
}
