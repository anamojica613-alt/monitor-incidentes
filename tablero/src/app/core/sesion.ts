import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { Observable, tap } from 'rxjs';

/** Lo que devuelve POST /auth/login. */
interface TokenRespuesta {
  token: string;
}

export type Rol = 'ADMINISTRADOR' | 'TECNICO' | 'CONSULTA';

/** Las claims que el backend pone en el JWT (ver AuthService.generarToken). */
interface ClaimsToken {
  sub: string;
  rol: Rol;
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

  /** Nombre de usuario de la sesión actual, leído del propio token (sin pedirlo al backend). */
  obtenerUsuario(): string | null {
    return this.leerClaims()?.sub ?? null;
  }

  /** Rol de la sesión actual, leído del propio token (sin pedirlo al backend). */
  obtenerRol(): Rol | null {
    return this.leerClaims()?.rol ?? null;
  }

  /** true si el rol actual puede crear, asignar o cerrar incidentes (según las reglas del backend). */
  puedeGestionarIncidentes(): boolean {
    const rol = this.obtenerRol();
    return rol === 'ADMINISTRADOR' || rol === 'TECNICO';
  }

  /** true si el rol actual puede crear clientes, servidores, aplicaciones o usuarios (solo admin). */
  esAdministrador(): boolean {
    return this.obtenerRol() === 'ADMINISTRADOR';
  }

  // El JWT no se valida aquí (eso lo hace el backend en cada petición); solo se lee
  // su payload para decidir qué botones mostrar. Nunca usar esto como control de acceso real.
  private leerClaims(): ClaimsToken | null {
    const token = this.obtenerToken();
    if (!token) {
      return null;
    }
    const partes = token.split('.');
    if (partes.length !== 3) {
      return null;
    }
    try {
      const payload = partes[1].replace(/-/g, '+').replace(/_/g, '/');
      const json = decodeURIComponent(
        atob(payload)
          .split('')
          .map((c) => '%' + c.charCodeAt(0).toString(16).padStart(2, '0'))
          .join(''),
      );
      return JSON.parse(json) as ClaimsToken;
    } catch {
      return null;
    }
  }
}
