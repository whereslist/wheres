import {Component, inject} from '@angular/core';
import {AccountService} from "../../data-access/account.service";
import {FormConfigModel} from "../../../form/data-access/model/form-config.model";
import {Router} from "@angular/router";
import {PageConfigModel} from "../../../page/data-access/model/page-config.model";
import {DynamicPageComponent} from "../../../page/ui/dynamic-page/dynamic-page.component";
import {Observable} from "rxjs";

@Component({
  selector: 'update-name-surname',
  imports: [DynamicPageComponent],
  templateUrl: './update-name-surname.component.html'
})
export class UpdateNameSurnameComponent {

  public readonly pageConfig: PageConfigModel = {
    type: 'details',
    title: 'Atualizar nome e sobrenome',
    description: 'Nome e sobrenome da sua conta do Wheres.',
    footer: 'Ao salvar, seu nome e sobrenome da sua conta serão atualizados.'
  };

  public readonly formConfig: FormConfigModel = {
    fields: [
      {
        name: 'firstName',
        type: 'text',
        label: 'Nome',
        hideLabel: true,
        appearance: 'outline',
        validators: [{type: 'required'}],
        iconSuffix: 'edit'
      },
      {
        name: 'lastName',
        type: 'text',
        label: 'Sobrenome',
        hideLabel: true,
        appearance: 'outline',
        iconSuffix: 'edit'
      }
    ]
  };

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
