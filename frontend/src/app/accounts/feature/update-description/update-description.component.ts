import {Component, inject, OnInit} from '@angular/core';
import {PersonService} from "../../../persons/data-access/person.service";
import {UpdateFormComponent} from "../../../shared/ui/update-form/update-form.component";
import {FormConfig} from "../../../shared/data-access/model/form-config";
import {Router} from "@angular/router";
import {PageConfig} from "../../../shared/data-access/model/page-config";

@Component({
  selector: 'update-description',
  standalone: true,
  imports: [
    UpdateFormComponent
  ],
  templateUrl: './update-description.component.html',
  styleUrl: './update-description.component.css'
})
export class UpdateDescriptionComponent implements OnInit {

  private personService = inject(PersonService);
  private router = inject(Router);

  public data: any;
  public fetchData: any;

  ngOnInit() {
    const nav = this.router.getCurrentNavigation();
    this.data = nav?.extras.state?.['data'] || history.state?.['data'];
    this.fetchData = this.data;
  }

  pageConfig: PageConfig = {
    title: 'Atualizar descrição',
    description: 'Descrição é a descrição no seu perfil pessoal público no Wheres.',
    footer: 'Ao salvar, sua descrição será atualizada para a nova descrição.'
  };

  formConfig: FormConfig = {
    fields: [
      {
        name: 'description', type: 'text', label: 'Descrição', appearance: 'outline', icon: 'edit'
      }
    ]
  };
  saveData = (data: any) => this.personService.patchDescription(data);
}
