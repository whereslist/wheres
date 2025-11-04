import {Component, inject, OnInit} from '@angular/core';
import {PlaceService} from '../../../place/data-access/place.service';
import {ProfileConfigModel} from "../../data-access/model/profile-config.model";
import {ProfileData} from "../../data-access/model/profile-data";
import {ProfileComponent} from "../../ui/profile/profile.component";
import {ProfileTooth} from "../../data-access/model/profile-tooth.enum";
import {ActivatedRoute} from "@angular/router";
import {ProfileStateService} from "../../data-access/profile-state.service";

@Component({
  selector: 'app-profile-place',
  imports: [
    ProfileComponent
  ],
  templateUrl: './profile-place.component.html',
  styleUrl: './profile-place.component.css'
})
export class ProfilePlaceComponent implements OnInit {

  protected profileState = inject(ProfileStateService);
  private placeService = inject(PlaceService);
  private route = inject(ActivatedRoute);

  profileConfig: ProfileConfigModel = {
    panels: [ProfileTooth.Review, ProfileTooth.Announcement, ProfileTooth.Activity, ProfileTooth.Event, ProfileTooth.Product, ProfileTooth.Service],
    showTabs: true,
    showBackButton: true,
    showFollowButton: true,
    showReviews: true,
    showPriceRange: true,
    showOpeningHours: true,
    showAddress: true,
    showIsOpen: true,
    showCategory: true
  };

  fetchData: ProfileData = {
    loadByAliasName: (aliasName: string) => this.placeService.findByAliasName(aliasName),
  }

  ngOnInit(): void {
    const aliasName = this.route.snapshot.params['aliasName'];
    this.profileState.loadProfile(aliasName, this.fetchData);
  }

}
