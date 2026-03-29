import { Component, inject, OnInit, signal } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { ProfilePersonComponent } from '../profile-person/profile-person.component';
import { ProfilePlaceComponent } from '../profile-place/profile-place.component';
import { ProfileEventComponent } from '../profile-event/profile-event.component';
import { ProfileServiceProviderComponent } from '../profile-service-provider/profile-service-provider.component';
import { ProfileCommunityComponent } from '../profile-community/profile-community.component';
import { ProfileStateService } from "../../data-access/profile-state.service";

@Component({
  selector: 'app-profile-operator',
  imports: [
    ProfilePersonComponent,
    ProfilePlaceComponent,
    ProfileEventComponent,
    ProfileServiceProviderComponent,
    ProfileCommunityComponent
  ],
  templateUrl: './profile-operator.component.html',
  styleUrl: './profile-operator.component.css',
  providers: [ProfileStateService]
})
export class ProfileOperatorComponent implements OnInit {

  private route = inject(ActivatedRoute);
  private profileState = inject(ProfileStateService);
  public aliasType = signal<string>('');

  ngOnInit(): void {
    this.route.data.subscribe(data => {
      const aliasTypeValue = data['aliasType'] as string | undefined;
      if (aliasTypeValue) {
        this.aliasType.set(aliasTypeValue);
        this.profileState.setTargetType(aliasTypeValue);
      }
    });
  }
}
