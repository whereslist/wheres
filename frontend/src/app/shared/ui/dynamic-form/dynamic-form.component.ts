import {Component, Input} from '@angular/core';
import {FormConfig} from "../../data-access/model/form-config";
import {AccordionPageComponent} from "../page/accordion-page/accordion-page.component";
import {SimplePageComponent} from "../page/simple-page/simple-page.component";

@Component({
  selector: 'dynamic-form',
  standalone: true,
  imports: [
    AccordionPageComponent,
    SimplePageComponent
  ],
  templateUrl: './dynamic-form.component.html',
  styleUrl: './dynamic-form.component.css'
})
export class DynamicFormComponent {
  @Input() formType!: string;
  @Input() formConfig!: FormConfig;
  @Input() initialData!: any;

}

