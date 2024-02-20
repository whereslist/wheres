import { Routes } from '@angular/router';
import { LoginComponent } from './core/feature/login/login.component';
import { authGuard } from './core/data-access/auth.guard';
import { RegistrationComponent } from './accounts/registration/registration.component';
import { CategoryComponent } from './categories/category.component';
import { HomeComponent } from './core/feature/home/home.component';
import { PageNotFoundComponent } from './core/ui/page-not-found/page-not-found.component';

export const APP_ROUTES: Routes = [
	{ path: 'login', title: 'Login', component: LoginComponent, canActivate: [authGuard], data: { showSearchInput: false } },
	{ path: 'register', title: 'Registration', component: RegistrationComponent, canActivate: [authGuard] },
	{ path: 'categories', title: 'Categories', component: CategoryComponent },
	{ path: 'my-account', loadChildren: () => import('./accounts/accounts.routes').then(r => r.ACCOUNT_ROUTES) },
	{ path: '', title: 'Wheres', component: HomeComponent },
	{ path: '**', title: 'Page not found', component: PageNotFoundComponent }
];