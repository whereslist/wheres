import {Component, inject} from '@angular/core';
import {MatCardModule} from '@angular/material/card';
import {MatFormFieldModule} from '@angular/material/form-field';
import {MatIconModule} from '@angular/material/icon';
import {MatInputModule} from '@angular/material/input';
import {WheresLogoComponent} from '../../../shared/ui/text/wheres-logo/wheres-logo.component';
import {MatButtonModule} from '@angular/material/button';
import {ReactiveFormsModule} from '@angular/forms';
import {AuthenticationService} from "../../data-access/authentication.service";
import {FormConfig} from "../../../form/data-access/model/form-config";
import {Observable} from "rxjs";
import {DynamicPageComponent} from "../../../page/ui/dynamic-page/dynamic-page.component";
import {PageConfig} from "../../../page/data-access/model/page-config";

@Component({
    selector: 'login',
    imports: [
        MatButtonModule,
        MatIconModule,
        MatInputModule,
        MatCardModule,
        ReactiveFormsModule,
        MatFormFieldModule,
        DynamicPageComponent
    ],
    templateUrl: './login.component.html',
    styleUrls: ['./login.component.css']
})
export class LoginComponent {

  private authenticationService = inject(AuthenticationService);

  public readonly pageConfig: PageConfig = {
    type: 'card',
    subtitle: 'Entrar',
    title: 'WheresLogoComponent',
    buttonMessage: 'Entrar'
  };

  formConfig: FormConfig = {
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
    ]
  };

  public saveData = (data: any): Observable<any> => {
    return this.authenticationService.login(data)
  };

  onSuccess = () => {
    window.location.href = '/feed';
  }
}
