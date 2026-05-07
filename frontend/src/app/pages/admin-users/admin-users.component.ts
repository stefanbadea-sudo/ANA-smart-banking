import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../../services/api.service';

@Component({
  selector: 'app-admin-users',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './admin-users.component.html'
})
export class AdminUsersComponent implements OnInit {
  private apiService = inject(ApiService);

  users: any[] = [];
  filteredUsers: any[] = [];
  editingUser: any = null;
  editError = '';
  editSuccess = '';
  userSearch = '';
  userLookupInfo = '';
  userLookupError = '';
  loading = true;

  ngOnInit() {
    this.loadUsers();
  }

  loadUsers() {
    this.apiService.getAdminUsers().subscribe({
      next: (users) => {
        this.users = users || [];
        this.filteredUsers = [...this.users];
        this.loading = false;
      },
      error: () => this.loading = false
    });
  }

  applyUserFilter(query: string) {
    const q = (query || '').toLowerCase();
    this.filteredUsers = this.users.filter(u =>
      !q || u.email.toLowerCase().includes(q) || (u.surname || '').toLowerCase().includes(q)
    );
  }

  lookupUserOnEnter() {
    this.userLookupError = '';
    this.userLookupInfo = '';
    const q = (this.userSearch || '').trim().toLowerCase();
    if (!q) { this.userLookupError = 'Introduceți un nume sau email.'; return; }
    const found = this.users.find(u =>
      (u.email || '').toLowerCase().includes(q) || (u.surname || '').toLowerCase().includes(q)
    );
    if (!found) { this.userLookupError = 'Utilizatorul nu a fost găsit.'; return; }
    this.editingUser = { ...found };
    this.userLookupInfo = `Utilizator găsit: ${found.email}`;
  }

  startEdit(user: any) {
    this.editingUser = { ...user };
    this.editError = '';
    this.editSuccess = '';
  }

  cancelEdit() {
    this.editingUser = null;
    this.editError = '';
    this.editSuccess = '';
  }

  saveUser() {
    if (!this.editingUser?.userId) return;
    this.apiService.updateAdminUser(this.editingUser.userId, {
      email: this.editingUser.email,
      role: this.editingUser.role,
      surname: this.editingUser.surname,
      age: Number(this.editingUser.age || 0),
      geography: this.editingUser.geography,
      segment: this.editingUser.segment,
      balance: Number(this.editingUser.balance || 0),
      isActiveMember: this.editingUser.isActiveMember,
      hasCrCard: this.editingUser.hasCrCard,
      estimatedSalary: Number(this.editingUser.estimatedSalary || 0)
    }).subscribe({
      next: () => {
        this.editSuccess = 'Utilizatorul a fost actualizat.';
        this.editError = '';
        this.loadUsers();
        this.cancelEdit();
      },
      error: (err) => {
        this.editError = err?.error?.message || 'Eroare la actualizare.';
      }
    });
  }

  toggleStatus(user: any) {
    this.apiService.toggleUserStatus(user.userId).subscribe({
      next: (updated) => {
        const idx = this.users.findIndex(u => u.userId === user.userId);
        if (idx !== -1) this.users[idx] = updated;
        this.applyUserFilter(this.userSearch);
      },
      error: (err) => console.error('Toggle status failed', err)
    });
  }
}
