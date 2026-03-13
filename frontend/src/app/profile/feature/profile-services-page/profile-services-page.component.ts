import { Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatButtonToggleModule } from '@angular/material/button-toggle';
import { MatIconModule } from '@angular/material/icon';
import { TranslateModule } from '@ngx-translate/core';
import { ServiceApiService } from '../../../service/data-access/service-api.service';
import { ServiceSummary } from '../../../service/data-access/model/service.model';
import { ListingPageBase } from '../../ui/listing-page/listing-page.base';
import { ServiceCardComponent } from '../../../service/ui/service-card/service-card.component';

@Component({
    selector: 'app-profile-services-page',
    standalone: true,
    imports: [CommonModule, MatButtonToggleModule, MatIconModule, TranslateModule, ServiceCardComponent],
    templateUrl: './profile-services-page.component.html',
    styleUrls: ['../../ui/listing-page/listing-page.base.css', './profile-services-page.component.css']
})
export class ProfileServicesPageComponent extends ListingPageBase<ServiceSummary> {

    private serviceApi = inject(ServiceApiService);
    aliasName = '';
    searchQuery = signal<string>('');
    statusFilter = signal<string>('');
    priceMin = signal<string>('');
    priceMax = signal<string>('');

    protected override fetchItems(page: number, size: number, sort: string) {
        const params: any = { sort };
        if (this.searchQuery()) params.q = this.searchQuery();
        if (this.statusFilter()) params.status = this.statusFilter();
        if (this.priceMin()) params.priceMin = this.priceMin();
        if (this.priceMax()) params.priceMax = this.priceMax();
        return this.serviceApi.getByOwner(this.aliasName, page, size, params);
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
        this.priceMin.set('');
        this.priceMax.set('');
        this.currentPage.set(0);
        this.items.set([]);
        this.loadItems();
    }
}
