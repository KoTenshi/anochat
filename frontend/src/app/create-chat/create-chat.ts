import { Component, inject, signal } from '@angular/core';
import { UserService } from '../user-service';

@Component({
  selector: 'app-create-chat',
  imports: [],
  templateUrl: './create-chat.html',
  styleUrl: './create-chat.css',
})
export class CreateChat {
  private readonly userService = inject(UserService);

  protected readonly currentFriendCode = signal("");
  protected readonly friendCodeIsGeneratedAndNotExpired = signal(false);
}
