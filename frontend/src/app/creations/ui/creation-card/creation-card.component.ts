import { Component, Input, Output, EventEmitter } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatIconModule } from '@angular/material/icon';
import { MatRippleModule } from '@angular/material/core';
import { AvatarComponent } from 'src/app/core/ui/avatar/avatar.component';

export interface CreationCardData {
    name: string;
    aliasName: string;
    photoUrl?: string | null;
    description?: string | null;
    subtitle?: string;
    status?: 'active' | 'inactive' | 'upcoming' | 'past';
    badge?: string;
}

@Component({
    selector: 'app-creation-card',
    standalone: true,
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
            case 'active': return 'Ativo';
            case 'inactive': return 'Inativo';
            case 'upcoming': return 'Em breve';
            case 'past': return 'Encerrado';
            default: return '';
        }
    }
}
