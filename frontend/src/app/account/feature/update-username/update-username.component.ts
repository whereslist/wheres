import {Component, inject} from '@angular/core';

import {AccountService} from '../../data-access/account.service';
import {FormConfigModel} from "../../../form/data-access/model/form-config.model";
import {Router} from "@angular/router";
import {PageConfigModel} from "../../../page/data-access/model/page-config.model";
import {DynamicPageComponent} from "../../../page/ui/dynamic-page/dynamic-page.component";
import {Observable} from "rxjs";

@Component({
  selector: 'app-update-username',
  imports: [DynamicPageComponent],
  templateUrl: './update-username.component.html'
})
export class UpdateUsernameComponent {

  public readonly pageConfig: PageConfigModel = {
    type: 'details',
    title: 'Atualizar e-mail',
    description: 'E-mail é a informação usada para entrar no Wheres.',
    footer: 'Ao salvar, você usará o seu novo e-mail para entrar no Wheres.'
  };

  public readonly formConfig: FormConfigModel = {
    fields: [
      {
        name: 'username',
        type: 'text',
        label: 'E-mail',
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

  private accountService = inject(AccountService);
  private router = inject(Router);

  constructor() {
    this.initialData = this.router.getCurrentNavigation()?.extras.state?.['data'] || history.state?.['data'];
  }

  saveData = (data: any): Observable<any> => {
    return this.accountService.patchUsername(data);
  }

}
