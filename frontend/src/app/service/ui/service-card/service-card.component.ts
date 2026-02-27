import { Component, Input } from '@angular/core';
import { CommonModule, CurrencyPipe } from '@angular/common';
import { RouterModule } from '@angular/router';
import { TranslateModule } from '@ngx-translate/core';
import { ServiceResponse } from '../../data-access/model/service.model';
import { AvatarComponent } from '../../../core/ui/avatar/avatar.component';

@Component({
  selector: 'app-service-card',
  imports: [CommonModule, RouterModule, TranslateModule, CurrencyPipe, AvatarComponent],
  templateUrl: './service-card.component.html',
  styleUrl: './service-card.component.css'
})
export class ServiceCardComponent {
  @Input() service!: ServiceResponse;

  get photoUrl(): string | null {
    return this.service?.photoUrls?.[0] ?? null;
  }

  get isPaused(): boolean {
    return this.service?.status === 'PAUSED';
  }

  get priceUnitKey(): string {
    return 'service.priceUnit.' + (this.service?.priceUnit?.toLowerCase().replace('_', '') ?? 'total');
  }
}
