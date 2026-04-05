import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatMenuModule } from '@angular/material/menu';
import { TranslateModule, TranslateService } from '@ngx-translate/core';
import { NavigationService } from '../../../shared/data-access/navigation.service';
import { ServiceApiService } from '../../../service/data-access/service-api.service';
import { ServiceResponse } from '../../../service/data-access/model/service.model';
import { ServiceCardComponent } from '../../../service/ui/service-card/service-card.component';

@Component({
  selector: 'app-my-services',
  imports: [
    CommonModule,
    RouterLink,
    MatButtonModule,
    MatIconModule,
    MatProgressSpinnerModule,
    MatMenuModule,
    TranslateModule,
    ServiceCardComponent
  ],
  templateUrl: './my-services.component.html',
  styleUrl: './my-services.component.css'
})
export class MyServicesComponent implements OnInit {

  services: ServiceResponse[] = [];
  filtered: ServiceResponse[] = [];
  isLoading = true;
  sortBy: 'recent' | 'name' | 'price' = 'recent';
  filterStatus: 'all' | 'active' | 'paused' = 'all';

  private navigationService = inject(NavigationService);
  private serviceApiService = inject(ServiceApiService);
  private translate = inject(TranslateService);

  ngOnInit(): void {
    this.serviceApiService.getMyServices(0, 100).subscribe({
      next: page => {
        this.services = page.content;
        this.updateFiltered();
        this.isLoading = false;
      },
      error: () => { this.isLoading = false; }
    });
  }

  private updateFiltered(): void {
    let list = [...this.services];

    if (this.filterStatus !== 'all') {
      list = list.filter(s => s.status === this.filterStatus.toUpperCase());
    }

    if (this.sortBy === 'name') {
      list.sort((a, b) => a.title.localeCompare(b.title));
    } else if (this.sortBy === 'price') {
      list.sort((a, b) => (b.price?.price ?? 0) - (a.price?.price ?? 0));
    }

    this.filtered = list;
  }

  onSortChange(sort: 'recent' | 'name' | 'price'): void {
    this.sortBy = sort;
    this.updateFiltered();
  }

  onFilterChange(filter: 'all' | 'active' | 'paused'): void {
    this.filterStatus = filter;
    this.updateFiltered();
  }

  onCardClick(service: ServiceResponse): void {
    this.navigationService.navigate('/services', service.slug);
  }

  onEditClick(service: ServiceResponse): void {
    this.navigationService.navigate('/my-creations/services', service.slug);
  }

  goBack(): void {
    this.navigationService.back();
  }

  getSortLabel(): string {
    const map: Record<string, string> = {
      recent: this.translate.instant('creation.myServices.recent'),
      name: this.translate.instant('creation.myServices.name'),
      price: this.translate.instant('creation.myServices.price')
    };
    return map[this.sortBy];
  }

  getFilterLabel(): string {
    const map: Record<string, string> = {
      all: this.translate.instant('creation.myServices.all'),
      active: this.translate.instant('service.status.active'),
      paused: this.translate.instant('service.status.paused')
    };
    return map[this.filterStatus];
  }
}
