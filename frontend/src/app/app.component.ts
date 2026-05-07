import { Component, inject, OnInit } from '@angular/core';
import { RouterOutlet, RouterLink, RouterLinkActive } from '@angular/router';
import { AuthService } from './services/auth.service';
import { CommonModule, DOCUMENT } from '@angular/common';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet, RouterLink, RouterLinkActive, CommonModule],
  templateUrl: './app.component.html',
  styleUrl: './app.component.scss'
})
export class AppComponent implements OnInit {
  authService = inject(AuthService);
  private document = inject(DOCUMENT);

  lightMode = false;

  get role() {
    return this.authService.getRole();
  }

  ngOnInit() {
    const saved = localStorage.getItem('ana_theme');
    this.lightMode = saved === 'light';
    this.applyTheme();
  }

  toggleTheme() {
    this.lightMode = !this.lightMode;
    localStorage.setItem('ana_theme', this.lightMode ? 'light' : 'dark');
    this.applyTheme();
  }

  private applyTheme() {
    if (this.lightMode) {
      this.document.body.classList.add('light-theme');
      this.document.body.classList.remove('dark-theme');
    } else {
      this.document.body.classList.add('dark-theme');
      this.document.body.classList.remove('light-theme');
    }
  }

  logout() {
    this.authService.logout();
  }
}
