import {Injectable} from "@angular/core";
import {BehaviorSubject, Observable} from "rxjs";
import {UserAccountResponse} from "../../accounts/data-access/model/user-account-response";

@Injectable({
  providedIn: 'root'
})
export class SharedAccountService {

  private userSubject = new BehaviorSubject<any | null>(null);
  public user$: Observable<any | null> = this.userSubject.asObservable();

  setAccount(account: UserAccountResponse) {
    this.userSubject.next(account);
  }

  clearAccount() {
    this.userSubject.next(null);
  }

  hasRole(role: string): boolean {
    const user = this.userSubject.value;
    if (user && user.roles) {
      return user.roles.includes(role);
    }
    return false;
  }

}
