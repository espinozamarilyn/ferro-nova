
import {
    ActivatedRouteSnapshot,
    CanActivateFn,
    RouterStateSnapshot,
    UrlTree
} from '@angular/router';

import {
    AuthGuardData,
    createAuthGuard
} from 'keycloak-angular';

const isAuthenticated = async (
    _route: ActivatedRouteSnapshot,
    state: RouterStateSnapshot,
    authData: AuthGuardData
): Promise<boolean | UrlTree> => {

    if (authData.authenticated) {
        return true;
    }

    void authData.keycloak.login({
        redirectUri: window.location.origin + state.url,
        prompt: 'login'
    });

    return false;
};

export const authGuard =
    createAuthGuard<CanActivateFn>(isAuthenticated);
