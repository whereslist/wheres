import {Component, inject} from '@angular/core';
import {AccountService} from '../../data-access/account.service';
import {PageConfig} from "../../../page/data-access/model/page-config";
import {FormConfig} from "../../../form/data-access/model/form-config";
import {DynamicPageComponent} from "../../../page/ui/dynamic-page/dynamic-page.component";
import {Observable} from "rxjs";

@Component({
    selector: 'app-update-password',
    imports: [DynamicPageComponent],
    templateUrl: './update-password.component.html',
    styleUrls: ['../../ui/account-form.component.css']
})
export class UpdatePasswordComponent {

  public readonly pageConfig: PageConfig = {
    type: 'details',
    title: 'Atualizar senha',
    description: 'Senha é a informação secreta usada para entrar no Wheres.',
    footer: 'Ao salvar, você usará a sua nova senha para entrar no Wheres.'
  };
  public readonly formConfig: FormConfig = {
    fields: [
      {
        name: 'password',
        type: 'password',
        label: 'Nova senha',
        hideLabel: true,
        appearance: 'outline',
        validators: [
          {type: 'required'},
          {type: 'passwordStrength'},
        ],
        icon: 'edit',
      },
      {
        name: 'confirmPassword',
        type: 'password',
        label: 'Confirme a nova senha',
        hideLabel: true,
        appearance: 'outline',
        validators: [
          {type: 'required'},
          {type: 'passwordStrength'},
          {type: 'matchField', matchWith: 'password', message: 'As senhas não coincidem'}
        ],
        icon: 'edit',
      }
    ],
  };

  private accountService = inject(AccountService);

  public saveData = (data: any): Observable<any> => {
    return this.accountService.patchPassword(data);
  }

}
