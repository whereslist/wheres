import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';

import { LoginComponent } from './core/feature/login/login.component';
import { HomeComponent } from './core/feature/home/home.component';
import { CategoryComponent } from './core/ui/category/category.component';
import { RegistrationComponent } from './core/feature/registration/registration.component';

const routes: Routes = [
  { path: 'login', title: 'Login', component: LoginComponent, data: { showSearchInput: false } },
  { path: 'register', title: 'Registration', component: RegistrationComponent },
  { path: 'categories', title: 'Categories', component: CategoryComponent },
  { path: '', title: 'WHERES', component: HomeComponent }
];

@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule]
})
export class AppRoutingModule { }
