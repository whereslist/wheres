import { Component, inject, OnInit } from '@angular/core';
import { PlaceService } from '../../../place/data-access/place.service';
import { ProfileConfigModel } from "../../data-access/model/profile-config.model";
import { ProfileData } from "../../data-access/model/profile-data";
import { ProfileComponent } from "../../ui/profile/profile.component";
import { ProfileTooth } from "../../data-access/model/profile-tooth.enum";
import { ActivatedRoute } from "@angular/router";
import { ProfileStateService } from "../../data-access/profile-state.service";
import { ProfilePanelLoaderComponent } from "../../ui/profile-panel-loader/profile-panel-loader.component";

@Component({
  selector: 'app-profile-place',
  imports: [
    ProfileComponent,
    ProfilePanelLoaderComponent
  ],
  templateUrl: './profile-place.component.html',
  styleUrl: './profile-place.component.css'
})
export class ProfilePlaceComponent implements OnInit {

  protected profileState = inject(ProfileStateService);
  private placeService = inject(PlaceService);
  private route = inject(ActivatedRoute);
  public ProfileTooth = ProfileTooth; // Para usar o Enum no template
  private aliasName!: string;

  profileConfig: ProfileConfigModel = {
    panels: [ProfileTooth.Review, ProfileTooth.Event, ProfileTooth.Product, ProfileTooth.Service],
    showTabs: true,
    showBackButton: true,
    showFollowButton: true,
    showReviews: true,
    showPriceRange: true,
    showOpeningHours: true,
    showAddress: true,
    showIsOpen: true,
    showStatus: false,
    showCategory: true
  };

  fetchData: ProfileData = {
    loadByAliasName: (aliasName: string) => this.placeService.findByAliasName(aliasName),
  }

  ngOnInit(): void {
    this.route.params.subscribe(params => {
      this.aliasName = params['aliasName'];
      this.profileState.loadProfile(this.aliasName, this.fetchData);
    });
  }

  // 4. Defina as funções de "fetch" para cada painel
  // O 'panel-loader' chamará estas funções.
  // Elas já têm o 'aliasName' no escopo.

  // fetchProductsFn = (page: number, size: number): Observable<Page<any>> => {
  //   return this.productService.getProductsByAlias(this.aliasName, page, size);
  // }

  // fetchServicesFn = (page: number, size: number): Observable<Page<any>> => {
  //   return this.serviceService.getServicesByAlias(this.aliasName, page, size);
  // }

}
