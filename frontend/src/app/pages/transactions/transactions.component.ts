import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../../services/api.service';

@Component({
  selector: 'app-transactions',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './transactions.component.html'
})
export class TransactionsComponent implements OnInit {
  private apiService = inject(ApiService);

  transactions: any[] = [];
  filterType: 'ALL' | 'INCOME' | 'EXPENSE' = 'ALL';
  sortBy: 'date-desc' | 'date-asc' | 'amount-desc' | 'amount-asc' = 'date-desc';
  searchText = '';
  loading = true;

  ngOnInit() {
    this.apiService.getClientTransactions().subscribe({
      next: (res) => { this.transactions = res || []; this.loading = false; },
      error: () => this.loading = false
    });
  }

  get displayedTransactions() {
    let txs = this.transactions;
    if (this.filterType !== 'ALL') txs = txs.filter(t => t.type === this.filterType);
    if (this.searchText.trim()) {
      const q = this.searchText.toLowerCase();
      txs = txs.filter(t =>
        t.description?.toLowerCase().includes(q) ||
        t.category?.toLowerCase().includes(q)
      );
    }
    return [...txs].sort((a, b) => {
      switch (this.sortBy) {
        case 'date-asc':    return new Date(a.createdAt).getTime() - new Date(b.createdAt).getTime();
        case 'date-desc':   return new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime();
        case 'amount-asc':  return Number(a.amount) - Number(b.amount);
        case 'amount-desc': return Number(b.amount) - Number(a.amount);
      }
    });
  }

  get totalIncome() {
    return this.transactions.filter(t => t.type === 'INCOME')
      .reduce((s, t) => s + Number(t.amount), 0);
  }

  get totalExpense() {
    return this.transactions.filter(t => t.type === 'EXPENSE')
      .reduce((s, t) => s + Number(t.amount), 0);
  }

  get thisMonthIncome() {
    const now = new Date();
    return this.transactions
      .filter(t => {
        const d = new Date(t.createdAt);
        return t.type === 'INCOME' && d.getMonth() === now.getMonth() && d.getFullYear() === now.getFullYear();
      })
      .reduce((s, t) => s + Number(t.amount), 0);
  }

  get thisMonthExpense() {
    const now = new Date();
    return this.transactions
      .filter(t => {
        const d = new Date(t.createdAt);
        return t.type === 'EXPENSE' && d.getMonth() === now.getMonth() && d.getFullYear() === now.getFullYear();
      })
      .reduce((s, t) => s + Number(t.amount), 0);
  }
}
