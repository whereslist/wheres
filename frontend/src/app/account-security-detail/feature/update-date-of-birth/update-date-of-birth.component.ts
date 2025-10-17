import {Component, inject} from '@angular/core';
import {AccountSecurityDetailService} from '../../data-access/account-secury-detail.service';
import {FormConfigModel} from "../../../form/data-access/model/form-config.model";
import {Router} from "@angular/router";
import {PageConfigModel} from "../../../page/data-access/model/page-config.model";
import {DynamicPageComponent} from "../../../page/ui/dynamic-page/dynamic-page.component";
import {Observable} from "rxjs";

@Component({
  selector: 'app-update-date-of-birth',
  imports: [DynamicPageComponent],
  templateUrl: './update-date-of-birth.component.html',
})
export class UpdateDateOfBirthComponent {

  public readonly pageConfig: PageConfigModel = {
    type: 'details',
    title: 'Atualizar data de nascimento',
    description: 'Data de nascimento é a informação secreta usada para recuperar sua conta e confirmar sua identidade no Wheres.',
    footer: 'Ao salvar, você usará a nova data de nascimento para confirmar sua identidade ou recuperar sua conta.'
  };

  public readonly formConfig: FormConfigModel = {
    fields: [
      {
        name: 'dateOfBirth',
        type: 'date',
        label: 'Data de nascimento',
        hideLabel: true,
        appearance: 'outline',
        validators: [
          {type: 'required'}
        ],
        iconSuffix: 'edit'
      }
    ]
  };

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
