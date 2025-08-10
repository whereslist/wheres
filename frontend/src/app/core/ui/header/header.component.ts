import {Component, inject, OnInit} from '@angular/core';
import {MatToolbarModule} from '@angular/material/toolbar';

import {CommonModule} from '@angular/common';
import {ActivatedRoute, NavigationEnd, Router, RouterLink} from '@angular/router';
import {SearchInputComponent} from '../../../search/feature/search-input/search-input.component';
import {MatButton, MatButtonModule} from "@angular/material/button";
import {MatDivider, MatDividerModule} from "@angular/material/divider";
import {MatMenuItem, MatMenuModule} from "@angular/material/menu";
import {MatIconModule} from "@angular/material/icon";
import {ThemeService} from "../../../shared/data-access/theme.service";
import {MatSlideToggleModule} from "@angular/material/slide-toggle";
import {AvatarComponent} from "../avatar/avatar.component";
import {SharedAccountService} from "../../../account/data-access/shared-account.service";
import {NavigationService} from "../../../shared/data-access/navigation.service";
import {AuthenticationStatusDto} from "../../../authentication/data-access/model/authentication-status-dto";
import {MatTooltipModule} from "@angular/material/tooltip";
import {AuthenticationService} from "../../../authentication/data-access/authentication.service";

@Component({
    selector: 'wheres-header',
    imports: [
        CommonModule,
        MatToolbarModule,
        SearchInputComponent,
        RouterLink,
        MatButton,
        MatDivider,
        MatMenuItem,
        MatButtonModule,
        MatMenuModule,
        MatDividerModule,
        MatIconModule,
        MatTooltipModule,
        MatSlideToggleModule,
        AvatarComponent
    ],
    templateUrl: './header.component.html',
    styleUrl: './header.component.css'
})
export class HeaderComponent implements OnInit {

  private authenticationService = inject(AuthenticationService);
  private sharedAccountService = inject(SharedAccountService);
  private navigationService = inject(NavigationService);
  themeService: ThemeService = inject(ThemeService);

  query!: string;
  isLoggedIn: boolean = false;
  isLoading = false;
  currentRoute: string = '';
  user: AuthenticationStatusDto | null = null;

  constructor(private router: Router,
              private route: ActivatedRoute) {
  }

  ngOnInit(): void {

    this.currentRoute = this.router.url;

    this.sharedAccountService.user$.subscribe(user => {
      this.user = user;
      this.isLoading = true;
      this.isLoggedIn = !!user;
    });

    this.router.events.subscribe(event => {
      if (event instanceof NavigationEnd) {
        this.currentRoute = this.router.url;
        this.mustShowSearchInput();
      }
    })

    this.route.queryParams.subscribe(params => {
      if (params) {
        this.query = params['q'];
      }
    });
  }

  toggleTheme(): void {
    this.themeService.updateTheme();
  }

  mustShowSearchInput(): boolean {
    const currentRoute = this.currentRoute;
    const prohibitedRoutes = ['/login', '/register', '/find-account', '/questions-validation', '/change-password'];

    return currentRoute !== '/' && !prohibitedRoutes.some(route => currentRoute.startsWith(route));
  }

  mustShowTitle(): boolean {
    return this.currentRoute !== '/';
  }

  goToHome(): void {
    if (this.isLoggedIn) {
      this.navigationService.navigate('/feed');
    } else {
      this.navigationService.navigate('/');
    }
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
    return !this.currentRoute.startsWith('/setting');
  }

  logout(): void {
    this.authenticationService.logout().subscribe(() => {
      this.sharedAccountService.clearAccount();
      Object.keys(localStorage).forEach(key => {
        if (key !== 'ws_lang') {
          localStorage.removeItem(key);
        }
      });
      window.location.href = '/login';
    });
  }

}
