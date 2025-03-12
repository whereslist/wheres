import {Component, inject, OnInit} from '@angular/core';
import {AccountSecurityDetailService} from '../../data-access/account-secury-detail.service';
import {UpdateFormComponent} from "../../../shared/ui/update-form/update-form.component";
import {FormConfig} from "../../../shared/data-access/model/form-config";
import {Router} from "@angular/router";
import {PageConfig} from "../../../shared/data-access/model/page-config";

@Component({
  selector: 'update-gender',
  standalone: true,
  imports: [
    UpdateFormComponent
  ],
  templateUrl: './update-gender.component.html',
  styleUrl: './update-gender.component.css'
})
export class UpdateGenderComponent implements OnInit {

  private accountSecurityDetailService: AccountSecurityDetailService = inject(AccountSecurityDetailService);
  private router = inject(Router);

  public data: any;
  public fetchData: any;

  ngOnInit() {
    const nav = this.router.getCurrentNavigation();
    this.data = nav?.extras.state?.['data'] || history.state?.['data'];
    this.fetchData = this.data;
  }

  pageConfig: PageConfig = {
    title: 'Atualizar gênero',
    description: 'Gênero da sua conta no Wheres.',
    footer: 'Ao salvar, você usará seu gênero para confirmar sua identidade.'
  };

  formConfig: FormConfig = {
    fields: [
      {
        name: 'gender', type: 'radio', label: 'Selecione um gênero', options: [
          {value: 'N', label: 'Não informado'},
          {value: 'M', label: 'Masculino'},
          {value: 'F', label: 'Feminino'}
        ],
        validators: [
          {type: 'required'}
        ],
      }
    ]
  };
  saveData = (data: any) => this.accountSecurityDetailService.patchGender(data);

}

