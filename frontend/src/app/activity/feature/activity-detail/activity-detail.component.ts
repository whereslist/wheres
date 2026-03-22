import { Component, inject, OnInit, signal, ViewChild } from '@angular/core';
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
import { ProfileMiniMapComponent } from '../../../profile/ui/profile-mini-map/profile-mini-map.component';
import { SharedAccountService } from '../../../account/data-access/shared-account.service';
import { Title } from '@angular/platform-browser';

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
        PhotoGalleryComponent,
        ProfileMiniMapComponent
    ],
    templateUrl: './activity-detail.component.html',
    styleUrl: './activity-detail.component.css'
})
export class ActivityDetailComponent implements OnInit {
    private activityService = inject(ActivityService);
    private route = inject(ActivatedRoute);
    private navigationService = inject(NavigationService);
    private translate = inject(TranslateService);
    private titleService = inject(Title);
    private sharedAccountService = inject(SharedAccountService);

    @ViewChild('miniMap') miniMap?: ProfileMiniMapComponent;

    activity = signal<ActivityResponse | null>(null);
    isLoading = signal(true);
    activePhotoIndex = signal(0);
    isInterested = signal(false);
    toggling = signal(false);

    ngOnInit(): void {
        const slug = this.route.snapshot.paramMap.get('slug') ?? '';
        this.activityService.getBySlug(slug).subscribe({
            next: (a) => {
                this.activity.set(a);
                this.titleService.setTitle(`${a?.title} ~ Wheres`);
                this.isLoading.set(false);
                if (this.isAuthenticated) {
                    this.checkParticipation(slug);
                }
            },
            error: () => {
                this.isLoading.set(false);
            }
        });
    }

    goBack(): void {
        this.navigationService.back();
    }

    toggleMap(): void {
        this.miniMap?.toggle();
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

    toggleInterest(): void {
        const slug = this.activity()?.slug;
        if (!slug || this.toggling()) return;
        this.toggling.set(true);

        if (this.isInterested()) {
            this.activityService.leave(slug).subscribe({
                next: () => {
                    const a = this.activity();
                    if (a) {
                        this.activity.set({ ...a, participantCount: Math.max(0, a.participantCount - 1) });
                    }
                    this.isInterested.set(false);
                    this.toggling.set(false);
                },
                error: () => this.toggling.set(false)
            });
        } else {
            this.activityService.join(slug).subscribe({
                next: () => {
                    const a = this.activity();
                    if (a) {
                        this.activity.set({ ...a, participantCount: a.participantCount + 1 });
                    }
                    this.isInterested.set(true);
                    this.toggling.set(false);
                },
                error: () => this.toggling.set(false)
            });
        }
    }

    private checkParticipation(slug: string): void {
        this.activityService.getMyParticipation(slug).subscribe({
            next: (status) => {
                this.isInterested.set(status != null);
            },
            error: () => { }
        });
    }
}
