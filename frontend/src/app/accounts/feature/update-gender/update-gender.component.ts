import {Component, inject} from '@angular/core';
import {AccountService} from '../../data-access/account.service';
import {AccountSecurityDetailService} from '../../data-access/account-secury-detail.service';
import {UpdateFormComponent} from "../../../shared/ui/update-form/update-form.component";
import {FormConfig} from "../../../shared/data-access/model/form-config";

@Component({
  selector: 'update-gender',
  standalone: true,
  imports: [
    UpdateFormComponent
  ],
  templateUrl: './update-gender.component.html',
  styleUrl: './update-gender.component.css'
})
export class UpdateGenderComponent {

  private accountService: AccountService = inject(AccountService);
  private accountSecurityDetailService: AccountSecurityDetailService = inject(AccountSecurityDetailService);

  formConfig: FormConfig = {
    page: {
      title: 'Atualizar gênero',
      description: 'Gênero da sua conta no Wheres.',
      footer: 'Ao salvar, você usará seu gênero para confirmar sua identidade.'
    },
    fields: [
      {
        name: 'gender', type: 'radio', label: 'Selecione um gênero', options: [
          {value: 'N', label: 'Não informado'},
          {value: 'M', label: 'Masculino'},
          {value: 'F', label: 'Feminino'}
        ]
      }
    ]
  };
  fetchData = () => this.accountService.getAccount();
  saveData = (data: any) => this.accountSecurityDetailService.patchGender(data);

}

