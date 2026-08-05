import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';
import { AuthService } from './auth.service';

/**
 * Agrega el token JWT a las peticiones del portal administrativo y,
 * si el token expiro, regresa al login.
 */
export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const auth = inject(AuthService);
  const router = inject(Router);
  const token = auth.token;

  const peticion = token && req.url.includes('/admin/')
    ? req.clone({ setHeaders: { Authorization: `Bearer ${token}` } })
    : req;

  return next(peticion).pipe(
    catchError(error => {
      if (error.status === 401 && req.url.includes('/admin/')) {
        auth.logout();
        router.navigate(['/admin/login'], { queryParams: { expirada: true } });
      }
      return throwError(() => error);
    })
  );
};
