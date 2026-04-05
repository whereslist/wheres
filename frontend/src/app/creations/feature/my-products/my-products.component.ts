import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatMenuModule } from '@angular/material/menu';
import { TranslateModule, TranslateService } from '@ngx-translate/core';
import { NavigationService } from '../../../shared/data-access/navigation.service';
import { ProductService } from '../../../product/data-access/product.service';
import { ProductResponse } from '../../../product/data-access/model/product.model';
import { ProductCardComponent } from '../../../product/ui/product-card/product-card.component';

@Component({
  selector: 'app-my-products',
  imports: [
    CommonModule,
    RouterLink,
    MatButtonModule,
    MatIconModule,
    MatProgressSpinnerModule,
    MatMenuModule,
    TranslateModule,
    ProductCardComponent
  ],
  templateUrl: './my-products.component.html',
  styleUrl: './my-products.component.css'
})
export class MyProductsComponent implements OnInit {

  products: ProductResponse[] = [];
  filtered: ProductResponse[] = [];
  isLoading = true;
  sortBy: 'recent' | 'name' | 'price' = 'recent';
  filterStatus: 'all' | 'active' | 'sold' | 'paused' = 'all';

  private navigationService = inject(NavigationService);
  private productService = inject(ProductService);
  private translate = inject(TranslateService);

  ngOnInit(): void {
    this.productService.getMyProducts(0, 100).subscribe({
      next: page => {
        this.products = page.content;
        this.updateFiltered();
        this.isLoading = false;
      },
      error: () => { this.isLoading = false; }
    });
  }

  private updateFiltered(): void {
    let list = [...this.products];

    if (this.filterStatus !== 'all') {
      list = list.filter(p => p.status === this.filterStatus.toUpperCase());
    }

    if (this.sortBy === 'name') {
      list.sort((a, b) => a.title.localeCompare(b.title));
    } else if (this.sortBy === 'price') {
      list.sort((a, b) => (b.price?.price ?? 0) - (a.price?.price ?? 0));
    }
    // 'recent' keeps server order (already sorted by createdAt desc)

    this.filtered = list;
  }

  onSortChange(sort: 'recent' | 'name' | 'price'): void {
    this.sortBy = sort;
    this.updateFiltered();
  }

  onFilterChange(filter: 'all' | 'active' | 'sold' | 'paused'): void {
    this.filterStatus = filter;
    this.updateFiltered();
  }

  onCardClick(product: ProductResponse): void {
    this.navigationService.navigate('/items', product.slug);
  }

  onEditClick(product: ProductResponse): void {
    this.navigationService.navigate('/items', product.slug, 'editar');
  }

  goBack(): void {
    this.navigationService.back();
  }

  getSortLabel(): string {
    const map: Record<string, string> = {
      recent: this.translate.instant('creation.myProducts.recent'),
      name: this.translate.instant('creation.myProducts.name'),
      price: this.translate.instant('creation.myProducts.price')
    };
    return map[this.sortBy];
  }

  getFilterLabel(): string {
    const map: Record<string, string> = {
      all: this.translate.instant('creation.myProducts.all'),
      active: this.translate.instant('product.status.active'),
      sold: this.translate.instant('product.status.sold'),
      paused: this.translate.instant('product.status.paused')
    };
    return map[this.filterStatus];
  }
}
