import { TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { SesionService } from './sesion';

describe('SesionService', () => {
  let servicio: SesionService;
  let httpMock: HttpTestingController;
  let router: Router;

  beforeEach(() => {
    sessionStorage.clear();

    TestBed.configureTestingModule({
      providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting()],
    });

    servicio = TestBed.inject(SesionService);
    httpMock = TestBed.inject(HttpTestingController);
    router = TestBed.inject(Router);
  });

  afterEach(() => {
    httpMock.verify();
    sessionStorage.clear();
  });

  it('no hay sesión cuando no hay token guardado', () => {
    expect(servicio.haySesion()).toBe(false);
    expect(servicio.obtenerToken()).toBeNull();
  });

  it('entrar() llama a POST /auth/login y guarda el token en sessionStorage', () => {
    let tokenRecibido: string | undefined;

    servicio.entrar('ana', 'secreta').subscribe((respuesta) => {
      tokenRecibido = respuesta.token;
    });

    const peticion = httpMock.expectOne('/auth/login');
    expect(peticion.request.method).toBe('POST');
    expect(peticion.request.body).toEqual({ nombreUsuario: 'ana', contrasena: 'secreta' });

    peticion.flush({ token: 'abc123' });

    expect(tokenRecibido).toBe('abc123');
    expect(servicio.obtenerToken()).toBe('abc123');
    expect(servicio.haySesion()).toBe(true);
  });

  it('obtenerRol() y obtenerUsuario() leen las claims del token (sin pedirlas al backend)', () => {
    const token = 'eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJhbmEiLCJyb2wiOiJURUNOSUNPIn0.firmafalsa';
    sessionStorage.setItem('tablero_token', token);

    expect(servicio.obtenerUsuario()).toBe('ana');
    expect(servicio.obtenerRol()).toBe('TECNICO');
    expect(servicio.puedeGestionarIncidentes()).toBe(true);
    expect(servicio.esAdministrador()).toBe(false);
  });

  it('obtenerRol() devuelve null si el token no tiene forma de JWT', () => {
    sessionStorage.setItem('tablero_token', 'abc123');

    expect(servicio.obtenerRol()).toBeNull();
    expect(servicio.puedeGestionarIncidentes()).toBe(false);
  });

  it('salir() borra el token y navega a /login', () => {
    sessionStorage.setItem('tablero_token', 'abc123');
    const navegarSpy = vi.spyOn(router, 'navigateByUrl');

    servicio.salir();

    expect(servicio.obtenerToken()).toBeNull();
    expect(servicio.haySesion()).toBe(false);
    expect(navegarSpy).toHaveBeenCalledWith('/login');
  });
});
