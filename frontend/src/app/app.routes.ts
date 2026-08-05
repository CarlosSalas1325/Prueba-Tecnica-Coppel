import { Routes } from '@angular/router';
import { authGuard } from './core/auth.guard';

/**
 * Las pantallas del portal administrativo se cargan de forma diferida
 * (lazy loading) para no incluirlas en el bundle del portal publico.
 */
export const routes: Routes = [
  {
    path: '',
    loadComponent: () => import('./pages/inicio/inicio.component').then(m => m.InicioComponent),
    title: 'Línea de Denuncia · Grupo Coppel'
  },
  {
    path: 'registro',
    loadComponent: () => import('./pages/registro/registro.component').then(m => m.RegistroComponent),
    title: 'Registrar denuncia'
  },
  {
    path: 'seguimiento',
    loadComponent: () => import('./pages/seguimiento/seguimiento.component').then(m => m.SeguimientoComponent),
    title: 'Seguimiento de denuncia'
  },
  {
    path: 'admin/login',
    loadComponent: () => import('./pages/admin/login/login.component').then(m => m.LoginComponent),
    title: 'Acceso administrativo'
  },
  {
    path: 'admin/denuncias',
    loadComponent: () => import('./pages/admin/lista/lista.component').then(m => m.ListaComponent),
    canActivate: [authGuard],
    title: 'Denuncias registradas'
  },
  {
    path: 'admin/denuncias/:folio',
    loadComponent: () => import('./pages/admin/detalle/detalle.component').then(m => m.DetalleComponent),
    canActivate: [authGuard],
    title: 'Detalle de la denuncia'
  },
  { path: '**', redirectTo: '' }
];
