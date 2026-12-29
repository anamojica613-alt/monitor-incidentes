import { Component, DestroyRef, inject, signal } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { SesionService } from '../../core/sesion';
import { Incidente, EstadoSla, estadoSla, porcentajeSla } from '../../core/incidente';

const TAMANO_PAGINA = 20;

/** Cada cuánto se refresca la barra de SLA sin volver a pedir datos al backend. */
const INTERVALO_RELOJ_MS = 30_000;

@Component({
  selector: 'app-lista',
  imports: [FormsModule, RouterLink],
  templateUrl: './lista.html',
  styleUrl: './lista.css',
})
export class Lista {
  private readonly http = inject(HttpClient);
  protected readonly sesion = inject(SesionService);

  protected readonly incidentes = signal<Incidente[]>([]);
  protected readonly total = signal(0);
  protected readonly pagina = signal(0);
  protected readonly cargando = signal(false);
  protected readonly error = signal(false);

  /** Se actualiza cada INTERVALO_RELOJ_MS solo para que las barras de SLA avancen sin recargar. */
  protected readonly ahora = signal(Date.now());

  protected estado = '';
  protected texto = '';
  protected vencidos = false;

  constructor() {
    this.cargar();

    const idIntervalo = setInterval(() => this.ahora.set(Date.now()), INTERVALO_RELOJ_MS);
    inject(DestroyRef).onDestroy(() => clearInterval(idIntervalo));
  }

  /** Filtrar: siempre vuelve a la primera página. */
  protected buscar(): void {
    this.pagina.set(0);
    this.cargar();
  }

  protected irAPagina(pagina: number): void {
    if (pagina < 0 || pagina >= this.totalPaginas()) {
      return;
    }
    this.pagina.set(pagina);
    this.cargar();
  }

  protected totalPaginas(): number {
    return Math.max(1, Math.ceil(this.total() / TAMANO_PAGINA));
  }

  protected porcentajeSla(incidente: Incidente): number | null {
    return porcentajeSla(incidente, this.ahora());
  }

  protected estadoSla(incidente: Incidente): EstadoSla {
    return estadoSla(incidente, this.ahora());
  }

  protected asignarRapido(incidente: Incidente): void {
    const responsable = window.prompt(`¿A quién se asigna "${incidente.titulo}"?`, incidente.responsable ?? '');
    if (responsable === null) {
      return;
    }
    if (!responsable.trim()) {
      window.alert('El responsable es obligatorio.');
      return;
    }
    this.http
      .put<Incidente>(
        `/incidentes/${incidente.id}/asignar`,
        null,
        { params: new HttpParams().set('responsable', responsable.trim()) },
      )
      .subscribe({
        next: () => this.cargar(),
        error: () => window.alert('No se pudo asignar el incidente. Intenta de nuevo.'),
      });
  }

  protected cerrarRapido(incidente: Incidente): void {
    const solucion = window.prompt(`¿Cómo se resolvió "${incidente.titulo}"?`);
    if (solucion === null) {
      return;
    }
    if (!solucion.trim()) {
      window.alert('Tienes que escribir la solución para poder cerrar el incidente.');
      return;
    }
    this.http
      .put<Incidente>(
        `/incidentes/${incidente.id}/cerrar`,
        null,
        { params: new HttpParams().set('solucion', solucion.trim()) },
      )
      .subscribe({
        next: () => this.cargar(),
        error: () => window.alert('No se pudo cerrar el incidente. Intenta de nuevo.'),
      });
  }

  private cargar(): void {
    this.cargando.set(true);
    this.error.set(false);

    let parametros = new HttpParams()
      .set('pagina', this.pagina())
      .set('tamano', TAMANO_PAGINA)
      .set('q', this.texto)
      .set('vencidos', this.vencidos);

    if (this.estado) {
      parametros = parametros.set('estado', this.estado);
    }

    this.http
      .get<Incidente[]>('/incidentes', { params: parametros, observe: 'response' })
      .subscribe({
        next: (respuesta) => {
          this.incidentes.set(respuesta.body ?? []);
          this.total.set(Number(respuesta.headers.get('X-Total-Count') ?? 0));
          this.cargando.set(false);
          this.ahora.set(Date.now());
        },
        error: () => {
          this.incidentes.set([]);
          this.error.set(true);
          this.cargando.set(false);
        },
      });
  }
}
