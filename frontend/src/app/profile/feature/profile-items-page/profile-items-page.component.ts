import { Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatButtonToggleModule } from '@angular/material/button-toggle';
import { TranslateModule } from '@ngx-translate/core';
import { ProductService } from '../../../product/data-access/product.service';
import { ProductSummary } from '../../../product/data-access/model/product.model';
import { ListingPageBase } from '../../ui/listing-page/listing-page.base';
import { ProductCardComponent } from '../../../product/ui/product-card/product-card.component';
import { MatIconModule } from '@angular/material/icon';

@Component({
    selector: 'app-profile-items-page',
    standalone: true,
    imports: [CommonModule, MatButtonToggleModule, TranslateModule, ProductCardComponent, MatIconModule],
    templateUrl: './profile-items-page.component.html',
    styleUrls: ['../../ui/listing-page/listing-page.base.css', './profile-items-page.component.css']
})
export class ProfileItemsPageComponent extends ListingPageBase<ProductSummary> {

    private productService = inject(ProductService);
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
        return this.productService.getByOwner(this.aliasName, page, size, params);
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
