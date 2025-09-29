import {Component, inject} from '@angular/core';

import {AccountService} from '../../data-access/account.service';
import {FormConfig} from "../../../form/data-access/model/form-config";
import {Router} from "@angular/router";
import {PageConfig} from "../../../page/data-access/model/page-config";
import {DynamicPageComponent} from "../../../page/ui/dynamic-page/dynamic-page.component";
import {Observable} from "rxjs";

@Component({
  selector: 'app-update-username',
  imports: [DynamicPageComponent],
  templateUrl: './update-username.component.html'
})
export class UpdateUsernameComponent {

  public readonly pageConfig: PageConfig = {
    type: 'details',
    title: 'Atualizar nome de usuário',
    description: 'Nome de usuário é a informação secreta usada para entrar no Wheres.',
    footer: 'Ao salvar, você usará o seu novo nome de usuário para entrar no Wheres.'
  };

  public readonly formConfig: FormConfig = {
    fields: [
      {
        name: 'username',
        type: 'text',
        label: 'Nome de usuário',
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
