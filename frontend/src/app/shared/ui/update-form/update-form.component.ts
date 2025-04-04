import {Component, Input, OnInit} from '@angular/core';
import {CreateUpdateFormComponent} from "../create-update-form/create-update-form.component";
import {FormConfig} from "../../data-access/model/form-config";
import {GoBackButtonComponent} from "../button/go-back-button/go-back-button.component";
import {PageConfig} from "../../data-access/model/page-config";
import {AccordionPageComponent} from "../page/accordion-page/accordion-page.component";
import {DynamicPageComponent} from "../dynamic-page/dynamic-page.component";

@Component({
  selector: 'update-form',
  standalone: true,
  imports: [
    CreateUpdateFormComponent,
    GoBackButtonComponent,
    AccordionPageComponent,
    DynamicPageComponent,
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
