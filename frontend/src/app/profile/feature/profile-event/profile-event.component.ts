import { Component, computed, DestroyRef, effect, inject, OnInit, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { Observable } from 'rxjs';
import { ActivatedRoute } from "@angular/router";
import { ProfileComponent } from "../../ui/profile/profile.component";
import { ProfileConfigModel } from "../../data-access/model/profile-config.model";
import { ProfileData } from "../../data-access/model/profile-data";
import { ProfileStateService } from "../../data-access/profile-state.service";
import { ProfileTooth } from "../../data-access/model/profile-tooth.enum";
import { PageModel } from '../../../shared/data-access/page.model';
import { EventService } from "../../../event/data-access/event.service";
import { ScheduleItemResponse } from "../../../event/data-access/model/event-profile-response";
import { ProfilePanelLoaderComponent } from "../../ui/profile-panel-loader/profile-panel-loader.component";
import { ScheduleCardComponent } from "../../../event/ui/schedule-card/schedule-card.component";
import { ProductService } from '../../../product/data-access/product.service';
import { ProductSummary } from '../../../product/data-access/model/product.model';
import { ProductCardComponent } from '../../../product/ui/product-card/product-card.component';
import { ServiceApiService } from '../../../service/data-access/service-api.service';
import { ServiceSummary } from '../../../service/data-access/model/service.model';
import { ServiceCardComponent } from '../../../service/ui/service-card/service-card.component';
import { AnnouncementService } from '../../../announcement/data-access/announcement.service';
import { AnnouncementSummary } from '../../../announcement/data-access/model/announcement.model';
import { AnnouncementCardComponent } from '../../../announcement/ui/announcement-card/announcement-card.component';
import { TranslateModule, TranslateService } from '@ngx-translate/core';
import { ButtonComponent } from "../../../shared/ui/button/ui/button/button.component";
import { TagListComponent } from '../../../shared/ui/tag-list/tag-list.component';
import { MatIconModule } from "@angular/material/icon";
import { ActivityService } from '../../../activity/data-access/activity.service';
import { ActivitySummary } from '../../../activity/data-access/model/activity.model';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-profile-event',
  imports: [
    ProfileComponent,
    ProfilePanelLoaderComponent,
    ScheduleCardComponent,
    ProductCardComponent,
    ServiceCardComponent,
    AnnouncementCardComponent,
    TranslateModule,
    ButtonComponent,
    TagListComponent,
    MatIconModule,
    RouterLink
  ],
  templateUrl: './profile-event.component.html',
  styleUrl: './profile-event.component.css'
})
export class ProfileEventComponent implements OnInit {

  protected profileState = inject(ProfileStateService);
  private eventService = inject(EventService);
  private productService = inject(ProductService);
  private serviceApi = inject(ServiceApiService);
  private announcementService = inject(AnnouncementService);
  private activityService = inject(ActivityService);
  private route = inject(ActivatedRoute);
  private destroyRef = inject(DestroyRef);
  private translate = inject(TranslateService);
  public ProfileTooth = ProfileTooth;

  private eventAliasName: string | null = null;
  hasLoadedSchedule = signal<boolean>(false);
  isLoadingSchedule = signal<boolean>(false);
  scheduleItems = signal<ScheduleItemResponse[]>([]);
  selectedDay = signal<string | null>(null);

  scheduleDays = computed<{ key: string; label: string }[]>(() => {
    const seen = new Set<string>();
    const days: { key: string; label: string }[] = [];
    for (const item of this.scheduleItems()) {
      if (!item.startDateTime) continue;
      const key = item.startDateTime.substring(0, 10);
      if (!seen.has(key)) {
        seen.add(key);
        const date = new Date(key + 'T00:00:00');
        const label = date.toLocaleDateString(this.translate.currentLang, { weekday: 'short', day: '2-digit', month: 'short' });
        days.push({ key, label });
      }
    }
    return days;
  });

  isMultiDay = computed<boolean>(() => this.scheduleDays().length > 1);

  filteredScheduleItems = computed<ScheduleItemResponse[]>(() => {
    const day = this.selectedDay();
    if (!day) return this.scheduleItems();
    return this.scheduleItems().filter(item => item.startDateTime?.startsWith(day));
  });

  constructor() {
    effect(() => {
      const isScheduleOpen = this.profileState.activePanel() === ProfileTooth.Schedule;
      const alreadyLoaded = this.hasLoadedSchedule();
      if (isScheduleOpen && !alreadyLoaded) {
        this.onSchedulePanelActivated();
      }
    });
  }

  profileConfig: ProfileConfigModel = {
    panels: [ProfileTooth.Schedule, ProfileTooth.Activity, ProfileTooth.Item, ProfileTooth.Announcement, ProfileTooth.Info],
    showTabs: true,
    showBackButton: true,
    showFollowButton: true,
    showReviews: false,
    showPriceRange: false,
    showOpeningHours: false,
    showAddress: true,
    showIsOpen: false,
    showStatus: true,
    showCategory: false,
    tagStyle: 'hashtag'
  };

  fetchData: ProfileData = {
    loadByAliasName: (aliasName: string) => this.eventService.findByAliasName(aliasName),
  }

  ngOnInit(): void {
    this.route.paramMap.pipe(takeUntilDestroyed(this.destroyRef)).subscribe(params => {
      if (this.route.snapshot.data['aliasType'] !== 'EVENT') {
        return;
      }

      const aliasName = params.get('aliasName');
      if (!aliasName) {
        return;
      }

      this.eventAliasName = aliasName;
      this.hasLoadedSchedule.set(false);
      this.scheduleItems.set([]);
      this.selectedDay.set(null);
      this.profileState.loadProfile(aliasName, this.fetchData);
    });
  }

  shouldShowDate(index: number): boolean {
    if (this.selectedDay()) return false;
    const items = this.filteredScheduleItems();
    const current = items[index];
    if (!current?.startDateTime) return false;
    if (index === 0) return true;
    const previous = items[index - 1];
    if (!previous?.startDateTime) return true;
    return current.startDateTime.substring(0, 10) !== previous.startDateTime.substring(0, 10);
  }

  selectDay(key: string | null): void {
    this.selectedDay.set(key);
  }

  fetchProductsFn = (page: number, size: number): Observable<PageModel<ProductSummary>> => {
    return this.productService.getByOwner(this.eventAliasName ?? '', page, size);
  }

  fetchServicesFn = (page: number, size: number): Observable<PageModel<ServiceSummary>> => {
    return this.serviceApi.getByOwner(this.eventAliasName ?? '', page, size);
  }

  fetchAnnouncementsFn = (page: number, size: number): Observable<PageModel<AnnouncementSummary>> => {
    return this.announcementService.getByOwner(this.eventAliasName ?? '', page, size);
  }

  fetchActivitiesFn = (page: number, size: number): Observable<PageModel<ActivitySummary>> => {
    return this.activityService.getByOwner(this.eventAliasName ?? '', page, size);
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
