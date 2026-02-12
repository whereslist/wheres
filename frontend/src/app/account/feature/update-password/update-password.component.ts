import {Component, inject} from '@angular/core';
import {AccountService} from '../../data-access/account.service';
import {PageConfigModel} from "../../../page/data-access/model/page-config.model";
import {FormConfigModel} from "../../../form/data-access/model/form-config.model";
import {DynamicPageComponent} from "../../../page/ui/dynamic-page/dynamic-page.component";
import {Observable} from "rxjs";
import {TranslateService} from "@ngx-translate/core";

@Component({
    selector: 'app-update-password',
    imports: [DynamicPageComponent],
    templateUrl: './update-password.component.html',
})
export class UpdatePasswordComponent {

  private translate = inject(TranslateService);

  public get pageConfig(): PageConfigModel {
    return {
      type: 'details',
      title: this.translate.instant('settings.updatePassword.title'),
      description: this.translate.instant('settings.updatePassword.description'),
      footer: this.translate.instant('settings.updatePassword.footer')
    };
  }

  public get formConfig(): FormConfigModel {
    return {
      fields: [
        {
          name: 'password',
          type: 'password',
          label: this.translate.instant('settings.updatePassword.newPassword'),
          hideLabel: true,
          appearance: 'outline',
          validators: [
            {type: 'required'},
            {type: 'passwordStrength'},
          ],
          iconSuffix: 'edit',
        },
        {
          name: 'confirmPassword',
          type: 'password',
          label: this.translate.instant('settings.updatePassword.confirmPassword'),
          hideLabel: true,
          appearance: 'outline',
          validators: [
            {type: 'required'},
            {type: 'passwordStrength'},
            {type: 'matchField', matchWith: 'password', message: this.translate.instant('settings.updatePassword.passwordsMismatch')}
          ],
          iconSuffix: 'edit',
        }
      ],
    };
  }

  private accountService = inject(AccountService);

  public saveData = (data: any): Observable<any> => {
    return this.accountService.patchPassword(data);
  }

}
