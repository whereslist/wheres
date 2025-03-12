import {Component, inject, OnInit} from '@angular/core';
import {AccountService} from "../../data-access/account.service";
import {FormConfig} from "../../../shared/data-access/model/form-config";
import {UpdateFormComponent} from "../../../shared/ui/update-form/update-form.component";
import {Router} from "@angular/router";
import {PageConfig} from "../../../shared/data-access/model/page-config";

@Component({
  selector: 'update-name-surname',
  standalone: true,
  imports: [
    UpdateFormComponent
  ],
  templateUrl: './update-name-surname.component.html',
  styleUrls: ['../../ui/account-form.component.css']
})
export class UpdateNameSurnameComponent implements OnInit {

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
    title: 'Atualizar nome e sobrenome',
    description: 'Nome e sobrenome da sua conta do Wheres.',
    footer: 'Ao salvar, seu nome e sobrenome da sua conta serão atualizados.'
  };

  formConfig: FormConfig = {
    fields: [
      {
        name: 'firstName', type: 'text', label: 'Nome', appearance: 'outline',
        validators: [
          {type: 'required'}
        ],
        icon: 'edit'
      },
      {
        name: 'lastName', type: 'text', label: 'Sobrenome', appearance: 'outline',
        validators: [
          {type: 'required'}
        ],
        icon: 'edit'
      }
    ]
  };
  saveData = (data: any) => this.accountService.patchBasicInformation(data);

}
