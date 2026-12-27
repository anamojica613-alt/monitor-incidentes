import { Routes } from '@angular/router';
import { authGuard } from './core/auth-guard';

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
  { path: '**', redirectTo: 'resumen' },
];
