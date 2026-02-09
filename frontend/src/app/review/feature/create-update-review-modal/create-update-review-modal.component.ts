import { CommonModule } from '@angular/common';
import { Component, inject, Inject, OnInit } from '@angular/core';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { FormManager } from "../../../form/data-access/form-manager.service";
import { FormConfigModel } from "../../../form/data-access/model/form-config.model";
import { Observable } from "rxjs";
import { PlaceService } from "../../../place/data-access/place.service";
import { PriceRange } from "../../data-access/model/price-range.enum";
import { ReusableFormComponent } from "../../../form/feature/reusable-form/reusable-form.component";
import { MatButtonModule } from "@angular/material/button";
import { ReactiveFormsModule } from "@angular/forms";
import { ModalLayoutComponent } from "../../../layout/ui/modal-layout/modal-layout.component";
import { MatSnackBar, MatSnackBarModule } from "@angular/material/snack-bar";
import { MatProgressSpinnerModule } from "@angular/material/progress-spinner";
import { CurrencyService } from "../../../shared/data-access/currency.service";
import { CurrencyDto } from "../../../shared/data-access/currency.model";

@Component({
  selector: 'app-create-update-review-modal',
  templateUrl: './create-update-review-modal.component.html',
  styleUrls: ['./create-update-review-modal.component.css'],
  imports: [
    ReusableFormComponent,
    MatDialogModule,
    MatButtonModule,
    ReactiveFormsModule,
    ModalLayoutComponent,
    MatSnackBarModule,
    MatProgressSpinnerModule,
    CommonModule
  ],
  providers: [FormManager]
})
export class CreateUpdateReviewModalComponent implements OnInit {

  public formManager: FormManager = inject(FormManager);
  private placeService: PlaceService = inject(PlaceService);
  private dialogRef: MatDialogRef<CreateUpdateReviewModalComponent> = inject(MatDialogRef);
  private snackBar: MatSnackBar = inject(MatSnackBar);
  private currencyService: CurrencyService = inject(CurrencyService);
  @Inject(MAT_DIALOG_DATA) public data: any = inject(MAT_DIALOG_DATA);

  public formConfig: FormConfigModel = { fields: [] };
  public isEditMode = false;
  public isLoading = false;
  public availableCurrencies: { value: string; label: string; }[] = [];
  public isFormInitialized = false;

  ngOnInit(): void {
    this.isEditMode = !!this.data.existingReview;

    this.currencyService.getCurrencies().subscribe(
      (currencies: CurrencyDto[]) => {
        this.availableCurrencies = currencies.map(c => ({ value: c.code, label: `${c.code} - ${c.name}` }));
        this.initializeForm();
      },
      error => {
        console.error('Error fetching currencies:', error);
        this.snackBar.open('Erro ao carregar moedas. Por favor, tente novamente.', 'Fechar', { duration: 5000 });
        this.initializeForm(); // Initialize form even if currencies fail to load
      }
    );
  }

  private initializeForm(): void {
    const defaultCurrency = this.availableCurrencies.length > 0 ? this.availableCurrencies[0].value : 'BRL';

    this.formConfig.fields = [
      {
        name: 'rating',
        label: 'Sua nota (1-5)',
        type: 'rating',
        validators: [{ type: 'required' }]
      },
      {
        name: 'priceRange',
        label: 'Faixa de Preço',
        type: 'toggle-group',
        defaultValue: this.isEditMode && this.data.existingReview?.priceRange
          ? this.data.existingReview.priceRange
          : PriceRange.Cheap,
        options: [
          { value: PriceRange.Cheap, label: 'Barato' },
          { value: PriceRange.Economical, label: 'Econômico' },
          { value: PriceRange.Moderate, label: 'Médio' },
          { value: PriceRange.Elevated, label: 'Elevado' },
          { value: PriceRange.Expensive, label: 'Caro' }
        ],
        validators: [{ type: 'required' }]
      },
      {
        name: 'averageSpent',
        label: 'Gasto Médio (Opcional)',
        type: 'money',
        row: 'averageSpent',
        priceControlName: 'averageSpentPrice',
        currencyControlName: 'averageSpentCurrency',
        currencies: this.availableCurrencies,
        defaultValue: {
          price: '',
          currency: defaultCurrency
        },
        inputMode: 'decimal',
        validators: [{ type: 'min', value: 0 }]
      },
      {
        name: 'commentary',
        appearance: 'fill',
        rows: 2,
        maxlength: 150,
        hintNumber: 150,
        label: 'Comentário (Opcional)',
        type: 'textarea',
        placeholder: 'Descreva sua experiência...',
        validators: [{ type: 'maxLength', value: 150 }]
      }
    ];

    const initialData = this.isEditMode && this.data.existingReview ? {
      ...this.data.existingReview,
      averageSpentPrice: this.data.existingReview.averageSpent?.price,
      averageSpentCurrency: this.data.existingReview.averageSpent?.currency,
    } : {};

    this.formManager.initialize(this.formConfig.fields, initialData);
    this.isFormInitialized = true;
  }

  submit(): void {
    this.isLoading = true;
    const saveDataFn = (formData: any): Observable<any> => {
      const payload: any = { ...formData };

      const priceRaw = formData.averageSpentPrice;
      const currencyRaw = formData.averageSpentCurrency;
      const price = priceRaw === null || priceRaw === undefined || priceRaw === ''
        ? null
        : Number(String(priceRaw).replace(/,/g, '.'));
      const currency = currencyRaw || null;

      if (price !== null && !Number.isNaN(price) && currency) {
        payload.averageSpent = { price, currency };
      } else {
        // ensure backend receives null when not provided
        payload.averageSpent = null;
      }

      delete payload.averageSpentPrice;
      delete payload.averageSpentCurrency;

      return this.placeService.saveReview(this.data.placeAliasName, payload);
    };

    const onSuccessFn = () => {
      this.isLoading = false;
      this.snackBar.open('Avaliação salva com sucesso!', 'Fechar', { duration: 3000 });
      this.dialogRef.close(true);
    };

    const onErrorFn = () => {
      this.isLoading = false;
      this.snackBar.open('Erro ao salvar avaliação. Tente novamente.', 'Fechar', { duration: 3000 });
    };

    this.formManager.handleSubmit(this.formConfig, saveDataFn, onSuccessFn, onErrorFn);
  }

  onDelete(): void {
    if (!this.isEditMode) return;

    this.isLoading = true;
    this.placeService.deleteReview(this.data.placeAliasName).subscribe({
      next: () => {
        this.isLoading = false;
        this.snackBar.open('Avaliação excluída com sucesso!', 'Fechar', { duration: 3000 });
        this.dialogRef.close(true);
      },
      error: () => {
        this.isLoading = false;
        this.snackBar.open('Erro ao excluir avaliação. Tente novamente.', 'Fechar', { duration: 3000 });
      }
    });
  }
}
