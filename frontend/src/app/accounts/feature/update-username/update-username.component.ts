import {Component, inject, OnInit} from '@angular/core';

import {AccountService} from '../../data-access/account.service';
import {UpdateFormComponent} from "../../../shared/ui/update-form/update-form.component";
import {FormConfig} from "../../../shared/data-access/model/form-config";
import {Router} from "@angular/router";
import {PageConfig} from "../../../shared/data-access/model/page-config";

@Component({
  selector: 'update-username',
  standalone: true,
  imports: [
    UpdateFormComponent
  ],
  templateUrl: './update-username.component.html',
  styleUrls: ['../../ui/account-form.component.css']
})
export class UpdateUsernameComponent implements OnInit {

  private accountService = inject(AccountService);
  private router = inject(Router);

  public data: any;
  public fetchData: any;

  ngOnInit() {
    const nav = this.router.getCurrentNavigation();
    this.data = nav?.extras.state?.['data'] || history.state?.['data'];
    this.fetchData = this.data;
  }

  pageConfig: PageConfig = {
    title: 'Atualizar nome de usuário',
    description: 'Nome de usuário é a informação secreta usada para entrar no Wheres.',
    footer: 'Ao salvar, você usará o seu novo nome de usuário para entrar no Wheres.'
  };

  formConfig: FormConfig = {
    fields: [
      {
        name: 'username', type: 'text', label: 'Nome de usuário', appearance: 'outline',
        validators: [
          {type: 'required'}
        ],
        icon: 'edit'
      }
    ]
  };
  saveData = (data: any) => this.accountService.patchUsername(data);

}
