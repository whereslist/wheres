import { Component, EventEmitter, inject, Input, OnInit, Output } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatCheckboxModule } from '@angular/material/checkbox';
import { MatButtonToggleModule } from '@angular/material/button-toggle';
import { MatIconModule } from '@angular/material/icon';
import { TranslateModule, TranslateService } from '@ngx-translate/core';
import { CreateProductDto, PriceUnit, ProductCondition, ProductResponse, ProductStatus, ProductType, UpdateProductDto } from '../../data-access/model/product.model';
import { ControlMoneyComponent } from '../../../form/ui/control-money/control-money.component';
import { FormFieldModel } from '../../../form/data-access/model/form-field.model';
import { CurrencyService } from '../../../shared/data-access/currency.service';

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
    TranslateModule,
    ControlMoneyComponent
  ],
  templateUrl: './product-form.component.html',
  styleUrl: './product-form.component.css'
})
export class ProductFormComponent implements OnInit {
  @Input() initialData?: ProductResponse;
  @Input() isEdit = false;
  @Output() formSubmit = new EventEmitter<CreateProductDto | UpdateProductDto>();
  @Output() cancel = new EventEmitter<void>();

  private fb = inject(FormBuilder);
  private translate = inject(TranslateService);
  private currencyService = inject(CurrencyService);

  form!: FormGroup;
  isSubmitting = false;
  priceField!: FormFieldModel;

  readonly conditions: { value: ProductCondition; labelKey: string }[] = [
    { value: 'NEW', labelKey: 'product.condition.new' },
    { value: 'USED', labelKey: 'product.condition.used' }
  ];

  readonly statuses: { value: ProductStatus; labelKey: string }[] = [
    { value: 'ACTIVE', labelKey: 'product.status.active' },
    { value: 'SOLD', labelKey: 'product.status.sold' },
    { value: 'PAUSED', labelKey: 'product.status.paused' }
  ];

  readonly types: { value: ProductType; labelKey: string }[] = [
    { value: 'SALE', labelKey: 'product.type.sale' },
    { value: 'RENT', labelKey: 'product.type.rent' },
    { value: 'OFFER', labelKey: 'product.type.offer' }
  ];

  readonly priceUnits: { value: PriceUnit; labelKey: string }[] = [
    { value: 'TOTAL', labelKey: 'product.priceUnit.total' },
    { value: 'MONTHLY', labelKey: 'product.priceUnit.monthly' },
    { value: 'DAILY', labelKey: 'product.priceUnit.daily' },
    { value: 'HOURLY', labelKey: 'product.priceUnit.hourly' }
  ];

  ngOnInit(): void {
    const d = this.initialData;
    this.buildForm(d);

    this.currencyService.getCurrencies().subscribe({
      next: (currencies) => {
        const options = currencies.map(c => ({ value: c.code, label: `${c.code} - ${c.name}` }));
        this.priceField = { ...this.priceField, currencies: options };
      }
    });
  }

  private buildForm(d?: ProductResponse): void {
    this.form = this.fb.group({
      title: [d?.title ?? '', [Validators.required, Validators.maxLength(255)]],
      description: [d?.description ?? ''],
      additionalInfo: [d?.additionalInfo ?? ''],
      negotiable: [d?.price == null],
      priceAmount: [d?.price?.price ?? null],
      priceCurrency: [d?.price?.currency ?? 'USD'],
      type: [d?.type ?? 'SALE', [Validators.required]],
      priceUnit: [d?.priceUnit ?? 'TOTAL'],
      condition: [d?.condition ?? 'USED', [Validators.required]],
      contactPhone: [d?.contactInfo?.phones?.[0] ?? '', [Validators.maxLength(50)]],
      contactEmail: [d?.contactInfo?.emails?.[0] ?? '', [Validators.maxLength(255), Validators.email]],
      showSeller: [d?.showSeller ?? true],
      listedOnProfile: [d?.listedOnProfile ?? true],
      status: [d?.status ?? 'ACTIVE']
    });

    this.priceField = {
      name: 'price',
      type: 'money',
      label: this.translate.instant('product.form.price'),
      priceControlName: 'priceAmount',
      currencyControlName: 'priceCurrency',
      currencies: [{ value: 'USD', label: 'USD - US Dollar' }],
      inputMode: 'decimal',
      placeholder: '0,00'
    };

    this.form.get('negotiable')!.valueChanges.subscribe(negotiable => {
      const priceCtrl = this.form.get('priceAmount')!;
      if (negotiable) {
        priceCtrl.setValue(null);
        priceCtrl.disable();
      } else {
        priceCtrl.enable();
      }
    });

    if (this.form.get('negotiable')!.value) {
      this.form.get('priceAmount')!.disable();
    }
  }

  onSubmit(): void {
    if (this.form.invalid || this.isSubmitting) return;
    this.isSubmitting = true;

    const v = this.form.getRawValue();
    const priceAmount = v.priceAmount != null && v.priceAmount !== '' ? Number(v.priceAmount) : null;
    const dto: CreateProductDto | UpdateProductDto = {
      title: v.title,
      description: v.description || undefined,
      additionalInfo: v.additionalInfo || undefined,
      price: v.negotiable || priceAmount == null ? undefined : { price: priceAmount, currency: v.priceCurrency || 'USD' },
      type: v.type,
      priceUnit: v.type === 'RENT' ? v.priceUnit : undefined,
      condition: v.condition,
      contactInfo: (v.contactPhone || v.contactEmail) ? {
        phones: v.contactPhone ? [v.contactPhone] : [],
        emails: v.contactEmail ? [v.contactEmail] : [],
      } : undefined,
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
