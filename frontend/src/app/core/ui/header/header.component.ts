import {Component, inject, OnInit} from '@angular/core';
import { MatToolbarModule } from '@angular/material/toolbar';

import { CommonModule } from '@angular/common';
import {ActivatedRoute, NavigationEnd, Router, RouterLink} from '@angular/router';
import { SearchInputComponent } from '../../../search/feature/search-input/search-input.component';
import { WheresLogoComponent } from 'src/app/shared/ui/wheres-logo/wheres-logo.component';
import {MatButton, MatButtonModule} from "@angular/material/button";
import {MatDivider, MatDividerModule} from "@angular/material/divider";
import {MatMenuItem, MatMenuModule} from "@angular/material/menu";
import {AuthService} from "../../data-access/auth.service";
import {MatIconModule} from "@angular/material/icon";
import {ThemeService} from "../../../shared/data-access/theme.service";
import {MatSlideToggleModule} from "@angular/material/slide-toggle";
import {AvatarComponent} from "../avatar/avatar.component";

@Component({
  selector: 'wheres-header',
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
    MatIconModule,
    MatSlideToggleModule,
    AvatarComponent
  ],
  templateUrl: './header.component.html',
  styleUrl: './header.component.css'
})
export class HeaderComponent implements OnInit {

  private authService = inject(AuthService);
  themeService: ThemeService = inject(ThemeService);

  query!: string;
  isLoggedIn: boolean = false;
  isLoading = false;
  currentRoute: string = '';
  pedro = 'pedro'; // TODO passar o nome via input
  photo = undefined; // TODO passar a foto via input

  constructor(private router: Router,
              private route: ActivatedRoute) { }

  ngOnInit(): void {

    this.currentRoute = this.router.url;

    this.authService.isAuth().subscribe(isAuth => {
      this.isLoading = true;
      this.isLoggedIn = isAuth;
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

  toggleTheme(): void {
    this.themeService.updateTheme();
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
