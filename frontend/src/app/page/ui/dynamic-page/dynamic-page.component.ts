import {AfterViewInit, Component, Input, ViewChild, ViewContainerRef} from '@angular/core';
import {FormConfig} from "../../../form/data-access/model/form-config";
import {PageConfig} from "../../data-access/model/page-config";
import {DetailsPageTemplateComponent} from "../details-page-template/details-page-template.component";
import {
  AccordionDetailsPageTemplateComponent
} from "../accordion-details-page-template/accordion-details-page-template.component";
import {Observable} from "rxjs";
import {CardPageTemplateComponent} from "../card-page-template/card-page-template.component";

interface DynamicPageComponentInstance {
  formConfig: FormConfig;
  pageConfig: PageConfig;
  pageSteps?: PageConfig[];
  formSteps?: FormConfig[];
  initialData?: any;
  saveData?: (data: any) => Observable<any>;
  onSuccess?: () => void;
}

const PAGE_REGISTRY = new Map<string, any>(
  [
    ['details', DetailsPageTemplateComponent],
    ['accordion', AccordionDetailsPageTemplateComponent],
    ['card', CardPageTemplateComponent]
  ]
);

export function getRegisteredPage(type: string) {
  return PAGE_REGISTRY.get(type) || null;
}

@Component({
    selector: 'dynamic-page',
    imports: [],
    templateUrl: './dynamic-page.component.html',
    styleUrl: './dynamic-page.component.css'
})
export class DynamicPageComponent implements AfterViewInit {

  @Input() pageConfig!: PageConfig;
  @Input() formConfig!: FormConfig;
  @Input() initialData?: any;
  @Input() pageSteps?: PageConfig[];
  @Input() formSteps?: FormConfig[];
  @Input() saveData!: (data: any) => Observable<any>;
  @Input() onSuccess?: () => void;

  @ViewChild('pageContainer', {read: ViewContainerRef, static: true})
  pageContainer!: ViewContainerRef;

  ngAfterViewInit() {
    this.pageContainer.clear();

    const component = getRegisteredPage(this.pageConfig?.type || this.pageSteps?.[0]?.type || '');
    if (component) {
      const componentRef = this.pageContainer.createComponent(component);
      const instance = componentRef.instance as DynamicPageComponentInstance;

      instance.pageConfig = this.pageConfig;
      instance.formConfig = this.formConfig;
      instance.pageSteps = this.pageSteps;
      instance.formSteps = this.formSteps;
      instance.initialData = this.initialData;
      instance.saveData = this.saveData;
      instance.onSuccess = this.onSuccess;
    }
  }

}
