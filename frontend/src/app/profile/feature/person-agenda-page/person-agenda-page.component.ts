import { Component, inject, OnInit, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { DatePipe, LowerCasePipe, SlicePipe } from '@angular/common';
import { TranslateModule } from '@ngx-translate/core';
import { MatIconModule } from '@angular/material/icon';
import { PersonService } from '../../../person/data-access/person.service';
import { NavigationService } from '../../../shared/data-access/navigation.service';
import { AgendaEntry } from '../../../agenda/data-access/model/agenda-entry.model';

@Component({
  selector: 'app-person-agenda-page',
  imports: [RouterLink, DatePipe, LowerCasePipe, SlicePipe, TranslateModule, MatIconModule],
  templateUrl: './person-agenda-page.component.html',
  styleUrl: './person-agenda-page.component.css'
})
export class PersonAgendaPageComponent implements OnInit {

  private route = inject(ActivatedRoute);
  private personService = inject(PersonService);
  private navigationService = inject(NavigationService);

  aliasName = signal<string>('');
  hasLoaded = signal<boolean>(false);
  isLoading = signal<boolean>(false);
  items = signal<AgendaEntry[]>([]);

  showHistory = signal<boolean>(false);
  hasLoadedHistory = signal<boolean>(false);
  isLoadingHistory = signal<boolean>(false);
  historyItems = signal<AgendaEntry[]>([]);

  ngOnInit(): void {
    this.route.params.subscribe(params => {
      const alias = params['aliasName'];
      this.aliasName.set(alias);
      this.hasLoaded.set(false);
      this.isLoading.set(true);
      this.items.set([]);
      this.showHistory.set(false);
      this.hasLoadedHistory.set(false);
      this.historyItems.set([]);

      this.personService.getAgenda(alias).subscribe({
        next: (items) => {
          this.items.set(items);
          this.hasLoaded.set(true);
          this.isLoading.set(false);
        },
        error: () => {
          this.hasLoaded.set(true);
          this.isLoading.set(false);
        }
      });
    });
  }

  toggleHistory(): void {
    if (this.showHistory()) {
      this.showHistory.set(false);
      return;
    }
    this.showHistory.set(true);
    if (this.hasLoadedHistory() || this.isLoadingHistory()) return;

    this.isLoadingHistory.set(true);
    this.personService.getAgenda(this.aliasName(), true).subscribe({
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

  goBack(): void {
    this.navigationService.back();
  }

  isNewMonth(items: AgendaEntry[], index: number): boolean {
    if (index === 0) return true;
    const curr = new Date(items[index].scheduledDate);
    const prev = new Date(items[index - 1].scheduledDate);
    return curr.getFullYear() !== prev.getFullYear() || curr.getMonth() !== prev.getMonth();
  }
}
