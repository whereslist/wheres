import {inject} from '@angular/core';
import {CanActivateFn} from '@angular/router';
import {map} from 'rxjs';
import {SharedAccountService} from "../../account/data-access/shared-account.service";
import {NavigationService} from "../../shared/data-access/navigation.service";
import {AuthenticationService} from "../../authentication/data-access/authentication.service";

export const authGuard: CanActivateFn = (route, state) => {
  const isLoggedInRequired = route.data?.['isLoggedInRequired'] ?? false;
  const isPublic = route.data?.['isPublic'] ?? false;
  const authenticationService = inject(AuthenticationService);
  const navigationService = inject(NavigationService);
  const sharedAccountService = inject(SharedAccountService);

  return authenticationService.getAuthStatus().pipe(
    map(({isAuthenticated, user}) => {
      if (isAuthenticated && user) {
        sharedAccountService.setAccount({isAuthenticated, user});

        if (isLoggedInRequired || isPublic) {
          return true;
        } else {
          navigationService.navigate('/feed');
          return false;
        }
      } else {
        sharedAccountService.clearAccount();
        Object.keys(localStorage).forEach(key => {
          if (key !== 'ws_lang') {
            localStorage.removeItem(key);
          }
        });
        if (isLoggedInRequired) {
          navigationService.navigate('/login');
          return false;
        }
        return true;
      }
    })
  );
};
