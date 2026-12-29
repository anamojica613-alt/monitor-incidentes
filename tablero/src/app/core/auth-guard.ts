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

/**
 * Como authGuard, pero además exige un rol que pueda gestionar incidentes
 * (ADMINISTRADOR o TECNICO). La API vuelve a exigirlo de todos modos; esto
 * solo evita mostrar una pantalla que de todas formas va a fallar.
 */
export const gestionGuard: CanActivateFn = () => {
  const sesion = inject(SesionService);
  const router = inject(Router);

  if (!sesion.haySesion()) {
    router.navigateByUrl('/login');
    return false;
  }

  if (sesion.puedeGestionarIncidentes()) {
    return true;
  }

  router.navigateByUrl('/lista');
  return false;
};
