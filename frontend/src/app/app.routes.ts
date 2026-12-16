import { Routes } from '@angular/router';
import {Login} from './login/login'
import {Signup} from './signup/signup'
import { Chats } from './chats/chats';

export const routes: Routes = [
  {
    path: '',
    redirectTo: 'login',
    pathMatch: 'full'
  },
  {
    path: 'login',
    component: Login
  },
  {
    path: 'signup',
    component: Signup
  },
  {
    path: 'chats',
    component: Chats
  }
];
