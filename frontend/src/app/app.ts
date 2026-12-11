import { Component, signal } from '@angular/core';
import { FormsModule, NgForm } from '@angular/forms';

@Component({
  selector: 'app-root',
  imports: [FormsModule],
  templateUrl: './app.html',
  styleUrl: './app.css',
})
export class App {
  protected readonly feedback = signal('');

  protected submitLogin(form: NgForm): void {
    if (form.invalid) {
      this.feedback.set('Bitte gib Benutzername und Passwort ein.');
      return;
    }

    this.feedback.set('Formular vollständig. Die Verbindung zum Server folgt im nächsten Schritt.');
  }
}
