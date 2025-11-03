import {Component, inject, OnInit} from '@angular/core';
import {PlaceService} from '../../../place/data-access/place.service';
import {ProfileConfig} from "../../data-access/profile-config";
import {ProfileData} from "../../data-access/profile-data";
import {ProfileComponent} from "../../ui/profile/profile.component";
import {Panel} from "../../data-access/profile-panel.enum";
import {ActivatedRoute} from "@angular/router";
import {ProfileStateService} from "../../data-access/profile-state.service";
import {ProfileReviewsComponent} from "../../../review/feature/profile-reviews/profile-reviews.component";

@Component({
  selector: 'app-profile-place',
  imports: [
    ProfileComponent,
    ProfileReviewsComponent
  ],
  templateUrl: './profile-place.component.html',
  styleUrl: './profile-place.component.css'
})
export class ProfilePlaceComponent implements OnInit {

  protected profileState = inject(ProfileStateService);
  private placeService = inject(PlaceService);
  private route = inject(ActivatedRoute);

  profileConfig: ProfileConfig = {
    panels: [Panel.Review, Panel.Announcement, Panel.Activity, Panel.Event, Panel.Product, Panel.Service],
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

  get activePanel(): Panel | null {
    return this.profileState.activePanel();
  }

  protected readonly Panel = Panel;
}
