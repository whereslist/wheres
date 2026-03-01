import { Component, inject, OnInit, signal, ViewChild } from '@angular/core';
import { CommonModule, CurrencyPipe, DatePipe } from '@angular/common';
import { ActivatedRoute, Router, RouterModule } from '@angular/router';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { TranslateModule } from '@ngx-translate/core';
import { ServiceApiService } from '../../data-access/service-api.service';
import { ServiceResponse } from '../../data-access/model/service.model';
import { ButtonComponent } from '../../../shared/ui/button/ui/button/button.component';
import { ProfileMiniMapComponent } from '../../../profile/ui/profile-mini-map/profile-mini-map.component';

@Component({
  selector: 'app-service-detail',
  imports: [
    CommonModule,
    RouterModule,
    MatIconModule,
    MatButtonModule,
    MatProgressSpinnerModule,
    TranslateModule,
    CurrencyPipe,
    DatePipe,
    ButtonComponent,
    ProfileMiniMapComponent
  ],
  templateUrl: './service-detail.component.html',
  styleUrl: './service-detail.component.css'
})
export class ServiceDetailComponent implements OnInit {
  private serviceApiService = inject(ServiceApiService);
  private route = inject(ActivatedRoute);
  private router = inject(Router);

  @ViewChild('miniMap') miniMap?: ProfileMiniMapComponent;

  service = signal<ServiceResponse | null>(null);
  isLoading = signal(true);
  activePhotoIndex = signal(0);

  ngOnInit(): void {
    const slug = this.route.snapshot.paramMap.get('slug') ?? '';
    this.serviceApiService.getBySlug(slug).subscribe({
      next: (s) => {
        this.service.set(s);
        this.isLoading.set(false);
      },
      error: () => {
        this.isLoading.set(false);
      }
    });
  }

  goBack(): void {
    this.router.navigate(['/feed']);
  }

  toggleMap(): void {
    this.miniMap?.toggle();
  }

  get priceUnitKey(): string {
    return 'service.priceUnit.' + (this.service()?.priceUnit?.toLowerCase().replace('_', '') ?? 'hourly');
  }

  get modeKey(): string {
    return 'service.mode.' + (this.service()?.mode?.toLowerCase().replace('_', '') ?? 'onsite');
  }

  get isModeRemote(): boolean {
    return this.service()?.mode === 'REMOTE';
  }

  get isModeInPerson(): boolean {
    return this.service()?.mode === 'ON_SITE';
  }
}
