import {Component, inject} from '@angular/core';

import {AccountService} from '../../data-access/account.service';
import {UpdateFormComponent} from "../../../shared/ui/update-form/update-form.component";
import {FormConfig} from "../../../shared/data-access/model/form-config";

@Component({
  selector: 'update-username',
  standalone: true,
  imports: [
    UpdateFormComponent
  ],
  templateUrl: './update-username.component.html',
  styleUrls: ['../../ui/account-form.component.css']
})
export class UpdateUsernameComponent {

  private accountService = inject(AccountService);

  formConfig: FormConfig = {
    page: {
      title: 'Atualizar nome de usuário',
      description: 'Nome de usuário é a informação secreta usada para entrar no Wheres.',
      footer: 'Ao salvar, você usará o seu novo nome de usuário para entrar no Wheres.'
    },
    fields: [
      {
        name: 'username', type: 'text', label: 'Nome de usuário', appearance: 'outline',
        validators: [
          {type: 'required'}
        ],
        icon: 'edit'
      }
    ]
  };
  fetchData = () => this.accountService.getAccountDetails();
  saveData = (data: any) => this.accountService.patchUsername(data);

}
