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
        type: 'radio',
        defaultValue: this.isEditMode && this.data.existingReview?.priceRange
          ? this.data.existingReview.priceRange
          : PriceRange.Cheap,
        options: [
          { value: PriceRange.Cheap, label: 'Barato' },
          { value: PriceRange.Economical, label: 'Econômico' },
          { value: PriceRange.Fair, label: 'Justo' },
          { value: PriceRange.Refined, label: 'Refinado' },
          { value: PriceRange.High_Standard, label: 'Alto Padrão' }
        ],
        validators: [{ type: 'required' }]
      },
      {
        name: 'averageSpentPrice',
        label: 'Gasto Médio (Opcional)',
        appearance: 'fill',
        type: 'number',
        placeholder: '50.00',
        row: 'averageSpent',
        validators: [{ type: 'min', value: 0 }]
      },
      {
        name: 'averageSpentCurrency',
        label: 'Moeda',
        type: 'select',
        row: 'averageSpent',
        appearance: 'fill',
        defaultValue: this.isEditMode && this.data.existingReview?.averageSpent?.currency
          ? this.data.existingReview.averageSpent.currency
          : defaultCurrency,
        dataSource: {
          type: 'static',
          data: this.availableCurrencies
        },
        trackBy: 'value',
        displayBy: 'label',
      },
      {
        name: 'commentary',
        appearance: 'fill',
        rows: 2,
        maxlength: 120,
        hintNumber: 120,
        label: 'Comentário (Opcional)',
        type: 'textarea',
        placeholder: 'Descreva sua experiência...',
        validators: [{ type: 'maxLength', value: 120 }]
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
      console.log('formData from FormManager:', formData);
      const payload = {
        ...formData,
        averageSpent: {
          price: formData.averageSpentPrice,
          currency: formData.averageSpentCurrency
        }
      };
      delete payload.averageSpentPrice;
      delete payload.averageSpentCurrency;
      console.log('payload to be sent:', payload);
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
