import { Component, EventEmitter, Input, Output } from '@angular/core';
import { CommonModule, DatePipe } from '@angular/common';
import { MatIconModule } from '@angular/material/icon';
import { TranslateModule } from '@ngx-translate/core';
import { GeneralResponseDto } from '../../data-access/model/general-response.dto';
import { SearchCardBaseComponent } from '../search-card-base/search-card-base.component';

@Component({
    selector: 'app-announcement-search-card',
    imports: [
        CommonModule,
        TranslateModule,
        MatIconModule,
        DatePipe,
        SearchCardBaseComponent
    ],
    templateUrl: './announcement-search-card.component.html',
    styleUrl: './announcement-search-card.component.css'
})
export class AnnouncementSearchCardComponent {
    @Input() result!: GeneralResponseDto;
    @Input() compact = false;
    @Input() showPreview = true;
    @Input() showEntityBadge = false;

    @Output() cardClick = new EventEmitter<GeneralResponseDto>();
    @Output() previewClick = new EventEmitter<GeneralResponseDto>();

    announcementColor = '#f99c57';

    get announcementType(): string | undefined {
        return (this.result as any)?.announcementType;
    }

    get announcementStatus(): string | undefined {
        return (this.result as any)?.announcementStatus;
    }

    get expiresAt(): string | undefined {
        return (this.result as any)?.announcementExpiresAt;
    }

    get createdAt(): string | undefined {
        return (this.result as any)?.announcementCreatedAt;
    }

    get typeKey(): string {
        return 'announcement.type.' + (this.announcementType?.toLowerCase() ?? 'neighborhood');
    }

    get typeBadgeClass(): string {
        switch (this.announcementType) {
            case 'OFFERING': return 'badge-offering';
            case 'LOOKING_FOR': return 'badge-looking-for';
            case 'LOST_AND_FOUND': return 'badge-lost-and-found';
            case 'NEIGHBORHOOD': return 'badge-neighborhood';
            default: return 'badge-neighborhood';
        }
    }

    get isResolved(): boolean {
        return this.announcementStatus === 'RESOLVED';
    }

    get isExpired(): boolean {
        return this.announcementStatus === 'EXPIRED';
    }

    get isExpiresAtPast(): boolean {
        if (!this.expiresAt) return false;
        return new Date(this.expiresAt) < new Date();
    }

    onCardClick(result: GeneralResponseDto): void {
        this.cardClick.emit(result);
    }

    onPreviewClick(result: GeneralResponseDto): void {
        this.previewClick.emit(result);
    }
}
