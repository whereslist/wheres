import {Component, inject, OnInit} from '@angular/core';
import {PersonService} from "../../../persons/data-access/person.service";
import {FormConfig} from "../../../shared/data-access/model/form-config";
import {Router} from "@angular/router";
import {PageConfig} from "../../../shared/data-access/model/page-config";
import {DynamicPageComponent} from "../../../shared/ui/dynamic-page/dynamic-page.component";

@Component({
  selector: 'update-description',
  standalone: true,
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
      type: 'simple-form',
      fields: [
        {
          name: 'description', type: 'text', label: 'Descrição', appearance: 'outline', icon: 'edit'
        }
      ],
      saveData: (data: any) => this.personService.patchDescription(data),
      fetchData: data
    };
  }
}
