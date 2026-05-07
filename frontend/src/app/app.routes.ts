import { Routes } from '@angular/router';
import { LoginComponent } from './pages/login/login.component';
import { ClientDashboardComponent } from './pages/client-dashboard/client-dashboard.component';
import { TransactionsComponent } from './pages/transactions/transactions.component';
import { TransferComponent } from './pages/transfer/transfer.component';
import { ProfileComponent } from './pages/profile/profile.component';
import { StatementComponent } from './pages/statement/statement.component';
import { AdminDashboardComponent } from './pages/admin-dashboard/admin-dashboard.component';
import { AdminUsersComponent } from './pages/admin-users/admin-users.component';
import { authGuard } from './guards/auth.guard';
import { adminGuard } from './guards/admin.guard';

export const routes: Routes = [
  { path: '',           redirectTo: 'login', pathMatch: 'full' },
  { path: 'login',      component: LoginComponent },

  // Client routes
  { path: 'client',       component: ClientDashboardComponent, canActivate: [authGuard] },
  { path: 'transactions', component: TransactionsComponent,    canActivate: [authGuard] },
  { path: 'transfer',     component: TransferComponent,        canActivate: [authGuard] },
  { path: 'profile',      component: ProfileComponent,         canActivate: [authGuard] },
  { path: 'statement',    component: StatementComponent,       canActivate: [authGuard] },

  // Admin routes
  { path: 'admin',        component: AdminDashboardComponent, canActivate: [adminGuard] },
  { path: 'admin/users',  component: AdminUsersComponent,     canActivate: [adminGuard] },

  { path: '**', redirectTo: 'login' }
];
