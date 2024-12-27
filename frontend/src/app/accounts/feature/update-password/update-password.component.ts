import {Component, inject} from '@angular/core';
import {AccountService} from '../../data-access/account.service';
import {FormConfig} from "../../../shared/data-access/model/form-config";
import {UpdateFormComponent} from "../../../shared/ui/update-form/update-form.component";

@Component({
  selector: 'app-update-password',
  standalone: true,
  imports: [UpdateFormComponent],
  templateUrl: './update-password.component.html',
  styleUrls: ['../../ui/account-form.component.css']
})
export class UpdatePasswordComponent {

  private accountService = inject(AccountService);

  formConfig: FormConfig = {
    page: {
      title: 'Atualizar senha',
      description: 'Senha é a informação secreta usada para entrar no Wheres.',
      footer: 'Ao salvar, você usará a sua nova senha para entrar no Wheres.'
    },
    fields: [
      {
        name: 'password', type: 'text', label: 'Nova senha', icon: 'edit',
        validators: [
          {type: 'required'},
          {type: 'passwordStrength'},
        ]
      },
      {
        name: 'confirmPassword', type: 'text', label: 'Confirme a nova senha', icon: 'edit',
        validators: [
          {type: 'required'},
          {type: 'passwordStrength'},
          {type: 'matchField', matchWith: 'password', message: 'As senhas não coincidem'}
        ]
      }
    ]
  };

  hidePassword = true;
  hideConfirmPassword = true;

  saveData = (data: any) => this.accountService.patchPassword(data.password);

}
