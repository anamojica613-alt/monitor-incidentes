/** Forma de un incidente tal como lo devuelve el backend (entidad Incidente). */
export interface Incidente {
  id: number;
  titulo: string;
  observacion: string | null;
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

export type EstadoSla = 'cerrado' | 'ok' | 'alerta' | 'vencido';

/** Porcentaje del plazo (SLA) ya consumido, entre 0 y 100. null si no aplica (sin fechaLimite). */
export function porcentajeSla(incidente: Incidente, ahoraMs: number): number | null {
  if (!incidente.fechaLimite) {
    return null;
  }
  const creacion = new Date(incidente.fechaCreacion).getTime();
  const limite = new Date(incidente.fechaLimite).getTime();
  const referencia =
    incidente.estado === 'CERRADO' && incidente.fechaCierre
      ? new Date(incidente.fechaCierre).getTime()
      : ahoraMs;

  if (limite <= creacion) {
    return 100;
  }
  const porcentaje = ((referencia - creacion) / (limite - creacion)) * 100;
  return Math.min(100, Math.max(0, porcentaje));
}

/** Clase/estado para colorear la barra/alerta según qué tan cerca está de vencerse. */
export function estadoSla(incidente: Incidente, ahoraMs: number): EstadoSla {
  if (incidente.estado === 'CERRADO') {
    return 'cerrado';
  }
  if (incidente.vencido) {
    return 'vencido';
  }
  const porcentaje = porcentajeSla(incidente, ahoraMs);
  if (porcentaje === null) {
    return 'ok';
  }
  return porcentaje >= 75 ? 'alerta' : 'ok';
}
