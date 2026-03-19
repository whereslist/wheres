import { Component, Input, OnInit, computed, signal, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { MatSnackBar } from '@angular/material/snack-bar';
import { TranslateModule, TranslateService } from '@ngx-translate/core';
import { NeighborhoodAlertDto } from '../../data-access/model/neighborhood-alert.model';
import { NeighborhoodAlertService } from '../../data-access/neighborhood-alert.service';

const CATEGORY_CONFIG: Record<string, { icon: string; color: string; borderColor: string }> = {
  EMERGENCY: { icon: 'emergency', color: '#f44336', borderColor: '#ef9a9a' },
  SECURITY: { icon: 'security', color: '#ff7043', borderColor: '#ffccbc' },
  URBAN: { icon: 'construction', color: '#039be5', borderColor: '#b3e5fc' },
  LOST_AND_FOUND: { icon: 'pets', color: '#ab47bc', borderColor: '#e1bee7' },
};

const TYPE_ICON: Record<string, string> = {
  LOST_PET: 'pets', FOUND_PET: 'pets', STRAY_ANIMAL: 'catching_pokemon',
  LOST_ITEM: 'search', FOUND_ITEM: 'check_circle',
  SECURITY_ALERT: 'warning', SUSPICIOUS_ACTIVITY: 'visibility', THEFT_REPORT: 'policy',
  ROAD_BLOCKED: 'block', POWER_OUTAGE: 'bolt', WATER_OUTAGE: 'water_drop', HAZARD: 'report',
  NOISE_COMPLAINT: 'volume_up', POTHOLE: 'wrong_location',
  FIRE: 'local_fire_department', FLOOD: 'water', ACCIDENT: 'car_crash',
};

@Component({
  selector: 'app-alert-card',
  standalone: true,
  imports: [CommonModule, MatIconModule, MatButtonModule, TranslateModule],
  templateUrl: './alert-card.component.html',
  styleUrl: './alert-card.component.css'
})
export class AlertCardComponent implements OnInit {

  @Input({ required: true }) alert!: NeighborhoodAlertDto;

  private static readonly STORAGE_KEY = 'wheres_voted_alerts';

  private readonly router = inject(Router);
  private readonly alertService = inject(NeighborhoodAlertService);
  private readonly snackBar = inject(MatSnackBar);
  private readonly translate = inject(TranslateService);

  readonly voted = signal(false);
  readonly localConfirm = signal(0);
  readonly localDismiss = signal(0);

  readonly config = computed(() => CATEGORY_CONFIG[this.alert.category] ?? CATEGORY_CONFIG['URBAN']);
  readonly typeIcon = computed(() => TYPE_ICON[this.alert.type] ?? 'warning');
  readonly isEmergency = computed(() => this.alert.category === 'EMERGENCY');

  readonly confirmCount = computed(() => this.alert.confirmCount + this.localConfirm());
  readonly dismissCount = computed(() => this.alert.dismissCount + this.localDismiss());

  readonly ttlPercent = computed(() => {
    const now = Date.now();
    const created = new Date(this.alert.createdAt).getTime();
    const expires = new Date(this.alert.expiresAt).getTime();
    const total = expires - created;
    if (total <= 0) return 0;
    const elapsed = now - created;
    return Math.max(0, Math.min(100, ((total - elapsed) / total) * 100));
  });

  readonly timeAgo = computed(() => {
    const diff = Date.now() - new Date(this.alert.createdAt).getTime();
    const mins = Math.floor(diff / 60000);
    if (mins < 60) return `${mins}m`;
    const hrs = Math.floor(mins / 60);
    if (hrs < 24) return `${hrs}h`;
    return `${Math.floor(hrs / 24)}d`;
  });

  ngOnInit(): void {
    if (this.isInLocalStorage(this.alert.slug)) {
      this.voted.set(true);
    }
  }

  openDetail(): void {
    this.router.navigate(['/alert', this.alert.slug]);
  }

  vote(voteType: 'CONFIRM' | 'DISMISS', event: Event): void {
    event.stopPropagation();
    if (this.voted()) return;
    this.voted.set(true);
    if (voteType === 'CONFIRM') this.localConfirm.set(1);
    else this.localDismiss.set(1);
    this.alertService.vote(this.alert.slug, voteType).subscribe({
      next: () => this.persistToLocalStorage(this.alert.slug),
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
      const stored = JSON.parse(localStorage.getItem(AlertCardComponent.STORAGE_KEY) ?? '[]') as string[];
      return stored.includes(slug);
    } catch { return false; }
  }

  private persistToLocalStorage(slug: string): void {
    try {
      const stored = JSON.parse(localStorage.getItem(AlertCardComponent.STORAGE_KEY) ?? '[]') as string[];
      if (!stored.includes(slug)) {
        stored.push(slug);
        localStorage.setItem(AlertCardComponent.STORAGE_KEY, JSON.stringify(stored));
      }
    } catch { /* ignore */ }
  }
}
