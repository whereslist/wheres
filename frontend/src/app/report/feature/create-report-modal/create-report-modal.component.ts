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
import { TranslateModule, TranslateService } from "@ngx-translate/core";

export interface ReportReason {
  id: string;
  name: string;
}

@Component({
  selector: 'app-create-report-modal',

  imports: [
    ReusableFormComponent,
    MatDialogModule,
    MatButtonModule,
    ReactiveFormsModule,
    ModalLayoutComponent,
    TranslateModule
  ],
  templateUrl: './create-report-modal.component.html',
  styleUrls: ['./create-report-modal.component.css'],
  providers: [FormManager]
})
export class CreateReportModalComponent implements OnInit {
  public formManager = inject(FormManager);
  private dialogRef = inject(MatDialogRef<CreateReportModalComponent>);
  private reportService = inject(ReportService);
  private translate = inject(TranslateService);
  @Inject(MAT_DIALOG_DATA) public data: any = inject(MAT_DIALOG_DATA);

  public formConfig: FormConfigModel = { fields: [] };
  public isLoading = false;

  ngOnInit(): void {
    const reportReasons: ReportReason[] = [
      { id: 'spam', name: 'Spam' },
      { id: 'abuse', name: this.translate.instant('report.abuse') },
      { id: 'fraude', name: this.translate.instant('report.fraud') },
      { id: 'inadequado', name: this.translate.instant('report.inappropriate') },
      { id: 'other', name: this.translate.instant('report.other') }
    ];

    this.formConfig.fields = [
      {
        name: 'reason',
        label: this.translate.instant('report.reason'),
        type: 'select',
        dataSource: {
          type: 'static',
          data: reportReasons
        },
        trackBy: 'id',
        validators: [{ type: 'required' }]
      },
      {
        name: 'details',
        label: this.translate.instant('report.description'),
        type: 'textarea',
        rows: 3,
        placeholder: this.translate.instant('report.placeholder'),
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
