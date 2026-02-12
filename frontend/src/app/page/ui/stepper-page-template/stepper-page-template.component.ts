import {Component, inject, Input, OnInit} from '@angular/core';
import {FormGroup, ReactiveFormsModule} from '@angular/forms';
import {MatStepperModule} from '@angular/material/stepper';
import {MatButton} from '@angular/material/button';
import {MatIcon} from '@angular/material/icon';
import {Observable} from 'rxjs';
import {ReusableFormComponent} from '../../../form/feature/reusable-form/reusable-form.component';
import {PageConfigModel, StepConfigModel} from '../../data-access/model/page-config.model';
import {FormConfigModel} from '../../../form/data-access/model/form-config.model';
import {FormFieldModel} from '../../../form/data-access/model/form-field.model';
import {FormFactoryService} from '../../../form/data-access/form-factory.service';
import {FormValidationService} from '../../../form/data-access/form-validation.service';
import {NavigationService} from '../../../shared/data-access/navigation.service';
import {MatSnackBar} from '@angular/material/snack-bar';
import {STEPPER_GLOBAL_OPTIONS} from '@angular/cdk/stepper';
import {ButtonComponent} from '../../../shared/ui/button/ui/button/button.component';
import {TranslateModule, TranslateService} from '@ngx-translate/core';

/**
 * Stepper Page Template Component
 * 
 * A universal editing model using a vertical stepper approach.
 * Designed for accessibility and ease of use, especially for elderly users.
 * 
 * Features:
 * - Fixed header with Cancel and Save buttons
 * - Vertical stepper with step indicators
 * - Large, readable inputs (1rem font-size)
 * - Always-visible labels above fields
 * - Progressive step validation
 */
@Component({
  selector: 'app-stepper-page-template',
  imports: [
    MatStepperModule,
    MatButton,
    MatIcon,
    ReactiveFormsModule,
    ReusableFormComponent,
    ButtonComponent,
    TranslateModule
  ],
  templateUrl: './stepper-page-template.component.html',
  styleUrl: './stepper-page-template.component.css',
  providers: [
    {
      provide: STEPPER_GLOBAL_OPTIONS,
      useValue: {showError: true, displayDefaultIndicatorType: false}
    }
  ]
})
export class StepperPageTemplateComponent implements OnInit {
  @Input() pageConfig!: PageConfigModel;
  @Input() formConfig!: FormConfigModel;
  @Input() initialData?: any;
  @Input() saveData!: (data: any) => Observable<any>;
  @Input() onSuccess?: () => void;

  private formFactory = inject(FormFactoryService);
  private formValidationService = inject(FormValidationService);
  private navigationService = inject(NavigationService);
  private snackBar = inject(MatSnackBar);
  private translateService = inject(TranslateService);

  /** Main form containing all fields across all steps */
  public form!: FormGroup;
  
  /** Fields grouped by step number */
  public stepFields: Map<number, FormFieldModel[]> = new Map();
  
  /** Step configurations in order */
  public orderedSteps: StepConfigModel[] = [];
  
  /** Currently selected step index */
  public currentStepIndex = 0;
  
  /** Whether form submission is in progress */
  public isSubmitting = false;
  
  /** Photo file selected (if any) */
  public selectedPhoto: File | null = null;

  ngOnInit(): void {
    this.initializeSteps();
    this.initializeForm();
  }

  /**
   * Groups fields by their step number and orders steps.
   */
  private initializeSteps(): void {
    const fields = this.formConfig.fields;
    
    // Group fields by step number
    fields.forEach(field => {
      const stepNum = field.step ?? 0;
      if (!this.stepFields.has(stepNum)) {
        this.stepFields.set(stepNum, []);
      }
      this.stepFields.get(stepNum)!.push(field);
    });

    // Get step configurations from page config, or create defaults
    if (this.pageConfig.steps && this.pageConfig.steps.length > 0) {
      this.orderedSteps = [...this.pageConfig.steps].sort((a, b) => a.stepNumber - b.stepNumber);
    } else {
      // Create default steps based on field groupings
      const stepNumbers = Array.from(this.stepFields.keys()).sort((a, b) => a - b);
      this.orderedSteps = stepNumbers.map(num => ({
        stepNumber: num,
        title: `${this.translateService.instant('form.step')} ${num + 1}`,
        description: ''
      }));
    }
  }

  /**
   * Creates the main form with all fields.
   */
  private initializeForm(): void {
    this.form = this.formFactory.createForm(this.formConfig.fields);
    if (this.initialData) {
      this.form.patchValue(this.initialData);
    }
  }

  /**
   * Gets the fields for a specific step.
   */
  getFieldsForStep(stepNumber: number): FormFieldModel[] {
    return this.stepFields.get(stepNumber) || [];
  }

  /**
   * Checks if a step is valid (all fields pass validation).
   * This is a pure check without side effects.
   */
  isStepValid(stepIndex: number): boolean {
    const step = this.orderedSteps[stepIndex];
    if (!step) return true;

    const stepFieldsList = this.getFieldsForStep(step.stepNumber);
    return stepFieldsList.every(field => {
      const control = this.form.get(field.name);
      return !control || control.valid;
    });
  }

  /**
   * Validates the current step and marks fields as touched.
   * Used when trying to navigate to the next step.
   */
  validateStep(stepIndex: number): boolean {
    const step = this.orderedSteps[stepIndex];
    if (!step) return true;

    const stepFieldsList = this.getFieldsForStep(step.stepNumber);
    let isValid = true;

    stepFieldsList.forEach(field => {
      const control = this.form.get(field.name);
      if (control && control.invalid) {
        control.markAsTouched();
        isValid = false;
      }
    });

    return isValid;
  }

  /**
   * Handles step change event from the stepper.
   */
  onStepChange(event: any): void {
    this.currentStepIndex = event.selectedIndex;
  }

  /**
   * Goes back to the previous page.
   */
  goBack(): void {
    this.navigationService.back();
  }

  /**
   * Handles photo selection from photo control.
   */
  handlePhotoSelection(file: File | null): void {
    this.selectedPhoto = file;
  }

  /**
   * Submits the form data.
   */
  submit(): void {
    // Validate all steps
    if (this.form.invalid) {
      this.formValidationService.validateAllFormFields(this.form);
      this.snackBar.open(this.translateService.instant('form.requiredFields'), 'Ok', {
        duration: 5000
      });
      return;
    }

    if (!this.saveData) {
      console.error("A função 'saveData' não foi fornecida.");
      return;
    }

    this.isSubmitting = true;
    const formData = this.form.getRawValue();
    let payload: any = formData;

    // Handle photo upload if present
    const hasPhotoField = this.formConfig.fields.some(f => f.type === 'photo');
    if (hasPhotoField && this.selectedPhoto) {
      const data = new FormData();
      Object.keys(formData).forEach(key => {
        const value = formData[key];
        if (value !== null && value !== undefined) {
          data.append(key, typeof value === 'object' ? JSON.stringify(value) : value);
        }
      });
      data.append('file', this.selectedPhoto);
      payload = data;
    }

    this.saveData(payload).subscribe({
      next: () => {
        this.isSubmitting = false;
        if (this.onSuccess) {
          this.onSuccess();
        } else {
          this.snackBar.open(this.translateService.instant('form.savedSuccessExcl'), 'Ok', {duration: 3000});
        }
        this.form.markAsPristine();
      },
      error: (err) => {
        this.isSubmitting = false;
        this.snackBar.open(this.translateService.instant('form.saveErrorRetry'), 'Ok', {duration: 5000});
        console.error('Submit error:', err);
      }
    });
  }

  /**
   * Checks if a step is completed (all required fields filled).
   */
  isStepCompleted(stepIndex: number): boolean {
    const step = this.orderedSteps[stepIndex];
    if (!step) return false;

    const stepFieldsList = this.getFieldsForStep(step.stepNumber);
    return stepFieldsList.every(field => {
      const control = this.form.get(field.name);
      return !control || control.valid;
    });
  }

  /**
   * Gets the icon for a step (from config or default).
   */
  getStepIcon(step: StepConfigModel, index: number): string {
    if (step.icon) return step.icon;
    
    // Default icons based on step position
    const defaultIcons = ['person', 'place', 'description', 'check_circle'];
    return defaultIcons[index] || 'circle';
  }
}
