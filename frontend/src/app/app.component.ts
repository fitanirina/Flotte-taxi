import { Component } from '@angular/core';
import { RouterOutlet } from '@angular/router';

/** Composant racine : uniquement le routeur (le layout gère l'habillage). */
@Component({
  selector: 'app-root',
  templateUrl: './app.component.html',
  styleUrl: './app.component.css',
  imports: [RouterOutlet],
})
export class App {}
