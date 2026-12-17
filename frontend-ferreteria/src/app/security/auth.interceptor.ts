
import { inject } from '@angular/core';

import {
    HttpInterceptorFn
} from '@angular/common/http';

import { AuthService } from './auth.service';

import { environment } from '../environments/environments';

export const authInterceptor: HttpInterceptorFn = (request, next) => {

    const authService = inject(AuthService);

    const token = authService.accessToken;

    const isApiRequest = request.url.startsWith(
        environment.urlBase
    );

    const isPublicRequest =
        request.url.includes('/api/auth/login') ||
        request.url.includes('/api/auth/setup');

    if (!token || !isApiRequest || isPublicRequest) {

        return next(request);

    }

    const authenticatedRequest = request.clone({

        setHeaders: {

            Authorization: `Bearer ${token}`

        }

    });

    return next(authenticatedRequest);

};
