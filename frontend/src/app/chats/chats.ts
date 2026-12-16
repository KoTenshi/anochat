import { Component } from '@angular/core';
import { Sidebar } from './sidebar/sidebar';
import { ChatWindow } from './chat-window/chat-window';

@Component({
  selector: 'app-chats',
  imports: [Sidebar, ChatWindow],
  templateUrl: './chats.html',
  styleUrl: './chats.css',
})
export class Chats {}
