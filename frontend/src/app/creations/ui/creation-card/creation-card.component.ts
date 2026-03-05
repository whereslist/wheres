import { Component, inject, Input, Output, EventEmitter } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatIconModule } from '@angular/material/icon';
import { MatRippleModule } from '@angular/material/core';
import { AvatarComponent } from 'src/app/core/ui/avatar/avatar.component';
import { TranslateService } from "@ngx-translate/core";

export interface CreationCardData {
    name: string;
    aliasName: string;
    photoUrl?: string | null;
    description?: string | null;
    subtitle?: string;
    status?: 'active' | 'inactive' | 'upcoming' | 'past';
    badge?: string;
    showAlias?: boolean;
}

@Component({
    selector: 'app-creation-card',
    imports: [
        CommonModule,
        MatIconModule,
        MatRippleModule,
        AvatarComponent
    ],
    templateUrl: './creation-card.component.html',
    styleUrl: './creation-card.component.css'
})
export class CreationCardComponent {
    private translate = inject(TranslateService);
    @Input() data!: CreationCardData;
    @Input() showEditButton = true;
    @Output() cardClick = new EventEmitter<CreationCardData>();
    @Output() editClick = new EventEmitter<CreationCardData>();

    onCardClick(): void {
        this.cardClick.emit(this.data);
    }

    onEditClick(event: Event): void {
        event.stopPropagation();
        this.editClick.emit(this.data);
    }

    getStatusClass(): string {
        switch (this.data.status) {
            case 'active': return 'status-active';
            case 'inactive': return 'status-inactive';
            case 'upcoming': return 'status-upcoming';
            case 'past': return 'status-past';
            default: return '';
        }
    }

    getStatusLabel(): string {
        switch (this.data.status) {
            case 'active': return this.translate.instant('creation.status.active');
            case 'inactive': return this.translate.instant('creation.status.inactive');
            case 'upcoming': return this.translate.instant('creation.status.comingSoon');
            case 'past': return this.translate.instant('creation.status.finished');
            default: return '';
        }
    }
}
