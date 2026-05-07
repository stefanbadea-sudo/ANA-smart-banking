import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../../services/api.service';

@Component({
  selector: 'app-statement',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './statement.component.html'
})
export class StatementComponent implements OnInit {
  private apiService = inject(ApiService);

  allTransactions: any[] = [];
  loading = true;

  dateFrom = '';
  dateTo = '';

  ngOnInit() {
    const now = new Date();
    const firstDay = new Date(now.getFullYear(), now.getMonth(), 1);
    this.dateFrom = firstDay.toISOString().split('T')[0];
    this.dateTo = now.toISOString().split('T')[0];

    this.apiService.getClientTransactions().subscribe({
      next: (res) => { this.allTransactions = res || []; this.loading = false; },
      error: () => this.loading = false
    });
  }

  get filteredTransactions() {
    return this.allTransactions.filter(t => {
      const d = new Date(t.createdAt);
      const from = this.dateFrom ? new Date(this.dateFrom) : null;
      const to = this.dateTo ? new Date(this.dateTo + 'T23:59:59') : null;
      if (from && d < from) return false;
      if (to && d > to) return false;
      return true;
    }).sort((a, b) => new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime());
  }

  get periodIncome() {
    return this.filteredTransactions.filter(t => t.type === 'INCOME')
      .reduce((s, t) => s + Number(t.amount), 0);
  }

  get periodExpense() {
    return this.filteredTransactions.filter(t => t.type === 'EXPENSE')
      .reduce((s, t) => s + Number(t.amount), 0);
  }

  exportCSV() {
    const rows = [
      ['Data', 'Descriere', 'Categorie', 'Tip', 'Suma (USD)'],
      ...this.filteredTransactions.map(t => [
        new Date(t.createdAt).toLocaleDateString('ro-RO'),
        `"${t.description || ''}"`,
        t.category || '',
        t.type,
        Number(t.amount).toFixed(2)
      ])
    ];
    const csv = rows.map(r => r.join(',')).join('\n');
    const blob = new Blob(['\uFEFF' + csv], { type: 'text/csv;charset=utf-8;' });
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = `extras_cont_${this.dateFrom}_${this.dateTo}.csv`;
    a.click();
    URL.revokeObjectURL(url);
  }
}
