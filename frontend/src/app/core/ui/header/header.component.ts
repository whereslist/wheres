import { Component, Input, OnInit } from '@angular/core';
import { MatToolbarModule } from '@angular/material/toolbar';

import { CommonModule } from '@angular/common';
import { NavigationEnd, Router, RouterLink } from '@angular/router';
import { SearchInputComponent } from 'src/app/shared/ui/search-input/search-input.component';

@Component({
  selector: 'header',
  standalone: true,
  imports: [
    CommonModule,
    MatToolbarModule,
    SearchInputComponent,
    RouterLink
  ],
  templateUrl: './header.component.html',
  styleUrl: './header.component.css'
})
export class HeaderComponent implements OnInit {

  constructor(private router: Router) { }

  ngOnInit(): void {
    this.router.events.subscribe(event => {
      if (event instanceof NavigationEnd) {
        this.mustShowSearchInput();
      }
    })
  }

  mustShowSearchInput(): boolean {
    const currentRoute = this.router.url;
    const prohibitedRoutes = ['/login', '/register', '/find-account', '/questions-validation', '/change-password'];

    return currentRoute !== '/' && !prohibitedRoutes.some(route => currentRoute.startsWith(route));
  }

  goToHome(): void {
    window.location.href = '/';
  }

}