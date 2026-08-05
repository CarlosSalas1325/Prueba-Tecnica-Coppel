import { Component, inject } from '@angular/core';
import { RouterLink, RouterOutlet, Router } from '@angular/router';
import { AuthService } from './core/auth.service';

/** Cascaron de la aplicacion: barra superior, contenido y pie. */
@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet, RouterLink],
  template: `
    <div class="envoltura">
      <header class="barra">
        <div class="barra__interior">
          <a class="barra__marca" routerLink="/">
            <strong>Coppel</strong>
            <span>Línea de Denuncia</span>
          </a>

          @if (auth.autenticado()) {
            <div class="barra__acciones">
              <span class="barra__usuario">{{ auth.usuario() }}</span>
              <a class="barra__enlace" routerLink="/admin/denuncias">Denuncias</a>
              <button type="button" class="barra__enlace" (click)="cerrarSesion()">Cerrar sesión</button>
            </div>
          }
        </div>
      </header>

      <main class="contenido">
        <router-outlet />
      </main>

      <footer class="pie">
        <div class="pie__interior">
          Grupo Coppel · Toda denuncia recibe tratamiento confidencial conforme a la normatividad aplicable.
        </div>
      </footer>
    </div>
  `
})
export class AppComponent {

  readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  cerrarSesion(): void {
    this.auth.logout();
    this.router.navigate(['/']);
  }
}
