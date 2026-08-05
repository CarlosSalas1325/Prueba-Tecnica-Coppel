/** Contratos que devuelve la API. */

export interface Catalogo {
  id: number;
  nombre: string;
}

export interface Pais extends Catalogo {
  codigoIso: string;
}

export interface Estatus {
  id: number;
  codigo: string;
  nombre: string;
}

export interface NuevaDenuncia {
  idEmpresa: number;
  idPais: number;
  idEstado: number;
  numeroCentro: number;
  anonimo: boolean;
  nombreCompleto?: string | null;
  correo?: string | null;
  telefono?: string | null;
  detalle: string;
  fechaHechos: string;
  password: string;
  confirmacionPassword: string;
}

export interface DenunciaCreada {
  folio: string;
  mensaje: string;
  fechaRegistro: string;
}

export interface Comentario {
  id: number;
  autor: string;
  comentario: string;
  estatusResultante?: string | null;
  fechaRegistro: string;
}

export interface Seguimiento {
  folio: string;
  empresa: string;
  estatus: string;
  codigoEstatus: string;
  fechaRegistro: string;
  historialComentarios: Comentario[];
}

export interface DenunciaResumen {
  folio: string;
  empresa: string;
  denunciante: string;
  estatus: string;
  codigoEstatus: string;
  fechaRegistro: string;
}

export interface DenunciaDetalle {
  folio: string;
  empresa: string;
  pais: string;
  estado: string;
  numeroCentro: number;
  anonimo: boolean;
  nombreCompleto?: string | null;
  correo?: string | null;
  telefono?: string | null;
  detalle: string;
  fechaHechos: string;
  estatus: string;
  codigoEstatus: string;
  cerrada: boolean;
  fechaRegistro: string;
  fechaActualizacion?: string | null;
  comentarios: Comentario[];
}

export interface Sesion {
  token: string;
  usuario: string;
  nombreCompleto: string;
  rol: string;
  expiraEnSegundos: number;
}

export interface ApiError {
  fecha: string;
  estado: number;
  error: string;
  mensaje: string;
  detalles?: Record<string, string>;
}
