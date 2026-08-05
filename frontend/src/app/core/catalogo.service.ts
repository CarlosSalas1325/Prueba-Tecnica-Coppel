import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { Catalogo, Estatus, Pais } from './models';

/** Consume los catalogos que alimentan los combos del portal. */
@Injectable({ providedIn: 'root' })
export class CatalogoService {

  private readonly base = `${environment.apiUrl}/catalogos`;

  constructor(private http: HttpClient) {}

  empresas(): Observable<Catalogo[]> {
    return this.http.get<Catalogo[]>(`${this.base}/empresas`);
  }

  paises(): Observable<Pais[]> {
    return this.http.get<Pais[]>(`${this.base}/paises`);
  }

  estados(idPais: number): Observable<Catalogo[]> {
    return this.http.get<Catalogo[]>(`${this.base}/paises/${idPais}/estados`);
  }

  estatus(): Observable<Estatus[]> {
    return this.http.get<Estatus[]>(`${this.base}/estatus`);
  }
}
