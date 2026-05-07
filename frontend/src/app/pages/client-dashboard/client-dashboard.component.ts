import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { ApiService } from '../../services/api.service';

@Component({
  selector: 'app-client-dashboard',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './client-dashboard.component.html'
})
export class ClientDashboardComponent implements OnInit {
  private apiService = inject(ApiService);

  customer: any = null;
  transactions: any[] = [];
  nudges: any[] = [];
  isGeneratingNudge = false;

  selectedCardId = 'platinum';

  readonly cards = [
    { id: 'platinum', label: 'ANA Platinum', maskedPan: '**** 4521', network: 'Visa',       color: 'from-slate-700 to-slate-900' },
    { id: 'debit',    label: 'Daily Debit',   maskedPan: '**** 1089', network: 'Mastercard', color: 'from-blue-700 to-indigo-900' }
  ];

  readonly bankingProducts = [
    { name: 'Savings Vault',    detail: '2.8% p.a. — Auto top-up enabled',           status: 'Active' },
    { name: 'Travel Insurance', detail: 'Worldwide coverage up to $50,000',           status: 'Active' },
    { name: 'Investment Plan',  detail: 'Balanced ETF portfolio — Monthly deposit',   status: 'Pending Review' }
  ];

  ngOnInit() {
    this.apiService.getClientDashboard().subscribe({ next: (res) => this.customer = res });
    this.apiService.getClientTransactions().subscribe({ next: (res) => this.transactions = res || [] });
    this.apiService.getNudges().subscribe({ next: (res) => this.nudges = res || [] });
  }

  generateNudge() {
    this.isGeneratingNudge = true;
    this.apiService.generateNudge().subscribe({
      next: (nudge) => { this.nudges.unshift(nudge); this.isGeneratingNudge = false; },
      error: () => this.isGeneratingNudge = false
    });
  }

  get recentTransactions() {
    return [...this.transactions]
      .sort((a, b) => new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime())
      .slice(0, 5);
  }

  get thisMonthIncome() {
    const now = new Date();
    return this.transactions
      .filter(t => { const d = new Date(t.createdAt); return t.type === 'INCOME' && d.getMonth() === now.getMonth() && d.getFullYear() === now.getFullYear(); })
      .reduce((s, t) => s + Number(t.amount), 0);
  }

  get thisMonthExpense() {
    const now = new Date();
    return this.transactions
      .filter(t => { const d = new Date(t.createdAt); return t.type === 'EXPENSE' && d.getMonth() === now.getMonth() && d.getFullYear() === now.getFullYear(); })
      .reduce((s, t) => s + Number(t.amount), 0);
  }

  get riskScore(): number { return Number(this.customer?.creditScore) || 600; }

  get riskLevelLabel(): string {
    if (this.riskScore >= 750) return 'Low Risk';
    if (this.riskScore >= 650) return 'Medium Risk';
    return 'High Risk';
  }

  get riskLevelClass(): string {
    if (this.riskScore >= 750) return 'text-emerald-300';
    if (this.riskScore >= 650) return 'text-amber-300';
    return 'text-rose-300';
  }

  get selectedCard() { return this.cards.find(c => c.id === this.selectedCardId) || this.cards[0]; }
}
