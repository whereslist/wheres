import {Component, inject} from '@angular/core';

import {AccountService} from '../../data-access/account.service';
import {FormConfigModel} from "../../../form/data-access/model/form-config.model";
import {Router} from "@angular/router";
import {PageConfigModel} from "../../../page/data-access/model/page-config.model";
import {DynamicPageComponent} from "../../../page/ui/dynamic-page/dynamic-page.component";
import {Observable} from "rxjs";
import {TranslateService} from "@ngx-translate/core";

@Component({
  selector: 'app-update-username',
  imports: [DynamicPageComponent],
  templateUrl: './update-username.component.html'
})
export class UpdateUsernameComponent {

  private translate = inject(TranslateService);

  public get pageConfig(): PageConfigModel {
    return {
      type: 'details',
      title: this.translate.instant('settings.updateEmail.title'),
      description: this.translate.instant('settings.updateEmail.description'),
      footer: this.translate.instant('settings.updateEmail.footer')
    };
  }

  public get formConfig(): FormConfigModel {
    return {
      fields: [
        {
          name: 'username',
          type: 'text',
          label: this.translate.instant('settings.updateEmail.email'),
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

  private accountService = inject(AccountService);
  private router = inject(Router);

  constructor() {
    this.initialData = this.router.getCurrentNavigation()?.extras.state?.['data'] || history.state?.['data'];
  }

  saveData = (data: any): Observable<any> => {
    return this.accountService.patchUsername(data);
  }

}
