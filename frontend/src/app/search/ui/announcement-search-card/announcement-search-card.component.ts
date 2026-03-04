import { Component, EventEmitter, Input, Output } from '@angular/core';
import { CommonModule } from '@angular/common';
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

    announcementColor = '#7b1fa2';

    get announcementType(): string | undefined {
        return (this.result as any)?.announcementType;
    }

    get announcementStatus(): string | undefined {
        return (this.result as any)?.announcementStatus;
    }

    get typeKey(): string {
        return 'announcement.type.' + (this.announcementType?.toLowerCase() ?? 'community');
    }

    get isResolved(): boolean {
        return this.announcementStatus === 'RESOLVED';
    }

    get isExpired(): boolean {
        return this.announcementStatus === 'EXPIRED';
    }

    onCardClick(result: GeneralResponseDto): void {
        this.cardClick.emit(result);
    }

    onPreviewClick(result: GeneralResponseDto): void {
        this.previewClick.emit(result);
    }
}
