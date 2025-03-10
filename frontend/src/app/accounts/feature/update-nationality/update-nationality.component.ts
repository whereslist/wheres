import {Component, inject, OnInit} from '@angular/core';
import {AccountSecurityDetailService} from '../../data-access/account-secury-detail.service';
import {MatButtonModule} from '@angular/material/button';
import {MatIconModule} from '@angular/material/icon';
import {MatRadioModule} from '@angular/material/radio';
import {UpdateFormComponent} from "../../../shared/ui/update-form/update-form.component";
import {FormConfig} from "../../../shared/data-access/model/form-config";
import {NationalityService} from "../../../nationalities/data-access/nationality.service";
import {SharedLanguageService} from "../../../shared/data-access/shared-language.service";
import {Router} from "@angular/router";

@Component({
  selector: 'update-nationality',
  standalone: true,
  imports: [
    MatButtonModule,
    MatRadioModule,
    MatIconModule,
    UpdateFormComponent
  ],
  templateUrl: './update-nationality.component.html',
})
export class UpdateNationalityComponent implements OnInit {

  private accountSecurityDetailService: AccountSecurityDetailService = inject(AccountSecurityDetailService);
  private nationalityService = inject(NationalityService);
  private sharedLanguageService = inject(SharedLanguageService);
  private data!: any;
  public fetchData: any;

  constructor(private router: Router) {
  }

  ngOnInit() {
    const nav = this.router.getCurrentNavigation();
    this.data = nav?.extras.state?.['data'] || history.state?.['data'];
    this.fetchData = {'nationalityId': this.data};
  }

  formConfig: FormConfig = {
    page: {
      title: 'Atualizar nacionalidade',
      description: 'Nacionalidade é a informação pessoal usada para confirmar sua identidade no Wheres.',
      footer: 'Ao salvar, você usará a nacionalidade atualizada para confirmar sua identidade.'
    },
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
