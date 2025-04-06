import {Component, inject, OnInit} from '@angular/core';
import {AccountSecurityDetailService} from '../../data-access/account-secury-detail.service';
import {FormConfig} from "../../../shared/data-access/model/form-config";
import {NationalityService} from "../../../nationalities/data-access/nationality.service";
import {Router} from "@angular/router";
import {PageConfig} from "../../../shared/data-access/model/page-config";
import {DynamicPageComponent} from "../../../shared/ui/dynamic-page/dynamic-page.component";

@Component({
  selector: 'update-nationality',
  standalone: true,
  imports: [
    DynamicPageComponent
  ],
  templateUrl: './update-nationality.component.html',
})
export class UpdateNationalityComponent implements OnInit {

  public formConfig!: FormConfig;
  public pageConfig: PageConfig = {
    type: 'details',
    title: 'Atualizar nacionalidade',
    description: 'Nacionalidade é a informação pessoal usada para confirmar sua identidade no Wheres.',
    footer: 'Ao salvar, você usará a nacionalidade atualizada para confirmar sua identidade.'
  };

  private accountSecurityDetailService: AccountSecurityDetailService = inject(AccountSecurityDetailService);
  private nationalityService = inject(NationalityService);
  private router = inject(Router);

  ngOnInit() {
    const data = this.router.getCurrentNavigation()?.extras.state?.['data'] || history.state?.['data'];
    this.formConfig = {
      type: 'simple-form',
      fields: [
        {
          name: 'nationalityId',
          validators: [
            {type: 'required'}
          ],
          appearance: 'outline',
          type: 'select',
          label: 'Selecione sua nacionalidade',
          items: () => this.nationalityService.list()
        }
      ],
      saveData: (data: any) => this.accountSecurityDetailService.patchNationality(data),
      fetchData: data
    };
  }

}
