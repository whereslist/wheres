import {Component, Input, OnInit} from '@angular/core';
import {DynamicFormComponent} from "../form/dynamic-form/dynamic-form.component";
import {FormConfig} from "../../data-access/model/form-config";
import {GoBackButtonComponent} from "../go-back-button/go-back-button.component";
import {PageConfig} from "../../data-access/model/page-config";
import {AccordionFormComponent} from "../accordion-form/accordion-form.component";

@Component({
  selector: 'update-form',
  standalone: true,
  imports: [
    DynamicFormComponent,
    GoBackButtonComponent,
    AccordionFormComponent,
  ],
  templateUrl: './update-form.component.html',
  styleUrl: './update-form.component.css'
})
export class UpdateFormComponent implements OnInit {

  @Input() pageConfig!: PageConfig;
  @Input() formConfig!: FormConfig;

  public initialData?: any;

  ngOnInit(): void {
    if(this.formConfig?.fetchData) {
      if (typeof this.formConfig?.fetchData === 'function') {
        this.formConfig?.fetchData().subscribe((data: any) => this.initialData = data);
      } else {
        this.initialData = this.formConfig?.fetchData;
      }
    }
  }

}
