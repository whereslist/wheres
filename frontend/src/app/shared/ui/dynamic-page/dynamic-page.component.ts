import {AfterViewInit, Component, Input, ViewChild, ViewContainerRef} from '@angular/core';
import {getRegisteredPage} from "../registry/registry-page";
import {FormConfig} from "../../data-access/model/form-config";
import {PageConfig} from "../../data-access/model/page-config";

interface DynamicPageComponentInstance {
  formConfig: FormConfig;
  pageConfig: PageConfig;
  initialData?: any;
}

@Component({
  selector: 'dynamic-page',
  standalone: true,
  imports: [],
  templateUrl: './dynamic-page.component.html',
  styleUrl: './dynamic-page.component.css'
})
export class DynamicPageComponent implements AfterViewInit {
  @Input() pageConfig!: PageConfig;
  @Input() formConfig!: FormConfig;
  @Input() initialData?: any;

  @ViewChild('pageContainer', {read: ViewContainerRef, static: true})
  pageContainer!: ViewContainerRef;

  ngAfterViewInit() {
    const component = getRegisteredPage(this.pageConfig.type);
    if (component) {
      const componentRef = this.pageContainer.createComponent(component);
      const instance = componentRef.instance as DynamicPageComponentInstance;
      instance.formConfig = this.formConfig;
      instance.pageConfig = this.pageConfig;
      instance.initialData = this.initialData;
    }
  }
}

