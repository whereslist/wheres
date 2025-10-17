import {Component, inject} from '@angular/core';
import {AccountSecurityDetailService} from '../../data-access/account-secury-detail.service';
import {FormConfigModel} from "../../../form/data-access/model/form-config.model";
import {PageConfigModel} from "../../../page/data-access/model/page-config.model";
import {DynamicPageComponent} from "../../../page/ui/dynamic-page/dynamic-page.component";
import {Observable} from "rxjs";

@Component({
  selector: 'update-pin-code',
  imports: [DynamicPageComponent],
  templateUrl: './update-pin-code.component.html',
})
export class UpdatePinCodeComponent {

  private accountSecurityDetailService = inject(AccountSecurityDetailService);

  public readonly pageConfig: PageConfigModel = {
    type: 'details',
    title: 'Atualizar código de quatro dígitos',
    description: 'Pin code é a informação secreta usada para recuperar sua conta e confirmar sua identidade no Wheres.',
    footer: 'Ao salvar, você usará o novo código para confirmar sua identidade ou recuperar sua conta.'
  };

  public readonly formConfig: FormConfigModel = {
    fields: [
      {
        name: 'pinCode',
        type: 'password',
        label: 'Novo código de quatro dígitos',
        hideLabel: true,
        appearance: 'outline',
        validators: [
          {type: 'required'},
          {type: 'minLength', value: 4},
          {type: 'maxLength', value: 4},
          {type: 'pattern', value: '[0-9]{4}', message: 'O código deve conter apenas números'}
        ],
        iconSuffix: 'edit',
      }
    ]
  };

  public saveData = (data: any): Observable<any> => {
    return this.accountSecurityDetailService.patchAccountSecurityDetails(data);
  }
}
