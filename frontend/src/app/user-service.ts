import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { firstValueFrom } from 'rxjs';

export interface FriendCodeResponse {
  friendCode: string | null;
  expiresAt: string | null;
  codeExists: boolean;
}

@Injectable({
  providedIn: 'root',
})
export class UserService {
  private readonly http = inject(HttpClient);
  private readonly friendCodeUrl = '/api/user/friendCode';

  getFriendCode(): Promise<FriendCodeResponse> {
    return firstValueFrom(this.http.get<FriendCodeResponse>(this.friendCodeUrl));
  }

  createFriendCode(): Promise<FriendCodeResponse> {
    return firstValueFrom(this.http.post<FriendCodeResponse>(this.friendCodeUrl, null));
  }

  deleteFriendCode(): Promise<FriendCodeResponse> {
    return firstValueFrom(this.http.delete<FriendCodeResponse>(this.friendCodeUrl));
  }
}
