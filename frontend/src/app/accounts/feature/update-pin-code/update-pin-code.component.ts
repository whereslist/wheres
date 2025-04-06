import {Component, inject} from '@angular/core';
import {AccountSecurityDetailService} from '../../data-access/account-secury-detail.service';
import {FormConfig} from "../../../shared/data-access/model/form-config";
import {PageConfig} from "../../../shared/data-access/model/page-config";
import {DynamicPageComponent} from "../../../shared/ui/dynamic-page/dynamic-page.component";

@Component({
  selector: 'update-pin-code',
  standalone: true,
  imports: [
    DynamicPageComponent
  ],
  templateUrl: './update-pin-code.component.html',
  styleUrls: ['../../ui/account-form.component.css']
})
export class UpdatePinCodeComponent {

  public readonly pageConfig: PageConfig = {
    type: 'details',
    title: 'Atualizar código de quatro dígitos',
    description: 'Pin code é a informação secreta usada para recuperar sua conta e confirmar sua identidade no Wheres.',
    footer: 'Ao salvar, você usará o novo código para confirmar sua identidade ou recuperar sua conta.'
  };

  public readonly formConfig: FormConfig = {
    type: 'simple-form',
    fields: [
      {
        name: 'pinCode', type: 'password', label: 'Novo código de quatro dígitos', appearance: 'outline',
        validators: [
          {type: 'required'},
          {type: 'minLength', value: 4},
          {type: 'maxLength', value: 4},
          {type: 'pattern', value: '[0-9]{4}', message: 'O código deve conter apenas números'}
        ],
        icon: 'edit',
      }
    ],
    saveData: (data: any) => this.accountSecurityDetailService.patchPinCode(data)
  };

  private accountSecurityDetailService = inject(AccountSecurityDetailService);

}
