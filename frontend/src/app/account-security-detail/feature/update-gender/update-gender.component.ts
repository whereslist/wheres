import {Component, inject} from '@angular/core';
import {AccountSecurityDetailService} from '../../data-access/account-secury-detail.service';
import {FormConfigModel} from "../../../form/data-access/model/form-config.model";
import {Router} from "@angular/router";
import {PageConfigModel} from "../../../page/data-access/model/page-config.model";
import {DynamicPageComponent} from "../../../page/ui/dynamic-page/dynamic-page.component";
import {Observable} from "rxjs";
import {TranslateService} from "@ngx-translate/core";

@Component({
  selector: 'update-gender',
  imports: [DynamicPageComponent],
  templateUrl: './update-gender.component.html',
})
export class UpdateGenderComponent {

  private translate = inject(TranslateService);

  public get pageConfig(): PageConfigModel {
    return {
      type: 'details',
      title: this.translate.instant('settings.updateGender.title'),
      description: this.translate.instant('settings.updateGender.description'),
      footer: this.translate.instant('settings.updateGender.footer')
    };
  }

  public get formConfig(): FormConfigModel {
    return {
      fields: [
        {
          name: 'gender',
          type: 'radio',
          label: this.translate.instant('form.selectGender'),
          options: [
            {value: 'N', label: this.translate.instant('settings.securityDetail.notSpecified')},
            {value: 'M', label: this.translate.instant('settings.securityDetail.male')},
            {value: 'F', label: this.translate.instant('settings.securityDetail.female')}
          ],
          validators: [
            {type: 'required'}
          ],
        }
      ],
    };
  }

  public initialData: any;

  private accountSecurityDetailService: AccountSecurityDetailService = inject(AccountSecurityDetailService);
  private router = inject(Router);

  constructor() {
    this.initialData = this.router.getCurrentNavigation()?.extras.state?.['data'] || history.state?.['data'];
    console.log('this', this.initialData);
  }

  saveData = (data: any): Observable<any> => {
    return this.accountSecurityDetailService.patchAccountSecurityDetails(data);
  }

}

