import { Component, inject, OnInit } from '@angular/core';
import { PersonService } from '../../../person/data-access/person.service';
import { ProfileComponent } from "../../ui/profile/profile.component";
import { ProfileData } from "../../data-access/model/profile-data";
import { ProfileConfigModel } from "../../data-access/model/profile-config.model";
import { ProfileTooth } from "../../data-access/model/profile-tooth.enum";
import { ProfileStateService } from "../../data-access/profile-state.service";
import { ActivatedRoute } from "@angular/router";

@Component({
  selector: 'app-profile-person',
  imports: [
    ProfileComponent
  ],
  templateUrl: './profile-person.component.html',
  styleUrl: './profile-person.component.css'
})
export class ProfilePersonComponent implements OnInit {

  private profileState = inject(ProfileStateService);
  private personService = inject(PersonService);
  private route = inject(ActivatedRoute);

  profileConfig: ProfileConfigModel = {
    panels: [ProfileTooth.Schedule, ProfileTooth.Event, ProfileTooth.Service],
    showTabs: true,
    showBackButton: true,
    showFollowButton: true
  };

  fetchData: ProfileData = {
    loadByAliasName: (aliasName: string) => this.personService.findByAliasName(aliasName)
  }

  ngOnInit(): void {
    this.route.data.subscribe(data => {
      if (data['aliasType'] !== 'PERSON') {
        return;
      }

      const aliasName = this.route.snapshot.paramMap.get('aliasName');
      if (!aliasName) {
        return;
      }

      this.profileState.loadProfile(aliasName, this.fetchData);
    });
  }

}
