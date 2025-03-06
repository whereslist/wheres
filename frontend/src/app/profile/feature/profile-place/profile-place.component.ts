import {Component, inject} from '@angular/core';
import {PlaceService} from '../../../places/data-access/place.service';
import {ProfileConfig} from "../../data-access/profile-config";
import {ProfileData} from "../../data-access/profile-data";
import {ProfileComponent} from "../profile/profile.component";
import {Panel} from "../../data-access/profile-panel.enum";

@Component({
  selector: 'profile-place',
  standalone: true,
  imports: [
    ProfileComponent
  ],
  templateUrl: './profile-place.component.html',
  styleUrl: './profile-place.component.css'
})
export class ProfilePlaceComponent {

  private placeService = inject(PlaceService);

  profileConfig: ProfileConfig = {
    panels: [Panel.Schedule, Panel.Announcement, Panel.Activity, Panel.Event, Panel.Product, Panel.Service],
    showTabs: true,
    showBackButton: true,
    showFollowButton: true,
    showIsOpen: true,
    showCategory: true
  };

  fetchData: ProfileData = {
    loadByAliasName: (aliasName: string) => this.placeService.findByAliasName(aliasName),
    posts: {
        getPosts: () => null,
        getResponses: () => null,
        getShared: () => null
      },
  }

}
