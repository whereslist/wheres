import {Component, inject} from '@angular/core';
import {PersonService} from "../../data-access/person.service";
import {FormConfigModel} from "../../../form/data-access/model/form-config.model";
import {Router} from "@angular/router";
import {PageConfigModel} from "../../../page/data-access/model/page-config.model";
import {DynamicPageComponent} from "../../../page/ui/dynamic-page/dynamic-page.component";
import {Observable} from "rxjs";
import {TranslateService} from "@ngx-translate/core";

@Component({
  selector: 'app-update-description',
  imports: [DynamicPageComponent],
  templateUrl: './update-description.component.html',
})
export class UpdateDescriptionComponent {

  private translate = inject(TranslateService);

  public get pageConfig(): PageConfigModel {
    return {
      type: 'details',
      title: this.translate.instant('settings.updateDescription.title'),
      description: this.translate.instant('settings.updateDescription.description'),
      footer: this.translate.instant('settings.updateDescription.footer')
    };
  }

  public get formConfig(): FormConfigModel {
    return {
      fields: [
        {
          name: 'description',
          type: 'text',
          label: this.translate.instant('settings.updateDescription.descriptionLabel'),
          hideLabel: true,
          appearance: 'outline',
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
