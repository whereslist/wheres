import { Component, inject, OnInit, signal } from '@angular/core';
import { CommonModule, DatePipe } from '@angular/common';
import { ActivatedRoute, RouterModule } from '@angular/router';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { TranslateModule, TranslateService } from '@ngx-translate/core';
import { NavigationService } from 'src/app/shared/data-access/navigation.service';
import { ActivityService } from '../../data-access/activity.service';
import { ActivityResponse, ActivitySchedule } from '../../data-access/model/activity.model';
import { ButtonComponent } from '../../../shared/ui/button/ui/button/button.component';
import { PhotoGalleryComponent } from '../../../shared/ui/photo-gallery/photo-gallery.component';
import { SharedAccountService } from '../../../account/data-access/shared-account.service';

@Component({
    selector: 'app-activity-detail',
    imports: [
        CommonModule,
        RouterModule,
        MatIconModule,
        MatButtonModule,
        MatProgressSpinnerModule,
        TranslateModule,
        DatePipe,
        ButtonComponent,
        PhotoGalleryComponent
    ],
    templateUrl: './activity-detail.component.html',
    styleUrl: './activity-detail.component.css'
})
export class ActivityDetailComponent implements OnInit {
    private activityService = inject(ActivityService);
    private route = inject(ActivatedRoute);
    private navigationService = inject(NavigationService);
    private translate = inject(TranslateService);
    private sharedAccountService = inject(SharedAccountService);

    activity = signal<ActivityResponse | null>(null);
    isLoading = signal(true);
    activePhotoIndex = signal(0);
    joining = signal(false);

    ngOnInit(): void {
        const slug = this.route.snapshot.paramMap.get('slug') ?? '';
        this.activityService.getBySlug(slug).subscribe({
            next: (a) => {
                this.activity.set(a);
                this.isLoading.set(false);
            },
            error: () => {
                this.isLoading.set(false);
            }
        });
    }

    goBack(): void {
        this.navigationService.back();
    }

    get isAuthenticated(): boolean {
        return this.sharedAccountService.isLoggedIn();
    }

    get priceLabel(): string {
        const a = this.activity();
        if (!a) return '';
        if (a.free) return this.translate.instant('activity.detail.free');
        if (a.price != null) return `${a.price} ${a.currency ?? ''}`;
        return '';
    }

    get skillLevelKey(): string {
        return 'activity.skillLevel.' + (this.activity()?.skillLevel ?? 'ALL');
    }

    get statusKey(): string {
        return 'activity.status.' + (this.activity()?.status ?? 'ACTIVE');
    }

    formatSchedule(s: ActivitySchedule): string {
        const day = this.translate.instant('activity.day.' + s.dayOfWeek);
        const recurrence = this.translate.instant('activity.recurrence.natural.' + s.recurrenceType);
        const time = s.endTime
            ? `${s.startTime} – ${s.endTime}`
            : s.startTime;
        return `${recurrence} ${day}, ${time}`;
    }

    join(): void {
        const slug = this.activity()?.slug;
        if (!slug || this.joining()) return;
        this.joining.set(true);
        this.activityService.join(slug).subscribe({
            next: () => {
                const a = this.activity();
                if (a) {
                    this.activity.set({ ...a, participantCount: a.participantCount + 1 });
                }
                this.joining.set(false);
            },
            error: () => this.joining.set(false)
        });
    }

    leave(): void {
        const slug = this.activity()?.slug;
        if (!slug || this.joining()) return;
        this.joining.set(true);
        this.activityService.leave(slug).subscribe({
            next: () => {
                const a = this.activity();
                if (a) {
                    this.activity.set({ ...a, participantCount: Math.max(0, a.participantCount - 1) });
                }
                this.joining.set(false);
            },
            error: () => this.joining.set(false)
        });
    }
}
