import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { Observable, tap } from 'rxjs';

/** Lo que devuelve POST /auth/login. */
interface TokenRespuesta {
  token: string;
}

const CLAVE_TOKEN = 'tablero_token';

/**
 * Guarda el token de sesión en sessionStorage (se borra al cerrar la pestaña,
 * a diferencia de localStorage) y ofrece entrar/salir de la sesión.
 */
@Injectable({ providedIn: 'root' })
export class SesionService {
  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);

  entrar(nombreUsuario: string, contrasena: string): Observable<TokenRespuesta> {
    return this.http
      .post<TokenRespuesta>('/auth/login', { nombreUsuario, contrasena })
      .pipe(tap((respuesta) => sessionStorage.setItem(CLAVE_TOKEN, respuesta.token)));
  }

  salir(): void {
    sessionStorage.removeItem(CLAVE_TOKEN);
    this.router.navigateByUrl('/login');
  }

  obtenerToken(): string | null {
    return sessionStorage.getItem(CLAVE_TOKEN);
  }

  haySesion(): boolean {
    return this.obtenerToken() !== null;
  }
}
