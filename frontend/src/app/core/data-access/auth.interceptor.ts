import {inject} from '@angular/core';
import {catchError} from 'rxjs';
import {throwError} from 'rxjs';
import {HttpInterceptorFn} from "@angular/common/http";
import {SharedAccountService} from "../../account/data-access/shared-account.service";
import {NavigationService} from "../../shared/data-access/navigation.service";

export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const sharedAccountService = inject(SharedAccountService);
  const navigationService = inject(NavigationService);

  return next(req).pipe(
    catchError((error) => {
      if ((error.status === 403 && !sharedAccountService.user$) || error.status === 401) {
        sharedAccountService.clearAccount();
        navigationService.navigate('/login');
      }
      return throwError(() => error);
    })
  );
};
