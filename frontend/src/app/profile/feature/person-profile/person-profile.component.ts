import {Component, inject} from '@angular/core';
import {PersonService} from '../../../persons/data-access/person.service';
import {ProfileComponent} from "../profile/profile.component";

@Component({
  selector: 'person-profile',
  standalone: true,
  imports: [
    ProfileComponent
  ],
  templateUrl: './person-profile.component.html',
  styleUrl: './person-profile.component.css'
})
export class PersonProfileComponent {

  private personService = inject(PersonService);

  profileConfig: any = {
    panels: ['agenda', 'anuncios', 'atividades', 'eventos', 'produtos', 'servicos'],
    showTabs: true,
    showBackButton: true,
    showFollowButton: true
  };

  fetchData = () => this.personService.getCurrentPerson();
  loadByAliasName = (aliasName: string) => this.personService.findByAliasName(aliasName);
}
