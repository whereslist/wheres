import {Component, inject} from '@angular/core';
import {AccountSecurityDetailService} from '../../data-access/account-secury-detail.service';
import {FormConfigModel} from "../../../form/data-access/model/form-config.model";
import {Router} from "@angular/router";
import {PageConfigModel} from "../../../page/data-access/model/page-config.model";
import {DynamicPageComponent} from "../../../page/ui/dynamic-page/dynamic-page.component";
import {Observable} from "rxjs";
import {TranslateService} from "@ngx-translate/core";

@Component({
  selector: 'app-update-date-of-birth',
  imports: [DynamicPageComponent],
  templateUrl: './update-date-of-birth.component.html',
})
export class UpdateDateOfBirthComponent {

  private translate = inject(TranslateService);

  public get pageConfig(): PageConfigModel {
    return {
      type: 'details',
      title: this.translate.instant('settings.updateDateOfBirth.title'),
      description: this.translate.instant('settings.updateDateOfBirth.description'),
      footer: this.translate.instant('settings.updateDateOfBirth.footer')
    };
  }

  public get formConfig(): FormConfigModel {
    return {
      fields: [
        {
          name: 'dateOfBirth',
          type: 'date',
          label: this.translate.instant('settings.securityDetail.dateOfBirth'),
          hideLabel: true,
          appearance: 'outline',
          validators: [
            {type: 'required'}
          ],
          iconSuffix: 'edit'
        }
      ]
    };
  }

  public initialData: any;

  private accountSecurityDetailService = inject(AccountSecurityDetailService);
  private router = inject(Router);

  constructor() {
    this.initialData = this.router.getCurrentNavigation()?.extras.state?.['data'] || history.state?.['data'];
  }

  public saveData = (data: any): Observable<any> => {
    return this.accountSecurityDetailService.patchAccountSecurityDetails(data);
  }
}
