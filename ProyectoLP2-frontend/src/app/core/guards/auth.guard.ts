import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { catchError, map, of, tap } from 'rxjs';
import { AuthService } from '../services/auth.service';

export const authGuard: CanActivateFn = () => {
  const auth = inject(AuthService); const router = inject(Router);
  if (auth.usuario()) return true;
  return auth.me().pipe(tap(u => auth.guardar(u)), map(() => true),
    catchError(() => of(router.createUrlTree(['/login']))));
};

export const adminGuard: CanActivateFn = () => {
  const auth = inject(AuthService); const router = inject(Router);
  const validar = () => auth.usuario()?.rolId === 1 ? true : router.createUrlTree(['/']);
  if (auth.usuario()) return validar();
  return auth.me().pipe(tap(u => auth.guardar(u)), map(validar),
    catchError(() => of(router.createUrlTree(['/login']))));
};
