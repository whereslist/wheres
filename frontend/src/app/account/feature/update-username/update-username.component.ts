import {Component, inject, OnInit} from '@angular/core';

import {AccountService} from '../../data-access/account.service';
import {FormConfig} from "../../../form/data-access/model/form-config";
import {Router} from "@angular/router";
import {PageConfig} from "../../../page/data-access/model/page-config";
import {DynamicPageComponent} from "../../../page/ui/dynamic-page/dynamic-page.component";
import {Observable} from "rxjs";

@Component({
  selector: 'update-username',
  standalone: true,
  imports: [
    DynamicPageComponent
  ],
  templateUrl: './update-username.component.html'
})
export class UpdateUsernameComponent implements OnInit {

  public formConfig!: FormConfig;
  public readonly pageConfig: PageConfig = {
    type: 'details',
    title: 'Atualizar nome de usuário',
    description: 'Nome de usuário é a informação secreta usada para entrar no Wheres.',
    footer: 'Ao salvar, você usará o seu novo nome de usuário para entrar no Wheres.'
  };

  private accountService = inject(AccountService);
  private router = inject(Router);

  ngOnInit() {
    const data = this.router.getCurrentNavigation()?.extras.state?.['data'] || history.state?.['data'];
    this.formConfig = {
      fields: [
        {
          name: 'username', type: 'text', label: 'Nome de usuário', appearance: 'outline',
          validators: [
            {type: 'required'}
          ],
          icon: 'edit'
        }
      ],
      fetchData: data
    };
  }

  saveData = (data: any): Observable<any> => {
    return this.accountService.patchUsername(data);
  }

}
