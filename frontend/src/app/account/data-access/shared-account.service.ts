import {computed, Injectable} from "@angular/core";
import {BehaviorSubject, Observable} from "rxjs";
import {AuthenticationStatusDto} from "../../authentication/data-access/model/authentication-status-dto";
import {toSignal} from "@angular/core/rxjs-interop";

@Injectable({
  providedIn: 'root'
})
export class SharedAccountService {

  private userSubject = new BehaviorSubject<AuthenticationStatusDto | null>(null);
  public user$: Observable<AuthenticationStatusDto | null> = this.userSubject.asObservable();

  public readonly currentUser = toSignal(this.user$);
  public readonly isLoggedIn = computed(() => !!this.currentUser());

  setAccount(account: AuthenticationStatusDto) {
    this.userSubject.next(account);
  }

  clearAccount() {
    this.userSubject.next(null);
  }
}
