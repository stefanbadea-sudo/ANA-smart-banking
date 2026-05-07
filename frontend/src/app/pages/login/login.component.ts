import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './login.component.html'
})
export class LoginComponent {
  private fb = inject(FormBuilder);
  private authService = inject(AuthService);
  private router = inject(Router);

  loginForm = this.fb.group({
    email: ['admin@ana.ro', [Validators.required, Validators.email]],
    password: ['admin', Validators.required],
    surname: [''],
    age: [null as number | null],
    geography: ['France'],
    gender: ['Female'],
    estimatedSalary: [null as number | null],
    balance: [null as number | null]
  });

  isLoginMode = true;

  constructor() {
    this.applyModeValidators();
  }

  toggleMode() {
    this.isLoginMode = !this.isLoginMode;
    this.applyModeValidators();
  }

  onSubmit() {
    if (this.loginForm.valid) {
      if (this.isLoginMode) {
        const loginPayload = {
          email: this.loginForm.value.email,
          password: this.loginForm.value.password
        };
        this.authService.login(loginPayload).subscribe({
          next: () => {
             if (this.loginForm.value.email?.includes('admin')) {
               this.authService.saveRole('ADMIN');
               this.router.navigate(['/admin']);
             } else {
               this.authService.saveRole('USER');
               this.router.navigate(['/client']);
             }
          },
          error: (err) => alert('Login failed: ' + err.message)
        });
      } else {
         const val = this.loginForm.value;
         if (!val.surname || !val.age || !val.geography || !val.gender || val.estimatedSalary == null || val.balance == null) {
            alert('Please fill out all registration fields for banking profile.');
            return;
         }

         const payload = {
            ...val,
            role: val.email?.includes('admin') ? 'ADMIN' : 'USER'
         };
         this.authService.register(payload).subscribe({
            next: (res) => {
               this.authService.saveToken(res.token);
               this.authService.saveRole(payload.role);
               this.router.navigate([payload.role === 'ADMIN' ? '/admin' : '/client']);
            },
            error: () => alert('Registration failed')
         });
      }
    }
  }

  private applyModeValidators() {
    const registrationFields = ['surname', 'age', 'geography', 'gender', 'estimatedSalary', 'balance'] as const;

    for (const field of registrationFields) {
      const control = this.loginForm.get(field);
      if (!control) {
        continue;
      }

      if (this.isLoginMode) {
        control.clearValidators();
      } else {
        switch (field) {
          case 'age':
            control.setValidators([Validators.required, Validators.min(18), Validators.max(120)]);
            break;
          case 'estimatedSalary':
          case 'balance':
            control.setValidators([Validators.required, Validators.min(0)]);
            break;
          default:
            control.setValidators([Validators.required]);
        }
      }

      control.updateValueAndValidity({ emitEvent: false });
    }
  }
}
