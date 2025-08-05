import {inject, Injectable} from '@angular/core';
import {SharedAccountService} from "./shared-account.service";
import {Role} from "./model/role";
import {map, Observable} from "rxjs";

@Injectable({
  providedIn: 'root',
})
export class SharedRoleService {

  private sharedAccountService = inject(SharedAccountService);

  hasRole(role: Role): Observable<boolean> {
    return this.sharedAccountService.user$.pipe(
      map((authenticationStatus) => authenticationStatus ? authenticationStatus.user.roles.includes(role) : false)
    );
  }
}
