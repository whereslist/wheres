import {Component, inject, OnInit} from '@angular/core';
import {PersonService} from "../../../persons/data-access/person.service";
import {FormConfig} from "../../../shared/data-access/model/form-config";
import {Router} from "@angular/router";
import {PageConfig} from "../../../shared/data-access/model/page-config";
import {DynamicPageComponent} from "../../../shared/ui/dynamic-page/dynamic-page.component";

@Component({
  selector: 'update-public-name',
  standalone: true,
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
      type: 'simple-form',
      fields: [
        {
          name: 'name', type: 'text', label: 'Nome público', appearance: 'outline',
          validators: [
            {type: 'required'}
          ],
          icon: 'edit'
        }
      ],
      saveData: (data: any) => this.personService.patchPublicName(data),
      fetchData: data
    };
  }

}
