import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';

import { LoginComponent } from './core/feature/login/login.component';
import { HomeComponent } from './core/feature/home/home.component';
import { CategoryComponent } from './core/feature/category/category.component';
import { RegistrationComponent } from './core/feature/registration/registration.component';
import { authGuard } from './core/data-access/auth.guard';
import { PageNotFoundComponent } from './core/ui/page-not-found/page-not-found.component';

const routes: Routes = [
  { path: 'login', title: 'Login', component: LoginComponent, canActivate: [authGuard], data: { showSearchInput: false } },
  { path: 'register', title: 'Registration', component: RegistrationComponent, canActivate: [authGuard] },
  { path: 'categories', title: 'Categories', component: CategoryComponent },
  { path: '', title: 'Wheres', component: HomeComponent },
  {path: '**', component: PageNotFoundComponent}
];

@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule]
})
export class AppRoutingModule { }
