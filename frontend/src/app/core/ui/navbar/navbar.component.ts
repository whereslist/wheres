import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { AuthService } from '../../data-access/auth.service';

@Component({
  selector: 'navbar',
  standalone: true,
  imports: [RouterLink],
  templateUrl: './navbar.component.html',
  styleUrl: './navbar.component.css'
})
export class NavbarComponent {
  isLoggedIn: boolean = false;

  constructor(private router: Router, private activatedRoute: ActivatedRoute, private authService: AuthService) {
    this.authService.isAuth().subscribe(isAuth => {
      this.isLoggedIn = isAuth;
    });
  }

  private getCurrentRoute(): string {
    return this.router.url;
  }

  goBack(): void {
    this.router.navigate(['../'], { relativeTo: this.activatedRoute })
  }

  mustShowGoBackLink(): boolean {
    const isHomePage = this.getCurrentRoute() === '/';

    return !isHomePage;
  }

  mustShowLoginLink(): boolean {
    const isLoginPage = this.getCurrentRoute() === '/login';

    return !isLoginPage;
  }

  mustShowRegisterLink(): boolean {
    const isRegisterPage = this.getCurrentRoute() === '/register';

    return !isRegisterPage;
  }

}
