import {inject} from '@angular/core';
import {CanActivateFn} from '@angular/router';
import {AuthService} from './auth.service';
import {Router} from '@angular/router';
import {map, switchMap, of} from 'rxjs';
import {AccountService} from "../../accounts/data-access/account.service";
import {SharedAccountService} from "../../shared/data-access/shared-account.service";

export const authGuard: CanActivateFn = (route, state) => {
  const isLoggedInRequired = route.data?.['isLoggedInRequired'] ?? true;
  const authService = inject(AuthService);
  const accountService = inject(AccountService);
  const sharedAccountService = inject(SharedAccountService);
  const router = inject(Router);

  return authService.isAuth().pipe(
    switchMap(isAuth => {
      if (isAuth) {
        return accountService.getUserAccount().pipe(
          map(user => {
            sharedAccountService.setAccount(user);

            if (!isLoggedInRequired) {
              window.location.href = '/feed';
              return false;
            }

            return true;
          })
        );
      } else {
        sharedAccountService.clearAccount();
        localStorage.clear();

        if (isLoggedInRequired) {
          window.location.href = '/login';
          return of(false);
        }

        return of(true);
      }
    })
  );
};
