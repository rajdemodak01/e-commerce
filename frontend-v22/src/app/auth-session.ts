import { Injectable, signal } from '@angular/core';
import { TokenResponse } from './store-api.service';

@Injectable({ providedIn: 'root' })
export class AuthSession {
  private readonly tokens = signal<TokenResponse | null>(null);

  readonly accessToken = () => this.tokens()?.accessToken ?? null;
  readonly refreshToken = () => this.tokens()?.refreshToken ?? null;

  start(tokens: TokenResponse): void {
    this.tokens.set(tokens);
  }

  end(): void {
    this.tokens.set(null);
  }
}
