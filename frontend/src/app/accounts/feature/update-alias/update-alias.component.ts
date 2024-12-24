import {Component, inject} from '@angular/core';
import {PersonService} from 'src/app/persons/data-access/person.service';
import {UpdateFormComponent} from "../../../shared/ui/update-form/update-form.component";

@Component({
  selector: 'update-alias',
  standalone: true,
  imports: [
    UpdateFormComponent
  ],
  templateUrl: './update-alias.component.html',
  styleUrls: ['../../ui/account-form.component.css']
})
export class UpdateAliasComponent {

  private personService = inject(PersonService);

  fetchData = () => this.personService.getCurrentPerson();
  saveData = (data: any) => this.personService.patchAliasName(data.aliasName);
}
