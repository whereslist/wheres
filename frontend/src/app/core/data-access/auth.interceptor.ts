import {inject} from '@angular/core';
import {catchError} from 'rxjs';
import {throwError} from 'rxjs';
import {HttpInterceptorFn} from "@angular/common/http";
import {SharedAccountService} from "../../shared/data-access/shared-account.service";
import {NavigationService} from "../../shared/data-access/navigation.service";

export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const sharedAccountService = inject(SharedAccountService);
  const navigationService = inject(NavigationService);

  return next(req).pipe(
    catchError((error) => {
      if ((error.status === 401 || error.status === 403) && !sharedAccountService.user$) {
        sharedAccountService.clearAccount();
        navigationService.navigate('/login');
      }
      return throwError(() => error);
    })
  );
};
