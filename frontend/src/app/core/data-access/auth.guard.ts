import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';

import { tap } from 'rxjs';
import { AuthService } from './auth.service';

export const authGuard: CanActivateFn = () => {

  const router = inject(Router);
  const authService = inject(AuthService)

  return authService.isAuthenticated().pipe(
    tap(isValid => {
      if (!isValid) {
        console.log("Log.auth-guard --- Não autenticado");
        router.navigate(['/login']);
      }
    })
  );
};
