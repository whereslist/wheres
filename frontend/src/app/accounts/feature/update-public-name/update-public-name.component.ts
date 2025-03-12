import {Component, inject, OnInit} from '@angular/core';
import {PersonService} from "../../../persons/data-access/person.service";
import {UpdateFormComponent} from "../../../shared/ui/update-form/update-form.component";
import {FormConfig} from "../../../shared/data-access/model/form-config";
import {Router} from "@angular/router";
import {PageConfig} from "../../../shared/data-access/model/page-config";

@Component({
  selector: 'update-public-name',
  standalone: true,
  imports: [
    UpdateFormComponent
  ],
  templateUrl: './update-public-name.component.html',
  styleUrl: './update-public-name.component.css'
})
export class UpdatePublicNameComponent implements OnInit {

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
    title: 'Atualizar nome',
    description: 'Nome público é o nome no seu perfil pessoal público no Wheres.',
    footer: 'Ao salvar, seu nome será atualizado para o novo nome.'
  };

  formConfig: FormConfig = {
    fields: [
      {
        name: 'name', type: 'text', label: 'Nome público', appearance: 'outline',
        validators: [
          {type: 'required'}
        ],
        icon: 'edit'
      }
    ]
  };
  saveData = (data: any) => this.personService.patchPublicName(data);

}
