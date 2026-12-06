import test from 'node:test';
import assert from 'node:assert/strict';

// Entorno simulado mínimo de navegador para probar módulos de servicio en Node.js
const almacenamiento = new Map();
globalThis.localStorage = {
  getItem: (k) => (almacenamiento.has(k) ? almacenamiento.get(k) : null),
  setItem: (k, v) => almacenamiento.set(k, String(v)),
  removeItem: (k) => almacenamiento.delete(k),
  clear: () => almacenamiento.clear(),
};

const {
  MOCK_TURNOS,
  MOCK_MESAS,
  mockGetReservas,
  mockCrearReserva,
  mockCancelarReserva,
  mockCompletarReserva,
  mockGetMesasOcupadas,
  getCuposDiariosConfig,
  setCuposDiariosConfig,
} = await import('../src/services/mockData.js');

const { ROLES_SENA, iniciarSesion, getUsuarioSesion, cerrarSesion } = await import(
  '../src/services/authService.js'
);
const { PLATOS_INICIALES, formatearPrecioCOP } = await import('../src/services/menuService.js');
const { generarEnlaceWhatsApp, generarEnlaceGoogleCalendar } = await import(
  '../src/utils/integraciones.js'
);
const { ESTADOS_RESERVA } = await import('../src/constants/index.js');

test('Catálogo: debe exponer 3 turnos y 8 mesas con capacidades válidas', () => {
  assert.equal(MOCK_TURNOS.length, 3);
  assert.equal(MOCK_MESAS.length, 8);
  assert.ok(MOCK_MESAS.every((m) => m.capacidad >= 2 && m.ubicacion));
});

test('Reservas: crear, consultar mesas ocupadas, hacer check-in y cancelar reserva', async () => {
  const fechaPrueba = '2026-12-20';
  const creada = await mockCrearReserva({
    clienteNombre: 'Laura Pérez',
    clienteTelefono: '3112223344',
    clienteEmail: 'laura@sena.edu.co',
    fecha: fechaPrueba,
    turnoId: 2,
    mesaId: 4,
    comensales: 4,
    tipoConsumo: 'En Sitio',
    preferenciaDietaria: 'Dieta Vegetariana',
    menuSeleccionado: 'Cazuela de Hongos Ostra y Plátano Asado',
  });

  assert.equal(creada.estado, 'CONFIRMADA');
  assert.equal(creada.mesa.id, 4);

  const ocupadas = await mockGetMesasOcupadas(fechaPrueba, 2);
  assert.ok(ocupadas.includes(4));

  const listado = await mockGetReservas(0, 10, '3112223344');
  assert.equal(listado.totalElements, 1);

  const completada = await mockCompletarReserva(creada.id);
  assert.equal(completada.estado, 'COMPLETADA');

  const cancelada = await mockCancelarReserva(creada.id);
  assert.equal(cancelada.estado, 'CANCELADA');

  await assert.rejects(() => mockCancelarReserva(creada.id), /ya se encuentra cancelada/i);
});

test('Carta Gastronómica: debe tener 9 platos iniciales y formatear precios en COP', () => {
  assert.equal(PLATOS_INICIALES.length, 9);
  const textoPrecio = formatearPrecioCOP(32000);
  assert.match(textoPrecio, /32\.000|32,000/);
});

test('Panel Administrativo (RBAC y Cupos): autenticación por roles y ajuste de aforo', () => {
  assert.equal(Object.keys(ROLES_SENA).length, 4);
  assert.throws(() => iniciarSesion('INSTRUCTOR_LIDER', '0000'), /incorrecto/i);

  const sesion = iniciarSesion('INSTRUCTOR_LIDER', '2026');
  assert.equal(sesion.id, 'INSTRUCTOR_LIDER');
  assert.equal(getUsuarioSesion().id, 'INSTRUCTOR_LIDER');

  cerrarSesion();
  assert.equal(getUsuarioSesion(), null);

  setCuposDiariosConfig(65);
  assert.equal(getCuposDiariosConfig(), 65);
});

test('Integraciones y Constantes: enlaces de WhatsApp, Google Calendar y estados', () => {
  const reservaEjemplo = {
    id: 15,
    clienteNombre: 'Mariana Toro',
    clienteTelefono: '3001234567',
    fecha: '2026-12-20',
    turno: { nombre: 'Almuerzo Degustación', horaInicio: '12:00:00', horaFin: '15:00:00' },
    mesa: { numero: 3, ubicacion: 'Salón Principal' },
    comensales: 4,
    tipoConsumo: 'En Sitio',
    preferenciaDietaria: 'Estándar (Sin restricciones)',
    menuSeleccionado: 'Solomillo de Cerdo',
  };

  const waUrl = generarEnlaceWhatsApp(reservaEjemplo);
  const calUrl = generarEnlaceGoogleCalendar(reservaEjemplo);

  assert.match(waUrl, /^https:\/\/api\.whatsapp\.com\/send\?phone=573001234567/);
  assert.match(calUrl, /^https:\/\/calendar\.google\.com\/calendar\/render\?/);
  assert.ok(ESTADOS_RESERVA.CONFIRMADA && ESTADOS_RESERVA.CANCELADA && ESTADOS_RESERVA.COMPLETADA);
});
