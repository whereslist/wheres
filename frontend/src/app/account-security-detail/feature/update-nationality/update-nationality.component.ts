import {Component, inject} from '@angular/core';
import {AccountSecurityDetailService} from '../../data-access/account-secury-detail.service';
import {FormConfigModel} from "../../../form/data-access/model/form-config.model";
import {NationalityService} from "../../../nationality/data-access/nationality.service";
import {Router} from "@angular/router";
import {PageConfigModel} from "../../../page/data-access/model/page-config.model";
import {DynamicPageComponent} from "../../../page/ui/dynamic-page/dynamic-page.component";
import {Observable} from "rxjs";
import {TranslateService} from "@ngx-translate/core";

@Component({
  selector: 'update-nationality',
  imports: [DynamicPageComponent],
  templateUrl: './update-nationality.component.html'
})
export class UpdateNationalityComponent {

  private translate = inject(TranslateService);

  public get pageConfig(): PageConfigModel {
    return {
      type: 'details',
      title: this.translate.instant('settings.updateNationality.title'),
      description: this.translate.instant('settings.updateNationality.description'),
      footer: this.translate.instant('settings.updateNationality.footer')
    };
  }

  public get formConfig(): FormConfigModel {
    return {
      fields: [
        {
          name: 'nationalityId',
          validators: [
            {type: 'required'}
          ],
          appearance: 'outline',
          type: 'select',
          label: this.translate.instant('form.selectNationality'),
          hideLabel: true,
          dataSource: {
            type: 'remote',
            load: () => this.nationalityService.list()
          },
        }
      ],
    };
  }

  public initialData: any;

  private accountSecurityDetailService: AccountSecurityDetailService = inject(AccountSecurityDetailService);
  private nationalityService = inject(NationalityService);
  private router = inject(Router);

  constructor() {
    this.initialData = this.router.getCurrentNavigation()?.extras.state?.['data'] || history.state?.['data'];
  }

  saveData = (data: any): Observable<any> => {
    return this.accountSecurityDetailService.patchAccountSecurityDetails(data);
  }
}
