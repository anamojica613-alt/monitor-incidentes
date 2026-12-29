import { Component, inject } from '@angular/core';
import { RouterLink, RouterOutlet } from '@angular/router';
import { SesionService } from './core/sesion';
import { Campanita } from './componentes/campanita/campanita';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, RouterLink, Campanita],
  templateUrl: './app.html',
  styleUrl: './app.css',
})
export class App {
  protected readonly sesion = inject(SesionService);
}
