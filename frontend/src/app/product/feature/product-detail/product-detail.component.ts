import { Component, inject, OnInit, signal, ViewChild } from '@angular/core';
import { CommonModule, CurrencyPipe, DatePipe, DecimalPipe, LowerCasePipe } from '@angular/common';
import { ActivatedRoute, RouterModule } from '@angular/router';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { NavigationService } from 'src/app/shared/data-access/navigation.service';
import { TranslateModule } from '@ngx-translate/core';
import { ProductService } from '../../data-access/product.service';
import { ProductResponse } from '../../data-access/model/product.model';
import { ButtonComponent } from '../../../shared/ui/button/ui/button/button.component';
import { ProfileMiniMapComponent } from '../../../profile/ui/profile-mini-map/profile-mini-map.component';
import { PhotoGalleryComponent } from '../../../shared/ui/photo-gallery/photo-gallery.component';
import { ProfileContactModalComponent } from '../../../profile/ui/profile-contact-modal/profile-contact-modal.component';
import { MatDialog } from '@angular/material/dialog';
import { Title } from '@angular/platform-browser';

@Component({
  selector: 'app-product-detail',
  imports: [
    CommonModule,
    RouterModule,
    MatIconModule,
    MatButtonModule,
    MatProgressSpinnerModule,
    TranslateModule,
    CurrencyPipe,
    DatePipe,
    DecimalPipe,
    LowerCasePipe,
    ButtonComponent,
    ProfileMiniMapComponent,
    PhotoGalleryComponent
  ],
  templateUrl: './product-detail.component.html',
  styleUrl: './product-detail.component.css'
})
export class ProductDetailComponent implements OnInit {
  private productService = inject(ProductService);
  private dialog = inject(MatDialog);
  private route = inject(ActivatedRoute);
  private navigationService = inject(NavigationService);
  private titleService = inject(Title);

  @ViewChild('miniMap') miniMap?: ProfileMiniMapComponent;

  product = signal<ProductResponse | null>(null);
  isLoading = signal(true);
  activePhotoIndex = signal(0);

  ngOnInit(): void {
    const slug = this.route.snapshot.paramMap.get('slug') ?? '';
    this.productService.getBySlug(slug).subscribe({
      next: (p) => {
        this.product.set(p);
        this.titleService.setTitle(`${p?.title} ~ Wheres`);
        this.isLoading.set(false);
      },
      error: () => {
        this.isLoading.set(false);
      }
    });
    this.productService.incrementView(slug).subscribe();
  }

  goBack(): void {
    this.navigationService.back();
  }

  openContactModal(): void {
    const p = this.product();
    if (!p) return;
    this.dialog.open(ProfileContactModalComponent, {
      data: {
        profileName: p.title,
        type: 'combined',
        phones: p.contactInfo?.phones ?? [],
        emails: p.contactInfo?.emails ?? [],
      },
    });
  }

  toggleMap(): void {
    this.miniMap?.toggle();
  }

  get conditionKey(): string {
    return 'product.condition.' + (this.product()?.condition?.toLowerCase() ?? 'used');
  }

  get showCondition(): boolean {
    return !!this.product()?.condition && this.product()?.category !== 'REAL_ESTATE';
  }

  get showDelivery(): boolean {
    return !!this.product()?.deliveryType && this.product()?.category !== 'REAL_ESTATE';
  }

  get isRealEstate(): boolean {
    return this.product()?.category === 'REAL_ESTATE';
  }

  get isVehicle(): boolean {
    return this.product()?.category === 'VEHICLES';
  }

  get deliveryTypeKey(): string {
    return 'product.deliveryType.' + (this.product()?.deliveryType?.toLowerCase() ?? '');
  }

  get typeKey(): string {
    return 'product.type.' + (this.product()?.type?.toLowerCase() ?? 'sale');
  }

  get priceUnitKey(): string {
    return 'product.priceUnit.' + (this.product()?.priceUnit?.toLowerCase() ?? 'total');
  }

  get furnishedKey(): string {
    return 'product.furnished.' + (this.product()?.furnished?.toLowerCase() ?? 'unfurnished');
  }
}
