import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { firstValueFrom } from 'rxjs';

export interface LoginCredentials {
  username: string;
  password: string;
}

interface UserResponse {
  id: string,
  username: string
}

interface CsrfToken {
  headerName: string;
  token: string;
}

interface LoginResponse {
  userResponse: UserResponse;
  csrfToken: CsrfToken;
}

@Injectable({ providedIn: 'root' })
export class AuthService {

  private csrfToken: CsrfToken | undefined;

  private readonly http = inject(HttpClient);

  async login(credentials: LoginCredentials): Promise<UserResponse> {
    const temporaryCSRF = await firstValueFrom(this.http.get<CsrfToken>('/api/auth/csrf'));

    const result = await firstValueFrom(
      this.http.post<LoginResponse>('/api/auth/login', credentials, {
        headers: { [temporaryCSRF.headerName]: temporaryCSRF.token }
      })
    );

    this.csrfToken = result.csrfToken; //saves the token corresponding to the authenticated session
    return result.userResponse;
  }




}
