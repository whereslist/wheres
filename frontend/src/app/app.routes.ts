import {Routes} from '@angular/router';

import {authGuard} from './core/data-access/auth.guard';
import {HomeComponent} from './core/feature/home/home.component';
import {FeedComponent} from './core/feature/feed/feed.component';
import {LoginComponent} from './authentication/feature/login/login.component';
import {CreateAccountComponent} from './account/feature/create-account/create-account.component';
import {CategoryComponent} from './category/feature/category/category.component';
import {SearchOverviewComponent} from "./search/feature/search-overview/search-overview.component";
import {ProfilePersonComponent} from './profile/feature/profile-person/profile-person.component';
import {ProfileOperatorComponent} from './profile/feature/profile-operator/profile-operator.component';
import {FindAccountComponent} from './core/feature/find-account/find-account.component';
import {QuestionsValidationComponent} from './core/feature/questions-validation/questions-validation.component';
import {ChangePasswordComponent} from './core/feature/change-password/change-password.component';
import {AboutComponent} from './core/ui/about/about.component';
import {PageNotFoundComponent} from './core/ui/page-not-found/page-not-found.component';
import {profileRedirectGuard} from "./core/data-access/profile-redirect.guard";
import {aliasTypeResolver} from "./core/data-access/alias-type.resolver";

export const APP_ROUTES: Routes = [
  {
    path: 'search', title: 'Search', component: SearchOverviewComponent, canActivate: [authGuard],
    data: {isPublic: true, layout: 'main'}
  },
  {
    path: 'categories', title: 'Categories', component: CategoryComponent, canActivate: [authGuard],
    data: {isPublic: true, layout: 'public'}
  },
  {
    path: 'login', title: 'Login', component: LoginComponent, canActivate: [authGuard],
    data: {layout: 'public'}
  },
  {
    path: 'register', title: 'Register', component: CreateAccountComponent, canActivate: [authGuard],
    data: {layout: 'public'}
  },
  {
    path: 'find-account', title: 'Find account', component: FindAccountComponent, canActivate: [authGuard],
    data: {layout: 'public'}
  },
  {
    path: 'questions-validation',
    title: 'Questions validation',
    component: QuestionsValidationComponent,
    canActivate: [authGuard],
    data: {layout: 'public'}
  },
  {
    path: 'change-password', title: 'Change password', component: ChangePasswordComponent, canActivate: [authGuard],
    data: {layout: 'public'}
  },
  {
    path: 'page-not-found', title: 'Page not found', component: PageNotFoundComponent, canActivate: [authGuard],
    data: {layout: 'public'}
  },
  {
    path: 'create',
    loadChildren: () => import('./creations/create.routes').then(r => r.CREATE_ROUTES),
    canActivateChild: [authGuard],
    data: {isLoggedInRequired: true, layout: 'main'}
  },
  {
    path: 'my-creations',
    loadChildren: () => import('./creations/creations.routes').then(r => r.CREATION_ROUTES),
    canActivateChild: [authGuard],
    data: {isLoggedInRequired: true, layout: 'public'}
  },
  {
    path: 'settings',
    loadChildren: () => import('./setting/settings.routes').then(r => r.SETTINGS_ROUTES),
    canActivateChild: [authGuard],
    data: {isLoggedInRequired: true, layout: 'settings'}
  },
  {
    path: 'feed', title: 'Feed', component: FeedComponent, canActivate: [authGuard],
    data: {isLoggedInRequired: true, layout: 'main'}
  },
  {
    path: 'profile', title: 'Profile', component: ProfilePersonComponent, canActivate: [profileRedirectGuard],
    data: {isLoggedInRequired: true, layout: 'main'}
  },
  {
    path: 'about', title: 'Wheres', component: AboutComponent, canActivate: [authGuard]
  },
  {
    path: 'home', title: 'Wheres', component: HomeComponent, canActivate: [authGuard],
    data: {layout: 'main'}
  },
  {
    path: ':aliasName', title: 'Profile', component: ProfileOperatorComponent, canActivate: [authGuard],
    resolve: {
      aliasType: aliasTypeResolver
    },
    data: {isPublic: true, layout: 'main'}
  },
  {
    path: '', title: 'Wheres', component: AboutComponent, canActivate: [authGuard],
  },
  {
    path: '**', component: PageNotFoundComponent, canActivate: [authGuard],
    data: {isPublic: true, layout: 'public'}
  }
];
