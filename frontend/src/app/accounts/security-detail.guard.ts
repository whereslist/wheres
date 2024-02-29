import { inject } from "@angular/core";
import { CanActivateFn, Router } from "@angular/router";
import { map } from "rxjs";
import { AuthService } from "../core/data-access/auth.service";

export const securityDetailGuard: CanActivateFn = () => {

    const authService = inject(AuthService);
    const router = inject(Router);

    return authService.isAccountSecurityDetail().pipe(
        map(isAccountSecurityDetail => {
            if (!isAccountSecurityDetail) {
                router.navigate(['/']);
                return false;
            }
            return true;
        })
    );
};
