import {Component, inject} from '@angular/core';
import {AccountService} from "../../data-access/account.service";
import {FormConfigModel} from "../../../form/data-access/model/form-config.model";
import {Router} from "@angular/router";
import {PageConfigModel} from "../../../page/data-access/model/page-config.model";
import {DynamicPageComponent} from "../../../page/ui/dynamic-page/dynamic-page.component";
import {Observable} from "rxjs";
import {TranslateService} from "@ngx-translate/core";

@Component({
  selector: 'update-name-surname',
  imports: [DynamicPageComponent],
  templateUrl: './update-name-surname.component.html'
})
export class UpdateNameSurnameComponent {

  private translate = inject(TranslateService);

  public get pageConfig(): PageConfigModel {
    return {
      type: 'details',
      title: this.translate.instant('settings.updateNameSurname.title'),
      description: this.translate.instant('settings.updateNameSurname.description'),
      footer: this.translate.instant('settings.updateNameSurname.footer')
    };
  }

  public get formConfig(): FormConfigModel {
    return {
      fields: [
        {
          name: 'firstName',
          type: 'text',
          label: this.translate.instant('settings.updateNameSurname.firstName'),
          hideLabel: true,
          appearance: 'outline',
          validators: [{type: 'required'}],
          iconSuffix: 'edit'
        },
        {
          name: 'lastName',
          type: 'text',
          label: this.translate.instant('settings.updateNameSurname.lastName'),
          hideLabel: true,
          appearance: 'outline',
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

  public saveData = (data: any): Observable<any> => {
    return this.accountService.patchAccountDetails(data);
  };

}
