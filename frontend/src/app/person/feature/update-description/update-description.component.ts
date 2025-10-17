import {Component, inject} from '@angular/core';
import {PersonService} from "../../data-access/person.service";
import {FormConfigModel} from "../../../form/data-access/model/form-config.model";
import {Router} from "@angular/router";
import {PageConfigModel} from "../../../page/data-access/model/page-config.model";
import {DynamicPageComponent} from "../../../page/ui/dynamic-page/dynamic-page.component";
import {Observable} from "rxjs";

@Component({
  selector: 'app-update-description',
  imports: [DynamicPageComponent],
  templateUrl: './update-description.component.html',
})
export class UpdateDescriptionComponent {

  public readonly pageConfig: PageConfigModel = {
    type: 'details',
    title: 'Atualizar descrição',
    description: 'Descrição é a descrição no seu perfil pessoal público no Wheres.',
    footer: 'Ao salvar, sua descrição será atualizada para a nova descrição.'
  };

  public readonly formConfig: FormConfigModel = {
    fields: [
      {
        name: 'description',
        type: 'text',
        label: 'Descrição',
        hideLabel: true,
        appearance: 'outline',
        iconSuffix: 'edit'
      }
    ]
  };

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
