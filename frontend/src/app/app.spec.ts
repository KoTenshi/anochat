import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { App } from './app';

function enterValue(page: HTMLElement, fieldId: string, value: string): HTMLInputElement {
  const field = page.querySelector<HTMLInputElement>(`#${fieldId}`)!;
  field.value = value;
  field.dispatchEvent(new Event('input', { bubbles: true }));
  return field;
}

describe('App', () => {
  let http: HttpTestingController;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [App],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    http.verify();
  });

  it('should create the app', () => {
    const fixture = TestBed.createComponent(App);
    const app = fixture.componentInstance;
    expect(app).toBeTruthy();
  });

  it('should render title', async () => {
    const fixture = TestBed.createComponent(App);
    await fixture.whenStable();
    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.querySelector('h1')?.textContent).toContain('Bei Anochat anmelden');
  });

  it('does not request a login when either required field is empty', async () => {
    const fixture = TestBed.createComponent(App);
    await fixture.whenStable();
    const page = fixture.nativeElement as HTMLElement;
    const submitButton = page.querySelector<HTMLButtonElement>('button[type="submit"]')!;
    const feedback = page.querySelector('[role="status"]')!;

    submitButton.click();
    await fixture.whenStable();
    expect(feedback.textContent).toContain('Bitte gib Benutzername und Passwort ein.');

    enterValue(page, 'username', 'testuser');
    submitButton.click();
    await fixture.whenStable();
    expect(feedback.textContent).toContain('Bitte gib Benutzername und Passwort ein.');
  });

  it('uses the server-provided CSRF header to log in and clears the password on success', async () => {
    const fixture = TestBed.createComponent(App);
    await fixture.whenStable();
    const page = fixture.nativeElement as HTMLElement;
    const submitButton = page.querySelector<HTMLButtonElement>('button[type="submit"]')!;
    enterValue(page, 'username', 'testuser');
    const password = enterValue(page, 'password', 'testpassword');

    submitButton.click();
    await fixture.whenStable();
    expect(submitButton.disabled).toBe(true);
    http.expectNone('/api/auth/login');
    http.expectOne({ method: 'GET', url: '/api/auth/csrf' }).flush({
      headerName: 'X-Test-Csrf',
      token: 'test-csrf-token',
    });
    await fixture.whenStable();

    const login = http.expectOne({ method: 'POST', url: '/api/auth/login' });
    expect(login.request.headers.get('X-Test-Csrf')).toBe('test-csrf-token');
    expect(login.request.body).toEqual({ username: 'testuser', password: 'testpassword' });
    login.flush({
      userResponse: { id: 'test-id', username: 'testuser' },
      csrf: { headerName: 'X-Test-Csrf', token: 'rotated-csrf-token' },
    });

    await expect
      .poll(() => page.querySelector('[role="status"]')?.textContent)
      .toBe('Angemeldet als testuser.');
    expect(password.value).toBe('');
    expect(submitButton.disabled).toBe(false);
  });

  it('allows another attempt when the server rejects the credentials', async () => {
    const fixture = TestBed.createComponent(App);
    await fixture.whenStable();
    const page = fixture.nativeElement as HTMLElement;
    const submitButton = page.querySelector<HTMLButtonElement>('button[type="submit"]')!;
    enterValue(page, 'username', 'testuser');
    enterValue(page, 'password', 'incorrect-password');

    submitButton.click();
    http.expectOne({ method: 'GET', url: '/api/auth/csrf' }).flush({
      headerName: 'X-Test-Csrf',
      token: 'test-csrf-token',
    });
    await fixture.whenStable();
    http.expectOne({ method: 'POST', url: '/api/auth/login' }).flush(null, {
      status: 401,
      statusText: 'Unauthorized',
    });

    await expect
      .poll(() => page.querySelector('[role="status"]')?.textContent)
      .toContain('Prüfe Benutzername und Passwort.');
    expect(submitButton.disabled).toBe(false);
  });
});
