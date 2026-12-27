import { TestBed } from '@angular/core/testing';
import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideRouter, Router } from '@angular/router';
import { authInterceptor } from './auth-interceptor';

describe('authInterceptor', () => {
  let http: HttpClient;
  let httpMock: HttpTestingController;
  let router: Router;

  beforeEach(() => {
    sessionStorage.clear();

    TestBed.configureTestingModule({
      providers: [
        provideRouter([]),
        provideHttpClient(withInterceptors([authInterceptor])),
        provideHttpClientTesting(),
      ],
    });

    http = TestBed.inject(HttpClient);
    httpMock = TestBed.inject(HttpTestingController);
    router = TestBed.inject(Router);
  });

  afterEach(() => {
    httpMock.verify();
    sessionStorage.clear();
  });

  it('agrega el encabezado Authorization cuando hay un token guardado', () => {
    sessionStorage.setItem('tablero_token', 'abc123');

    http.get('/incidentes').subscribe();

    const peticion = httpMock.expectOne('/incidentes');
    expect(peticion.request.headers.get('Authorization')).toBe('Bearer abc123');
    peticion.flush([]);
  });

  it('no agrega el encabezado cuando no hay sesión', () => {
    http.get('/incidentes').subscribe();

    const peticion = httpMock.expectOne('/incidentes');
    expect(peticion.request.headers.has('Authorization')).toBe(false);
    peticion.flush([]);
  });

  it('ante un 401 borra el token y navega a /login', () => {
    sessionStorage.setItem('tablero_token', 'expirado');
    const navegarSpy = vi.spyOn(router, 'navigateByUrl');

    http.get('/incidentes').subscribe({ error: () => {} });

    const peticion = httpMock.expectOne('/incidentes');
    peticion.flush('No autorizado', { status: 401, statusText: 'Unauthorized' });

    expect(sessionStorage.getItem('tablero_token')).toBeNull();
    expect(navegarSpy).toHaveBeenCalledWith('/login');
  });
});
