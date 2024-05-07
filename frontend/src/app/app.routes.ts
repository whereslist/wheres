import { Routes } from '@angular/router';

import { CategoryComponent } from './categories/category.component';
import { authGuard } from './core/data-access/auth.guard';
import { loggedInGuard } from './core/data-access/logged-in.guard';
import { HomeComponent } from './core/feature/home/home.component';
import { LoginComponent } from './core/feature/login/login.component';
import { PageNotFoundComponent } from './core/ui/page-not-found/page-not-found.component';
import { FindAccountComponent } from './core/feature/find-account/find-account.component';
import { RegisterComponent } from './core/feature/register/register.component';

import { securityDetailGuard } from './core/data-access/security-detail.guard';
import { QuestionsValidationComponent } from './core/feature/questions-validation/questions-validation.component';
import { ChangePasswordComponent } from './core/feature/change-password/change-password.component';
import { ProfileComponent } from './core/feature/profile/profile.component';
import { CreateComponent } from './core/ui/create/create.component';

export const APP_ROUTES: Routes = [
	{ path: 'login', title: 'Login', component: LoginComponent, canActivate: [authGuard] },
	{ path: 'register', title: 'Register', component: RegisterComponent, canActivate: [authGuard] },
	{ path: 'categories', title: 'Categories', component: CategoryComponent },
	{ path: 'find-account', title: 'Find account', component: FindAccountComponent, canActivate: [authGuard] },
	{ path: 'questions-validation', title: 'Questions validation', component: QuestionsValidationComponent, canActivate: [authGuard, securityDetailGuard] },
	{ path: 'change-password', title: 'Change password', component: ChangePasswordComponent, canActivate: [authGuard, securityDetailGuard] },
	{ path: 'my-account', loadChildren: () => import('./accounts/accounts.routes').then(r => r.ACCOUNT_ROUTES), canActivateChild: [loggedInGuard] },
	{ path: 'create', title: 'Create', component: CreateComponent, canActivate: [loggedInGuard] },
	{ path: 'page-not-found', title: 'Page not found', component: PageNotFoundComponent },
	{ path: ':aliasName', title: 'Profile', component: ProfileComponent },
	{ path: '', title: 'Wheres', component: HomeComponent },
	{ path: '**', title: 'Page not found', component: PageNotFoundComponent }
];