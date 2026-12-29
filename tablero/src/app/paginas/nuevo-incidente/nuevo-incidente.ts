import { Component, computed, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';

/** GET /servidores (ServidorRespuesta del backend). */
interface Servidor {
  id: number;
  nombre: string;
  clienteId: number;
  clienteNombre: string;
}

/** GET /aplicaciones (AplicacionRespuesta del backend). */
interface Aplicacion {
  id: number;
  nombre: string;
  servidorId: number;
  servidorNombre: string;
  responsableId: number;
  responsableNombre: string;
}

@Component({
  selector: 'app-nuevo-incidente',
  imports: [FormsModule, RouterLink],
  templateUrl: './nuevo-incidente.html',
  styleUrl: './nuevo-incidente.css',
})
export class NuevoIncidente {
  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);

  protected readonly servidores = signal<Servidor[]>([]);
  protected readonly aplicaciones = signal<Aplicacion[]>([]);
  protected readonly cargando = signal(true);
  protected readonly error = signal(false);
  protected readonly enviando = signal(false);
  protected readonly mensaje = signal<string | null>(null);

  protected titulo = '';
  protected observacion = '';
  protected servidorId: number | null = null;
  protected aplicacionId: number | null = null;

  /** Solo las aplicaciones del servidor elegido (la API rechaza cualquier otra combinación). */
  protected readonly aplicacionesDelServidor = computed(() =>
    this.aplicaciones().filter((aplicacion) => aplicacion.servidorId === this.servidorId),
  );

  constructor() {
    this.http.get<Servidor[]>('/servidores').subscribe({
      next: (servidores) => {
        this.servidores.set(servidores);
        this.cargando.set(false);
      },
      error: () => {
        this.error.set(true);
        this.cargando.set(false);
      },
    });
    this.http.get<Aplicacion[]>('/aplicaciones').subscribe({
      next: (aplicaciones) => this.aplicaciones.set(aplicaciones),
      error: () => {
        // Las aplicaciones son opcionales al crear un incidente; si falla, se deja sin esa lista.
      },
    });
  }

  /** Al cambiar de servidor, la aplicación elegida deja de ser válida si era de otro servidor. */
  protected alCambiarServidor(): void {
    this.aplicacionId = null;
  }

  protected crear(): void {
    if (!this.titulo.trim()) {
      this.mensaje.set('El título es obligatorio.');
      return;
    }
    if (!this.observacion.trim()) {
      this.mensaje.set('Escribe una observación de lo que está pasando.');
      return;
    }
    if (this.servidorId === null) {
      this.mensaje.set('Elige un servidor.');
      return;
    }

    this.enviando.set(true);
    this.mensaje.set(null);

    this.http
      .post<{ id: number }>('/incidentes', {
        titulo: this.titulo.trim(),
        observacion: this.observacion.trim(),
        servidorId: this.servidorId,
        aplicacionId: this.aplicacionId,
      })
      .subscribe({
        next: (incidente) => {
          this.router.navigate(['/incidente', incidente.id]);
        },
        error: (respuesta) => {
          this.enviando.set(false);
          this.mensaje.set(this.mensajeDeError(respuesta?.status));
        },
      });
  }

  private mensajeDeError(status: number | undefined): string {
    if (status === 409) {
      return 'Ya existe un incidente sin cerrar con ese mismo título en ese servidor.';
    }
    if (status === 400) {
      return 'Revisa los datos: el título o el servidor no son válidos.';
    }
    return 'No se pudo crear el incidente. Intenta de nuevo.';
  }
}
