import { Component, inject, OnInit, signal, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router } from '@angular/router';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatSnackBar } from '@angular/material/snack-bar';
import { TranslateModule, TranslateService } from '@ngx-translate/core';
import { NeighborhoodAlertService } from '../../data-access/neighborhood-alert.service';
import { NeighborhoodAlertDto } from '../../data-access/model/neighborhood-alert.model';
import { NavigationService } from 'src/app/shared/data-access/navigation.service';

const CATEGORY_COLOR: Record<string, string> = {
  EMERGENCY: '#f44336',
  SECURITY: '#ff7043',
  URBAN: '#039be5',
  LOST_AND_FOUND: '#ab47bc',
};

const TYPE_ICON: Record<string, string> = {
  LOST_PET: 'pets', FOUND_PET: 'pets', STRAY_ANIMAL: 'catching_pokemon',
  LOST_ITEM: 'search', FOUND_ITEM: 'check_circle',
  SECURITY_ALERT: 'warning', SUSPICIOUS_ACTIVITY: 'visibility', THEFT_REPORT: 'policy',
  ROAD_BLOCKED: 'block', POWER_OUTAGE: 'bolt', WATER_OUTAGE: 'water_drop',
  HAZARD: 'report', NOISE_COMPLAINT: 'volume_up', POTHOLE: 'wrong_location',
  FIRE: 'local_fire_department', FLOOD: 'water', ACCIDENT: 'car_crash',
};

@Component({
  selector: 'app-alert-detail',
  standalone: true,
  imports: [CommonModule, MatIconModule, MatButtonModule, MatProgressSpinnerModule, TranslateModule],
  templateUrl: './alert-detail.component.html',
  styleUrl: './alert-detail.component.css'
})
export class AlertDetailComponent implements OnInit {

  private readonly alertService = inject(NeighborhoodAlertService);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly snackBar = inject(MatSnackBar);
  private readonly translate = inject(TranslateService);
  private readonly navigationService = inject(NavigationService);

  readonly alert = signal<NeighborhoodAlertDto | null>(null);
  readonly loading = signal(true);
  readonly voted = signal(false);
  readonly localConfirm = signal(0);
  readonly localDismiss = signal(0);

  readonly color = computed(() => CATEGORY_COLOR[this.alert()?.category ?? ''] ?? '#555');
  readonly typeIcon = computed(() => TYPE_ICON[this.alert()?.type ?? ''] ?? 'warning');
  readonly confirmCount = computed(() => (this.alert()?.confirmCount ?? 0) + this.localConfirm());
  readonly dismissCount = computed(() => (this.alert()?.dismissCount ?? 0) + this.localDismiss());
  readonly isActive = computed(() => this.alert()?.status === 'ACTIVE');

  private static readonly STORAGE_KEY = 'wheres_voted_alerts';

  ngOnInit(): void {
    const slug = this.route.snapshot.paramMap.get('slug') ?? '';
    this.alertService.getBySlug(slug).subscribe({
      next: (a) => {
        this.alert.set(a);
        this.loading.set(false);
        // Restore voted state from server or localStorage
        if (a.userVote || this.isInLocalStorage(a.slug)) {
          this.voted.set(true);
        }
      },
      error: () => this.loading.set(false)
    });
  }

  vote(voteType: 'CONFIRM' | 'DISMISS'): void {
    const a = this.alert();
    if (!a || this.voted()) return;
    this.voted.set(true);
    if (voteType === 'CONFIRM') this.localConfirm.set(1);
    else this.localDismiss.set(1);
    this.alertService.vote(a.slug, voteType).subscribe({
      next: () => this.persistToLocalStorage(a.slug),
      error: () => {
        this.voted.set(false);
        this.localConfirm.set(0);
        this.localDismiss.set(0);
        this.snackBar.open(this.translate.instant('alert.vote.error'), '', { duration: 3000 });
      }
    });
  }

  private isInLocalStorage(slug: string): boolean {
    try {
      const stored = JSON.parse(localStorage.getItem(AlertDetailComponent.STORAGE_KEY) ?? '[]') as string[];
      return stored.includes(slug);
    } catch { return false; }
  }

  private persistToLocalStorage(slug: string): void {
    try {
      const stored = JSON.parse(localStorage.getItem(AlertDetailComponent.STORAGE_KEY) ?? '[]') as string[];
      if (!stored.includes(slug)) {
        stored.push(slug);
        localStorage.setItem(AlertDetailComponent.STORAGE_KEY, JSON.stringify(stored));
      }
    } catch { /* ignore */ }
  }

  goBack(): void {
    this.navigationService.back();
  }

  goEdit(): void {
    const slug = this.alert()?.slug;
    if (slug) this.router.navigate(['/my-creations', 'alerts', slug]);
  }
}
