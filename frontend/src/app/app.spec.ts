import { TestBed } from '@angular/core/testing';
import { By } from '@angular/platform-browser';
import { provideRouter, Router } from '@angular/router';
import { App } from './app';
import { routes } from './app.routes';
import { CreateChat } from './create-chat/create-chat';

describe('App', () => {
  it('renders CreateChat at /create-chat', async () => {
    TestBed.configureTestingModule({
      imports: [App],
      providers: [provideRouter(routes)],
    });
    const fixture = TestBed.createComponent(App);
    fixture.detectChanges();
    await TestBed.inject(Router).navigateByUrl('/create-chat');
    fixture.detectChanges();
    expect(fixture.debugElement.query(By.directive(CreateChat))).not.toBeNull();
  });
});
