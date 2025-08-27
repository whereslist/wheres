import {Component, inject, OnInit} from '@angular/core';
import {AccountSecurityDetailService} from '../../data-access/account-secury-detail.service';
import {FormConfig} from "../../../form/data-access/model/form-config";
import {Router} from "@angular/router";
import {PageConfig} from "../../../page/data-access/model/page-config";
import {DynamicPageComponent} from "../../../page/ui/dynamic-page/dynamic-page.component";
import {Observable} from "rxjs";

@Component({
    selector: 'app-update-date-of-birth',
    imports: [
        DynamicPageComponent
    ],
    templateUrl: './update-date-of-birth.component.html',
    styleUrls: ['../../../account/ui/account-form.component.css']
})
export class UpdateDateOfBirthComponent implements OnInit {

  public formConfig!: FormConfig;
  public pageConfig: PageConfig = {
    type: 'details',
    title: 'Atualizar data de nascimento',
    description: 'Data de nascimento é a informação secreta usada para recuperar sua conta e confirmar sua identidade no Wheres.',
    footer: 'Ao salvar, você usará a nova data de nascimento para confirmar sua identidade ou recuperar sua conta.'
  };

  private accountSecurityDetailService = inject(AccountSecurityDetailService);
  private router = inject(Router);

  ngOnInit() {
    const data = this.router.getCurrentNavigation()?.extras.state?.['data'] || history.state?.['data'];
    this.formConfig = {
      fields: [
        {
          name: 'dateOfBirth',
          type: 'date',
          label: 'Data de nascimento',
          hideLabel: true,
          appearance: 'outline',
          validators: [
            {type: 'required'}
          ],
          icon: 'edit'
        }
      ],
      fetchData: data
    };
  }

  public saveData = (data: any): Observable<any> => {
    return this.accountSecurityDetailService.patchAccountSecurityDetails(data);
  }
}
