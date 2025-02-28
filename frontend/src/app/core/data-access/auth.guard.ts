import {inject} from '@angular/core';
import {CanActivateFn} from '@angular/router';
import {AuthService} from './auth.service';
import {map, switchMap, of} from 'rxjs';
import {AccountService} from "../../accounts/data-access/account.service";
import {SharedAccountService} from "../../shared/data-access/shared-account.service";
import {NavigationService} from "../../shared/data-access/navigation.service";

export const authGuard: CanActivateFn = (route, state) => {
  const isLoggedInRequired = route.data?.['isLoggedInRequired'] ?? false;
  const isPublic = route.data?.['isPublic'] ?? false;
  const authService = inject(AuthService);
  const accountService = inject(AccountService);
  const navigationService = inject(NavigationService);
  const sharedAccountService = inject(SharedAccountService);

  return authService.isAuth().pipe(
    switchMap(isAuth => {
      if (isAuth) {
        return accountService.getUserAccount().pipe(
          map(user => {
            sharedAccountService.setAccount(user);

            if (isLoggedInRequired || isPublic) {
              return true;
            } else {
              navigationService.navigate('/feed');
              return false;
            }
          })
        );
      } else {
        sharedAccountService.clearAccount();
        Object.keys(localStorage).forEach(key => {
          if (key !== 'ws_lang') {
            localStorage.removeItem(key);
          }
        });
        if (isLoggedInRequired) {
          navigationService.navigate('/login');
          return of(false);
        }

        return of(true);
      }
    })
  );
};
