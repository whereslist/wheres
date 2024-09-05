import { CanActivateFn } from '@angular/router';

export const queryGuard: CanActivateFn = (route, state) => {
  return true;
};
