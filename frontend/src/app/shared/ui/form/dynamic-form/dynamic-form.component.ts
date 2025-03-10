import {
  ChangeDetectorRef,
  Component,
  EventEmitter,
  inject,
  Input,
  OnChanges,
  OnInit,
  Output,
  SimpleChanges
} from '@angular/core';
import {FormGroup, ReactiveFormsModule} from "@angular/forms";
import {FormField} from "../../../data-access/model/form-field";
import {FormFieldComponent} from "../form-field/form-field.component";
import {MatButton} from "@angular/material/button";
import {FormValidationService} from "../../../data-access/form-validation.service";
import {FormFactoryService} from "../../../data-access/form-factory.service";

@Component({
  selector: 'dynamic-form',
  standalone: true,
  imports: [
    ReactiveFormsModule,
    FormFieldComponent,
    MatButton
  ],
  templateUrl: './dynamic-form.component.html',
  styleUrl: './dynamic-form.component.css'
})
export class DynamicFormComponent implements OnInit, OnChanges {

  @Input() fields: FormField[] = [];
  @Input() initialData!: any;
  @Output() formSubmit = new EventEmitter<any>();

  private formValidationService: FormValidationService = inject(FormValidationService);
  private formFactoryService: FormFactoryService = inject(FormFactoryService);

  public form!: FormGroup;

  constructor(private cdr: ChangeDetectorRef) {
  }

  ngOnInit(): void {
    this.initForm();
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['initialData'] && changes['initialData'].currentValue) {
      setTimeout(() => {
        this.form.patchValue(this.initialData, {emitEvent: false});
        this.cdr.detectChanges();
      });
    }
  }

  private initForm(): void {
    this.form = this.formFactoryService.createForm(this.fields);
  }

  onSubmit(): void {
    if (this.form.valid) {
      this.formSubmit.emit(this.form);
    } else {
      this.formValidationService.validateAllFormFields(this.form);
    }
  }

}
