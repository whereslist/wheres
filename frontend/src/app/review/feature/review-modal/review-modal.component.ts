import {Component, inject, Inject, OnInit} from '@angular/core';
import {MAT_DIALOG_DATA, MatDialogClose, MatDialogRef} from '@angular/material/dialog';
import {FormManager} from "../../../form/data-access/form-manager.service";
import {FormConfigModel} from "../../../form/data-access/model/form-config.model";
import {Observable} from "rxjs";
import {PlaceService} from "../../../place/data-access/place.service";
import {PriceRange} from "../../data-access/model/price-range.enum";
import {ReusableFormComponent} from "../../../form/feature/reusable-form/reusable-form.component";
import {MatButton} from "@angular/material/button";
import {ReactiveFormsModule} from "@angular/forms";
import {ModalLayoutComponent} from "../../../layout/ui/modal-layout/modal-layout.component";

@Component({
  selector: 'app-review-modal',
  templateUrl: './review-modal.component.html',
  styleUrls: ['./review-modal.component.css'],
  imports: [
    ReusableFormComponent,
    MatButton,
    MatDialogClose,
    ReactiveFormsModule,
    ModalLayoutComponent
  ],
  providers: [FormManager]
})
export class ReviewModalComponent implements OnInit {

  public formManager: FormManager = inject(FormManager);
  private placeService: PlaceService = inject(PlaceService);
  private dialogRef: MatDialogRef<ReviewModalComponent> = inject(MatDialogRef);
  @Inject(MAT_DIALOG_DATA) public data: any = inject(MAT_DIALOG_DATA);

  public formConfig: FormConfigModel = {fields: []};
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
        defaultValue: PriceRange.Cheap,
        options: [
          {value: PriceRange.Cheap, label: 'Barato'},
          {value: PriceRange.Economical, label: 'Econômico'},
          {value: PriceRange.Fair, label: 'Justo'},
          {value: PriceRange.Refined, label: 'Refinado'},
          {value: PriceRange.High_Standard, label: 'Alto Padrão'}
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

  submit(): void {
    this.isLoading = true;
    const saveDataFn = (formData: any): Observable<any> => {
      return this.placeService.saveReview(this.data.placeAliasName, formData);
    };

    const onSuccessFn = () => {
      this.isLoading = false;
      this.dialogRef.close(true);
    };

    const onErrorFn = () => {
      this.isLoading = false;
    };

    this.formManager.handleSubmit(this.formConfig, saveDataFn, onSuccessFn);
  }

  onDelete(): void {
    if (!this.isEditMode) return;

    this.isLoading = true;
    this.placeService.deleteReview(this.data.placeAliasName).subscribe({
      next: () => {
        this.isLoading = false;
        this.dialogRef.close(true);
      },
      error: () => {
        this.isLoading = false;
      }
    });
  }
}
