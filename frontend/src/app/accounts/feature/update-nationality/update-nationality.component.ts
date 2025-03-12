import {Component, inject, OnInit} from '@angular/core';
import {AccountSecurityDetailService} from '../../data-access/account-secury-detail.service';
import {UpdateFormComponent} from "../../../shared/ui/update-form/update-form.component";
import {FormConfig} from "../../../shared/data-access/model/form-config";
import {NationalityService} from "../../../nationalities/data-access/nationality.service";
import {Router} from "@angular/router";
import {PageConfig} from "../../../shared/data-access/model/page-config";

@Component({
  selector: 'update-nationality',
  standalone: true,
  imports: [
    UpdateFormComponent
  ],
  templateUrl: './update-nationality.component.html',
})
export class UpdateNationalityComponent implements OnInit {

  private accountSecurityDetailService: AccountSecurityDetailService = inject(AccountSecurityDetailService);
  private nationalityService = inject(NationalityService);
  private router = inject(Router);

  private data!: any;
  public fetchData: any;

  ngOnInit() {
    const nav = this.router.getCurrentNavigation();
    this.data = nav?.extras.state?.['data'] || history.state?.['data'];
    this.fetchData = this.data;
  }

  pageConfig: PageConfig = {
    title: 'Atualizar nacionalidade',
    description: 'Nacionalidade é a informação pessoal usada para confirmar sua identidade no Wheres.',
    footer: 'Ao salvar, você usará a nacionalidade atualizada para confirmar sua identidade.'
  };

  formConfig: FormConfig = {
    fields: [
      {
        name: 'nationalityId',
        validators: [
          {type: 'required'}
        ],
        type: 'select',
        label: 'Selecione sua nacionalidade',
        items: () => this.nationalityService.list()
      }
    ]
  };
  saveData = (data: any) => this.accountSecurityDetailService.patchNationality(data);

}
