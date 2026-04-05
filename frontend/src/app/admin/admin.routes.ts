import { Routes } from '@angular/router';

export const ADMIN_ROUTES: Routes = [
  {
    path: '',
    redirectTo: 'ingestion',
    pathMatch: 'full'
  },
  {
    path: 'ingestion',
    title: 'Data Ingestion',
    loadComponent: () => import('./feature/admin-dashboard/admin-dashboard.component').then(m => m.AdminDashboardComponent)
  }
];
