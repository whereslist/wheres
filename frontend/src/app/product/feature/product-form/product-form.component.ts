import { Component, EventEmitter, inject, Input, OnInit, Output } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatCheckboxModule } from '@angular/material/checkbox';
import { MatButtonToggleModule } from '@angular/material/button-toggle';
import { MatIconModule } from '@angular/material/icon';
import { TranslateModule } from '@ngx-translate/core';
import { CreateProductDto, ProductCondition, ProductResponse, ProductStatus, UpdateProductDto } from '../../data-access/model/product.model';

@Component({
  selector: 'app-product-form',
  imports: [
    CommonModule,
    ReactiveFormsModule,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule,
    MatCheckboxModule,
    MatButtonToggleModule,
    MatIconModule,
    TranslateModule
  ],
  templateUrl: './product-form.component.html',
  styleUrl: './product-form.component.css'
})
export class ProductFormComponent implements OnInit {
  @Input() initialData?: ProductResponse;
  @Input() isEdit = false;
  @Input() ownerAlias = '';
  @Input() showLocationField = true;
  @Output() formSubmit = new EventEmitter<CreateProductDto | UpdateProductDto>();
  @Output() cancel = new EventEmitter<void>();

  private fb = inject(FormBuilder);
  form!: FormGroup;
  isSubmitting = false;

  readonly conditions: { value: ProductCondition; labelKey: string }[] = [
    { value: 'NEW', labelKey: 'product.condition.new' },
    { value: 'USED', labelKey: 'product.condition.used' }
  ];

  readonly statuses: { value: ProductStatus; labelKey: string }[] = [
    { value: 'ACTIVE', labelKey: 'product.status.active' },
    { value: 'SOLD', labelKey: 'product.status.sold' },
    { value: 'PAUSED', labelKey: 'product.status.paused' }
  ];

  ngOnInit(): void {
    const d = this.initialData;
    this.form = this.fb.group({
      ownerAliasName: [d?.ownerAliasName ?? this.ownerAlias, [Validators.required]],
      title: [d?.title ?? '', [Validators.required, Validators.maxLength(255)]],
      description: [d?.description ?? ''],
      negotiable: [d?.price == null],
      price: [d?.price ?? null],
      condition: [d?.condition ?? 'USED', [Validators.required]],
      locationLabel: [d?.locationLabel ?? ''],
      contactPhone: [d?.contactPhone ?? ''],
      contactEmail: [d?.contactEmail ?? ''],
      showSeller: [d?.showSeller ?? true],
      listedOnProfile: [d?.listedOnProfile ?? true],
      status: [d?.status ?? 'ACTIVE']
    });

    this.form.get('negotiable')!.valueChanges.subscribe(negotiable => {
      const priceCtrl = this.form.get('price')!;
      if (negotiable) {
        priceCtrl.setValue(null);
        priceCtrl.disable();
      } else {
        priceCtrl.enable();
      }
    });

    if (this.form.get('negotiable')!.value) {
      this.form.get('price')!.disable();
    }
  }

  onSubmit(): void {
    if (this.form.invalid || this.isSubmitting) return;
    this.isSubmitting = true;

    const v = this.form.getRawValue();
    const dto: CreateProductDto | UpdateProductDto = {
      ownerAliasName: v.ownerAliasName,
      title: v.title,
      description: v.description || undefined,
      price: v.negotiable ? undefined : (v.price ? Number(v.price) : undefined),
      currency: 'BRL',
      condition: v.condition,
      locationLabel: v.locationLabel || undefined,
      contactPhone: v.contactPhone || undefined,
      contactEmail: v.contactEmail || undefined,
      showSeller: v.showSeller,
      listedOnProfile: v.listedOnProfile
    };

    this.formSubmit.emit(dto);
  }

  onCancel(): void {
    this.cancel.emit();
  }

  setSubmitting(value: boolean): void {
    this.isSubmitting = value;
  }
}
