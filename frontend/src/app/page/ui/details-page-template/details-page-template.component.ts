import {Component} from '@angular/core';
import {GoBackButtonComponent} from "../../../shared/ui/button/go-back-button/go-back-button.component";
import {ReusableFormComponent} from "../../../form/feature/reusable-form/reusable-form.component";
import {ReactiveFormsModule} from "@angular/forms";
import {MatButton} from "@angular/material/button";
import {BaseFormPageComponent} from "../base-form-page/base-form.component";

@Component({
    selector: 'details-page-template',
    imports: [
        GoBackButtonComponent,
        ReusableFormComponent,
        ReactiveFormsModule,
        MatButton
    ],
    templateUrl: './details-page-template.component.html',
    styleUrl: './details-page-template.component.css'
})
export class DetailsPageTemplateComponent extends BaseFormPageComponent {

}
