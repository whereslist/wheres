import {Component, EventEmitter, OnInit, Output} from '@angular/core';
import { MatToolbarModule } from '@angular/material/toolbar';

import { CommonModule } from '@angular/common';
import {ActivatedRoute, NavigationEnd, Router, RouterLink} from '@angular/router';
import { SearchInputComponent } from '../../../shared/feature/search-input/search-input.component';
import { WheresLogoComponent } from 'src/app/shared/ui/wheres-logo/wheres-logo.component';

@Component({
  selector: 'header',
  standalone: true,
  imports: [
    CommonModule,
    MatToolbarModule,
    SearchInputComponent,
    WheresLogoComponent,
    RouterLink
  ],
  templateUrl: './header.component.html',
  styleUrl: './header.component.css'
})
export class HeaderComponent implements OnInit {
  query!: string;

  constructor(private router: Router, private route: ActivatedRoute) { }

  ngOnInit(): void {
    this.router.events.subscribe(event => {
      if (event instanceof NavigationEnd) {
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
    const currentRoute = this.router.url;
    const prohibitedRoutes = ['/login', '/register', '/find-account', '/questions-validation', '/change-password', '/create'];

    return currentRoute !== '/' && !prohibitedRoutes.some(route => currentRoute.startsWith(route));
  }

  mustShowTitle(): boolean {
    const currentRoute = this.router.url;
    return currentRoute !== '/';
  }

  goToHome(): void {
    window.location.href = '/';
  }

}
