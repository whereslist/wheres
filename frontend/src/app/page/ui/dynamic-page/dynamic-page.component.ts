import {Component, Input, OnChanges, SimpleChanges, Type} from '@angular/core';
import {FormConfigModel} from "../../../form/data-access/model/form-config.model";
import {PageConfigModel} from "../../data-access/model/page-config.model";
import {DetailsPageTemplateComponent} from "../details-page-template/details-page-template.component";
import {Observable} from "rxjs";
import {CardPageTemplateComponent} from "../card-page-template/card-page-template.component";
import {StepperPageTemplateComponent} from "../stepper-page-template/stepper-page-template.component";
import {NgComponentOutlet} from "@angular/common";

const PAGE_REGISTRY = new Map<string, any>(
  [
    ['details', DetailsPageTemplateComponent],
    ['card', CardPageTemplateComponent],
    ['stepper', StepperPageTemplateComponent]
  ]
);

export function getRegisteredPage(type: string) {
  return PAGE_REGISTRY.get(type) || null;
}

@Component({
  selector: 'app-dynamic-page',
  imports: [
    NgComponentOutlet
  ],
  templateUrl: './dynamic-page.component.html',
  styleUrl: './dynamic-page.component.css'
})
export class DynamicPageComponent implements OnChanges {

  @Input() pageConfig!: PageConfigModel;
  @Input() formConfig!: FormConfigModel;
  @Input() initialData?: any;
  @Input() pageSteps?: PageConfigModel[];
  @Input() formSteps?: FormConfigModel[];
  @Input() saveData!: (data: any) => Observable<any>;
  @Input() onSuccess?: () => void;

  public componentToLoad: Type<any> | null = null;
  public componentInputs: Record<string, unknown> = {};

  ngOnChanges(changes: SimpleChanges): void {
    this.updateDynamicComponent();
  }

  private updateDynamicComponent(): void {
    const type = this.pageConfig?.type || this.pageSteps?.[0]?.type || '';
    this.componentToLoad = getRegisteredPage(type);

    this.componentInputs = {
      pageConfig: this.pageConfig,
      formConfig: this.formConfig,
      initialData: this.initialData,
      pageSteps: this.pageSteps,
      formSteps: this.formSteps,
      saveData: this.saveData,
      onSuccess: this.onSuccess,
    };
  }

}
