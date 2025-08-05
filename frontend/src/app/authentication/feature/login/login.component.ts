import {Component, inject} from '@angular/core';
import {MatCardModule} from '@angular/material/card';
import {MatFormFieldModule} from '@angular/material/form-field';
import {MatIconModule} from '@angular/material/icon';
import {MatInputModule} from '@angular/material/input';
import {WheresLogoComponent} from '../../../shared/ui/text/wheres-logo/wheres-logo.component';
import {MatButtonModule} from '@angular/material/button';
import {ReactiveFormsModule} from '@angular/forms';

import {RouterLink} from '@angular/router';
import {MatSnackBar} from '@angular/material/snack-bar';
import {AuthenticationService} from "../../data-access/authentication.service";
import {FormConfig} from "../../../form/data-access/model/form-config";
import {ReusableFormComponent} from "../../../form/feature/reusable-form/reusable-form.component";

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
    RouterLink,
    ReusableFormComponent
  ],
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.css', '../../../shared/ui/shared-card.css']
})
export class LoginComponent {

  private authenticationService = inject(AuthenticationService);
  private _snackBar = inject(MatSnackBar);

  loginFormConfig: FormConfig = {
    fields: [
      {
        name: 'username',
        type: 'text',
        label: 'Nome de usuário',
        appearance: 'fill',
        showMessageValidation: false,
        validators: [
          {type: 'required'},
          {type: 'minLength', value: 6},
          {type: 'maxLength', value: 23}
        ],
        placeholder: 'Exemplo: wheres123'
      },
      {
        name: 'password',
        type: 'password',
        label: 'Senha',
        appearance: 'fill',
        showMessageValidation: false,
        validators: [
          {type: 'required'}
        ],
        placeholder: 'Digite sua senha'
      }
    ],
    saveData: (data) => this.authenticationService.login(data),
    onSuccess: () => window.location.href = '/feed',
    onErrorMessage: 'Falha no login. Verifique suas informações.'
  };
}
