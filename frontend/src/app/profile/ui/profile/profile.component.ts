import { Component, inject, Input } from '@angular/core';
import { CommonModule } from '@angular/common';

import { ProfileTeethComponent } from "../profile-teeth/profile-teeth.component";
import { ProfileData } from "../../data-access/model/profile-data";
import { ProfileConfigModel } from "../../data-access/model/profile-config.model";
import { ProfileTooth } from "../../data-access/model/profile-tooth.enum";
import { ProfileStateService } from "../../data-access/profile-state.service";
import { ProfileFaceComponent } from "../profile-face/profile-face.component";
import { ProfileHeaderComponent } from "../profile-header/profile-header.component";

@Component({
  selector: 'app-profile',
  imports: [
    CommonModule,
    ProfileFaceComponent,
    ProfileHeaderComponent,
    ProfileTeethComponent
  ],
  templateUrl: './profile.component.html',
  styleUrl: './profile.component.css'
})
export class ProfileComponent {

  @Input() fetchData!: ProfileData;
  @Input() config!: ProfileConfigModel;

  public state = inject(ProfileStateService);

  get activePanel(): ProfileTooth | null {
    return this.state.activePanel();
  }

  onPanelSelected(panel: ProfileTooth) {
    this.state.selectPanel(panel);
  }

}
