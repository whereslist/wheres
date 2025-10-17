import {Component, inject} from '@angular/core';
import {AccountSecurityDetailService} from '../../data-access/account-secury-detail.service';
import {FormConfigModel} from "../../../form/data-access/model/form-config.model";
import {Router} from "@angular/router";
import {PageConfigModel} from "../../../page/data-access/model/page-config.model";
import {DynamicPageComponent} from "../../../page/ui/dynamic-page/dynamic-page.component";
import {Observable} from "rxjs";

@Component({
  selector: 'update-gender',
  imports: [DynamicPageComponent],
  templateUrl: './update-gender.component.html',
})
export class UpdateGenderComponent {

  public readonly pageConfig: PageConfigModel = {
    type: 'details',
    title: 'Atualizar gênero',
    description: 'Gênero da sua conta no Wheres.',
    footer: 'Ao salvar, você usará seu gênero para confirmar sua identidade.'
  };

  public readonly formConfig: FormConfigModel = {
    fields: [
      {
        name: 'gender',
        type: 'radio',
        label: 'Selecione um gênero',
        options: [
          {value: 'N', label: 'Não informado'},
          {value: 'M', label: 'Masculino'},
          {value: 'F', label: 'Feminino'}
        ],
        validators: [
          {type: 'required'}
        ],
      }
    ],
  };

  public initialData: any;

  private accountSecurityDetailService: AccountSecurityDetailService = inject(AccountSecurityDetailService);
  private router = inject(Router);

  constructor() {
    this.initialData = this.router.getCurrentNavigation()?.extras.state?.['data'] || history.state?.['data'];
    console.log('this', this.initialData);
  }

  saveData = (data: any): Observable<any> => {
    return this.accountSecurityDetailService.patchAccountSecurityDetails(data);
  }

}

