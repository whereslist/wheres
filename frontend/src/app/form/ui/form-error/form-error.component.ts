import { AbstractControl, FormGroup, UntypedFormControl } from "@angular/forms";
import { FormValidationService } from "../../data-access/form-validation.service";
import { ChangeDetectionStrategy, Component, inject, Input } from "@angular/core";
import { MatError } from "@angular/material/form-field";
import { FormFieldModel } from "../../data-access/model/form-field.model";
import { TranslateModule } from "@ngx-translate/core";

@Component({
  selector: 'app-form-error',
  imports: [MatError, TranslateModule],
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './form-error.component.html',
  styleUrl: './form-error.component.css',
})
export class FormErrorComponent {
  @Input() formGroup!: FormGroup;
  @Input() field!: FormFieldModel;

  private formValidationService = inject(FormValidationService);

  get control(): AbstractControl | null {
    return this.formGroup.get(this.field.name);
  }

  get shouldShowError(): boolean {
    return (this.control?.touched && this.control?.invalid) || this.isGroupErrorRelevant();
  }

  get errorMessage(): string | null {

    if (!this.control && !this.isGroupErrorRelevant()) return null;

    const customMessages: { [key: string]: string } = {};

    this.field.validators?.forEach(validator => {
      if (validator.message != null) {
        customMessages[validator.type.toLowerCase()] = validator.message;
      }
    });

    // If there are custom messages, use them directly (not translated)
    if (this.control && this.control.invalid && customMessages && Object.keys(customMessages).length > 0) {
      return this.getCustomErrorMessage(this.control as UntypedFormControl, customMessages) || this.getTranslationKey(this.control as UntypedFormControl);
    }

    if (this.control && this.control.invalid) {
      return this.getTranslationKey(this.control as UntypedFormControl);
    }

    if (this.isGroupErrorRelevant()) {
      const groupErrorKey = Object.keys(this.formGroup.errors!).find((key) =>
        this.isErrorRelatedToField(key)
      );
      return `form.validation.${groupErrorKey}` || 'form.validation.unknown';
    }

    return null;
  }

  private getCustomErrorMessage(field: UntypedFormControl, customMessages: { [key: string]: string }): string | null {
    if (field?.hasError('required') && customMessages?.['required']) {
      return customMessages['required'];
    }
    if (field?.hasError('maxlength') && customMessages?.['maxlength']) {
      return customMessages['maxlength'];
    }
    if (field?.hasError('minlength') && customMessages?.['minlength']) {
      return customMessages['minlength'];
    }
    if (field?.hasError('min') && customMessages?.['min']) {
      return customMessages['min'];
    }
    if (field?.hasError('max') && customMessages?.['max']) {
      return customMessages['max'];
    }
    if (field?.hasError('pattern') && customMessages?.['pattern']) {
      return customMessages['pattern'];
    }
    if (field?.hasError('aliasTaken') && customMessages?.['aliasTaken']) {
      return customMessages['aliasTaken'];
    }
    if (field?.hasError('fieldsMismatch') && customMessages?.['matchField']) {
      return customMessages['matchField'];
    }
    if (field?.hasError('passwordStrength') && customMessages?.['passwordStrength']) {
      return customMessages['passwordStrength'];
    }
    return null;
  }

  get errorParams(): { [key: string]: any } {
    if (this.control && this.control.invalid) {
      return this.formValidationService.getErrorMessageParams(this.control as UntypedFormControl);
    }
    return {};
  }

  private getTranslationKey(field: UntypedFormControl): string {
    if (field?.hasError('required')) {
      return 'form.validation.required';
    }
    if (field?.hasError('maxlength')) {
      return 'form.validation.maxlength';
    }
    if (field?.hasError('minlength')) {
      return 'form.validation.minlength';
    }
    if (field?.hasError('min')) {
      return 'form.validation.min';
    }
    if (field?.hasError('max')) {
      return 'form.validation.max';
    }
    if (field?.hasError('pattern')) {
      return 'form.validation.pattern';
    }
    if (field?.hasError('aliasTaken')) {
      return 'form.validation.aliasTaken';
    }
    if (field?.hasError('fieldsMismatch')) {
      return 'form.validation.fieldsMismatch';
    }
    if (field?.hasError('passwordStrength')) {
      return 'form.validation.passwordStrength';
    }
    return 'form.validation.unknown';
  }

  private isGroupErrorRelevant(): boolean {
    return !!this.formGroup.errors && this.isErrorRelatedToField(Object.keys(this.formGroup.errors!)[0]);
  }

  private isErrorRelatedToField(errorKey: string): boolean {
    return errorKey === 'fieldsMismatch' && this.field.name === 'confirmPassword';
  }
}
