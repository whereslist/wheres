import { Component, Inject, inject, OnInit } from '@angular/core';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { FormManager } from '../../../form/data-access/form-manager.service';
import { FormConfigModel } from '../../../form/data-access/model/form-config.model';
import { Observable } from 'rxjs';
import { ReactiveFormsModule } from '@angular/forms';
import { ModalLayoutComponent } from '../../../layout/ui/modal-layout/modal-layout.component';
import { MatButtonModule } from '@angular/material/button';
import { ReusableFormComponent } from '../../../form/feature/reusable-form/reusable-form.component';
import { ReportService } from "../../data-access/report.service";

export interface ReportReason {
  id: string;
  name: string;
}

export const REPORT_REASONS: ReportReason[] = [
  { id: 'spam', name: 'Spam' },
  { id: 'abuse', name: 'Abuso ou violência' },
  { id: 'fraude', name: 'Fraude ou engano' },
  { id: 'inadequado', name: 'Conteúdo inapropriado' },
  { id: 'other', name: 'Outro' }
];

@Component({
  selector: 'app-create-report-modal',

  imports: [
    ReusableFormComponent,
    MatDialogModule,
    MatButtonModule,
    ReactiveFormsModule,
    ModalLayoutComponent
  ],
  templateUrl: './create-report-modal.component.html',
  styleUrls: ['./create-report-modal.component.css'],
  providers: [FormManager]
})
export class CreateReportModalComponent implements OnInit {
  public formManager = inject(FormManager);
  private dialogRef = inject(MatDialogRef<CreateReportModalComponent>);
  private reportService = inject(ReportService);
  @Inject(MAT_DIALOG_DATA) public data: any = inject(MAT_DIALOG_DATA);

  public formConfig: FormConfigModel = { fields: [] };
  public isLoading = false;

  ngOnInit(): void {
    this.formConfig.fields = [
      {
        name: 'reason',
        label: 'Motivo da denúncia',
        type: 'select',
        dataSource: {
          type: 'static',
          data: REPORT_REASONS
        },
        trackBy: 'id',
        validators: [{ type: 'required' }]
      },
      {
        name: 'details',
        label: 'Descrição',
        type: 'textarea',
        rows: 3,
        placeholder: 'Explique brevemente o problema...',
        validators: [{ type: 'maxLength', value: 500 }]
      }
    ];

    this.formManager.initialize(this.formConfig.fields);
  }

  submit(): void {
    if (!this.formManager.form.valid) return;
    this.isLoading = true;

    const saveFn = (formData: any): Observable<any> => {
      return this.reportService.createReport(this.data.entityAliasName, formData);
    };

    const onSuccess = () => {
      this.isLoading = false;
      this.dialogRef.close(true);
    };

    const onError = () => {
      this.isLoading = false;
    };

    this.formManager.handleSubmit(this.formConfig, saveFn, onSuccess);
  }

  cancel(): void {
    this.dialogRef.close(false);
  }
}
