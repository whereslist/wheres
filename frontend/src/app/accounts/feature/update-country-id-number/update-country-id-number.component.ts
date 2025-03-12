import {Component, inject, OnInit} from '@angular/core';
import {FormConfig} from "../../../shared/data-access/model/form-config";
import {UpdateFormComponent} from "../../../shared/ui/update-form/update-form.component";
import {AccountSecurityDetailService} from "../../data-access/account-secury-detail.service";
import {Router} from "@angular/router";
import {PageConfig} from "../../../shared/data-access/model/page-config";

@Component({
  selector: 'app-update-country-id-number',
  standalone: true,
  imports: [
    UpdateFormComponent
  ],
  templateUrl: './update-country-id-number.component.html',
  styleUrls: ['../../ui/account-form.component.css']
})
export class UpdateCountryIdNumberComponent implements OnInit {

  private accountSecurityDetailService = inject(AccountSecurityDetailService);
  private router = inject(Router);

  public data: any;
  public fetchData: any;

  ngOnInit() {
    const nav = this.router.getCurrentNavigation();
    this.data = nav?.extras.state?.['data'] || history.state?.['data'];
    this.fetchData = this.data;
  }

  pageConfig: PageConfig = {
    title: 'Atualizar número de identificação',
    description: 'Número de identificação do País é a informação secreta usada para recuperar sua conta e confirmar sua identidade no Wheres.',
    footer: 'Ao salvar, você usará o novo número para confirmar sua identidade ou recuperar sua conta.'
  };

  formConfig: FormConfig = {
    fields: [
      {
        name: 'countryIDNumber', type: 'text', label: 'Número de identificação', appearance: 'outline',
        validators: [
          {type: 'required'}
        ],
        icon: 'edit'
      }
    ]
  };
  saveData = (data: any) => this.accountSecurityDetailService.patchCountryIDNumber(data);
}
