import {Component, inject, OnInit} from '@angular/core';
import {AccountSecurityDetailService} from '../../data-access/account-secury-detail.service';
import {UpdateFormComponent} from "../../../shared/ui/update-form/update-form.component";
import {FormConfig} from "../../../shared/data-access/model/form-config";
import {Router} from "@angular/router";
import {PageConfig} from "../../../shared/data-access/model/page-config";

@Component({
  selector: 'app-update-date-of-birth',
  standalone: true,
  imports: [
    UpdateFormComponent
  ],
  templateUrl: './update-date-of-birth.component.html',
  styleUrls: ['../../ui/account-form.component.css']
})
export class UpdateDateOfBirthComponent implements OnInit {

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
    title: 'Atualizar data de nascimento',
    description: 'Data de nascimento é a informação secreta usada para recuperar sua conta e confirmar sua identidade no Wheres.',
    footer: 'Ao salvar, você usará a nova data de nascimento para confirmar sua identidade ou recuperar sua conta.'
  };

  formConfig: FormConfig = {
    fields: [
      {
        name: 'dateOfBirth', type: 'date', label: 'Data de nascimento', appearance: 'outline',
        validators: [
          {type: 'required'}
        ],
        icon: 'edit'
      }
    ]
  };
  saveData = (data: any) => this.accountSecurityDetailService.patchDateOfBirth(data);
}
