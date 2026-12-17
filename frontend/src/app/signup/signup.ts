import { Component, inject, signal } from '@angular/core';
import { FormsModule, NgForm } from '@angular/forms';
import { AuthService, type LoginOrSignupCredentials } from '../auth-service';
import { HttpErrorResponse } from '@angular/common/http';


@Component({
  selector: 'app-signup',
  imports: [FormsModule],
  templateUrl: './signup.html',
  styleUrl: './signup.css',
})
export class Signup {
  private readonly auth = inject(AuthService);

  protected readonly credentials: LoginOrSignupCredentials = { username: '', password: ''};
  protected readonly feedback = signal('');
  protected readonly isSubmitting = signal(false);

  protected async submitSignup(form: NgForm): Promise<void> {
    if (this.isSubmitting()){
      return;
    }

    if (form.invalid) {
      this.feedback.set('Bitte gib Benutzername und Password ein.');
      return;
    }

    this.isSubmitting.set(true);
    this.feedback.set('Registrierung läuft ...');

    try {
      const user = await this.auth.signup({... this.credentials});
      form.resetForm({ username: user.username, password: ''});
      this.feedback.set(`Der Account mit dem Benutzernamen "${user.username}" wurde erfolgreich angelegt.`);
    } catch (error) {
      if (error instanceof HttpErrorResponse && error.status === 401){
        this.feedback.set('Registrierung fehlgeschlagen. Prüfe Benutzername und Passwort.');
      } else {
        this.feedback.set('Die Registrierung ist gerade nicht möglich. Bitte versuche es erneut.');
      }
    } finally {
      this.isSubmitting.set(false);
    }
  }
}
