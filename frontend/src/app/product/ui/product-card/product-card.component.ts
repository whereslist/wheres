import { Component, Input } from '@angular/core';
import { CommonModule, CurrencyPipe } from '@angular/common';
import { RouterModule } from '@angular/router';
import { TranslateModule } from '@ngx-translate/core';
import { ProductCardData } from '../../data-access/model/product.model';
import { AvatarComponent } from '../../../core/ui/avatar/avatar.component';

@Component({
  selector: 'app-product-card',
  imports: [CommonModule, RouterModule, TranslateModule, CurrencyPipe, AvatarComponent],
  templateUrl: './product-card.component.html',
  styleUrl: './product-card.component.css'
})
export class ProductCardComponent {
  @Input() product!: ProductCardData;

  get photoUrl(): string | null {
    if ('photoUrl' in this.product && this.product.photoUrl) return this.product.photoUrl;
    if ('photoUrls' in this.product) return this.product.photoUrls?.[0] ?? null;
    return null;
  }

  get isSold(): boolean {
    return this.product?.status === 'SOLD';
  }

  get isPaused(): boolean {
    return this.product?.status === 'PAUSED';
  }

  get isRealEstate(): boolean {
    return this.product?.category === 'REAL_ESTATE';
  }

  get isVehicle(): boolean {
    return this.product?.category === 'VEHICLES';
  }

  get conditionKey(): string {
    return 'product.condition.' + (this.product?.condition?.toLowerCase() ?? 'used');
  }

  get typeKey(): string | null {
    const type = this.product?.type;
    if (!type || type === 'SALE') return null;
    return 'product.type.' + type.toLowerCase();
  }

  get deliveryTypeKey(): string | null {
    const dt = this.product?.deliveryType;
    if (!dt) return null;
    return 'product.deliveryType.' + dt.toLowerCase();
  }
}
