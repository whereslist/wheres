import {Component, inject, OnInit} from '@angular/core';
import {PersonService} from '../../data-access/person.service';
import {FormConfig} from "../../../form/data-access/model/form-config";
import {Router} from "@angular/router";
import {PageConfig} from "../../../page/data-access/model/page-config";
import {DynamicPageComponent} from "../../../page/ui/dynamic-page/dynamic-page.component";
import {Observable} from "rxjs";

@Component({
    selector: 'app-update-alias-name',
    imports: [
        DynamicPageComponent
    ],
    templateUrl: './update-alias-name.component.html'
})
export class UpdateAliasNameComponent implements OnInit {

  public formConfig!: FormConfig;
  public pageConfig: PageConfig = {
    type: 'details',
    title: 'Atualizar apelido',
    description: 'Apelido é a informação pública usada para as pessoas te encontrarem no Wheres.',
    footer: 'Ao salvar, você será encontrado pelo seu novo apelido.'
  };

  private personService = inject(PersonService);
  private router = inject(Router);

  ngOnInit() {

    const data = this.router.getCurrentNavigation()?.extras.state?.['data'] || history.state?.['data'];

    this.formConfig = {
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
          textPrefix: '&', icon: 'edit'
        }
      ],
      fetchData: data
    };
  }

  public saveData = (data: any): Observable<any> => {
    return this.personService.patchAccountDetails(data);
  }

}
