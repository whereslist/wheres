import { Component, EventEmitter, Input, Output, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { MatTooltipModule } from '@angular/material/tooltip';
import { TranslateModule } from '@ngx-translate/core';
import { LocationService } from '../../../shared/data-access/location.service';

@Component({
    selector: 'app-location-badge',
    standalone: true,
    imports: [CommonModule, MatIconModule, MatButtonModule, MatTooltipModule, TranslateModule],
    templateUrl: './location-badge.component.html',
    styleUrls: ['./location-badge.component.css']
})
export class LocationBadgeComponent {
    @Input() show = true;
    @Output() open = new EventEmitter<void>();

    readonly locationService = inject(LocationService);

    onOpen(): void {
        this.open.emit();
    }
}
