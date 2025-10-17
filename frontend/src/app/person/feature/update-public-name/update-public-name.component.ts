import {Component, inject} from '@angular/core';
import {PersonService} from "../../data-access/person.service";
import {FormConfigModel} from "../../../form/data-access/model/form-config.model";
import {Router} from "@angular/router";
import {PageConfigModel} from "../../../page/data-access/model/page-config.model";
import {DynamicPageComponent} from "../../../page/ui/dynamic-page/dynamic-page.component";
import {Observable} from "rxjs";

@Component({
  selector: 'app-update-public-name',
  imports: [DynamicPageComponent],
  templateUrl: './update-public-name.component.html'
})
export class UpdatePublicNameComponent {

  public readonly pageConfig: PageConfigModel = {
    type: 'details',
    title: 'Atualizar nome',
    description: 'Nome público é o nome no seu perfil pessoal público no Wheres.',
    footer: 'Ao salvar, seu nome será atualizado para o novo nome.'
  };

  public readonly formConfig: FormConfigModel = {
    fields: [
      {
        name: 'name',
        type: 'text',
        label: 'Nome público',
        hideLabel: true,
        appearance: 'outline',
        validators: [
          {type: 'required'}
        ],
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
