import { Component } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';


@Component({
  selector: 'navbar',
  standalone: true,
  imports: [RouterLink],
  templateUrl: './navbar.component.html',
  styleUrl: './navbar.component.css'
})
export class NavbarComponent {

  constructor(private router: Router, private activatedRoute: ActivatedRoute) {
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
