import { Component, DestroyRef, inject, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { HttpClient, HttpParams } from '@angular/common/http';
import { DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { SesionService } from '../../core/sesion';
import { Incidente, EstadoSla, estadoSla, porcentajeSla } from '../../core/incidente';

/** Forma de cada elemento de GET /incidentes/{id}/historial (CambioRespuesta del backend). */
interface Cambio {
  accion: 'CREADO' | 'ASIGNADO' | 'CERRADO';
  detalle: string | null;
  fecha: string;
  autor: string;
}

/** Forma de cada elemento de GET /usuarios (UsuarioRespuesta del backend). */
interface Usuario {
  id: number;
  nombreUsuario: string;
  rol: 'ADMINISTRADOR' | 'TECNICO' | 'CONSULTA';
}

/** Cada cuánto se refresca la barra de SLA sin volver a pedir datos al backend. */
const INTERVALO_RELOJ_MS = 30_000;

@Component({
  selector: 'app-detalle-incidente',
  imports: [DatePipe, FormsModule, RouterLink],
  templateUrl: './detalle-incidente.html',
  styleUrl: './detalle-incidente.css',
})
export class DetalleIncidente {
  private readonly http = inject(HttpClient);
  private readonly ruta = inject(ActivatedRoute);
  protected readonly sesion = inject(SesionService);

  private readonly id = Number(this.ruta.snapshot.paramMap.get('id'));

  protected readonly incidente = signal<Incidente | null>(null);
  protected readonly historial = signal<Cambio[]>([]);
  protected readonly cargando = signal(true);
  protected readonly error = signal(false);
  protected readonly ahora = signal(Date.now());

  protected readonly enviando = signal(false);
  protected readonly mensajeAccion = signal<string | null>(null);
  protected readonly usuariosAsignables = signal<Usuario[]>([]);
  protected responsable = '';
  protected solucion = '';

  constructor() {
    this.cargar();

    // Solo quien puede asignar necesita ver la lista; además, un CONSULTA no tiene
    // permiso para GET /usuarios y la llamada le daría 403.
    if (this.sesion.puedeGestionarIncidentes()) {
      this.http.get<Usuario[]>('/usuarios').subscribe({
        next: (usuarios) => this.usuariosAsignables.set(usuarios.filter((u) => u.rol !== 'CONSULTA')),
        error: () => {
          // Si falla, se cae al campo de texto (ver plantilla); no tumba la pantalla.
        },
      });
    }

    const idIntervalo = setInterval(() => this.ahora.set(Date.now()), INTERVALO_RELOJ_MS);
    inject(DestroyRef).onDestroy(() => clearInterval(idIntervalo));
  }

  protected porcentajeSla(): number | null {
    const incidente = this.incidente();
    return incidente ? porcentajeSla(incidente, this.ahora()) : null;
  }

  protected estadoSla(): EstadoSla | null {
    const incidente = this.incidente();
    return incidente ? estadoSla(incidente, this.ahora()) : null;
  }

  protected puedeGestionar(): boolean {
    const incidente = this.incidente();
    return !!incidente && incidente.estado !== 'CERRADO' && this.sesion.puedeGestionarIncidentes();
  }

  /** La solución no se guarda como campo del incidente, sino como el detalle
   * del registro CERRADO en su historial; se busca ahí para mostrarla. */
  protected solucionGuardada(): string | null {
    return this.historial().find((cambio) => cambio.accion === 'CERRADO')?.detalle ?? null;
  }

  protected asignar(): void {
    if (!this.responsable.trim()) {
      this.mensajeAccion.set('El responsable es obligatorio.');
      return;
    }
    this.enviando.set(true);
    this.mensajeAccion.set(null);
    this.http
      .put<Incidente>(`/incidentes/${this.id}/asignar`, null, {
        params: new HttpParams().set('responsable', this.responsable.trim()),
      })
      .subscribe({
        next: (incidente) => {
          this.incidente.set(incidente);
          this.responsable = '';
          this.enviando.set(false);
          this.cargarHistorial();
        },
        error: () => {
          this.enviando.set(false);
          this.mensajeAccion.set('No se pudo asignar el incidente.');
        },
      });
  }

  protected cerrar(): void {
    if (!this.solucion.trim()) {
      this.mensajeAccion.set('Escribe la solución para poder cerrar el incidente.');
      return;
    }
    if (!window.confirm('¿Seguro que quieres cerrar este incidente?')) {
      return;
    }
    this.enviando.set(true);
    this.mensajeAccion.set(null);
    this.http
      .put<Incidente>(`/incidentes/${this.id}/cerrar`, null, {
        params: new HttpParams().set('solucion', this.solucion.trim()),
      })
      .subscribe({
        next: (incidente) => {
          this.incidente.set(incidente);
          this.solucion = '';
          this.enviando.set(false);
          this.cargarHistorial();
        },
        error: () => {
          this.enviando.set(false);
          this.mensajeAccion.set('No se pudo cerrar el incidente.');
        },
      });
  }

  private cargar(): void {
    this.cargando.set(true);
    this.error.set(false);
    this.http.get<Incidente>(`/incidentes/${this.id}`).subscribe({
      next: (incidente) => {
        this.incidente.set(incidente);
        this.cargando.set(false);
        this.cargarHistorial();
      },
      error: () => {
        this.error.set(true);
        this.cargando.set(false);
      },
    });
  }

  private cargarHistorial(): void {
    this.http.get<Cambio[]>(`/incidentes/${this.id}/historial`).subscribe({
      next: (datos) => this.historial.set(datos),
      error: () => {
        // El historial es un extra informativo; si falla, se deja vacío sin tumbar la pantalla.
      },
    });
  }
}
