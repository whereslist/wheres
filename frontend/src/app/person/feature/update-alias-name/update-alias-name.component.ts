import {Component, inject} from '@angular/core';
import {PersonService} from '../../data-access/person.service';
import {FormConfigModel} from "../../../form/data-access/model/form-config.model";
import {Router} from "@angular/router";
import {PageConfigModel} from "../../../page/data-access/model/page-config.model";
import {DynamicPageComponent} from "../../../page/ui/dynamic-page/dynamic-page.component";
import {Observable} from "rxjs";

@Component({
  selector: 'app-update-alias-name',
  imports: [DynamicPageComponent],
  templateUrl: './update-alias-name.component.html'
})
export class UpdateAliasNameComponent {

  public readonly pageConfig: PageConfigModel = {
    type: 'details',
    title: 'Atualizar apelido',
    description: 'Apelido é a informação pública usada para as pessoas te encontrarem no Wheres.',
    footer: 'Ao salvar, você será encontrado pelo seu novo apelido.'
  };

  public readonly formConfig: FormConfigModel = {
    fields: [
      {
        name: 'aliasName',
        type: 'text',
        label: 'Apelido',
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
