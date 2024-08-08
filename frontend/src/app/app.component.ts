import { Component, OnInit } from '@angular/core';
import { Router, RouterOutlet } from '@angular/router';
import { HeaderComponent } from './core/ui/header/header.component';
import { NavbarComponent } from './core/ui/navbar/navbar.component';
import { RightSidebarComponent } from './core/ui/right-sidebar/right-sidebar.component';
import { LeftSidebarComponent } from './core/ui/left-sidebar/left-sidebar.component';
import { FooterComponent } from './core/ui/footer/footer.component';
import { CategoryComponent } from './categories/feature/category/category.component';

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
    RouterOutlet
  ],
  templateUrl: './app.component.html',
  styleUrls: ['./app.component.css']
})
export class AppComponent {
  title = 'wheres-list-frontend';

  constructor(private router: Router) {
  }

  mustShowHeader(): boolean {
    const currentRoute = this.router.url;
    const prohibitedRoutes = ['/about'];
    return !prohibitedRoutes.some(route => currentRoute.startsWith(route));
  }

  mustShowNavbar(): boolean {
    const currentRoute = this.router.url;
    const prohibitedRoutes = ['/about'];
    return !prohibitedRoutes.some(route => currentRoute.startsWith(route));
  }

  mustShowSidebar(): boolean {
    const currentRoute = this.router.url;
    const prohibitedRoutes = ['/login', '/register', '/categories', '/about'];
    return !prohibitedRoutes.some(route => currentRoute.startsWith(route));
  }

  mustShowFooter(): boolean {
    const currentRoute = this.router.url;
    const permittedRoutes = ['/login', '/register'];
    return currentRoute === '/' || permittedRoutes.some(route => currentRoute.includes(route));
  }
}
