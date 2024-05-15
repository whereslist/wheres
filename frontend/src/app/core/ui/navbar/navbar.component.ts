import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { AuthService } from '../../data-access/auth.service';
import { MatButtonModule } from '@angular/material/button';
import { MatMenuModule } from '@angular/material/menu';

@Component({
  selector: 'navbar',
  standalone: true,
  imports: [
    RouterLink,
    MatButtonModule,
    MatMenuModule
  ],
  templateUrl: './navbar.component.html',
  styleUrl: './navbar.component.css'
})
export class NavbarComponent implements OnInit {
  isLoggedIn: boolean = false;

  constructor(private router: Router, private activatedRoute: ActivatedRoute, private authService: AuthService) {
  }

  ngOnInit(): void {
    this.authService.isAuth().subscribe(isAuth => {
      this.isLoggedIn = isAuth;
    });
  }

  private getCurrentRoute(): string {
    return this.router.url;
  }

  goBack(): void {
    this.router.navigate(['../'], { relativeTo: this.activatedRoute });
  }

  mustShowGoBackLink(): boolean {
    const currentRoute = this.getCurrentRoute();
    return currentRoute !== '/' && !currentRoute.startsWith('/my-account/update');
  }

  mustShowLoginLink(): boolean {
    return this.getCurrentRoute() !== '/login';
  }

  mustShowRegisterLink(): boolean {
    return this.getCurrentRoute() !== '/register';
  }

  mustShowCreateLink(): boolean {
    return !this.getCurrentRoute().startsWith('/create');
  }

  mustShowMyAccountLink(): boolean {
    return !this.getCurrentRoute().startsWith('/my-account');
  }

  mustShowProfileLink(): boolean {
    return this.getCurrentRoute() == '/' || this.getCurrentRoute() == '/my-account';
  }

  logout(): void {
    this.authService.logout().subscribe(() => {
      localStorage.clear();
      window.location.href = '/login';
      localStorage.clear();
    });
  }

}
