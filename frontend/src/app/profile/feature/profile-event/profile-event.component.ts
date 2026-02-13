import { Component, effect, inject, OnInit, signal } from '@angular/core';
import { ActivatedRoute } from "@angular/router";
import { ProfileComponent } from "../../ui/profile/profile.component";
import { ProfileConfigModel } from "../../data-access/model/profile-config.model";
import { ProfileData } from "../../data-access/model/profile-data";
import { ProfileStateService } from "../../data-access/profile-state.service";
import { ProfileTooth } from "../../data-access/model/profile-tooth.enum";
import { EventService } from "../../../event/data-access/event.service";
import { ScheduleItemResponse } from "../../../event/data-access/model/event-profile-response";
import { ProfilePanelLoaderComponent } from "../../ui/profile-panel-loader/profile-panel-loader.component";
import { ScheduleCardComponent } from "../../../event/ui/schedule-card/schedule-card.component";
import { TranslateModule } from '@ngx-translate/core';

@Component({
  selector: 'app-profile-event',
  imports: [
    ProfileComponent,
    ProfilePanelLoaderComponent,
    ScheduleCardComponent,
    TranslateModule
  ],
  templateUrl: './profile-event.component.html',
  styleUrl: './profile-event.component.css'
})
export class ProfileEventComponent implements OnInit {

  protected profileState = inject(ProfileStateService);
  private eventService = inject(EventService);
  private route = inject(ActivatedRoute);
  public ProfileTooth = ProfileTooth;

  hasLoadedSchedule = signal<boolean>(false);
  isLoadingSchedule = signal<boolean>(false);
  scheduleItems = signal<ScheduleItemResponse[]>([]);

  constructor() {
    effect(() => {
      if (this.profileState.activePanel() === ProfileTooth.Schedule) {
        this.onSchedulePanelActivated();
      }
    });
  }

  profileConfig: ProfileConfigModel = {
    panels: [ProfileTooth.Schedule],
    showTabs: true,
    showBackButton: true,
    showFollowButton: true,
    showReviews: false,
    showPriceRange: false,
    showOpeningHours: false,
    showAddress: true,
    showIsOpen: false,
    showStatus: true,
    showCategory: false
  };

  fetchData: ProfileData = {
    loadByAliasName: (aliasName: string) => this.eventService.findByAliasName(aliasName),
  }

  ngOnInit(): void {
    this.route.data.subscribe(data => {
      if (data['aliasType'] !== 'EVENT') {
        return;
      }

      const aliasName = this.route.snapshot.paramMap.get('aliasName');
      if (!aliasName) {
        return;
      }

      this.hasLoadedSchedule.set(false);
      this.scheduleItems.set([]);
      this.profileState.loadProfile(aliasName, this.fetchData);
    });
  }

  private onSchedulePanelActivated(): void {
    if (this.hasLoadedSchedule() || this.isLoadingSchedule()) return;

    const data = this.profileState.data();
    if (!data || !data.aliasName) return;

    this.isLoadingSchedule.set(true);
    this.eventService.getSchedule(data.aliasName).subscribe({
      next: (items) => {
        const sorted = [...items].sort((a, b) => (a.orderIndex ?? 0) - (b.orderIndex ?? 0));
        this.scheduleItems.set(sorted);
        this.hasLoadedSchedule.set(true);
        this.isLoadingSchedule.set(false);
      },
      error: () => {
        this.hasLoadedSchedule.set(true);
        this.isLoadingSchedule.set(false);
      }
    });
  }

}
