import { Component, DestroyRef, effect, inject, OnInit, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { RouterLink } from "@angular/router";
import { DatePipe, LowerCasePipe, SlicePipe } from "@angular/common";
import { FormsModule } from "@angular/forms";
import { Observable, Subject, debounceTime, distinctUntilChanged, switchMap, EMPTY, map, of } from 'rxjs';
import { PersonService } from '../../../person/data-access/person.service';
import { SearchService } from '../../../search/data-access/search.service';
import { GeneralResponseDto } from '../../../search/data-access/model/general-response.dto';
import { ProfileComponent } from "../../ui/profile/profile.component";
import { ProfilePanelLoaderComponent } from "../../ui/profile-panel-loader/profile-panel-loader.component";
import { ProfileData } from "../../data-access/model/profile-data";
import { ProfileConfigModel } from "../../data-access/model/profile-config.model";
import { ProfileTooth } from "../../data-access/model/profile-tooth.enum";
import { ProfileStateService } from "../../data-access/profile-state.service";
import { PageModel } from '../../../shared/data-access/page.model';
import { ActivatedRoute } from "@angular/router";
import { AgendaEntry, CreateAgendaItemDto } from "../../../agenda/data-access/model/agenda-entry.model";
import { ProductService } from '../../../product/data-access/product.service';
import { ProductSummary } from '../../../product/data-access/model/product.model';
import { ProductCardComponent } from '../../../product/ui/product-card/product-card.component';
import { ServiceApiService } from '../../../service/data-access/service-api.service';
import { ServiceSummary } from '../../../service/data-access/model/service.model';
import { ServiceCardComponent } from '../../../service/ui/service-card/service-card.component';
import { AnnouncementService } from '../../../announcement/data-access/announcement.service';
import { EventService } from '../../../event/data-access/event.service';
import { EventSummary } from '../../../event/data-access/model/event.model';
import { AnnouncementSummary } from '../../../announcement/data-access/model/announcement.model';
import { AnnouncementCardComponent } from '../../../announcement/ui/announcement-card/announcement-card.component';
import { EventCardComponent } from '../../../event/ui/event-card/event-card.component';
import { PostService } from '../../../post/data-access/post.service';
import { PostSummary } from '../../../post/data-access/model/post.model';
import { PostCardComponent } from '../../../post/ui/post-card/post-card.component';
import { ActivityService } from '../../../activity/data-access/activity.service';
import { ActivitySummary } from '../../../activity/data-access/model/activity.model';
import { TranslateModule } from "@ngx-translate/core";
import { MatIconModule } from '@angular/material/icon';
import { PlaceSearchResult } from '../../../place/data-access/place.service';

@Component({
  selector: 'app-profile-person',
  imports: [
    ProfileComponent,
    ProfilePanelLoaderComponent,
    ProductCardComponent,
    EventCardComponent,
    ServiceCardComponent,
    AnnouncementCardComponent,
    PostCardComponent,
    TranslateModule,
    MatIconModule,
    RouterLink,
    DatePipe,
    LowerCasePipe,
    SlicePipe,
    FormsModule
  ],
  templateUrl: './profile-person.component.html',
  styleUrl: './profile-person.component.css'
})
export class ProfilePersonComponent implements OnInit {

  public profileState = inject(ProfileStateService);
  private personService = inject(PersonService);
  private productService = inject(ProductService);
  private serviceApi = inject(ServiceApiService);
  private announcementService = inject(AnnouncementService);
  private eventService = inject(EventService);
  private activityService = inject(ActivityService);
  private postService = inject(PostService);
  private searchService = inject(SearchService);
  private destroyRef = inject(DestroyRef);
  private route = inject(ActivatedRoute);
  public ProfileTooth = ProfileTooth;

  personAliasName: string | null = null;

  posts = signal<PostSummary[]>([]);
  isLoadingPosts = signal<boolean>(false);
  hasMorePosts = signal<boolean>(true);
  private postsPage = 0;

  hasLoadedAgenda = signal<boolean>(false);
  isLoadingAgenda = signal<boolean>(false);
  agendaItems = signal<AgendaEntry[]>([]);

  showHistory = signal<boolean>(false);
  hasLoadedHistory = signal<boolean>(false);
  isLoadingHistory = signal<boolean>(false);
  historyItems = signal<AgendaEntry[]>([]);

  isAddingItem = signal<boolean>(false);
  newItemMode = signal<'event' | 'place' | 'free'>('free');
  newItemPlaceAlias = signal<string>('');
  newItemTitle = signal<string>('');
  newItemDate = signal<string>('');
  newItemStartTime = signal<string>('');
  newItemLocationName = signal<string>('');
  newItemNotes = signal<string>('');
  isSavingItem = signal<boolean>(false);

  searchQuery = signal<string>('');
  searchResults = signal<GeneralResponseDto[]>([]);
  isSearching = signal<boolean>(false);
  showSearchResults = signal<boolean>(false);
  selectedItem = signal<GeneralResponseDto | null>(null);
  private searchSubject = new Subject<string>();

  constructor() {
    effect(() => {
      const isAgendaOpen = this.profileState.activePanel() === ProfileTooth.Agenda;
      const alreadyLoaded = this.hasLoadedAgenda();
      if (isAgendaOpen && !alreadyLoaded) {
        this.onAgendaPanelActivated();
      }
    });

    this.searchSubject.pipe(
      debounceTime(300),
      distinctUntilChanged(),
      switchMap(query => {
        if (!query || query.length < 2) {
          this.searchResults.set([]);
          this.isSearching.set(false);
          return EMPTY;
        }
        this.isSearching.set(true);
        return this.searchAgendaEntities(query);
      }),
      takeUntilDestroyed(this.destroyRef)
    ).subscribe({
      next: (results) => {
        this.searchResults.set(results.slice(0, 6));
        this.isSearching.set(false);
        this.showSearchResults.set(true);
      },
      error: () => {
        this.searchResults.set([]);
        this.isSearching.set(false);
      }
    });
  }

  profileConfig: ProfileConfigModel = {
    panels: [ProfileTooth.Agenda, ProfileTooth.Activity, ProfileTooth.Service, ProfileTooth.Item, ProfileTooth.Event, ProfileTooth.Announcement],
    showTabs: true,
    showBackButton: true,
    showFollowButton: true
  };

  fetchData: ProfileData = {
    loadByAliasName: (aliasName: string) => this.personService.findByAliasName(aliasName)
  }

  ngOnInit(): void {
    this.route.data.subscribe(data => {
      if (data['aliasType'] !== 'PERSON') return;
      const aliasName = this.route.snapshot.paramMap.get('aliasName');
      if (!aliasName) return;
      this.personAliasName = aliasName;
      this.posts.set([]);
      this.postsPage = 0;
      this.hasMorePosts.set(true);
      this.hasLoadedAgenda.set(false);
      this.agendaItems.set([]);
      this.showHistory.set(false);
      this.hasLoadedHistory.set(false);
      this.historyItems.set([]);
      this.profileState.loadProfile(aliasName, this.fetchData);
      this.loadPosts();
    });
  }

  loadPosts(): void {
    if (!this.personAliasName || this.isLoadingPosts()) return;
    this.isLoadingPosts.set(true);
    this.postService.getByOwner(this.personAliasName, this.postsPage, 5).subscribe({
      next: (page) => {
        this.posts.update(list => [...list, ...page.content]);
        this.hasMorePosts.set(!page.last);
        this.postsPage++;
        this.isLoadingPosts.set(false);
      },
      error: () => this.isLoadingPosts.set(false)
    });
  }

  toggleAddForm(): void {
    this.isAddingItem.set(!this.isAddingItem());
    if (!this.isAddingItem()) this.resetForm();
  }

  onModeChange(mode: 'event' | 'place' | 'free'): void {
    this.newItemMode.set(mode);
    this.searchQuery.set('');
    this.searchResults.set([]);
    this.selectedItem.set(null);
    this.showSearchResults.set(false);
    this.newItemPlaceAlias.set('');
  }

  onSearchQueryChange(value: string): void {
    this.searchQuery.set(value);
    this.selectedItem.set(null);
    this.newItemPlaceAlias.set('');
    this.searchSubject.next(value);
  }

  selectSearchResult(result: GeneralResponseDto): void {
    this.selectedItem.set(result);
    this.newItemPlaceAlias.set(result.aliasName!);
    this.showSearchResults.set(false);
    this.searchResults.set([]);
  }

  onSearchBlur(): void {
    setTimeout(() => this.showSearchResults.set(false), 200);
  }

  switchToFree(title: string): void {
    this.newItemMode.set('free');
    this.newItemTitle.set(title);
    this.searchQuery.set('');
    this.searchResults.set([]);
    this.selectedItem.set(null);
    this.showSearchResults.set(false);
    this.newItemPlaceAlias.set('');
  }

  get canSubmit(): boolean {
    if (!this.newItemDate()) return false;
    if (this.newItemMode() !== 'free' && !this.selectedItem()) return false;
    if (this.newItemMode() === 'free' && !this.newItemTitle()) return false;
    return true;
  }

  submitAgendaItem(): void {
    const date = this.newItemDate();
    if (!date) return;

    let type: 'PLACE' | 'EVENT' | 'FREE';
    let dto: CreateAgendaItemDto;
    if (this.newItemMode() === 'place') {
      type = 'PLACE';
      dto = {
        type,
        scheduledDate: date,
        aliasName: this.newItemPlaceAlias(),
        ...(this.newItemStartTime() && { scheduledStartTime: this.newItemStartTime() }),
        ...(this.newItemNotes() && { notes: this.newItemNotes() }),
      };
    } else if (this.newItemMode() === 'event') {
      type = 'EVENT';
      dto = {
        type,
        scheduledDate: date,
        aliasName: this.newItemPlaceAlias(),
        ...(this.newItemStartTime() && { scheduledStartTime: this.newItemStartTime() }),
        ...(this.newItemNotes() && { notes: this.newItemNotes() }),
      };
    } else {
      type = 'FREE';
      dto = {
        type,
        scheduledDate: date,
        title: this.newItemTitle(),
        ...(this.newItemStartTime() && { scheduledStartTime: this.newItemStartTime() }),
        ...(this.newItemLocationName() && { locationName: this.newItemLocationName() }),
        ...(this.newItemNotes() && { notes: this.newItemNotes() }),
      };
    }

    this.isSavingItem.set(true);
    this.personService.addAgendaItem(dto).subscribe({
      next: () => {
        if (this.personAliasName) {
          this.personService.getAgenda(this.personAliasName).subscribe({
            next: (items) => {
              this.agendaItems.set(items);
              this.isSavingItem.set(false);
              this.isAddingItem.set(false);
              this.resetForm();
            },
            error: () => this.isSavingItem.set(false)
          });
        }
      },
      error: () => this.isSavingItem.set(false)
    });
  }

  removeAgendaItem(id: string): void {
    this.personService.removeAgendaItem(id).subscribe({
      next: () => {
        this.agendaItems.update(items => items.filter(i => i.id !== id));
        this.historyItems.update(items => items.filter(i => i.id !== id));
      },
      error: (err) => console.error('Erro ao remover item da agenda', err)
    });
  }

  toggleHistory(): void {
    if (this.showHistory()) {
      this.showHistory.set(false);
      return;
    }
    this.showHistory.set(true);
    if (this.hasLoadedHistory() || this.isLoadingHistory()) return;
    if (!this.personAliasName) return;

    this.isLoadingHistory.set(true);
    const agendaRequest$ = (this.profileState.isCurrentUser() && this.profileState.isLoggedIn())
      ? this.personService.getMyAgenda(true)
      : this.personService.getAgenda(this.personAliasName, true);

    agendaRequest$.subscribe({
      next: (items) => {
        this.historyItems.set(items);
        this.hasLoadedHistory.set(true);
        this.isLoadingHistory.set(false);
      },
      error: () => {
        this.hasLoadedHistory.set(true);
        this.isLoadingHistory.set(false);
      }
    });
  }

  private onAgendaPanelActivated(): void {
    if (this.hasLoadedAgenda() || this.isLoadingAgenda()) return;
    if (!this.personAliasName) return;

    this.isLoadingAgenda.set(true);
    const agendaRequest$ = (this.profileState.isCurrentUser() && this.profileState.isLoggedIn())
      ? this.personService.getMyAgenda(false)
      : this.personService.getAgenda(this.personAliasName);

    agendaRequest$.subscribe({
      next: (items) => {
        this.agendaItems.set(items);
        this.hasLoadedAgenda.set(true);
        this.isLoadingAgenda.set(false);
      },
      error: () => {
        this.hasLoadedAgenda.set(true);
        this.isLoadingAgenda.set(false);
      }
    });
  }

  isNewMonth(items: AgendaEntry[], index: number): boolean {
    if (index === 0) return true;
    const curr = new Date(items[index].scheduledDate);
    const prev = new Date(items[index - 1].scheduledDate);
    return curr.getFullYear() !== prev.getFullYear() || curr.getMonth() !== prev.getMonth();
  }

  fetchProductsFn = (page: number, size: number): Observable<PageModel<ProductSummary>> => {
    return this.productService.getByOwner(this.personAliasName ?? '', page, size);
  }

  fetchServicesFn = (page: number, size: number): Observable<PageModel<ServiceSummary>> => {
    return this.serviceApi.getByOwner(this.personAliasName ?? '', page, size);
  }

  fetchAnnouncementsFn = (page: number, size: number): Observable<PageModel<AnnouncementSummary>> => {
    return this.announcementService.getByOwner(this.personAliasName ?? '', page, size);
  }

  fetchEventsFn = (page: number, size: number): Observable<PageModel<EventSummary>> => {
    return this.eventService.getByOwner(this.personAliasName ?? '', page, size);
  }

  fetchActivitiesFn = (page: number, size: number): Observable<PageModel<ActivitySummary>> => {
    return this.activityService.getByOwner(this.personAliasName ?? '', page, size);
  }

  private searchAgendaEntities(query: string): Observable<GeneralResponseDto[]> {
    if (this.newItemMode() === 'place') {
      return this.searchService.searchPlacesDirect(query, 0).pipe(
        map(response => (response.results || []).map((place: any) => ({
          type: 'place',
          aliasName: place.aliasName,
          photoUrl: place.photoUrl ?? '',
          name: place.name,
          description: place.description ?? place.address ?? '',
          address: place.address
        })))
      );
    }
    if (this.newItemMode() === 'event') {
      return this.searchService.searchEventsDirect(query, 0).pipe(
        map(response => (response.results || []).map((event: any) => ({
          type: 'event',
          aliasName: event.aliasName,
          photoUrl: event.photoUrl ?? '',
          name: event.name,
          description: event.description ?? '',
          startDate: event.startDate,
          placeName: event.placeName
        })))
      );
    }
    return of([]);
  }

  private toGeneralEventResult(event: any): GeneralResponseDto {
    return {
      type: 'event',
      aliasName: event.aliasName,
      photoUrl: event.photoUrl ?? '',
      name: event.name,
      description: event.description ?? '',
      startDate: event.startDate,
      placeName: event.placeName
    };
  }

  private isEventResult(type?: string): boolean {
    return type === 'event' || type === 'events';
  }

  private toGeneralPlaceResult(place: PlaceSearchResult): GeneralResponseDto {
    return {
      type: 'place',
      aliasName: place.aliasName,
      photoUrl: place.photoUrl ?? '',
      name: place.name,
      description: place.description ?? place.address ?? '',
      address: place.address
    };
  }

  private resetForm(): void {
    this.newItemMode.set('free');
    this.searchQuery.set('');
    this.searchResults.set([]);
    this.selectedItem.set(null);
    this.showSearchResults.set(false);
    this.newItemPlaceAlias.set('');
    this.newItemTitle.set('');
    this.newItemDate.set('');
    this.newItemStartTime.set('');
    this.newItemLocationName.set('');
    this.newItemNotes.set('');
  }
}
