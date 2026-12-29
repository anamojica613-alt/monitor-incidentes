import { Component, DestroyRef, computed, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { RouterLink } from '@angular/router';
import { EstadoSla, Incidente, estadoSla } from '../../core/incidente';

/** Cada cuánto se refrescan los datos y se recalculan los estados de SLA. */
const INTERVALO_MS = 30_000;

interface Alerta {
  incidente: Incidente;
  estado: Extract<EstadoSla, 'vencido' | 'alerta'>;
}

/**
 * Campanita de notificaciones en la barra superior: muestra cuántos incidentes
 * (no cerrados) están vencidos o por vencer, y una lista desplegable con cada uno.
 * No guarda cuáles ya se vieron: siempre refleja el estado actual, igual que la
 * barra de SLA de la lista y el detalle.
 */
@Component({
  selector: 'app-campanita',
  imports: [RouterLink],
  templateUrl: './campanita.html',
  styleUrl: './campanita.css',
})
export class Campanita {
  private readonly http = inject(HttpClient);

  protected readonly abierta = signal(false);
  private readonly incidentes = signal<Incidente[]>([]);
  private readonly ahora = signal(Date.now());

  protected readonly alertas = computed<Alerta[]>(() => {
    const ahoraMs = this.ahora();
    return this.incidentes()
      .filter((incidente) => incidente.estado !== 'CERRADO')
      .map((incidente) => ({ incidente, estado: estadoSla(incidente, ahoraMs) }))
      .filter((item): item is Alerta => item.estado === 'vencido' || item.estado === 'alerta')
      .sort((a, b) => (a.estado === b.estado ? 0 : a.estado === 'vencido' ? -1 : 1));
  });

  constructor() {
    this.cargar();

    const idIntervalo = setInterval(() => {
      this.ahora.set(Date.now());
      this.cargar();
    }, INTERVALO_MS);
    inject(DestroyRef).onDestroy(() => clearInterval(idIntervalo));
  }

  protected alternar(): void {
    this.abierta.set(!this.abierta());
  }

  protected cerrar(): void {
    this.abierta.set(false);
  }

  private cargar(): void {
    // No cerrados, suficientes como para no paginar en un proyecto de portafolio.
    this.http.get<Incidente[]>('/incidentes', { params: { tamano: '100' } }).subscribe({
      next: (incidentes) => this.incidentes.set(incidentes),
      // Silencioso a propósito: la campanita es un extra, no debe romper el resto del tablero.
      error: () => {},
    });
  }
}
