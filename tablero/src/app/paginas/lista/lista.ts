import { Component, DestroyRef, inject, signal } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { FormsModule } from '@angular/forms';

/** Forma de cada elemento de GET /incidentes (entidad Incidente del backend). */
interface Incidente {
  id: number;
  titulo: string;
  servidor: string;
  servidorId: number | null;
  aplicacionId: number | null;
  responsable: string | null;
  prioridad: 'BAJA' | 'MEDIA' | 'ALTA';
  estado: 'ABIERTO' | 'ASIGNADO' | 'CERRADO';
  fechaCreacion: string;
  fechaCierre: string | null;
  fechaLimite: string | null;
  vencido: boolean;
}

const TAMANO_PAGINA = 20;

/** Cada cuánto se refresca la barra de SLA sin volver a pedir datos al backend. */
const INTERVALO_RELOJ_MS = 30_000;

@Component({
  selector: 'app-lista',
  imports: [FormsModule],
  templateUrl: './lista.html',
  styleUrl: './lista.css',
})
export class Lista {
  private readonly http = inject(HttpClient);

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

  /** Porcentaje del plazo (SLA) ya consumido, entre 0 y 100. null si no aplica (sin fechaLimite). */
  protected porcentajeSla(incidente: Incidente): number | null {
    if (!incidente.fechaLimite) {
      return null;
    }
    const creacion = new Date(incidente.fechaCreacion).getTime();
    const limite = new Date(incidente.fechaLimite).getTime();
    const referencia =
      incidente.estado === 'CERRADO' && incidente.fechaCierre
        ? new Date(incidente.fechaCierre).getTime()
        : this.ahora();

    if (limite <= creacion) {
      return 100;
    }
    const porcentaje = ((referencia - creacion) / (limite - creacion)) * 100;
    return Math.min(100, Math.max(0, porcentaje));
  }

  /** Clase CSS para colorear la barra/alerta según qué tan cerca está de vencerse. */
  protected estadoSla(incidente: Incidente): 'cerrado' | 'ok' | 'alerta' | 'vencido' {
    if (incidente.estado === 'CERRADO') {
      return 'cerrado';
    }
    if (incidente.vencido) {
      return 'vencido';
    }
    const porcentaje = this.porcentajeSla(incidente);
    if (porcentaje === null) {
      return 'ok';
    }
    return porcentaje >= 75 ? 'alerta' : 'ok';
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
