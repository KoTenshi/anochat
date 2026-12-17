import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { firstValueFrom, Observable, of, shareReplay } from 'rxjs';

export interface LoginOrSignupCredentials {
  username: string;
  password: string;
}

interface UserResponse {
  id: string;
  username: string;
}

interface CsrfToken {
  headerName: string;
  token: string;
}

interface LoginResponse {
  userResponse: UserResponse;
  csrf: CsrfToken;
}

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private csrfToken$?: Observable<CsrfToken>;

  getCsrfToken(): Observable<CsrfToken> {
    // Concurrent requests share the first token lookup, including after a page reload.
    this.csrfToken$ ??= this.http.get<CsrfToken>('/api/auth/csrf').pipe(shareReplay(1));
    return this.csrfToken$;
  }

  invalidateCsrfToken(usedToken$: Observable<CsrfToken>): void {
    // An older request may fail after login has already replaced the token.
    if (this.csrfToken$ === usedToken$) {
      this.csrfToken$ = undefined;
    }
  }

  async login(credentials: LoginOrSignupCredentials): Promise<UserResponse> {
    const result = await firstValueFrom(
      this.http.post<LoginResponse>('/api/auth/login', credentials),
    );

    this.csrfToken$ = of(result.csrf);
    return result.userResponse;
  }

  signup(credentials: LoginOrSignupCredentials): Promise<UserResponse> {
    return firstValueFrom(this.http.post<UserResponse>('/api/user/createUser', credentials));
  }
}
