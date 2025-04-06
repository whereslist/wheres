import {Component, inject, OnInit} from '@angular/core';
import {AccountSecurityDetailService} from '../../data-access/account-secury-detail.service';
import {FormConfig} from "../../../shared/data-access/model/form-config";
import {Router} from "@angular/router";
import {PageConfig} from "../../../shared/data-access/model/page-config";
import {DynamicPageComponent} from "../../../shared/ui/dynamic-page/dynamic-page.component";

@Component({
  selector: 'update-gender',
  standalone: true,
  imports: [
    DynamicPageComponent
  ],
  templateUrl: './update-gender.component.html',
  styleUrl: './update-gender.component.css'
})
export class UpdateGenderComponent implements OnInit {

  public formConfig!: FormConfig;
  public pageConfig: PageConfig = {
    type: 'details',
    title: 'Atualizar gênero',
    description: 'Gênero da sua conta no Wheres.',
    footer: 'Ao salvar, você usará seu gênero para confirmar sua identidade.'
  };

  private accountSecurityDetailService: AccountSecurityDetailService = inject(AccountSecurityDetailService);
  private router = inject(Router);

  ngOnInit() {
    const data = this.router.getCurrentNavigation()?.extras.state?.['data'] || history.state?.['data'];
    this.formConfig = {
      type: 'simple-form',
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
      ],
      saveData: (data: any) => this.accountSecurityDetailService.patchGender(data),
      fetchData: data
    };
  }

}

