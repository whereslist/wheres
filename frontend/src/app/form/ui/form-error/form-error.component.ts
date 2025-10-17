import {AbstractControl, FormGroup, UntypedFormControl} from "@angular/forms";
import {FormValidationService} from "../../data-access/form-validation.service";
import {ChangeDetectionStrategy, Component, inject, Input} from "@angular/core";
import {MatError} from "@angular/material/form-field";
import {FormFieldModel} from "../../data-access/model/form-field.model";

@Component({
  selector: 'app-form-error',
  imports: [MatError],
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

    if (this.control && this.control.invalid) {
      return this.formValidationService.getErrorMessageFromField(
        this.control as UntypedFormControl,
        customMessages
      );
    }

    if (this.isGroupErrorRelevant()) {
      const groupErrorKey = Object.keys(this.formGroup.errors!).find((key) =>
        this.isErrorRelatedToField(key)
      );
      return customMessages?.[groupErrorKey!] || this.getDefaultGroupErrorMessage(groupErrorKey!);
    }

    return null;
  }

  private isGroupErrorRelevant(): boolean {
    return !!this.formGroup.errors && this.isErrorRelatedToField(Object.keys(this.formGroup.errors!)[0]);
  }

  private isErrorRelatedToField(errorKey: string): boolean {
    return errorKey === 'fieldsMismatch' && this.field.name === 'confirmPassword';
  }

  private getDefaultGroupErrorMessage(errorKey: string): string {
    const defaultMessages: { [key: string]: string } = {
      fieldsMismatch: 'Os campos não coincidem.',
    };
    return defaultMessages[errorKey] || 'Erro desconhecido.';
  }
}
