import {Component, inject} from '@angular/core';
import {PersonService} from "../../../persons/data-access/person.service";
import {UpdateFormComponent} from "../../../shared/ui/update-form/update-form.component";
import {FormConfig} from "../../../shared/data-access/model/form-config";

@Component({
  selector: 'update-public-name',
  standalone: true,
  imports: [
    UpdateFormComponent
  ],
  templateUrl: './update-public-name.component.html',
  styleUrl: './update-public-name.component.css'
})
export class UpdatePublicNameComponent {

  private personService = inject(PersonService);

  formConfig: FormConfig = {
    page: {
      title: 'Atualizar nome',
      description: 'Nome público é o nome no seu perfil pessoal público no Wheres.',
      footer: 'Ao salvar, seu nome será atualizado para o novo nome.'
    },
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
  fetchData = () => this.personService.getCurrentPerson();
  saveData = (data: any) => this.personService.patchPublicName(data);

}
