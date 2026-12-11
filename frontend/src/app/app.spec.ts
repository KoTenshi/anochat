import { TestBed } from '@angular/core/testing';
import { App } from './app';

describe('App', () => {
  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [App],
    }).compileComponents();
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

  it('requires both login fields before accepting the form', async () => {
    const fixture = TestBed.createComponent(App);
    await fixture.whenStable();
    const page = fixture.nativeElement as HTMLElement;
    const submitButton = page.querySelector<HTMLButtonElement>('button[type="submit"]')!;
    const feedback = page.querySelector('[role="status"]')!;

    submitButton.click();
    await fixture.whenStable();
    expect(feedback.textContent).toContain('Bitte gib Benutzername und Passwort ein.');

    const username = page.querySelector<HTMLInputElement>('#username')!;
    username.value = 'testuser';
    username.dispatchEvent(new Event('input', { bubbles: true }));
    submitButton.click();
    await fixture.whenStable();
    expect(feedback.textContent).toContain('Bitte gib Benutzername und Passwort ein.');

    const password = page.querySelector<HTMLInputElement>('#password')!;
    password.value = 'testpassword';
    password.dispatchEvent(new Event('input', { bubbles: true }));
    submitButton.click();
    await fixture.whenStable();
    expect(feedback.textContent).toContain('Formular vollständig.');
  });
});
