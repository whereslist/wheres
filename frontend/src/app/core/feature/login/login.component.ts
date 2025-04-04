import {Component, inject} from '@angular/core';
import {MatCardModule} from '@angular/material/card';
import {MatFormFieldModule} from '@angular/material/form-field';
import {MatIconModule} from '@angular/material/icon';
import {MatInputModule} from '@angular/material/input';
import {WheresLogoComponent} from '../../../shared/ui/text/wheres-logo/wheres-logo.component';
import {MatButtonModule} from '@angular/material/button';
import {FormGroup, NonNullableFormBuilder, ReactiveFormsModule, Validators} from '@angular/forms';

import {RouterLink} from '@angular/router';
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

  formLogin!: FormGroup;
  hide = true;

  private authService = inject(AuthService);
  private _snackBar = inject(MatSnackBar);

  constructor(private formBuilder: NonNullableFormBuilder) {
    this.formLogin = this.formBuilder.group({
      username: ['', [Validators.required, Validators.minLength(6), Validators.maxLength(23)]],
      password: ['', [Validators.required]]
    });
  }

  onLogin(): void {

    if (this.formLogin.invalid) {
      this._snackBar.open('Por favor, preencha os campos corretamente.', 'Fechar');
      return;
    }

    this.authService.login(this.formLogin.value as LoginRequest).subscribe(
      {
        next: () => {
          window.location.href = '/feed';
        },
        error: () => {
          this._snackBar.open('Falha no login. Verifique suas informações.', 'Fechar');
        }
      });
  }
}
