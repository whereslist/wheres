import {AfterViewInit, Component, Input, ViewChild, ViewContainerRef} from '@angular/core';
import {FormConfig} from "../../data-access/model/form-config";
import {AccordionFormComponent} from "../form-style/accordion-form/accordion-form.component";
import {SimpleFormComponent} from "../form-style/simple-form/simple-form.component";
import {getRegisteredForm} from "../registry/registry-form";
import {FormField} from "../../data-access/model/form-field";
import {Observable} from "rxjs";

interface DynamicFormComponentInstance {
  fields: FormField | FormField[];
  saveData?: (data: any) => Observable<any>;
  initialData?: any;
  onSuccess?: () => void;
  onError?: (error: any) => void;
}

@Component({
  selector: 'dynamic-form',
  standalone: true,
  imports: [
    AccordionFormComponent,
    SimpleFormComponent
  ],
  templateUrl: './dynamic-form.component.html',
  styleUrl: './dynamic-form.component.css'
})
export class DynamicFormComponent implements AfterViewInit {
  @Input() formType!: string;
  @Input() formConfig!: FormConfig;
  @Input() initialData!: any;

  @ViewChild('formContainer', {read: ViewContainerRef, static: true})
  formContainer!: ViewContainerRef;

  ngAfterViewInit() {
    const component = getRegisteredForm(this.formConfig.type);
    if (component) {
      const componentRef = this.formContainer.createComponent(component);
      const instance = componentRef.instance as DynamicFormComponentInstance;
      instance.fields = this.formConfig.fields;
      instance.saveData = this.formConfig.saveData;
      instance.onError = this.formConfig.onError;
      instance.onSuccess = this.formConfig.onSuccess;
      instance.initialData = this.initialData;
    }
  }

}

