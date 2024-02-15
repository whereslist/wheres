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
  @Input() showSearchInput: boolean = true;

  constructor(private router: Router) { }

  ngOnInit(): void {
    this.router.events.subscribe(event => {
      if (event instanceof NavigationEnd) {
        this.updateShowSearchInput();
      }
    })
  }

  private updateShowSearchInput(): void {
    this.showSearchInput = this.router.url !== '/login' && this.router.url !== '/register' && this.router.url !=='/';
  }
}