import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { SesionService } from './sesion';

/** Equivalente a un [Authorize] de .NET, aunque la seguridad real vive en la API. */
export const authGuard: CanActivateFn = () => {
  const sesion = inject(SesionService);
  const router = inject(Router);

  if (sesion.haySesion()) {
    return true;
  }

  router.navigateByUrl('/login');
  return false;
};
