import { Component, inject, signal } from '@angular/core';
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

  protected estado = '';
  protected texto = '';
  protected vencidos = false;

  constructor() {
    this.cargar();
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
        },
        error: () => {
          this.incidentes.set([]);
          this.error.set(true);
          this.cargando.set(false);
        },
      });
  }
}
