import { Incidente, estadoSla, porcentajeSla } from './incidente';

function incidenteBase(extra: Partial<Incidente> = {}): Incidente {
  return {
    id: 1,
    titulo: 'Disco lleno',
    observacion: null,
    servidor: 'srv-01',
    servidorId: 1,
    aplicacionId: null,
    responsable: null,
    prioridad: 'MEDIA',
    estado: 'ABIERTO',
    fechaCreacion: '2026-01-01T00:00:00Z',
    fechaCierre: null,
    fechaLimite: '2026-01-02T00:00:00Z', // 24h después de fechaCreacion
    vencido: false,
    ...extra,
  };
}

describe('porcentajeSla', () => {
  it('devuelve null si no hay fechaLimite', () => {
    const incidente = incidenteBase({ fechaLimite: null });
    expect(porcentajeSla(incidente, Date.now())).toBeNull();
  });

  it('devuelve 0% justo al crear', () => {
    const incidente = incidenteBase();
    const ahora = new Date('2026-01-01T00:00:00Z').getTime();
    expect(porcentajeSla(incidente, ahora)).toBe(0);
  });

  it('devuelve 50% a la mitad del plazo', () => {
    const incidente = incidenteBase();
    const ahora = new Date('2026-01-01T12:00:00Z').getTime();
    expect(porcentajeSla(incidente, ahora)).toBe(50);
  });

  it('no pasa de 100% aunque ya esté vencido hace rato', () => {
    const incidente = incidenteBase({ vencido: true });
    const ahora = new Date('2026-01-10T00:00:00Z').getTime();
    expect(porcentajeSla(incidente, ahora)).toBe(100);
  });

  it('usa fechaCierre (no la hora actual) si el incidente ya está cerrado', () => {
    const incidente = incidenteBase({
      estado: 'CERRADO',
      fechaCierre: '2026-01-01T06:00:00Z', // se cerró al 25% del plazo
    });
    // "ahora" está muy lejos en el futuro; no debería importar porque ya está cerrado.
    const ahora = new Date('2026-06-01T00:00:00Z').getTime();
    expect(porcentajeSla(incidente, ahora)).toBe(25);
  });
});

describe('estadoSla', () => {
  it('"ok" cuando hay bastante margen todavía', () => {
    const incidente = incidenteBase();
    const ahora = new Date('2026-01-01T06:00:00Z').getTime(); // 25%
    expect(estadoSla(incidente, ahora)).toBe('ok');
  });

  it('"alerta" cuando ya se consumió el 75% o más del plazo', () => {
    const incidente = incidenteBase();
    const ahora = new Date('2026-01-01T18:00:00Z').getTime(); // 75%
    expect(estadoSla(incidente, ahora)).toBe('alerta');
  });

  it('"vencido" cuando el backend ya lo marcó como vencido', () => {
    const incidente = incidenteBase({ vencido: true });
    expect(estadoSla(incidente, Date.now())).toBe('vencido');
  });

  it('"cerrado" para un incidente ya cerrado, sin importar el SLA', () => {
    const incidente = incidenteBase({ estado: 'CERRADO', fechaCierre: '2026-01-05T00:00:00Z', vencido: true });
    expect(estadoSla(incidente, Date.now())).toBe('cerrado');
  });
});
