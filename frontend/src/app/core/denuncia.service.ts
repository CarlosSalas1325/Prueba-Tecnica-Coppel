import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import {
  Comentario, DenunciaCreada, DenunciaDetalle, DenunciaResumen, NuevaDenuncia, Seguimiento
} from './models';

/** Punto unico de acceso a los endpoints de denuncias. */
@Injectable({ providedIn: 'root' })
export class DenunciaService {

  private readonly base = `${environment.apiUrl}/denuncias`;
  private readonly baseAdmin = `${environment.apiUrl}/admin/denuncias`;

  constructor(private http: HttpClient) {}

  // --- Portal publico ---
  registrar(denuncia: NuevaDenuncia): Observable<DenunciaCreada> {
    return this.http.post<DenunciaCreada>(this.base, denuncia);
  }

  consultarSeguimiento(folio: string, password: string): Observable<Seguimiento> {
    return this.http.post<Seguimiento>(`${this.base}/seguimiento`, { folio, password });
  }

  // --- Portal administrativo ---
  listar(): Observable<DenunciaResumen[]> {
    return this.http.get<DenunciaResumen[]>(this.baseAdmin);
  }

  detalle(folio: string): Observable<DenunciaDetalle> {
    return this.http.get<DenunciaDetalle>(`${this.baseAdmin}/${folio}`);
  }

  comentar(folio: string, comentario: string): Observable<Comentario> {
    return this.http.post<Comentario>(`${this.baseAdmin}/${folio}/comentarios`, { comentario });
  }

  cambiarEstatus(folio: string, codigoEstatus: string, comentario?: string): Observable<DenunciaDetalle> {
    return this.http.put<DenunciaDetalle>(`${this.baseAdmin}/${folio}/estatus`, { codigoEstatus, comentario });
  }

  /** Regresa un caso cerrado a EN_PROCESO. */
  reabrir(folio: string): Observable<DenunciaDetalle> {
    return this.http.put<DenunciaDetalle>(`${this.baseAdmin}/${folio}/reabrir`, {});
  }
}
