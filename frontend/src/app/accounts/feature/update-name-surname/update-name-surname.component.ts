import {Component, inject, OnInit} from '@angular/core';
import {AccountService} from "../../data-access/account.service";
import {FormConfig} from "../../../shared/data-access/model/form-config";
import {Router} from "@angular/router";
import {PageConfig} from "../../../shared/data-access/model/page-config";
import {DynamicPageComponent} from "../../../shared/ui/dynamic-page/dynamic-page.component";

@Component({
  selector: 'update-name-surname',
  standalone: true,
  imports: [
    DynamicPageComponent
  ],
  templateUrl: './update-name-surname.component.html'
})
export class UpdateNameSurnameComponent implements OnInit {

  public formConfig!: FormConfig;
  public readonly pageConfig: PageConfig = {
    type: 'details',
    title: 'Atualizar nome e sobrenome',
    description: 'Nome e sobrenome da sua conta do Wheres.',
    footer: 'Ao salvar, seu nome e sobrenome da sua conta serão atualizados.'
  };

  private accountService = inject(AccountService);
  private router = inject(Router);

  ngOnInit() {
    const data = this.router.getCurrentNavigation()?.extras.state?.['data'] || history.state?.['data'];
    this.formConfig = {
      type: 'simple-form',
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
      ],
      saveData: (data: any) => this.accountService.patchBasicInformation(data),
      fetchData: data
    };
  }

}
