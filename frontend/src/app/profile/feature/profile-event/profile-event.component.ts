import { Component, effect, inject, OnInit, signal } from '@angular/core';
import { ActivatedRoute } from "@angular/router";
import { ProfileComponent } from "../../ui/profile/profile.component";
import { ProfileConfigModel } from "../../data-access/model/profile-config.model";
import { ProfileData } from "../../data-access/model/profile-data";
import { ProfileStateService } from "../../data-access/profile-state.service";
import { ProfileTooth } from "../../data-access/model/profile-tooth.enum";
import { EventService } from "../../../event/data-access/event.service";
import { ProfilePanelLoaderComponent } from "../../ui/profile-panel-loader/profile-panel-loader.component";
import { ScheduleCardComponent, ScheduleItem } from "../../../event/ui/schedule-card/schedule-card.component";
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
  scheduleItems = signal<ScheduleItem[]>([]);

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
    if (this.hasLoadedSchedule()) return;

    const data = this.profileState.data();
    if (!data) return;

    const schedule: ScheduleItem[] = (data.schedule || [])
      .sort((a: ScheduleItem, b: ScheduleItem) => (a.orderIndex ?? 0) - (b.orderIndex ?? 0));

    this.scheduleItems.set(schedule);
    this.hasLoadedSchedule.set(true);
  }

}
