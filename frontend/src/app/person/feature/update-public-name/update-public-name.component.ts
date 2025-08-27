import {Component, inject, OnInit} from '@angular/core';
import {PersonService} from "../../data-access/person.service";
import {FormConfig} from "../../../form/data-access/model/form-config";
import {Router} from "@angular/router";
import {PageConfig} from "../../../page/data-access/model/page-config";
import {DynamicPageComponent} from "../../../page/ui/dynamic-page/dynamic-page.component";
import {Observable} from "rxjs";

@Component({
    selector: 'app-update-public-name',
    imports: [
        DynamicPageComponent
    ],
    templateUrl: './update-public-name.component.html',
    styleUrl: './update-public-name.component.css'
})
export class UpdatePublicNameComponent implements OnInit {

  public formConfig!: FormConfig;
  public readonly pageConfig: PageConfig = {
    type: 'details',
    title: 'Atualizar nome',
    description: 'Nome público é o nome no seu perfil pessoal público no Wheres.',
    footer: 'Ao salvar, seu nome será atualizado para o novo nome.'
  };

  private personService = inject(PersonService);
  private router = inject(Router);

  ngOnInit() {
    const data = this.router.getCurrentNavigation()?.extras.state?.['data'] || history.state?.['data'];
    this.formConfig = {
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
