import {Routes} from '@angular/router';

import {CategoryComponent} from './categories/feature/category/category.component';
import {authGuard} from './core/data-access/auth.guard';
import {HomeComponent} from './core/feature/home/home.component';
import {LoginComponent} from './core/feature/login/login.component';
import {PageNotFoundComponent} from './core/ui/page-not-found/page-not-found.component';
import {FindAccountComponent} from './core/feature/find-account/find-account.component';
import {RegisterComponent} from './core/feature/register/register.component';
import {securityDetailGuard} from './core/data-access/security-detail.guard';
import {QuestionsValidationComponent} from './core/feature/questions-validation/questions-validation.component';
import {ChangePasswordComponent} from './core/feature/change-password/change-password.component';
import {ProfileOperatorComponent} from './profile/feature/profile-operator/profile-operator.component';
import {AboutComponent} from './core/ui/about/about.component';
import {ProfilePersonComponent} from './profile/feature/profile-person/profile-person.component';
import {SearchOverviewComponent} from "./search/feature/search-overview/search-overview.component";
import {FeedComponent} from "./core/feature/feed/feed.component";

export const APP_ROUTES: Routes = [
  {
    path: 'search',
    title: 'Search',
    component: SearchOverviewComponent,
    canActivate: [authGuard],
    data: {isPublic: true}
  },
  {
    path: 'feed',
    title: 'Feed',
    component: FeedComponent,
    canActivate: [authGuard],
    data: {isLoggedInRequired: true}
  },
  {
    path: 'categories',
    title: 'Categories',
    component: CategoryComponent,
    canActivate: [authGuard],
    data: {isPublic: true}
  },
  {
    path: 'login',
    title: 'Login',
    component: LoginComponent,
    canActivate: [authGuard],
  },
  {
    path: 'register',
    title: 'Register',
    component: RegisterComponent,
    canActivate: [authGuard],
  },
  {
    path: 'find-account',
    title: 'Find account',
    component: FindAccountComponent,
    canActivate: [authGuard],
  },
  {
    path: 'about',
    title: 'Wheres',
    component: AboutComponent,
    canActivate: [authGuard],
  },
  {
    path: 'questions-validation',
    title: 'Questions validation',
    component: QuestionsValidationComponent,
    canActivate: [authGuard, securityDetailGuard],
  },
  {
    path: 'change-password',
    title: 'Change password',
    component: ChangePasswordComponent,
    canActivate: [authGuard, securityDetailGuard],
  },
  {
    path: 'my-creations',
    loadChildren: () => import('./creations/creations.routes').then(r => r.CREATION_ROUTES),
    canActivateChild: [authGuard],
    data: {isLoggedInRequired: true}
  },
  {
    path: 'create',
    loadChildren: () => import('./core/create.routes').then(r => r.CREATE_ROUTES),
    canActivateChild: [authGuard],
    data: {isLoggedInRequired: true}
  },
  {
    path: 'settings',
    loadChildren: () => import('./settings/settings.routes').then(r => r.SETTINGS_ROUTES),
    canActivateChild: [authGuard],
    data: {isLoggedInRequired: true}
  },
  {
    path: 'profile',
    title: 'Profile',
    component: ProfilePersonComponent,
    canActivate: [authGuard],
    data: {isLoggedInRequired: true}
  },
  {
    path: 'page-not-found',
    title: 'Page not found',
    component: PageNotFoundComponent,
    canActivate: [authGuard]
  },
  {
    path: ':aliasName',
    title: 'Profile',
    component: ProfileOperatorComponent,
    canActivate: [authGuard],
    data: {isPublic: true}
  },
  {
    path: '',
    title: 'Wheres',
    component: HomeComponent,
    canActivate: [authGuard],
  },
  {
    path: '**',
    title: 'Page not found',
    component: PageNotFoundComponent,
    canActivate: [authGuard],
    data: {isPublic: true}
  }
];
