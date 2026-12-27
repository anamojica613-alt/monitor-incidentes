import { Component, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';

/** Forma de la respuesta de GET /informes/resumen (ResumenRespuesta en el backend). */
interface ResumenRespuesta {
  total: number;
  porEstado: Record<string, number>;
  porPrioridad: Record<string, number>;
  vencidos: number;
}

@Component({
  selector: 'app-resumen',
  imports: [],
  templateUrl: './resumen.html',
  styleUrl: './resumen.css',
})
export class Resumen {
  private readonly http = inject(HttpClient);

  protected readonly resumen = signal<ResumenRespuesta | null>(null);
  protected readonly cargando = signal(true);
  protected readonly error = signal(false);

  constructor() {
    this.http.get<ResumenRespuesta>('/informes/resumen').subscribe({
      next: (datos) => {
        this.resumen.set(datos);
        this.cargando.set(false);
      },
      error: () => {
        this.error.set(true);
        this.cargando.set(false);
      },
    });
  }

  protected entradas(valor: Record<string, number>): [string, number][] {
    return Object.entries(valor);
  }
}
