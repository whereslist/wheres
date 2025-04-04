import {Component, Input} from '@angular/core';
import {FormConfig} from "../../data-access/model/form-config";
import {CreateUpdateFormComponent} from "../create-update-form/create-update-form.component";
import {AccordionPageComponent} from "../page/accordion-page/accordion-page.component";

@Component({
  selector: 'dynamic-form',
  standalone: true,
  imports: [
    CreateUpdateFormComponent,
    AccordionPageComponent
  ],
  templateUrl: './dynamic-form.component.html',
  styleUrl: './dynamic-form.component.css'
})
export class DynamicFormComponent {
  @Input() formType!: string;
  @Input() formConfig!: FormConfig;
  @Input() initialData!: any;

}

