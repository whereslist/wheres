import {AfterViewInit, Component, Input, OnInit, ViewChild, ViewContainerRef} from '@angular/core';
import {getRegisteredPage} from "../registry/registry-page";
import {FormConfig} from "../../../form/data-access/model/form-config";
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
export class DynamicPageComponent implements AfterViewInit, OnInit {

  @Input() pageConfig!: PageConfig;
  @Input() formConfig!: FormConfig;

  initialData?: any;

  @ViewChild('pageContainer', {read: ViewContainerRef, static: true})
  pageContainer!: ViewContainerRef;

  ngAfterViewInit() {
    const component = getRegisteredPage(this.pageConfig.type);
    if (component) {
      const componentRef = this.pageContainer.createComponent(component);
      const instance = componentRef.instance as DynamicPageComponentInstance;
      instance.pageConfig = this.pageConfig;
      instance.formConfig = this.formConfig;
      instance.initialData = this.initialData;
    }
  }

  ngOnInit(): void {
    if (this.formConfig?.fetchData) {
      if (typeof this.formConfig?.fetchData === 'function') {
        this.formConfig?.fetchData().subscribe((data: any) => this.initialData = data);
      } else {
        this.initialData = this.formConfig?.fetchData;
      }
    }
  }
}

