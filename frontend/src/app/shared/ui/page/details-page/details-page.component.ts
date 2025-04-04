import {Component, Input} from '@angular/core';
import {PageConfig} from "../../../data-access/model/page-config";
import {AccordionPageComponent} from "../accordion-page/accordion-page.component";
import {CreateUpdateFormComponent} from "../../create-update-form/create-update-form.component";
import {GoBackButtonComponent} from "../../button/go-back-button/go-back-button.component";
import {FormConfig} from "../../../data-access/model/form-config";
import {DynamicFormComponent} from "../../dynamic-form/dynamic-form.component";

@Component({
  selector: 'details-page',
  standalone: true,
  imports: [
    AccordionPageComponent,
    CreateUpdateFormComponent,
    GoBackButtonComponent,
    DynamicFormComponent
  ],
  templateUrl: './details-page.component.html',
  styleUrl: './details-page.component.css'
})
export class DetailsPageComponent {
  @Input() pageConfig!: PageConfig;
  @Input() formConfig!: FormConfig;
  @Input() initialData?: any;
}
