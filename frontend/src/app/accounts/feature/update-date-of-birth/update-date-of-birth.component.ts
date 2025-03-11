import {Component, inject} from '@angular/core';
import {AccountSecurityDetailService} from '../../data-access/account-secury-detail.service';
import {AccountService} from '../../data-access/account.service';
import {UpdateFormComponent} from "../../../shared/ui/update-form/update-form.component";
import {FormConfig} from "../../../shared/data-access/model/form-config";

@Component({
  selector: 'app-update-date-of-birth',
  standalone: true,
  imports: [
    UpdateFormComponent
  ],
  templateUrl: './update-date-of-birth.component.html',
  styleUrls: ['../../ui/account-form.component.css']
})
export class UpdateDateOfBirthComponent {

  private accountService = inject(AccountService);
  private accountSecurityDetailService = inject(AccountSecurityDetailService);

  formConfig: FormConfig = {
    page: {
      title: 'Atualizar data de nascimento',
      description: 'Data de nascimento é a informação secreta usada para recuperar sua conta e confirmar sua identidade no Wheres.',
      footer: 'Ao salvar, você usará a nova data de nascimento para confirmar sua identidade ou recuperar sua conta.'
    },
    fields: [
      {
        name: 'dateOfBirth', type: 'date', label: 'Data de nascimento', appearance: 'outline',
        validators: [
          {type: 'required'}
        ],
        icon: 'edit'
      }
    ]
  };
  fetchData = () => this.accountService.getAccountDetails();
  saveData = (data: any) => this.accountSecurityDetailService.patchDateOfBirth(data);
}
