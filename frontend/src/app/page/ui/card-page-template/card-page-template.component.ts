// card-page-template.component.ts
import {Component, Input, OnInit, Type} from "@angular/core";
import {FormGroup, ReactiveFormsModule} from "@angular/forms";
import {MatButton, MatIconButton} from "@angular/material/button";
import {BaseFormPageComponent} from "../base-form-page/base-form.component";
import {
  MatCard,
  MatCardActions,
  MatCardContent,
  MatCardFooter,
  MatCardHeader,
  MatCardSubtitle,
  MatCardTitle
} from "@angular/material/card";
import {NgComponentOutlet} from "@angular/common";
import {PageConfig} from "../../data-access/model/page-config";
import {FormConfig} from "../../../form/data-access/model/form-config";
import {ReusableFormComponent} from "../../../form/feature/reusable-form/reusable-form.component";
import {MatIcon} from "@angular/material/icon";

@Component({
  selector: 'app-card-page-template',
  standalone: true,
  imports: [
    ReusableFormComponent,
    ReactiveFormsModule,
    MatIcon,
    MatButton,
    MatCard,
    MatCardContent,
    MatCardFooter,
    MatCardHeader,
    MatCardSubtitle,
    MatCardTitle,
    MatCardActions,
    NgComponentOutlet,
    MatIconButton
  ],
  templateUrl: './card-page-template.component.html',
  styleUrl: './card-page-template.component.css'
})
export class CardPageTemplateComponent extends BaseFormPageComponent implements OnInit {

  @Input() pageSteps: PageConfig[] = [];
  @Input() formSteps: FormConfig[] = [];

  currentPageIndex = 0;
  forms: FormGroup[] = [];

  override handleFormSubmit(): void {
    const isAllStepsValid = this.forms.every(f => f.valid);

    if (!isAllStepsValid) {
      this.forms.forEach(formStep => this.formValidationService.validateAllFormFields(formStep));
      return;
    }

    const combinedData = this.forms.reduce((acc, formStep) => {
      return {...acc, ...formStep.getRawValue()};
    }, {});

    this.saveData(combinedData).subscribe({
      next: () => {
        if (this.onSuccess) {
          this.onSuccess();
        } else {
          this._snackBar.open('Salvo com sucesso.', 'Ok');
        }
        this.forms.forEach(f => f.markAsPristine());
      },
      error: (err) => {
        this._snackBar.open('Erro.', 'Fechar');
        console.error(err);
      }
    });
  }


  override ngOnInit(): void {
    if (!this.formSteps || this.formSteps.length === 0) {
      this.formSteps = [this.formConfig];
      this.pageSteps = [this.pageConfig];
    }

    // Cria um FormGroup para cada passo
    this.forms = this.formSteps.map(step => this.formFactory.createForm(step.fields));

    // O 'form' da classe base pode apontar para o formulário atual
    this.form = this.currentFormGroup;

    if (this.initialData) {
      this.forms.forEach(f => f.patchValue(this.initialData, {emitEvent: false}));
    }
  }

  get currentStepPageConfig(): PageConfig {
    return this.pageSteps[this.currentPageIndex] || this.pageConfig;
  }

  get currentStepFormConfig(): FormConfig {
    return this.formSteps[this.currentPageIndex] || this.formConfig;
  }

  // Getter para o FormGroup do passo atual
  get currentFormGroup(): FormGroup {
    return this.forms[this.currentPageIndex];
  }

  get isLastStep(): boolean {
    return this.currentPageIndex === this.formSteps.length - 1;
  }

  // Verifica se todos os formulários até o último são válidos
  get isEntireFormValid(): boolean {
    return this.forms.every(f => f.valid);
  }

  get titleComponent(): Type<any> | null {
    const title = this.currentStepPageConfig.title;
    return typeof title === 'function' ? title : null;
  }

  goToNextPage(): void {
    if (this.currentFormGroup.invalid) {
      this.formValidationService.validateAllFormFields(this.currentFormGroup);
      return;
    }

    if (!this.isLastStep) {
      this.currentPageIndex++;
      this.form = this.currentFormGroup; // Atualiza a referência do form base
    }
  }

  goToPreviousPage(): void {
    if (this.currentPageIndex > 0) {
      this.currentPageIndex--;
      this.form = this.currentFormGroup; // Atualiza a referência do form base
    }
  }
}
