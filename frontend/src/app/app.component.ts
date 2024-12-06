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
import {AuthService} from "./core/data-access/auth.service";
import {SharedAccountService} from "./shared/data-access/shared-account.service";
import {AccountService} from "./accounts/data-access/account.service";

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

  private accountService = inject(AccountService);
  private authService = inject(AuthService);
  private sharedAccountService = inject(SharedAccountService);
  private navigationService = inject(NavigationService);

  ngOnInit(): void {
    this.authService.isAuth().subscribe(isAuthenticated => {
      if (isAuthenticated) {
        this.accountService.getUserAccount().subscribe(user => {
          this.sharedAccountService.setAccount(user);
        });
      }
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
    const prohibitedRoutes = ['/login', '/register', '/categories', '/about'];
    return !prohibitedRoutes.some(route => this.navigationService.url().startsWith(route));
  }

  mustShowFooter(): boolean {
    const currentRoute = this.navigationService.url();
    const permittedRoutes = ['/login', '/register'];
    return currentRoute === '/' || permittedRoutes.some(route => currentRoute.includes(route));
  }
}
