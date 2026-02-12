import {Component, inject, Input, OnDestroy, OnInit, Type} from "@angular/core";
import {PageConfigModel} from "../../data-access/model/page-config.model";
import {FormConfigModel} from "../../../form/data-access/model/form-config.model";
import {Observable, Subject, takeUntil} from "rxjs";
import {FormValidationService} from "../../../form/data-access/form-validation.service";
import {MatSnackBar} from "@angular/material/snack-bar";
import {ReusableFormComponent} from "../../../form/feature/reusable-form/reusable-form.component";
import {MatButton, MatIconButton} from "@angular/material/button";
import {
  MatCard,
  MatCardActions,
  MatCardContent,
  MatCardFooter,
  MatCardHeader,
  MatCardSubtitle,
  MatCardTitle
} from "@angular/material/card";
import {ReactiveFormsModule} from "@angular/forms";
import {AsyncPipe, NgComponentOutlet} from "@angular/common";
import {MatIcon} from "@angular/material/icon";
import {FormWizardState} from "../../../form/data-access/form-wizard-state.service";
import {TranslateModule, TranslateService} from "@ngx-translate/core";

@Component({
  selector: 'app-card-page-template',
  imports: [
    ReusableFormComponent, ReactiveFormsModule, MatIcon, MatButton, MatCard,
    MatCardContent, MatCardFooter, MatCardHeader, MatCardSubtitle,
    MatCardTitle, MatCardActions, NgComponentOutlet, MatIconButton,
    AsyncPipe, TranslateModule
  ],
  templateUrl: './card-page-template.component.html',
  styleUrl: './card-page-template.component.css',
  providers: [FormWizardState]
})
export class CardPageTemplateComponent implements OnInit, OnDestroy {

  @Input() pageConfig!: PageConfigModel;
  @Input() formConfig!: FormConfigModel;
  @Input() pageSteps: PageConfigModel[] = [];
  @Input() formSteps: FormConfigModel[] = [];
  @Input() initialData?: any;
  @Input() saveData!: (data: any) => Observable<any>;
  @Input() onSuccess?: () => void;

  public wizardState = inject(FormWizardState);
  private _snackBar = inject(MatSnackBar);
  private formValidationService = inject(FormValidationService);
  private translate = inject(TranslateService);

  public isLastStep = false;
  private destroy$ = new Subject<void>();

  ngOnInit(): void {
    const pageSteps = this.pageSteps?.length ? this.pageSteps : [this.pageConfig];
    const formSteps = this.formSteps?.length ? this.formSteps : [this.formConfig];
    this.wizardState.initialize(pageSteps, formSteps, this.initialData);

    this.wizardState.isLastStep$.pipe(
      takeUntil(this.destroy$)
    ).subscribe(value => {
      this.isLastStep = value;
    });
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  onFormSubmit(): void {
    if (this.isLastStep) {
      this.handleFinalSubmit();
    } else {
      this.wizardState.goToNext();
    }
  }

  get titleComponent(): Type<any> | null {
    const currentIndex = this.wizardState['currentIndexSub'].value;
    let title: string | Type<any> | null = null;

    if (this.pageSteps?.length > 0) {
      title = this.pageSteps[currentIndex]?.title;
    } else {
      title = this.pageConfig?.title;
    }

    return typeof title === 'function' ? title : null;
  }

  private handleFinalSubmit(): void {
    if (!this.wizardState.isEntireFormValid()) {
      this.wizardState['forms'].forEach(form => this.formValidationService.validateAllFormFields(form));
      return;
    }

    const combinedData = this.wizardState.getCombinedData();

    this.saveData(combinedData).subscribe({
      next: () => {
        if (this.onSuccess) {
          this.onSuccess();
        } else {
          this._snackBar.open(this.translate.instant('form.savedSuccess'), 'Ok');
        }
        this.wizardState.markAllAsPristine();
      },
      error: (err) => {
        this._snackBar.open(this.translate.instant('form.saveError'), 'Ok');
        console.error(err);
      }
    });
  }
}
