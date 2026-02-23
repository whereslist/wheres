import { Component, inject, OnDestroy, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router } from '@angular/router';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { FormsModule } from '@angular/forms';
import { Title } from '@angular/platform-browser';
import { TranslateModule, TranslateService } from '@ngx-translate/core';
import { Subject, takeUntil } from 'rxjs';

import { ProductService } from '../../../product/data-access/product.service';
import { ProductResponse } from '../../../product/data-access/model/product.model';
import { ProductCardComponent } from '../../../product/ui/product-card/product-card.component';

@Component({
  selector: 'app-products-search',
  imports: [
    CommonModule,
    MatPaginatorModule,
    MatIconModule,
    MatInputModule,
    MatButtonModule,
    FormsModule,
    TranslateModule,
    ProductCardComponent
  ],
  templateUrl: './products-search.component.html',
  styleUrl: './products-search.component.css'
})
export class ProductsSearchComponent implements OnInit, OnDestroy {

  private destroy$ = new Subject<void>();
  private productService = inject(ProductService);
  private titleService = inject(Title);
  private translate = inject(TranslateService);
  private router = inject(Router);

  products: ProductResponse[] = [];
  totalHits = 0;
  query = '';
  pageSize = 16;
  currentPage = 0;
  isLoading = false;

  constructor(private route: ActivatedRoute) {}

  ngOnInit(): void {
    this.titleService.setTitle(this.translate.instant('nav.products') + ' ~ Wheres');

    this.route.queryParams.pipe(takeUntil(this.destroy$)).subscribe(params => {
      this.query = params['q'] || '';
      this.executeSearch();
    });
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  executeSearch(): void {
    this.isLoading = true;
    this.productService.search(this.query, this.currentPage, this.pageSize).subscribe({
      next: page => {
        this.products = page.content;
        this.totalHits = page.totalElements;
        this.isLoading = false;
      },
      error: () => {
        this.products = [];
        this.totalHits = 0;
        this.isLoading = false;
      }
    });
  }

  onSearch(): void {
    this.currentPage = 0;
    this.router.navigate([], {
      queryParams: { q: this.query || null },
      queryParamsHandling: 'merge'
    });
    this.executeSearch();
  }

  clearSearch(): void {
    this.query = '';
    this.onSearch();
  }

  onPageChange(event: PageEvent): void {
    this.pageSize = event.pageSize;
    this.currentPage = event.pageIndex;
    this.executeSearch();
  }

  onCardClick(product: ProductResponse): void {
    this.router.navigate(['/p', product.slug]);
  }
}
