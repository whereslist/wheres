import {Component, inject, Inject, OnInit} from '@angular/core';
import {
  MAT_DIALOG_DATA,
  MatDialogActions, MatDialogClose,
  MatDialogContent,
  MatDialogRef,
  MatDialogTitle
} from '@angular/material/dialog';
import {FormManager} from "../../../form/data-access/form-manager.service";
import {FormConfigModel} from "../../../form/data-access/model/form-config.model";
import {Observable} from "rxjs";
import {PlaceService} from "../../../place/data-access/place.service";
import {PriceRange} from "../../data-access/model/price-range.enum";
import {ReusableFormComponent} from "../../../form/feature/reusable-form/reusable-form.component";
import {MatButton} from "@angular/material/button";
import {ReactiveFormsModule} from "@angular/forms";

@Component({
  selector: 'app-review-modal',
  templateUrl: './review-modal.component.html',
  styleUrls: ['./review-modal.component.css'],
  imports: [
    ReusableFormComponent,
    MatDialogContent,
    MatDialogTitle,
    MatDialogActions,
    MatButton,
    MatDialogClose,
    ReactiveFormsModule
  ],
  providers: [FormManager]
})
export class ReviewModalComponent implements OnInit {

  public formManager: FormManager = inject(FormManager);

  private placeService: PlaceService = inject(PlaceService);
  private dialogRef: MatDialogRef<ReviewModalComponent> = inject(MatDialogRef);
  @Inject(MAT_DIALOG_DATA) public data: any = inject(MAT_DIALOG_DATA);

  public formConfig: FormConfigModel = {
    fields: []
  };

  public isEditMode = false;
  public isLoading = false;

  ngOnInit(): void {
    this.isEditMode = !!this.data.existingReview;

    this.formConfig.fields = [
      {
        name: 'rating',
        label: 'Sua nota (1-10)',
        type: 'rating',
        validators: [{type: 'required'}]
      },
      {
        name: 'priceRange',
        label: 'Faixa de Preço',
        type: 'radio',
        defaultValue: PriceRange.Fair,
        options: [
          { value: PriceRange.Cheap, label: 'Barato' },
          { value: PriceRange.Economical, label: 'Econômico' },
          { value: PriceRange.Fair, label: 'Justo' },
          { value: PriceRange.Refined, label: 'Refinado' },
          { value: PriceRange.High_Standard, label: 'Alto Padrão' }
        ],
        validators: [{type: 'required'}]
      },
      {
        name: 'commentary',
        appearance: 'fill',
        rows: 2,
        maxlength: 120,
        label: 'Comentário (Opcional)',
        hideLabel: true,
        type: 'textarea',
        placeholder: 'Descreva sua experiência...',
        validators: [{type: 'maxLength', value: 120}]
      }
    ];

    this.formManager.initialize(this.formConfig.fields, this.data.existingReview);
  }

  /**
   * Chamado ao clicar no botão "Salvar" ou "Enviar".
   * Usa o mesmo padrão do seu details-page-template.
   */
  submit(): void {
    this.isLoading = true;

    // A função que o FormManager irá executar para salvar
    const saveDataFn = (formData: any): Observable<any> => {
      return this.placeService.saveReview(this.data.placeAliasName, formData);
    };

    // A função que o FormManager irá executar em caso de sucesso
    const onSuccessFn = () => {
      this.isLoading = false;
      this.dialogRef.close(true); // Fecha o modal e retorna 'true'
    };

    // A função para tratar erros
    const onErrorFn = () => {
      this.isLoading = false;
      // Opcional: mostrar snackbar de erro
    };

    // Delega o submit para o FormManager
    // (A implementação do handleSubmit precisa ser atualizada para aceitar onErrorFn)
    this.formManager.handleSubmit(this.formConfig, saveDataFn, onSuccessFn);

    // Se o seu handleSubmit não suportar onError, você pode fazer manualmente:
    /*
    if (this.formManager.form.invalid) {
        this.formManager.formValidationService.validateAllFormFields(this.formManager.form);
        this.isLoading = false;
        return;
    }
    saveDataFn(this.formManager.form.getRawValue()).subscribe({
        next: onSuccessFn,
        error: onErrorFn
    });
    */
  }

  /**
   * Chamado ao clicar no botão "Excluir".
   */
  onDelete(): void {
    if (!this.isEditMode) return;

    this.isLoading = true;
    this.placeService.deleteReview(this.data.placeAliasName).subscribe({
      next: () => {
        this.isLoading = false;
        this.dialogRef.close(true); // Fecha o modal e retorna 'true'
      },
      error: () => {
        this.isLoading = false;
        // Opcional: mostrar snackbar de erro
      }
    });
  }
}
