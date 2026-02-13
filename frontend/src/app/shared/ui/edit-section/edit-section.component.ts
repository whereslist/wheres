import { Component, inject, Input, OnChanges, SimpleChanges } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { Observable } from 'rxjs';
import { ReusableFormComponent } from '../../../form/feature/reusable-form/reusable-form.component';
import { FormManager } from '../../../form/data-access/form-manager.service';
import { FormConfigModel } from '../../../form/data-access/model/form-config.model';
import { FormFieldModel } from '../../../form/data-access/model/form-field.model';
import { TranslateModule } from '@ngx-translate/core';

@Component({
  selector: 'app-edit-section',
  imports: [
    ReactiveFormsModule,
    MatIconModule,
    MatButtonModule,
    ReusableFormComponent,
    TranslateModule
  ],
  templateUrl: './edit-section.component.html',
  styleUrl: './edit-section.component.css',
  providers: [FormManager]
})
export class EditSectionComponent implements OnChanges {
  @Input() sectionTitle!: string;
  @Input() sectionIcon?: string;
  @Input() formConfig?: FormConfigModel;
  @Input() initialData?: any;
  @Input() saveData?: (data: any) => Observable<any>;
  @Input() onSuccess?: () => void;

  formManager = inject(FormManager);
  isSaving = false;
  cachedFields: FormFieldModel[] = [];
  private initialized = false;

  get isFormMode(): boolean {
    return !!this.formConfig;
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (!this.initialized && this.formConfig) {
      this.cachedFields = this.formConfig.fields;
      this.formManager.initialize(this.cachedFields, this.initialData);
      this.initialized = true;
    }
  }

  submit(): void {
    if (!this.formConfig || !this.saveData) return;
    this.formManager.handleSubmit(this.formConfig, this.saveData, this.onSuccess);
  }
}
