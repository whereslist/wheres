import { Component, effect, inject, OnInit, signal } from '@angular/core';
import { RouterLink } from "@angular/router";
import { DatePipe, LowerCasePipe, SlicePipe } from "@angular/common";
import { FormsModule } from "@angular/forms";
import { PersonService } from '../../../person/data-access/person.service';
import { ProfileComponent } from "../../ui/profile/profile.component";
import { ProfileData } from "../../data-access/model/profile-data";
import { ProfileConfigModel } from "../../data-access/model/profile-config.model";
import { ProfileTooth } from "../../data-access/model/profile-tooth.enum";
import { ProfileStateService } from "../../data-access/profile-state.service";
import { ActivatedRoute } from "@angular/router";
import { AgendaEntry, CreateAgendaItemDto } from "../../../agenda/data-access/model/agenda-entry.model";
import { TranslateModule } from "@ngx-translate/core";

@Component({
  selector: 'app-profile-person',
  imports: [
    ProfileComponent,
    TranslateModule,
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
  private route = inject(ActivatedRoute);
  public ProfileTooth = ProfileTooth;

  personAliasName: string | null = null;
  hasLoadedAgenda = signal<boolean>(false);
  isLoadingAgenda = signal<boolean>(false);
  agendaItems = signal<AgendaEntry[]>([]);

  // History (past items)
  showHistory = signal<boolean>(false);
  hasLoadedHistory = signal<boolean>(false);
  isLoadingHistory = signal<boolean>(false);
  historyItems = signal<AgendaEntry[]>([]);

  // Add-item form state
  isAddingItem = signal<boolean>(false);
  newItemType = signal<'PLATFORM_PLACE' | 'EXTERNAL'>('EXTERNAL');
  newItemPlaceAlias = signal<string>('');
  newItemTitle = signal<string>('');
  newItemDate = signal<string>('');
  newItemStartTime = signal<string>('');
  newItemLocationName = signal<string>('');
  newItemNotes = signal<string>('');
  isSavingItem = signal<boolean>(false);

  constructor() {
    effect(() => {
      const isAgendaOpen = this.profileState.activePanel() === ProfileTooth.Agenda;
      const alreadyLoaded = this.hasLoadedAgenda();
      if (isAgendaOpen && !alreadyLoaded) {
        this.onAgendaPanelActivated();
      }
    });
  }

  profileConfig: ProfileConfigModel = {
    panels: [ProfileTooth.Event, ProfileTooth.Service, ProfileTooth.Agenda],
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
      this.hasLoadedAgenda.set(false);
      this.agendaItems.set([]);
      this.showHistory.set(false);
      this.hasLoadedHistory.set(false);
      this.historyItems.set([]);
      this.profileState.loadProfile(aliasName, this.fetchData);
    });
  }

  toggleAddForm(): void {
    this.isAddingItem.set(!this.isAddingItem());
    if (!this.isAddingItem()) this.resetForm();
  }

  submitAgendaItem(): void {
    const date = this.newItemDate();
    if (!date) return;

    const dto: CreateAgendaItemDto = {
      type: this.newItemType(),
      scheduledDate: date,
      ...(this.newItemType() === 'PLATFORM_PLACE' && { placeAliasName: this.newItemPlaceAlias() }),
      ...(this.newItemType() === 'EXTERNAL' && { title: this.newItemTitle() }),
      ...(this.newItemStartTime() && { scheduledStartTime: this.newItemStartTime() }),
      ...(this.newItemLocationName() && { locationName: this.newItemLocationName() }),
      ...(this.newItemNotes() && { notes: this.newItemNotes() }),
    };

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
    this.personService.getAgenda(this.personAliasName, true).subscribe({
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
    this.personService.getAgenda(this.personAliasName).subscribe({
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

  private resetForm(): void {
    this.newItemType.set('EXTERNAL');
    this.newItemPlaceAlias.set('');
    this.newItemTitle.set('');
    this.newItemDate.set('');
    this.newItemStartTime.set('');
    this.newItemLocationName.set('');
    this.newItemNotes.set('');
  }
}
