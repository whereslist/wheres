import {Component, inject, OnInit} from '@angular/core';
import {PersonService} from 'src/app/persons/data-access/person.service';
import {FormConfig} from "../../../shared/data-access/model/form-config";
import {Router} from "@angular/router";
import {PageConfig} from "../../../shared/data-access/model/page-config";
import {DynamicPageComponent} from "../../../shared/ui/dynamic-page/dynamic-page.component";

@Component({
  selector: 'update-alias',
  standalone: true,
  imports: [
    DynamicPageComponent
  ],
  templateUrl: './update-alias.component.html'
})
export class UpdateAliasComponent implements OnInit {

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
      type: 'simple-form',
      fields: [
        {
          name: 'aliasName', type: 'text', label: 'Apelido', appearance: 'outline',
          validators: [
            {type: 'required'}
          ],
          textPrefix: '&', icon: 'edit'
        }
      ],
      saveData: (data: any) => this.personService.patchAliasName(data),
      fetchData: data
    };
  }

}
