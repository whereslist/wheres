import { Component, OnInit } from '@angular/core';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { WheresLogoComponent } from '../wheres-logo/wheres-logo.component';
import { MatButtonModule } from '@angular/material/button';

import { FormGroup, FormsModule, NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Login } from 'src/app/models/login';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { AuthService } from 'src/app/services/auth.service';

@Component({
  selector: 'login',
  standalone: true,
  imports: [
    CommonModule,
    MatButtonModule,
    MatIconModule,
    MatInputModule,
    MatCardModule,
    FormsModule,
    ReactiveFormsModule,
    MatFormFieldModule,
    WheresLogoComponent
  ],
  templateUrl: './login.component.html',
  styleUrl: './login.component.css'
})
export class LoginComponent {
  formLogin!: FormGroup;
  hide = true;

  constructor(private router: Router, private formBuilder: NonNullableFormBuilder, private authService: AuthService) {
    this.formLogin = this.formBuilder.group({
      username: ['', [Validators.required, Validators.minLength(6), Validators.maxLength(23)]],
      password: ['', [Validators.required]]
    });
  }

  onLogin(): void {
    const loginData = this.formLogin.value;
    this.authService.login(loginData).subscribe(
      {
        next: () => {
          this.router.navigate(['/']);
          console.log("Deu certo");
        },
        error: (error) => { console.log(error); }
      });
  }
}
