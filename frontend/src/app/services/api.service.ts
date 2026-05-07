import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';

@Injectable({
  providedIn: 'root'
})
export class ApiService {
  private http = inject(HttpClient);
  private baseUrl = 'http://localhost:8081/api';

  getAdminStats() {
    return this.http.get<any>(`${this.baseUrl}/admin/stats`);
  }

  getClientDashboard() {
    return this.http.get<any>(`${this.baseUrl}/client/dashboard`);
  }

  getClientTransactions() {
    return this.http.get<any[]>(`${this.baseUrl}/client/transactions`);
  }

  quickTransfer(payload: {recipient: string, amount: number}) {
    return this.http.post<any>(`${this.baseUrl}/client/transfer`, payload);
  }

  getTransferUsers() {
    return this.http.get<any[]>(`${this.baseUrl}/client/users`);
  }

  getAdminUsers() {
    return this.http.get<any[]>(`${this.baseUrl}/admin/users`);
  }

  updateAdminUser(userId: number, payload: any) {
    return this.http.put<any>(`${this.baseUrl}/admin/users/${userId}`, payload);
  }

  getNudges() {
    return this.http.get<any[]>(`${this.baseUrl}/client/nudges`);
  }

  generateNudge() {
    return this.http.post<any>(`${this.baseUrl}/client/nudges/generate`, {});
  }

  updateProfile(payload: any) {
    return this.http.put<any>(`${this.baseUrl}/client/profile`, payload);
  }

  toggleUserStatus(userId: number) {
    return this.http.post<any>(`${this.baseUrl}/admin/users/${userId}/toggle-status`, {});
  }
}
