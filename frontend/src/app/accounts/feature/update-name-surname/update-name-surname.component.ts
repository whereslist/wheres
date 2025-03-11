import {Component, inject} from '@angular/core';
import {AccountService} from "../../data-access/account.service";
import {FormConfig} from "../../../shared/data-access/model/form-config";
import {UpdateFormComponent} from "../../../shared/ui/update-form/update-form.component";

@Component({
  selector: 'update-name-surname',
  standalone: true,
  imports: [
    UpdateFormComponent
  ],
  templateUrl: './update-name-surname.component.html',
  styleUrls: ['../../ui/account-form.component.css']
})
export class UpdateNameSurnameComponent {

  private accountService = inject(AccountService);

  formConfig: FormConfig = {
    page: {
      title: 'Atualizar nome e sobrenome',
      description: 'Nome e sobrenome da sua conta do Wheres.',
      footer: 'Ao salvar, seu nome e sobrenome da sua conta serão atualizados.'
    },
    fields: [
      {
        name: 'firstName', type: 'text', label: 'Nome', appearance: 'outline',
        validators: [
          {type: 'required'}
        ],
        icon: 'edit'
      },
      {
        name: 'lastName', type: 'text', label: 'Sobrenome', appearance: 'outline',
        validators: [
          {type: 'required'}
        ],
        icon: 'edit'
      }
    ]
  };
  fetchData = () => this.accountService.getAccountDetails();
  saveData = (data: any) => this.accountService.patchBasicInformation(data);

}
