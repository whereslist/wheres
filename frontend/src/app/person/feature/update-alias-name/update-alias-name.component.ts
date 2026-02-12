import {Component, inject} from '@angular/core';
import {PersonService} from '../../data-access/person.service';
import {FormConfigModel} from "../../../form/data-access/model/form-config.model";
import {Router} from "@angular/router";
import {PageConfigModel} from "../../../page/data-access/model/page-config.model";
import {DynamicPageComponent} from "../../../page/ui/dynamic-page/dynamic-page.component";
import {Observable} from "rxjs";
import {TranslateService} from "@ngx-translate/core";

@Component({
  selector: 'app-update-alias-name',
  imports: [DynamicPageComponent],
  templateUrl: './update-alias-name.component.html'
})
export class UpdateAliasNameComponent {

  private translate = inject(TranslateService);

  public get pageConfig(): PageConfigModel {
    return {
      type: 'details',
      title: this.translate.instant('settings.updateAliasName.title'),
      description: this.translate.instant('settings.updateAliasName.description'),
      footer: this.translate.instant('settings.updateAliasName.footer')
    };
  }

  public get formConfig(): FormConfigModel {
    return {
      fields: [
        {
          name: 'aliasName',
          type: 'text',
          label: this.translate.instant('settings.updateAliasName.aliasName'),
          hideLabel: true,
          appearance: 'outline',
          validators: [
            {type: 'required'}
          ],
          textPrefix: '&',
          iconSuffix: 'edit'
        }
      ]
    };
  }

  public initialData: any;

  private personService = inject(PersonService);
  private router = inject(Router);

  constructor() {
    this.initialData = this.router.getCurrentNavigation()?.extras.state?.['data'] || history.state?.['data'];
  }

  public saveData = (data: any): Observable<any> => {
    return this.personService.patchAccountDetails(data);
  }

}
