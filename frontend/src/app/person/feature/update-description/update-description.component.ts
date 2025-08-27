import {Component, inject, OnInit} from '@angular/core';
import {PersonService} from "../../data-access/person.service";
import {FormConfig} from "../../../form/data-access/model/form-config";
import {Router} from "@angular/router";
import {PageConfig} from "../../../page/data-access/model/page-config";
import {DynamicPageComponent} from "../../../page/ui/dynamic-page/dynamic-page.component";
import {Observable} from "rxjs";

@Component({
    selector: 'app-update-description',
    imports: [
        DynamicPageComponent
    ],
    templateUrl: './update-description.component.html',
    styleUrl: './update-description.component.css'
})
export class UpdateDescriptionComponent implements OnInit {

  public formConfig!: FormConfig;
  public pageConfig: PageConfig = {
    type: 'details',
    title: 'Atualizar descrição',
    description: 'Descrição é a descrição no seu perfil pessoal público no Wheres.',
    footer: 'Ao salvar, sua descrição será atualizada para a nova descrição.'
  };

  private personService = inject(PersonService);
  private router = inject(Router);

  ngOnInit() {
    const data = this.router.getCurrentNavigation()?.extras.state?.['data'] || history.state?.['data'];
    this.formConfig = {
      fields: [
        {
          name: 'description',
          type: 'text',
          label: 'Descrição',
          hideLabel: true,
          appearance: 'outline',
          icon: 'edit'
        }
      ],
      fetchData: data
    };
  }

  public saveData = (data: any): Observable<any> => {
    return this.personService.patchAccountDetails(data);
  }
}
