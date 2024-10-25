import {Component, inject, OnInit} from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { AuthService } from '../../data-access/auth.service';
import { MatButtonModule } from '@angular/material/button';
import { MatMenuModule } from '@angular/material/menu';
import { MatDividerModule } from '@angular/material/divider';
import { MatIconModule } from '@angular/material/icon';
import {LanguageSelectorComponent} from "../../../language/feature/language-selector/language-selector.component";

@Component({
  selector: 'navbar',
  standalone: true,
  imports: [
    RouterLink,
    MatButtonModule,
    MatMenuModule,
    MatDividerModule,
    MatIconModule
  ],
  templateUrl: './navbar.component.html',
  styleUrl: './navbar.component.css'
})
export class NavbarComponent implements OnInit {

  private authService = inject(AuthService);

  isLoggedIn: boolean = false;
  isLoading = false;

  ngOnInit(): void {
    //this.authService.isAuth().subscribe(isAuth => {
    //  this.isLoggedIn = isAuth;
    //  this.isLoading = true;
    //});
  }

}
