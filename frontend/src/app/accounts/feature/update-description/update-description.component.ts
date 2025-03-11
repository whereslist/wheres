import {Component, inject} from '@angular/core';
import {PersonService} from "../../../persons/data-access/person.service";
import {UpdateFormComponent} from "../../../shared/ui/update-form/update-form.component";
import {FormConfig} from "../../../shared/data-access/model/form-config";

@Component({
  selector: 'update-description',
  standalone: true,
  imports: [
    UpdateFormComponent
  ],
  templateUrl: './update-description.component.html',
  styleUrl: './update-description.component.css'
})
export class UpdateDescriptionComponent {

  private personService = inject(PersonService);

  formConfig: FormConfig = {
    page: {
      title: 'Atualizar descrição',
      description: 'Descrição é a descrição no seu perfil pessoal público no Wheres.',
      footer: 'Ao salvar, sua descrição será atualizada para a nova descrição.'
    },
    fields: [
      {
        name: 'description', type: 'text', label: 'Descrição', appearance: 'outline', icon: 'edit'
      }
    ]
  };
  fetchData = () => this.personService.getCurrentPerson();
  saveData = (data: any) => this.personService.patchDescription(data);
}
