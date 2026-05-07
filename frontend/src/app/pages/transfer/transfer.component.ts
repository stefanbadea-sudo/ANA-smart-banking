import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../../services/api.service';

@Component({
  selector: 'app-transfer',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './transfer.component.html'
})
export class TransferComponent implements OnInit {
  private apiService = inject(ApiService);

  availableUsers: any[] = [];
  recentTransfers: any[] = [];

  recipientQuery = '';
  selectedRecipient: any = null;
  amount: number | null = null;

  transferError = '';
  transferSuccess = '';
  userLookupInfo = '';
  userLookupError = '';
  loading = false;

  ngOnInit() {
    this.apiService.getTransferUsers().subscribe(res => this.availableUsers = res || []);
    this.loadRecentTransfers();
  }

  loadRecentTransfers() {
    this.apiService.getClientTransactions().subscribe(res => {
      this.recentTransfers = (res || [])
        .filter((t: any) => t.type === 'EXPENSE' && t.description?.startsWith('Transfer to'))
        .slice(0, 6);
    });
  }

  get filteredRecipients() {
    if (!this.recipientQuery.trim()) return [];
    const q = this.recipientQuery.toLowerCase();
    return this.availableUsers.filter(u =>
      u.email.toLowerCase().includes(q) || (u.surname || '').toLowerCase().includes(q)
    );
  }

  selectRecipient(user: any) {
    this.selectedRecipient = user;
    this.recipientQuery = `${user.surname || user.email} <${user.email}>`;
    this.userLookupInfo = `Destinatar selectat: ${user.surname || user.email}`;
    this.userLookupError = '';
  }

  doTransfer() {
    this.transferError = '';
    this.transferSuccess = '';

    if (!this.selectedRecipient?.email) {
      this.transferError = 'Selectează un destinatar din lista de sugestii.';
      return;
    }
    if (!this.amount || this.amount <= 0) {
      this.transferError = 'Introdu o sumă validă mai mare decât 0.';
      return;
    }

    this.loading = true;
    this.apiService.quickTransfer({ recipient: this.selectedRecipient.email, amount: this.amount }).subscribe({
      next: () => {
        this.transferSuccess = `Transfer de $${this.amount?.toFixed(2)} către ${this.selectedRecipient.surname || this.selectedRecipient.email} realizat cu succes!`;
        this.recipientQuery = '';
        this.selectedRecipient = null;
        this.amount = null;
        this.userLookupInfo = '';
        this.loading = false;
        this.loadRecentTransfers();
      },
      error: (err) => {
        this.transferError = err.error?.message || 'Transfer eșuat. Verifică soldul disponibil.';
        this.loading = false;
      }
    });
  }
}
