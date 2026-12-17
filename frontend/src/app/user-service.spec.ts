import { HttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { appConfig } from './app.config';
import { AuthService } from './auth-service';
import { UserService } from './user-service';

describe('UserService', () => {
  const url = '/api/user/friendCode';
  const code = { friendCode: 'ABCDEF', expiresAt: '2026-12-17T15:00:00Z', codeExists: true };
  const noCode = { friendCode: null, expiresAt: null, codeExists: false };
  let service: UserService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [...appConfig.providers, provideHttpClientTesting()],
    });
    service = TestBed.inject(UserService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('reads the current friend code with GET', async () => {
    const result = service.getFriendCode();
    const request = http.expectOne({ method: 'GET', url });
    expect(request.request.headers.has('X-CSRF-TOKEN')).toBe(false);
    request.flush(code);
    expect(await result).toEqual(code);
  });

  it('shares the token between signup and login, then uses the new token for POST and DELETE', async () => {
    const auth = TestBed.inject(AuthService);
    const credentials = { username: 'Ada', password: 'test' };
    const userResponse = { id: '1', username: 'Ada' };
    const signup = auth.signup(credentials);
    http.expectOne('/api/auth/csrf').flush({ headerName: 'X-CSRF-TOKEN', token: 'before' });
    const registration = http.expectOne({ method: 'POST', url: '/api/user/createUser' });
    expect(registration.request.headers.get('X-CSRF-TOKEN')).toBe('before');
    registration.flush(userResponse);
    expect(await signup).toEqual(userResponse);

    const login = auth.login(credentials);
    const request = http.expectOne({ method: 'POST', url: '/api/auth/login' });
    expect(request.request.headers.get('X-CSRF-TOKEN')).toBe('before');
    request.flush({
      userResponse,
      csrf: { headerName: 'X-CSRF-TOKEN', token: 'after' },
    });
    await login;

    const result = service.createFriendCode();
    const post = http.expectOne({ method: 'POST', url });
    expect(post.request.headers.get('X-CSRF-TOKEN')).toBe('after');
    expect(post.request.body).toBeNull();
    post.flush(code);
    expect(await result).toEqual(code);

    const deleted = service.deleteFriendCode();
    const remove = http.expectOne({ method: 'DELETE', url });
    expect(remove.request.headers.get('X-CSRF-TOKEN')).toBe('after');
    remove.flush(noCode);
    expect(await deleted).toEqual(noCode);
    http.expectNone('/api/auth/csrf');
  });

  it('fetches a missing CSRF token before DELETE and returns the empty code state', async () => {
    const result = service.deleteFriendCode();
    http.expectOne({ method: 'GET', url: '/api/auth/csrf' }).flush({
      headerName: 'X-CSRF-TOKEN',
      token: 'session',
    });
    const request = http.expectOne({ method: 'DELETE', url });
    expect(request.request.headers.get('X-CSRF-TOKEN')).toBe('session');
    request.flush(noCode);
    expect(await result).toEqual(noCode);
  });

  it('shares one token lookup across concurrent writes and skips external URLs', async () => {
    const client = TestBed.inject(HttpClient);
    const first = service.createFriendCode();
    client.patch('/api/profile', {}).subscribe();
    http.expectOne('/api/auth/csrf').flush({ headerName: 'X-CSRF-TOKEN', token: 'shared' });
    const patch = http.expectOne('/api/profile');
    expect(patch.request.headers.get('X-CSRF-TOKEN')).toBe('shared');
    patch.flush({});
    const post = http.expectOne(url);
    expect(post.request.headers.get('X-CSRF-TOKEN')).toBe('shared');
    post.flush(code);
    await first;

    client.post('https://example.org/api/upload', {}).subscribe();
    const external = http.expectOne('https://example.org/api/upload');
    expect(external.request.headers.has('X-CSRF-TOKEN')).toBe(false);
    external.flush({});
  });

  it('refreshes the token on the next request without replaying a rejected write', async () => {
    const result = service.createFriendCode();
    http.expectOne('/api/auth/csrf').flush({ headerName: 'X-CSRF-TOKEN', token: 'old' });
    http.expectOne(url).flush(null, { status: 403, statusText: 'Forbidden' });
    await expect(result).rejects.toMatchObject({ status: 403 });
    http.verify();

    const retry = service.createFriendCode();
    http.expectOne('/api/auth/csrf').flush({ headerName: 'X-CSRF-TOKEN', token: 'new' });
    const request = http.expectOne(url);
    expect(request.request.headers.get('X-CSRF-TOKEN')).toBe('new');
    request.flush(code);
    expect(await retry).toEqual(code);
  });
});
