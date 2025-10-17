import {inject, Injectable} from '@angular/core';
import {FormGroup} from '@angular/forms';
import {BehaviorSubject, map, Observable} from 'rxjs';
import {FormConfigModel} from './model/form-config.model';
import {PageConfigModel} from '../../page/data-access/model/page-config.model';
import {FormFactoryService} from './form-factory.service';
import {FormValidationService} from './form-validation.service';

@Injectable()
export class FormWizardState {

  private formFactory = inject(FormFactoryService);
  private formValidationService = inject(FormValidationService);
  private forms: FormGroup[] = [];
  private pageConfigs: PageConfigModel[] = [];
  private formConfigs: FormConfigModel[] = [];
  public selectedPhoto: File | null = null;
  private currentIndexSub = new BehaviorSubject<number>(0);

  public readonly currentIndex$ = this.currentIndexSub.asObservable();

  public readonly currentForm$: Observable<FormGroup> = this.currentIndex$.pipe(
    map(index => this.forms[index])
  );

  public readonly currentPageConfig$: Observable<PageConfigModel> = this.currentIndex$.pipe(
    map(index => this.pageConfigs[index])
  );

  public readonly currentFormConfig$: Observable<FormConfigModel> = this.currentIndex$.pipe(
    map(index => this.formConfigs[index])
  );

  public readonly isLastStep$: Observable<boolean> = this.currentIndex$.pipe(
    map(index => index === this.forms.length - 1)
  );

  /**
   * Inicializa o estado do wizard com as configurações de página e formulário.
   */
  initialize(pageSteps: PageConfigModel[], formSteps: FormConfigModel[], initialData?: any): void {
    this.pageConfigs = pageSteps;
    this.formConfigs = formSteps;
    this.forms = this.formConfigs.map(step => {
      const form = this.formFactory.createForm(step.fields);
      if (initialData) {
        form.patchValue(initialData, {emitEvent: false});
      }
      return form;
    });
    this.currentIndexSub.next(0); // Reseta para o primeiro passo
  }

  /**
   * Valida o passo atual e avança para o próximo, se válido.
   */
  goToNext(): void {
    const currentForm = this.forms[this.currentIndexSub.value];
    if (currentForm.invalid) {
      this.formValidationService.validateAllFormFields(currentForm);
      return;
    }
    if (this.currentIndexSub.value < this.forms.length - 1) {
      this.currentIndexSub.next(this.currentIndexSub.value + 1);
    }
  }

  /**
   * Volta para o passo anterior.
   */
  goToPrevious(): void {
    if (this.currentIndexSub.value > 0) {
      this.currentIndexSub.next(this.currentIndexSub.value - 1);
    }
  }

  /**
   * Verifica se todos os passos do formulário são válidos.
   */
  isEntireFormValid(): boolean {
    return this.forms.every(f => f.valid);
  }

  /**
   * Retorna um objeto único com os valores de todos os formulários combinados.
   */
  getCombinedData(): any {
    return this.forms.reduce((acc, form) => {
      return {...acc, ...form.getRawValue()};
    }, {});
  }

  /**
   * Marca todos os formulários como 'pristine' após salvar com sucesso.
   */
  markAllAsPristine(): void {
    this.forms.forEach(f => f.markAsPristine());
  }
}
