import {Component, inject} from '@angular/core';
import {AccountSecurityDetailService} from '../../data-access/account-secury-detail.service';
import {FormConfigModel} from "../../../form/data-access/model/form-config.model";
import {PageConfigModel} from "../../../page/data-access/model/page-config.model";
import {DynamicPageComponent} from "../../../page/ui/dynamic-page/dynamic-page.component";
import {Observable} from "rxjs";
import {TranslateService} from "@ngx-translate/core";

@Component({
  selector: 'update-pin-code',
  imports: [DynamicPageComponent],
  templateUrl: './update-pin-code.component.html',
})
export class UpdatePinCodeComponent {

  private accountSecurityDetailService = inject(AccountSecurityDetailService);
  private translate = inject(TranslateService);

  public get pageConfig(): PageConfigModel {
    return {
      type: 'details',
      title: this.translate.instant('settings.updatePinCode.title'),
      description: this.translate.instant('settings.updatePinCode.description'),
      footer: this.translate.instant('settings.updatePinCode.footer')
    };
  }

  public get formConfig(): FormConfigModel {
    return {
      fields: [
        {
          name: 'pinCode',
          type: 'password',
          label: this.translate.instant('settings.updatePinCode.newPinCode'),
          hideLabel: true,
          appearance: 'outline',
          validators: [
            {type: 'required'},
            {type: 'minLength', value: 4},
            {type: 'maxLength', value: 4},
            {type: 'pattern', value: '[0-9]{4}', message: this.translate.instant('settings.updatePinCode.numbersOnly')}
          ],
          iconSuffix: 'edit',
        }
      ]
    };
  }

  public saveData = (data: any): Observable<any> => {
    return this.accountSecurityDetailService.patchAccountSecurityDetails(data);
  }
}
