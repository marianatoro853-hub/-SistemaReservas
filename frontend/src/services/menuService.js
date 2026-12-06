import api from './api.js';

/**
 * Servicio de Gestión Dinámica de la Carta Gastronómica
 * Escuela Gastronómica SENA Risaralda
 *
 * Consume la API REST (/api/platos) cuando VITE_USE_MOCK !== 'true'
 * y mantiene respaldo automático en localStorage para modo mock/demostración.
 */

const useMock = import.meta.env?.VITE_USE_MOCK === 'true';

export const PLATOS_INICIALES = [
  {
    id: 1,
    nombre: 'Solomillo de Cerdo en Glaseado de Café Especial',
    categoria: 'Platos Fuertes',
    descripcion: 'Medallón sellado a fuego vivo con reducción demi-glace infusionada en café variedad Geisha y uchuvas silvestres, acompañado de mousseline de yuca al cilantro.',
    precio: 32000,
    disponible: true,
    badge: 'Recomendado del Chef',
    imagen: 'https://images.unsplash.com/photo-1544025162-d76694265947?auto=format&fit=crop&w=800&q=80',
  },
  {
    id: 2,
    nombre: 'Ceviche de Trucha Risaraldense con Maíz Chulpi',
    categoria: 'Entradas de Autor',
    descripcion: 'Trucha fresca de cuenca alta marinada en cítricos regionales, maíz chulpi crocante, mousse de aguacate hass y chips de plátano verde.',
    precio: 18000,
    disponible: true,
    badge: 'Plato Insignia',
    imagen: 'https://images.unsplash.com/photo-1535400255456-984241443b29?auto=format&fit=crop&w=800&q=80',
  },
  {
    id: 3,
    nombre: 'Suprema Campesina en Costra de Finas Hierbas',
    categoria: 'Platos Fuertes',
    descripcion: 'Pechuga de ave de pastoreo con hierbas del huerto botánico SENA, risotto de quinua perlada y salteado de vegetales de estación a la mantequilla.',
    precio: 28000,
    disponible: true,
    badge: 'Técnica Clásica',
    imagen: 'https://images.unsplash.com/photo-1604908176997-125f25cc6f3d?auto=format&fit=crop&w=800&q=80',
  },
  {
    id: 4,
    nombre: 'Cazuela de Hongos Ostra y Plátano Asado',
    categoria: 'Platos Fuertes',
    descripcion: 'Setas cultivadas en la región estofadas en leche de coco artesanal, ají dulce aromatizado y nido crujiente de plátano maduro.',
    precio: 26000,
    disponible: true,
    badge: 'Plant Based / Vegano',
    imagen: 'https://images.unsplash.com/photo-1546069901-ba9599a7e63c?auto=format&fit=crop&w=800&q=80',
  },
  {
    id: 5,
    nombre: 'Velouté de Ahuyama y Jengibre con Queso Campesino',
    categoria: 'Entradas de Autor',
    descripcion: 'Sopa aterciopelada de calabaza asada, reducción de miel de panela orgánica, semillas tostadas y quenelle de queso campesino fresco.',
    precio: 14000,
    disponible: true,
    badge: 'Cocina de Origen',
    imagen: 'https://images.unsplash.com/photo-1476718406336-bb5a9690ee2a?auto=format&fit=crop&w=800&q=80',
  },
  {
    id: 6,
    nombre: 'Mousse de Maracuyá y Cacao Fino de Aroma',
    categoria: 'Repostería & Postres',
    descripcion: 'Espuma ligera de fruta de la pasión con crumble crocante de cacao risaraldense al 70% y reducción de frutos del bosque.',
    precio: 12000,
    disponible: true,
    badge: 'Cacao Risaralda',
    imagen: 'https://images.unsplash.com/photo-1551024709-8f23befc6f87?auto=format&fit=crop&w=800&q=80',
  },
  {
    id: 7,
    nombre: 'Cheesecake Horneado de Arequipe de Café',
    categoria: 'Repostería & Postres',
    descripcion: 'Tarta tradicional de queso crema con infusión de café arábico sobre base de galleta de mantequilla de campo y caramelo suave.',
    precio: 13000,
    disponible: true,
    badge: 'Artesanal',
    imagen: 'https://images.unsplash.com/photo-1533134242443-d4fd215305ad?auto=format&fit=crop&w=800&q=80',
  },
  {
    id: 8,
    nombre: 'Café de Especialidad Filtrado en Mesa',
    categoria: 'Cafetería & Bebidas',
    descripcion: 'Extracción en métodos artesanales (Chemex / V60) con microlotes cultivados y tostados por aprendices del SENA Centro Agropecuario.',
    precio: 7000,
    disponible: true,
    badge: 'Origen SENA',
    imagen: 'https://images.unsplash.com/photo-1495474472287-4d71bcdd2085?auto=format&fit=crop&w=800&q=80',
  },
  {
    id: 9,
    nombre: 'Limonada de Coco y Menta Fresca',
    categoria: 'Cafetería & Bebidas',
    descripcion: 'Bebida cítrica cremosa elaborada al momento con leche de coco natural y hojas de menta maceradas.',
    precio: 8500,
    disponible: true,
    badge: 'Refrescante',
    imagen: 'https://images.unsplash.com/photo-1513558161293-cdaf765ed2fd?auto=format&fit=crop&w=800&q=80',
  },
];

const STORAGE_KEY = 'sena_carta_gastronomica';

const getPlatosLocal = () => {
  try {
    const data = localStorage.getItem(STORAGE_KEY);
    if (data) {
      return JSON.parse(data);
    }
  } catch (e) {
    console.error('Error al cargar carta local de platos:', e);
  }
  localStorage.setItem(STORAGE_KEY, JSON.stringify(PLATOS_INICIALES));
  return PLATOS_INICIALES;
};

const emitirCambioCarta = () => {
  if (typeof window !== 'undefined') {
    window.dispatchEvent(new Event('sena_carta_actualizada'));
  }
};

const guardarPlatosLocal = (platos) => {
  localStorage.setItem(STORAGE_KEY, JSON.stringify(platos));
  emitirCambioCarta();
};

export const getPlatosCarta = async () => {
  if (useMock) {
    return getPlatosLocal();
  }
  try {
    const response = await api.get('/platos');
    const lista = Array.isArray(response.data) ? response.data : [];
    return lista.length > 0 ? lista : getPlatosLocal();
  } catch (error) {
    console.warn('No se pudo obtener /api/platos, usando respaldo local:', error.message);
    return getPlatosLocal();
  }
};

export const guardarPlato = async (platoData) => {
  const payload = {
    nombre: platoData.nombre?.trim(),
    categoria: platoData.categoria?.trim(),
    descripcion: platoData.descripcion?.trim() || '',
    precio: Number(platoData.precio),
    disponible: platoData.disponible !== undefined ? Boolean(platoData.disponible) : true,
    badge: platoData.badge?.trim() || 'Recomendado',
    imagen:
      platoData.imagen?.trim() ||
      'https://images.unsplash.com/photo-1546069901-ba9599a7e63c?auto=format&fit=crop&w=800&q=80',
  };

  if (useMock) {
    const platos = getPlatosLocal();
    const actualizados = platoData.id
      ? platos.map((p) => (p.id === Number(platoData.id) ? { ...p, ...payload, id: p.id } : p))
      : [{ ...payload, id: Date.now() }, ...platos];
    guardarPlatosLocal(actualizados);
    return actualizados;
  }

  if (platoData.id) {
    await api.put(`/platos/${platoData.id}`, payload);
  } else {
    await api.post('/platos', payload);
  }
  window.dispatchEvent(new Event('sena_carta_actualizada'));
  return getPlatosCarta();
};

export const toggleDisponibilidadPlato = async (id) => {
  if (useMock) {
    const platos = getPlatosLocal();
    const actualizados = platos.map((p) =>
      p.id === Number(id) ? { ...p, disponible: !p.disponible } : p
    );
    guardarPlatosLocal(actualizados);
    return actualizados;
  }

  await api.patch(`/platos/${id}/disponibilidad`);
  window.dispatchEvent(new Event('sena_carta_actualizada'));
  return getPlatosCarta();
};

export const eliminarPlato = async (id) => {
  if (useMock) {
    const platos = getPlatosLocal();
    const actualizados = platos.filter((p) => p.id !== Number(id));
    guardarPlatosLocal(actualizados);
    return actualizados;
  }

  await api.delete(`/platos/${id}`);
  window.dispatchEvent(new Event('sena_carta_actualizada'));
  return getPlatosCarta();
};

export const formatearPrecioCOP = (precio) => {
  return new Intl.NumberFormat('es-CO', {
    style: 'currency',
    currency: 'COP',
    maximumFractionDigits: 0,
  }).format(Number(precio) || 0);
};
