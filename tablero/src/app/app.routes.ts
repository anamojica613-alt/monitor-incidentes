import { Routes } from '@angular/router';
import { authGuard, gestionGuard } from './core/auth-guard';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'resumen' },
  {
    path: 'login',
    loadComponent: () => import('./paginas/login/login').then((m) => m.Login),
  },
  {
    path: 'resumen',
    canActivate: [authGuard],
    loadComponent: () => import('./paginas/resumen/resumen').then((m) => m.Resumen),
  },
  {
    path: 'lista',
    canActivate: [authGuard],
    loadComponent: () => import('./paginas/lista/lista').then((m) => m.Lista),
  },
  {
    path: 'incidentes/nuevo',
    canActivate: [gestionGuard],
    loadComponent: () =>
      import('./paginas/nuevo-incidente/nuevo-incidente').then((m) => m.NuevoIncidente),
  },
  {
    path: 'incidentes/:id',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./paginas/detalle-incidente/detalle-incidente').then((m) => m.DetalleIncidente),
  },
  { path: '**', redirectTo: 'resumen' },
];
