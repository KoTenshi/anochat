import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { switchMap, tap } from 'rxjs';
import { AuthService } from './auth-service';

export const csrfInterceptor: HttpInterceptorFn = (request, next) => {
  if (
    !request.url.startsWith('/api/') ||
    ['GET', 'HEAD', 'OPTIONS', 'TRACE'].includes(request.method)
  ) {
    return next(request);
  }

  const auth = inject(AuthService);
  const csrfToken$ = auth.getCsrfToken();
  return csrfToken$.pipe(
    switchMap(({ headerName, token }) =>
      next(request.clone({ setHeaders: { [headerName]: token } })),
    ),
    tap({
      error: (error: unknown) => {
        if (error instanceof HttpErrorResponse && (error.status === 401 || error.status === 403)) {
          auth.invalidateCsrfToken(csrfToken$);
        }
      },
    }),
  );
};
