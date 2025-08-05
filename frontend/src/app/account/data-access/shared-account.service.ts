import {Injectable} from "@angular/core";
import {BehaviorSubject, Observable} from "rxjs";
import {AuthenticationStatusDto} from "../../authentication/data-access/model/authentication-status-dto";

@Injectable({
  providedIn: 'root'
})
export class SharedAccountService {

  private userSubject = new BehaviorSubject<any | null>(null);
  public user$: Observable<AuthenticationStatusDto | null> = this.userSubject.asObservable();

  setAccount(account: AuthenticationStatusDto) {
    this.userSubject.next(account);
  }

  clearAccount() {
    this.userSubject.next(null);
  }

}
