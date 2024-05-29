import { inject } from "@angular/core";
import { CanActivateFn } from "@angular/router";
import { map } from "rxjs";
import { AuthService } from "./auth.service";

export const loggedInGuard: CanActivateFn = () => {

    const authService = inject(AuthService)

    return authService.isAuth().pipe(
        map(isAuth => {
            if (!isAuth) {
                localStorage.clear();
                window.location.href = '/login';
                return false;
            }
            return true;
        })
    );
};
