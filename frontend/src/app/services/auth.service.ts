import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { BehaviorSubject, tap } from 'rxjs';
import { Router } from '@angular/router';

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private http = inject(HttpClient);
  private router = inject(Router);
  private tokenKey = 'jwt_token';
  private roleKey = 'user_role';

  private isAuthenticated = new BehaviorSubject<boolean>(this.hasToken());
  isAuthenticated$ = this.isAuthenticated.asObservable();

  constructor() {}

  login(credentials: any) {
    return this.http.post<any>('http://localhost:8081/api/auth/login', credentials).pipe(
      tap(res => {
        this.saveToken(res.token);
        this.isAuthenticated.next(true);
      })
    );
  }

  register(userData: any) {
    return this.http.post<any>('http://localhost:8081/api/auth/register', userData);
  }

  logout() {
    localStorage.removeItem(this.tokenKey);
    localStorage.removeItem(this.roleKey);
    this.isAuthenticated.next(false);
    this.router.navigate(['/login']);
  }

  getToken(): string | null {
    return localStorage.getItem(this.tokenKey);
  }

  hasToken(): boolean {
    return !!this.getToken();
  }

  saveToken(token: string) {
    localStorage.setItem(this.tokenKey, token);
  }

  saveRole(role: string) {
    localStorage.setItem(this.roleKey, role);
  }

  getRole() {
    return localStorage.getItem(this.roleKey);
  }
}
