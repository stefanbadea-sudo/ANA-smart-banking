import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../../services/api.service';

@Component({
  selector: 'app-profile',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './profile.component.html'
})
export class ProfileComponent implements OnInit {
  private apiService = inject(ApiService);

  customer: any = null;
  editMode = false;
  saving = false;
  saveSuccess = '';
  saveError = '';

  draft: any = {};

  ngOnInit() {
    this.apiService.getClientDashboard().subscribe(res => {
      this.customer = res;
      this.resetDraft();
    });
  }

  resetDraft() {
    this.draft = {
      surname: this.customer?.surname || '',
      age: this.customer?.age || null,
      geography: this.customer?.geography || '',
      gender: this.customer?.gender || '',
      estimatedSalary: this.customer?.estimatedSalary || null
    };
  }

  startEdit() {
    this.editMode = true;
    this.saveSuccess = '';
    this.saveError = '';
    this.resetDraft();
  }

  cancelEdit() {
    this.editMode = false;
    this.saveSuccess = '';
    this.saveError = '';
  }

  save() {
    this.saving = true;
    this.saveSuccess = '';
    this.saveError = '';
    this.apiService.updateProfile(this.draft).subscribe({
      next: (updated) => {
        this.customer = updated;
        this.editMode = false;
        this.saving = false;
        this.saveSuccess = 'Profilul a fost actualizat cu succes.';
      },
      error: (err) => {
        this.saveError = err.error?.message || 'Eroare la salvare.';
        this.saving = false;
      }
    });
  }
}
