import { Component, DestroyRef, effect, inject, OnInit, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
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
  private destroyRef = inject(DestroyRef);
  public ProfileTooth = ProfileTooth;

  private eventAliasName: string | null = null;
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
    this.route.data.pipe(takeUntilDestroyed(this.destroyRef)).subscribe(data => {
      if (data['aliasType'] !== 'EVENT') {
        return;
      }

      const aliasName = this.route.snapshot.paramMap.get('aliasName');
      if (!aliasName) {
        return;
      }

      this.eventAliasName = aliasName;
      this.hasLoadedSchedule.set(false);
      this.scheduleItems.set([]);
      this.profileState.loadProfile(aliasName, this.fetchData);
    });
  }

  shouldShowDate(index: number): boolean {
    const items = this.scheduleItems();
    const current = items[index];
    if (!current?.startDateTime) return false;
    if (index === 0) return true;
    const previous = items[index - 1];
    if (!previous?.startDateTime) return true;
    return current.startDateTime.substring(0, 10) !== previous.startDateTime.substring(0, 10);
  }

  private onSchedulePanelActivated(): void {
    if (this.hasLoadedSchedule() || this.isLoadingSchedule()) return;
    if (!this.eventAliasName) return;

    this.isLoadingSchedule.set(true);
    this.eventService.getSchedule(this.eventAliasName).subscribe({
      next: (items) => {
        const sorted = [...items].sort((a, b) => {
          if (a.startDateTime && b.startDateTime) {
            return new Date(a.startDateTime).getTime() - new Date(b.startDateTime).getTime();
          }
          return (a.orderIndex ?? 0) - (b.orderIndex ?? 0);
        });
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
