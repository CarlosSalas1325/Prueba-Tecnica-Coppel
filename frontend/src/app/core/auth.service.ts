import { Injectable, computed, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';
import { environment } from '../../environments/environment';
import { Sesion } from './models';

const LLAVE_SESION = 'portal-denuncias.sesion';

/** Maneja el inicio de sesion y conserva el token del administrador. */
@Injectable({ providedIn: 'root' })
export class AuthService {

  private readonly sesionActual = signal<Sesion | null>(this.leerSesionGuardada());

  readonly usuario = computed(() => this.sesionActual()?.nombreCompleto ?? null);
  readonly autenticado = computed(() => this.sesionActual() !== null);

  constructor(private http: HttpClient) {}

  login(usuario: string, password: string): Observable<Sesion> {
    return this.http
      .post<Sesion>(`${environment.apiUrl}/auth/login`, { usuario, password })
      .pipe(tap(sesion => this.guardarSesion(sesion)));
  }

  logout(): void {
    localStorage.removeItem(LLAVE_SESION);
    this.sesionActual.set(null);
  }

  get token(): string | null {
    return this.sesionActual()?.token ?? null;
  }

  private guardarSesion(sesion: Sesion): void {
    localStorage.setItem(LLAVE_SESION, JSON.stringify(sesion));
    this.sesionActual.set(sesion);
  }

  private leerSesionGuardada(): Sesion | null {
    const guardada = localStorage.getItem(LLAVE_SESION);
    if (!guardada) {
      return null;
    }
    try {
      return JSON.parse(guardada) as Sesion;
    } catch {
      localStorage.removeItem(LLAVE_SESION);
      return null;
    }
  }
}
