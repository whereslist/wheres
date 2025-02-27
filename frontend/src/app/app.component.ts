import {Component, inject, OnInit} from '@angular/core';
import {RouterOutlet} from '@angular/router';
import {HeaderComponent} from './core/ui/header/header.component';
import {NavbarComponent} from './core/ui/navbar/navbar.component';
import {RightSidebarComponent} from './core/ui/right-sidebar/right-sidebar.component';
import {LeftSidebarComponent} from './core/ui/left-sidebar/left-sidebar.component';
import {FooterComponent} from './core/ui/footer/footer.component';
import {CategoryComponent} from './categories/feature/category/category.component';
import {CommonModule} from "@angular/common";
import {NavigationService} from "./shared/data-access/navigation.service";
import {SharedAccountService} from "./shared/data-access/shared-account.service";
import {LocalStorageService} from "./shared/data-access/local-storage.service";

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [
    HeaderComponent,
    NavbarComponent,
    RightSidebarComponent,
    LeftSidebarComponent,
    CategoryComponent,
    FooterComponent,
    RouterOutlet,
    CommonModule
  ],
  templateUrl: './app.component.html',
  styleUrls: ['./app.component.css']
})
export class AppComponent implements OnInit {

  private sharedAccountService = inject(SharedAccountService);
  private localStorageService = inject(LocalStorageService);
  private navigationService = inject(NavigationService);

  isLoggedIn: boolean = false;
  isLoading = false;

  ngOnInit() {
    this.sharedAccountService.user$.subscribe(user => {
      if (user?.accountPreference?.language != null) {
        this.localStorageService.setItem('ws_lang', user.accountPreference.language);
      }
      this.isLoading = true;
      this.isLoggedIn = !!user;
    });
  }

  mustShowHeader(): boolean {
    const prohibitedRoutes = ['/about'];
    return !prohibitedRoutes.some(route => this.navigationService.url().startsWith(route));
  }

  mustShowNavbar(): boolean {
    const prohibitedRoutes = ['/about'];
    return !prohibitedRoutes.some(route => this.navigationService.url().startsWith(route));
  }

  mustShowSidebar(): boolean {
    const prohibitedRoutes = ['/login', '/register', '/categories', '/about', '/settings', '/create', '/my-creations', '/search', '/page-not-found'];
    return !prohibitedRoutes.some(route => this.navigationService.url().startsWith(route));
  }

  mustShowFooter(): boolean {
    const currentRoute = this.navigationService.url();
    const permittedRoutes = ['/login', '/register'];
    return currentRoute === '/' || permittedRoutes.some(route => currentRoute.includes(route));
  }
}
