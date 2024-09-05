import { Routes } from '@angular/router';

import { CategoryComponent } from './categories/feature/category/category.component';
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
import { AboutComponent } from './core/ui/about/about.component';
import { PersonProfileComponent } from './persons/feature/person-profile/person-profile.component';
import {SearchOverviewComponent} from "./search/feature/search-overview/search-overview.component";
import {queryGuard} from "./search/data-access/query.guard";

export const APP_ROUTES: Routes = [
  { path: 'search', title: 'Search / Wheres', component: SearchOverviewComponent, canActivate: [queryGuard] },
  { path: 'categories', title: 'Categories / Wheres', component: CategoryComponent },
	{ path: 'login', title: 'Login / Wheres', component: LoginComponent, canActivate: [authGuard] },
	{ path: 'register', title: 'Register / Wheres', component: RegisterComponent, canActivate: [authGuard] },
	{ path: 'find-account', title: 'Find account', component: FindAccountComponent, canActivate: [authGuard] },
  { path: 'about', title: 'About / Wheres', component: AboutComponent, canActivate: [authGuard] },
	{ path: 'questions-validation', title: 'Questions validation', component: QuestionsValidationComponent, canActivate: [authGuard, securityDetailGuard] },
	{ path: 'change-password', title: 'Change password', component: ChangePasswordComponent, canActivate: [authGuard, securityDetailGuard] },
	{ path: 'my-creations', loadChildren: () => import('./creations/creations.routes').then(r => r.CREATION_ROUTES), canActivateChild: [loggedInGuard] },
	{ path: 'settings', loadChildren: () => import('./settings/settings.routes').then(r => r.SETTINGS_ROUTES), canActivateChild: [loggedInGuard] },
	{ path: 'create', loadChildren: () => import('./core/create.routes').then(r => r.CREATE_ROUTES), canActivateChild: [loggedInGuard] },
	{ path: 'profile', title: 'Profile', component: PersonProfileComponent, canActivate: [loggedInGuard] },
	{ path: 'page-not-found', title: 'Page not found', component: PageNotFoundComponent },
	{ path: ':aliasName', title: 'Profile', component: ProfileComponent },
	{ path: '', title: 'Wheres', component: HomeComponent },
	{ path: '**', title: 'Page not found', component: PageNotFoundComponent }
];
