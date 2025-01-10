import {Component, inject} from '@angular/core';
import {PersonService} from '../../../persons/data-access/person.service';
import {ProfileComponent} from "../profile/profile.component";
import {ProfileData} from "../../data-access/profile-data";
import {ProfileConfig} from "../../data-access/profile-config";

@Component({
  selector: 'profile-person',
  standalone: true,
  imports: [
    ProfileComponent
  ],
  templateUrl: './profile-person.component.html',
  styleUrl: './profile-person.component.css'
})
export class ProfilePersonComponent {

  private personService = inject(PersonService);

  profileConfig: ProfileConfig = {
    panels: ['agenda', 'anuncios', 'atividades', 'eventos', 'produtos', 'servicos'],
    showTabs: true,
    showBackButton: true,
    showFollowButton: true
  };

  fetchData: ProfileData = {
    getCurrent: () => this.personService.getCurrentPerson(),
    loadByAliasName: (aliasName: string) => this.personService.findByAliasName(aliasName),
    posts: {
      getPosts: (aliasName: string) => this.personService.getPosts(aliasName),
      getResponses: (aliasName: string) => this.personService.getResponses(aliasName),
      getShared: (aliasName: string) => this.personService.getShared(aliasName)
    }
  }

}
