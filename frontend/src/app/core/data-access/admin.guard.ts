import { inject } from '@angular/core';
import { CanActivateFn } from '@angular/router';
import { map } from 'rxjs';
import { AuthenticationService } from '../../authentication/data-access/authentication.service';
import { NavigationService } from '../../shared/data-access/navigation.service';
import { Role } from '../../account/data-access/model/role';

export const adminGuard: CanActivateFn = () => {
  const authenticationService = inject(AuthenticationService);
  const navigationService = inject(NavigationService);

  return authenticationService.getAuthStatus().pipe(
    map(({ isAuthenticated, user }) => {
      if (isAuthenticated && user && user.roles.includes(Role.ROLE_ADMIN)) {
        return true;
      }
      navigationService.navigate('/feed');
      return false;
    })
  );
};
