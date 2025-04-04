import {Component, Input} from '@angular/core';
import {MatExpansionModule} from "@angular/material/expansion";
import {FormConfig} from "../../../data-access/model/form-config";
import {CreateUpdateFormComponent} from "../../create-update-form/create-update-form.component";
import {FormField} from "../../../data-access/model/form-field";
import {Observable} from "rxjs";

@Component({
  selector: 'accordion-page',
  standalone: true,
  imports: [
    MatExpansionModule,
    CreateUpdateFormComponent
  ],
  templateUrl: './accordion-page.component.html',
  styleUrl: './accordion-page.component.css'
})
export class AccordionPageComponent {
  @Input() fields!: FormField | FormField[];
  @Input() saveData!: (data: any) => Observable<any>;
  @Input() initialData?: any;
  protected readonly Array = Array;
}
