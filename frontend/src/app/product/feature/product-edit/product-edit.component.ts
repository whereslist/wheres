import { Component, ElementRef, inject, OnInit, signal, ViewChild } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { MatSnackBar } from '@angular/material/snack-bar';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { TranslateModule, TranslateService } from '@ngx-translate/core';
import { Observable, tap } from 'rxjs';
import { CdkDragDrop, DragDropModule, moveItemInArray } from '@angular/cdk/drag-drop';
import { ProductFormComponent } from '../product-form/product-form.component';
import { ProductService } from '../../data-access/product.service';
import { ProductResponse, UpdateProductDto } from '../../data-access/model/product.model';
import { EditAddressSectionComponent } from '../../../address/feature/edit-address-section/edit-address-section.component';

@Component({
  selector: 'app-product-edit',
  imports: [
    ProductFormComponent,
    MatProgressSpinnerModule,
    MatButtonModule,
    MatIconModule,
    TranslateModule,
    EditAddressSectionComponent,
    DragDropModule
  ],
  templateUrl: './product-edit.component.html',
  styleUrl: './product-edit.component.css'
})
export class ProductEditComponent implements OnInit {
  @ViewChild('photoInput') photoInput!: ElementRef<HTMLInputElement>;

  private productService = inject(ProductService);
  private router = inject(Router);
  private route = inject(ActivatedRoute);
  private snackBar = inject(MatSnackBar);
  private translate = inject(TranslateService);

  product = signal<ProductResponse | null>(null);
  isLoading = signal(true);
  isUploadingPhoto = false;
  private slug!: string;

  ngOnInit(): void {
    this.slug = this.route.snapshot.paramMap.get('slug') ?? '';
    this.productService.getBySlug(this.slug).subscribe({
      next: (p) => {
        this.product.set(p);
        this.isLoading.set(false);
      },
      error: () => {
        this.isLoading.set(false);
        this.snackBar.open('Produto não encontrado.', 'Ok', { duration: 3000 });
        this.router.navigate(['/feed']);
      }
    });
  }

  onSubmit(dto: UpdateProductDto | any): void {
    this.productService.update(this.slug, dto as UpdateProductDto).subscribe({
      next: (updated) => {
        this.snackBar.open(this.translate.instant('product.form.saveEdit'), 'Ok', { duration: 3000 });
        this.router.navigate(['/p', updated.slug]);
      },
      error: () => {
        this.snackBar.open('Erro ao salvar produto. Tente novamente.', 'Ok', { duration: 4000 });
      }
    });
  }

  onCancel(): void {
    this.router.navigate(['/p', this.slug]);
  }

  triggerPhotoUpload(): void {
    this.photoInput?.nativeElement.click();
  }

  onPhotoSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    if (!input.files?.[0]) return;
    const file = input.files[0];
    input.value = '';
    this.isUploadingPhoto = true;
    this.productService.uploadPhoto(this.slug, file).subscribe({
      next: (updated) => {
        this.product.set(updated);
        this.isUploadingPhoto = false;
        this.snackBar.open(this.translate.instant('product.form.photoSuccess'), 'Ok', { duration: 3000 });
      },
      error: () => {
        this.isUploadingPhoto = false;
        this.snackBar.open(this.translate.instant('product.form.photoError'), 'Ok', { duration: 3000 });
      }
    });
  }

  onPhotoDrop(event: CdkDragDrop<string[]>): void {
    if (event.previousIndex === event.currentIndex) return;
    const count = this.product()!.photoUrls.length;
    const order = Array.from({ length: count }, (_, i) => i);
    moveItemInArray(order, event.previousIndex, event.currentIndex);
    this.productService.reorderPhotos(this.slug, order).subscribe({
      next: (updated) => this.product.set(updated),
      error: () => this.snackBar.open(this.translate.instant('product.form.photoError'), 'Ok', { duration: 3000 })
    });
  }

  removePhoto(index: number): void {
    this.productService.removePhotoByIndex(this.slug, index).subscribe({
      next: (updated) => {
        this.product.set(updated);
        this.snackBar.open(this.translate.instant('product.form.photoRemoved'), 'Ok', { duration: 3000 });
      },
      error: () => {
        this.snackBar.open(this.translate.instant('product.form.photoError'), 'Ok', { duration: 3000 });
      }
    });
  }

  saveAddress = (dto: any): Observable<any> => {
    const updateDto: UpdateProductDto = dto.placeAliasName
      ? { placeAliasName: dto.placeAliasName }
      : { address: dto };
    return this.productService.update(this.slug, updateDto).pipe(
      tap((updated) => this.product.set(updated))
    );
  };

  get currentLocationLabel(): string | null {
    return this.product()?.addressFormatted ?? null;
  }
}
