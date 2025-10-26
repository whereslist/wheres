// src/app/features/profile/guards/profile-redirect.guard.ts
import {inject} from '@angular/core';
import {CanActivateFn, Router} from '@angular/router';
import {map, take} from 'rxjs/operators';
import {SharedAccountService} from '../../account/data-access/shared-account.service';

export const profileRedirectGuard: CanActivateFn = (route, state) => {
  const sharedAccountService = inject(SharedAccountService);
  const router = inject(Router);

  return sharedAccountService.user$.pipe(
    take(1),
    map(user => {
      if (user) {
        const aliasName = user.user.aliasName;
        return router.parseUrl(`/${aliasName}`);
      } else {
        return router.parseUrl('/login');
      }
    })
  );
};
