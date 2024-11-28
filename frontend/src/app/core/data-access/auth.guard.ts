import {inject} from '@angular/core';
import {CanActivateFn} from '@angular/router';

import {map} from 'rxjs';
import {AuthService} from './auth.service';

export const authGuard: CanActivateFn = (route, state) => {

  return inject(AuthService).isAuth().pipe(
    map(isAuth => {
      if (isAuth) {
        window.location.href = '/feed';
        return false;
      }
      return true;
    })
  );
};
