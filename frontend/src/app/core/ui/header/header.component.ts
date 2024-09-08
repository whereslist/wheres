import {Component, inject, OnInit} from '@angular/core';
import { MatToolbarModule } from '@angular/material/toolbar';

import { CommonModule } from '@angular/common';
import {ActivatedRoute, NavigationEnd, Router, RouterLink} from '@angular/router';
import { SearchInputComponent } from '../../../shared/feature/search-input/search-input.component';
import { WheresLogoComponent } from 'src/app/shared/ui/wheres-logo/wheres-logo.component';
import {MatButton, MatButtonModule} from "@angular/material/button";
import {MatDivider, MatDividerModule} from "@angular/material/divider";
import {MatMenuItem, MatMenuModule} from "@angular/material/menu";
import {AuthService} from "../../data-access/auth.service";
import {MatIconModule} from "@angular/material/icon";

@Component({
  selector: 'header',
  standalone: true,
  imports: [
    CommonModule,
    MatToolbarModule,
    SearchInputComponent,
    WheresLogoComponent,
    RouterLink,
    MatButton,
    MatDivider,
    MatMenuItem,
    MatButtonModule,
    MatMenuModule,
    MatDividerModule,
    MatIconModule
  ],
  templateUrl: './header.component.html',
  styleUrl: './header.component.css'
})
export class HeaderComponent implements OnInit {
  query!: string;
  isLoggedIn: boolean = false;
  isLoading = false;
  currentRoute: string = '';
  private authService = inject(AuthService);

  constructor(private router: Router,
              private route: ActivatedRoute) { }

  ngOnInit(): void {

    this.currentRoute = this.router.url;

    this.authService.isAuth().subscribe(isAuth => {
      console.log('Antes isLoggedIn', this.isLoggedIn);
      console.log('Antes isLoading', this.isLoading);
      this.isLoading = true;
      this.isLoggedIn = isAuth;
      console.log('Depois isLoggedIn', this.isLoggedIn);
      console.log('Depois isLoading', this.isLoading);
    });


    this.router.events.subscribe(event => {
      if (event instanceof NavigationEnd) {
        this.currentRoute = this.router.url;
        this.mustShowSearchInput();
      }
    })

    this.route.queryParams.subscribe(params => {
      if(params){
        this.query = params['q'];
      }
    });
  }

  mustShowSearchInput(): boolean {
    const currentRoute = this.currentRoute;
    const prohibitedRoutes = ['/login', '/register', '/find-account', '/questions-validation', '/change-password', '/create'];

    return currentRoute !== '/' && !prohibitedRoutes.some(route => currentRoute.startsWith(route));
  }

  mustShowTitle(): boolean {
    return this.currentRoute !== '/';
  }

  goToHome(): void {
    window.location.href = '/';
  }

  mustShowLoginLink(): boolean {
    return this.currentRoute !== '/login';
  }

  mustShowRegisterLink(): boolean {
    return this.currentRoute !== '/register';
  }

  mustShowMyCreationsLink(): boolean {
    return !this.currentRoute.startsWith('/my-creations');
  }

  mustShowCreateLink(): boolean {
    return !this.currentRoute.startsWith('/create');
  }

  mustShowSettingsLink(): boolean {
    return !this.currentRoute.startsWith('/settings');
  }

  logout(): void {
    this.authService.logout().subscribe(() => {
      localStorage.clear();
      window.location.href = '/login';
    });
  }

}
