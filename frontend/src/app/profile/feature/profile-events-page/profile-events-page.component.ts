import { Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatButtonToggleModule } from '@angular/material/button-toggle';
import { TranslateModule } from '@ngx-translate/core';
import { EventService } from '../../../event/data-access/event.service';
import { EventSummary } from '../../../event/data-access/model/event.model';
import { ListingPageBase } from '../../ui/listing-page/listing-page.base';
import { MatIconModule } from '@angular/material/icon';
import { EventCardComponent } from '../../../event/ui/event-card/event-card.component';

@Component({
    selector: 'app-profile-events-page',
    standalone: true,
    imports: [CommonModule, MatButtonToggleModule, TranslateModule, MatIconModule, EventCardComponent],
    templateUrl: './profile-events-page.component.html',
    styleUrls: ['../../ui/listing-page/listing-page.base.css', './profile-events-page.component.css']
})
export class ProfileEventsPageComponent extends ListingPageBase<EventSummary> {

    private eventService = inject(EventService);
    aliasName = '';
    searchQuery = signal<string>('');
    statusFilter = signal<string>('');
    dateFrom = signal<string>('');
    dateTo = signal<string>('');

    protected override fetchItems(page: number, size: number, sort: string) {
        const params: any = { sort };
        if (this.searchQuery()) params.q = this.searchQuery();
        if (this.statusFilter()) params.status = this.statusFilter();
        if (this.dateFrom()) params.dateFrom = this.dateFrom();
        if (this.dateTo()) params.dateTo = this.dateTo();
        return this.eventService.getByOwner(this.aliasName, page, size, params);
    }

    protected override handleParams(params: any): void {
        this.aliasName = params['aliasName'];
    }

    protected override isReadyToLoad(): boolean {
        return !!this.aliasName && this.aliasName.length > 0;
    }

    applyFilters(): void {
        this.currentPage.set(0);
        this.items.set([]);
        this.loadItems();
    }

    clearFilters(): void {
        this.searchQuery.set('');
        this.statusFilter.set('');
        this.dateFrom.set('');
        this.dateTo.set('');
        this.currentPage.set(0);
        this.items.set([]);
        this.loadItems();
    }
}
