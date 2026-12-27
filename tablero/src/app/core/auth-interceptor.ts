import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, throwError } from 'rxjs';
import { SesionService } from './sesion';

/**
 * Agrega el token guardado a cada petición saliente y, si el backend
 * responde 401 (token ausente, inválido o ya expirado), cierra la sesión
 * y manda de vuelta a /login.
 *
 * Equivalente a un DelegatingHandler de .NET que se engancha en el HttpClient.
 */
export const authInterceptor: HttpInterceptorFn = (peticion, siguiente) => {
  const sesion = inject(SesionService);
  const token = sesion.obtenerToken();

  const conToken = token
    ? peticion.clone({ setHeaders: { Authorization: `Bearer ${token}` } })
    : peticion;

  return siguiente(conToken).pipe(
    catchError((error: unknown) => {
      if (error instanceof HttpErrorResponse && error.status === 401) {
        sesion.salir();
      }
      return throwError(() => error);
    })
  );
};
