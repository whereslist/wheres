import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from '../services/auth.service';
import { tap } from 'rxjs';

export const authGuard: CanActivateFn = () => {

  const router = inject(Router);
  const authService = inject(AuthService)

  return authService.isAuthenticated().pipe(
    tap(isValid => {
      if (!isValid) {
        console.log("Nao deu");
        router.navigate(['/login']);
      }
    })
  );
};
