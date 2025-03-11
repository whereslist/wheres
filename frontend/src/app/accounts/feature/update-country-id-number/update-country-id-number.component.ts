import {Component, inject} from '@angular/core';
import {FormConfig} from "../../../shared/data-access/model/form-config";
import {UpdateFormComponent} from "../../../shared/ui/update-form/update-form.component";
import {AccountService} from "../../data-access/account.service";
import {AccountSecurityDetailService} from "../../data-access/account-secury-detail.service";

@Component({
  selector: 'app-update-country-id-number',
  standalone: true,
  imports: [
    UpdateFormComponent
  ],
  templateUrl: './update-country-id-number.component.html',
  styleUrls: ['../../ui/account-form.component.css']
})
export class UpdateCountryIdNumberComponent {

  private accountService = inject(AccountService);
  private accountSecurityDetailService = inject(AccountSecurityDetailService);

  formConfig: FormConfig = {
    page: {
      title: 'Atualizar número de identificação',
      description: 'Número de identificação do País é a informação secreta usada para recuperar sua conta e confirmar sua identidade no Wheres.',
      footer: 'Ao salvar, você usará o novo número para confirmar sua identidade ou recuperar sua conta.'
    },
    fields: [
      {
        name: 'countryIDNumber', type: 'text', label: 'Número de identificação', appearance: 'outline',
        validators: [
          {type: 'required'}
        ],
        icon: 'edit'
      }
    ]
  };
  fetchData = () => this.accountService.getAccountDetails();
  saveData = (data: any) => this.accountSecurityDetailService.patchCountryIDNumber(data);
}
