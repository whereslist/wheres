import {Component, inject, Input} from '@angular/core';
import {CommonModule} from "@angular/common";
import {ProfilePanelsComponent} from "../../ui/profile-panel/profile-panel.component";
import {ProfileData} from "../../data-access/profile-data";
import {ProfileConfig} from "../../data-access/profile-config";
import {Panel} from "../../data-access/profile-panel.enum";
import {ProfileStateService} from "../../data-access/profile-state.service";
import {ProfileBodyComponent} from "../../ui/profile-body/profile-body.component";
import {ProfileHeaderComponent} from "../../ui/profile-header/profile-header.component";

@Component({
  selector: 'app-profile',
  imports: [
    CommonModule,
    ProfilePanelsComponent,
    ProfileBodyComponent,
    ProfileHeaderComponent
  ],
  templateUrl: './profile.component.html',
  styleUrl: './profile.component.css'
})
export class ProfileComponent {

  @Input() fetchData!: ProfileData;
  @Input() config!: ProfileConfig;

  public state = inject(ProfileStateService);
  public activePanel: Panel | null = null;

  onPanelSelected(panel: Panel) {
    this.activePanel = this.activePanel === panel ? null : panel;
  }


}
