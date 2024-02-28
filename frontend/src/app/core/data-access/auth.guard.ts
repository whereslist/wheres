import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';

import { map } from 'rxjs';
import { AuthService } from './auth.service';

export const authGuard: CanActivateFn = () => {

  const authService = inject(AuthService)

  return authService.isAuth().pipe(
    map(isAuth => {
      if (isAuth) {
        window.location.href = '/';
        return false;
      }
      return true;
    })
  );
};
