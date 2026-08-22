import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { catchError, throwError } from 'rxjs';

export const apiErrorInterceptor: HttpInterceptorFn = (req, next) => {
  const apiRequest = req.url.startsWith('/api/')
    ? req.clone({ withCredentials: true }) : req;
  return next(apiRequest).pipe(
  catchError((error: HttpErrorResponse) => {
    const message = error.error?.message || 'No fue posible completar la operación';
    return throwError(() => ({ ...error, userMessage: message }));
  })
  );
};
