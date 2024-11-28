import {Component, inject} from '@angular/core';
import {MatCardModule} from '@angular/material/card';
import {MatFormFieldModule} from '@angular/material/form-field';
import {MatIconModule} from '@angular/material/icon';
import {MatInputModule} from '@angular/material/input';
import {WheresLogoComponent} from '../../../shared/ui/wheres-logo/wheres-logo.component';
import {MatButtonModule} from '@angular/material/button';
import {FormGroup, NonNullableFormBuilder, ReactiveFormsModule, Validators} from '@angular/forms';

import {Router, RouterLink} from '@angular/router';
import {AuthService} from '../../data-access/auth.service';
import {MatSnackBar} from '@angular/material/snack-bar';
import {LoginRequest} from "../../data-access/model/login-request";

@Component({
  selector: 'login',
  standalone: true,
  imports: [
    MatButtonModule,
    MatIconModule,
    MatInputModule,
    MatCardModule,
    ReactiveFormsModule,
    MatFormFieldModule,
    WheresLogoComponent,
    RouterLink
  ],
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.css', '../../../shared/ui/shared-card.css']
})
export class LoginComponent {
  private _snackBar = inject(MatSnackBar);
  formLogin!: FormGroup;
  hide = true;

  constructor(private router: Router, private formBuilder: NonNullableFormBuilder, private authService: AuthService) {
    this.formLogin = this.formBuilder.group({
      username: ['', [Validators.required, Validators.minLength(6), Validators.maxLength(23)]],
      password: ['', [Validators.required]]
    });
  }

  onLogin(): void {
    this.authService.login(this.formLogin.value as LoginRequest).subscribe(
      {
        next: () => {
          window.location.href = '/feed';
        },
        error: (error) => { this._snackBar.open('Falha no login. Verifique suas informações.', 'Fechar'); }
      });
  }
}
