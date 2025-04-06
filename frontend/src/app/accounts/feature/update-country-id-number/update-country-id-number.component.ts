import {Component, inject, OnInit} from '@angular/core';
import {FormConfig} from "../../../shared/data-access/model/form-config";
import {AccountSecurityDetailService} from "../../data-access/account-secury-detail.service";
import {Router} from "@angular/router";
import {PageConfig} from "../../../shared/data-access/model/page-config";
import {DynamicPageComponent} from "../../../shared/ui/dynamic-page/dynamic-page.component";

@Component({
  selector: 'app-update-country-id-number',
  standalone: true,
  imports: [
    DynamicPageComponent
  ],
  templateUrl: './update-country-id-number.component.html',
  styleUrls: ['../../ui/account-form.component.css']
})
export class UpdateCountryIdNumberComponent implements OnInit {

  public formConfig!: FormConfig;
  public pageConfig: PageConfig = {
    type: 'details',
    title: 'Atualizar número de identificação',
    description: 'Número de identificação do País é a informação secreta usada para recuperar sua conta e confirmar sua identidade no Wheres.',
    footer: 'Ao salvar, você usará o novo número para confirmar sua identidade ou recuperar sua conta.'
  };

  private accountSecurityDetailService = inject(AccountSecurityDetailService);
  private router = inject(Router);

  ngOnInit() {
    const data = this.router.getCurrentNavigation()?.extras.state?.['data'] || history.state?.['data'];
    this.formConfig = {
      type: 'simple-form',
      fields: [
        {
          name: 'countryIDNumber', type: 'text', label: 'Número de identificação', appearance: 'outline',
          validators: [
            {type: 'required'}
          ],
          icon: 'edit'
        }
      ],
      saveData: (data: any) => this.accountSecurityDetailService.patchCountryIDNumber(data),
      fetchData: data
    };
  }

}
