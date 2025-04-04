import {Component, Input} from '@angular/core';
import {CreateUpdateFormComponent} from "../../create-update-form/create-update-form.component";
import {FormField} from "../../../data-access/model/form-field";
import {Observable} from "rxjs";

@Component({
  selector: 'simple-page',
  standalone: true,
  imports: [
    CreateUpdateFormComponent
  ],
  templateUrl: './simple-page.component.html',
  styleUrl: './simple-page.component.css'
})
export class SimplePageComponent {
  @Input() fields!: FormField | FormField[];
  @Input() saveData!: (data: any) => Observable<any>;
  @Input() initialData?: any;
}
