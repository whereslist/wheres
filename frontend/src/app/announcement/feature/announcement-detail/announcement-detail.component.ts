import { Component, inject, OnInit, signal, ViewChild } from '@angular/core';
import { CommonModule, DatePipe } from '@angular/common';
import { ActivatedRoute, Router, RouterModule } from '@angular/router';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { NavigationService } from 'src/app/shared/data-access/navigation.service';
import { TranslateModule } from '@ngx-translate/core';
import { AnnouncementService } from '../../data-access/announcement.service';
import { AnnouncementResponse } from '../../data-access/model/announcement.model';
import { ButtonComponent } from '../../../shared/ui/button/ui/button/button.component';
import { ProfileMiniMapComponent } from '../../../profile/ui/profile-mini-map/profile-mini-map.component';
import { PhotoGalleryComponent } from '../../../shared/ui/photo-gallery/photo-gallery.component';

@Component({
    selector: 'app-announcement-detail',
    imports: [
        CommonModule,
        RouterModule,
        MatIconModule,
        MatButtonModule,
        MatProgressSpinnerModule,
        TranslateModule,
        DatePipe,
        ButtonComponent,
        ProfileMiniMapComponent,
        PhotoGalleryComponent
    ],
    templateUrl: './announcement-detail.component.html',
    styleUrl: './announcement-detail.component.css'
})
export class AnnouncementDetailComponent implements OnInit {
    private announcementService = inject(AnnouncementService);
    private route = inject(ActivatedRoute);
    private router = inject(Router);
    private navigationService = inject(NavigationService);

    @ViewChild('miniMap') miniMap?: ProfileMiniMapComponent;

    announcement = signal<AnnouncementResponse | null>(null);
    isLoading = signal(true);
    activePhotoIndex = signal(0);

    ngOnInit(): void {
        const slug = this.route.snapshot.paramMap.get('slug') ?? '';
        this.announcementService.getBySlug(slug).subscribe({
            next: (a) => {
                this.announcement.set(a);
                this.isLoading.set(false);
            },
            error: () => {
                this.isLoading.set(false);
            }
        });
        this.announcementService.incrementView(slug).subscribe();
    }

    goBack(): void {
        this.navigationService.back();
    }

    toggleMap(): void {
        this.miniMap?.toggle();
    }

    get typeKey(): string {
        return 'announcement.type.' + (this.announcement()?.announcementType?.toLowerCase() ?? 'neighborhood');
    }

    get statusKey(): string {
        return 'announcement.status.' + (this.announcement()?.status?.toLowerCase() ?? 'active');
    }

    get typeBadgeClass(): string {
        switch (this.announcement()?.announcementType) {
            case 'OFFERING': return 'badge-offering';
            case 'LOOKING_FOR': return 'badge-looking-for';
            case 'LOST_AND_FOUND': return 'badge-lost-and-found';
            case 'NEIGHBORHOOD': return 'badge-neighborhood';
            default: return 'badge-neighborhood';
        }
    }

    get accentColor(): string {
        switch (this.announcement()?.announcementType) {
            case 'OFFERING': return '#2e7d32';
            case 'LOOKING_FOR': return '#2563a8';
            case 'LOST_AND_FOUND': return '#e65100';
            case 'NEIGHBORHOOD': return '#c76b0a';
            default: return '#c76b0a';
        }
    }
}
