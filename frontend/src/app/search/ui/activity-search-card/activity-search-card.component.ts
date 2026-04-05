import { Component, EventEmitter, Input, Output } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatIconModule } from '@angular/material/icon';
import { ActivitySearchResultDto, GeneralResponseDto } from '../../data-access/model/general-response.dto';
import { SearchCardBaseComponent } from '../search-card-base/search-card-base.component';
import { TranslateModule } from '@ngx-translate/core';

@Component({
    selector: 'app-activity-search-card',
    imports: [
        CommonModule,
        MatIconModule,
        TranslateModule,
        SearchCardBaseComponent
    ],
    templateUrl: './activity-search-card.component.html',
    styleUrl: './activity-search-card.component.css'
})
export class ActivitySearchCardComponent {
    @Input() result!: ActivitySearchResultDto | GeneralResponseDto;
    @Input() compact = false;
    @Input() showPreview = true;
    @Input() showEntityBadge = false;

    @Output() cardClick = new EventEmitter<GeneralResponseDto>();
    @Output() previewClick = new EventEmitter<GeneralResponseDto>();

    activityColor = '#00897b';

    get placeName(): string | undefined {
        return (this.result as GeneralResponseDto)?.placeName;
    }

    get address(): string | undefined {
        return (this.result as GeneralResponseDto)?.address;
    }

    get nextOccurrence(): string | undefined {
        const result = this.result as GeneralResponseDto & { nextOccurrence?: string };
        return result.startDate || result.nextOccurrence;
    }

    get tags(): string[] | undefined {
        return (this.result as GeneralResponseDto)?.tags;
    }

    onCardClick(result: GeneralResponseDto): void {
        this.cardClick.emit(result);
    }

    onPreviewClick(result: GeneralResponseDto): void {
        this.previewClick.emit(result);
    }

    formatDate(value: string | undefined): string {
        if (!value) return '';
        const date = new Date(value.includes('T') ? value : value.replace(' ', 'T'));
        if (isNaN(date.getTime())) return value;
        return new Intl.DateTimeFormat(undefined, {
            day: 'numeric',
            month: 'short',
            hour: '2-digit',
            minute: '2-digit'
        }).format(date);
    }
}
