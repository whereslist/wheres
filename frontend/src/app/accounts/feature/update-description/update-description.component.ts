import {Component, inject} from '@angular/core';
import {PersonService} from "../../../persons/data-access/person.service";
import {UpdateFormComponent} from "../../../shared/ui/update-form/update-form.component";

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

  fetchData = () => this.personService.getCurrentPerson();
  saveData = (data: any) => this.personService.patchDescription(data.description);
}
