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

import { ServiceApiService } from '../../../service/data-access/service-api.service';
import { ServiceResponse } from '../../../service/data-access/model/service.model';
import { ServiceCardComponent } from '../../../service/ui/service-card/service-card.component';

@Component({
  selector: 'app-services-search',
  imports: [
    CommonModule,
    MatPaginatorModule,
    MatIconModule,
    MatInputModule,
    MatButtonModule,
    FormsModule,
    TranslateModule,
    ServiceCardComponent
  ],
  templateUrl: './services-search.component.html',
  styleUrl: './services-search.component.css'
})
export class ServicesSearchComponent implements OnInit, OnDestroy {

  private destroy$ = new Subject<void>();
  private serviceApi = inject(ServiceApiService);
  private titleService = inject(Title);
  private translate = inject(TranslateService);
  private router = inject(Router);

  results: ServiceResponse[] = [];
  totalHits = 0;
  query = '';
  pageSize = 12;
  currentPage = 0;
  isLoading = false;

  constructor(private route: ActivatedRoute) {}

  ngOnInit(): void {
    this.titleService.setTitle(this.translate.instant('nav.services') + ' ~ Wheres');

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
    this.serviceApi.search(this.query, this.currentPage, this.pageSize).subscribe({
      next: (page) => {
        this.results = page.content;
        this.totalHits = page.totalElements;
        this.isLoading = false;
      },
      error: () => {
        this.results = [];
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
}
