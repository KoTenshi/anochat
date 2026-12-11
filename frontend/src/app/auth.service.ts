import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { firstValueFrom } from 'rxjs';

export interface LoginCredentials {
  username: string;
  password: string;
}

interface CsrfToken {
  headerName: string;
  token: string;
}

interface AuthenticatedUser {
  id: string;
  username: string;
}

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);

  async login(credentials: LoginCredentials): Promise<AuthenticatedUser> {
    const csrf = await firstValueFrom(this.http.get<CsrfToken>('/api/auth/csrf'));

    return firstValueFrom(
      this.http.post<AuthenticatedUser>('/api/auth/login', credentials, {
        headers: { [csrf.headerName]: csrf.token },
      }),
    );
  }



}
