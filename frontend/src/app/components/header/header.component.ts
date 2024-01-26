import { Component, Input, OnInit } from '@angular/core';
import { MatToolbarModule } from '@angular/material/toolbar';
import { SearchInputComponent } from '../search-input/search-input.component';
import { CommonModule } from '@angular/common';
import { NavigationEnd, Router } from '@angular/router';

@Component({
  selector: 'header',
  standalone: true,
  imports: [CommonModule, MatToolbarModule, SearchInputComponent],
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
    this.showSearchInput = this.router.url !== '/login' && this.router.url !=='/';
  }
}