import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormsModule, NgForm } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService, type LoginOrSignupCredentials } from '../auth.service';

@Component({
  selector: 'app-login',
  imports: [FormsModule],
  templateUrl: './login.html',
  styleUrl: './login.css',
})
export class Login {
  private readonly router = inject(Router);
  private readonly auth = inject(AuthService);

  protected readonly credentials: LoginOrSignupCredentials = { username: '', password: '' };
  protected readonly feedback = signal('');
  protected readonly isSubmitting = signal(false);

  protected async submitLogin(form: NgForm): Promise<void> {
    if (this.isSubmitting()) {
      return;
    }

    if (form.invalid) {
      this.feedback.set('Bitte gib Benutzername und Passwort ein.');
      return;
    }

    this.isSubmitting.set(true);
    this.feedback.set('Anmeldung läuft …');

    try {
      const user = await this.auth.login({ ...this.credentials });
      await this.router.navigate(['/chats']);
      form.resetForm({ username: user.username, password: '' });
      this.feedback.set(`Angemeldet als ${user.username}.`);
    } catch (error) {
      if (error instanceof HttpErrorResponse && error.status === 401) {
        this.feedback.set('Anmeldung fehlgeschlagen. Prüfe Benutzername und Passwort.');
      } else {
        this.feedback.set('Die Anmeldung ist gerade nicht möglich. Bitte versuche es erneut.');
      }
    } finally {
      this.isSubmitting.set(false);
    }
  }
}
