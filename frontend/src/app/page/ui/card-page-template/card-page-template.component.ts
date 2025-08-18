import {Component, Type} from "@angular/core";
import {ReusableFormComponent} from "../../../form/feature/reusable-form/reusable-form.component";
import {ReactiveFormsModule} from "@angular/forms";
import {MatButton} from "@angular/material/button";
import {BaseFormPageComponent} from "../base-form-page/base-form.component";
import {
  MatCard,
  MatCardActions,
  MatCardContent,
  MatCardFooter,
  MatCardHeader,
  MatCardSubtitle,
  MatCardTitle
} from "@angular/material/card";
import {NgComponentOutlet, NgIf} from "@angular/common";

@Component({
    selector: 'app-card-page-template',
  imports: [
    ReusableFormComponent,
    ReactiveFormsModule,
    MatButton,
    MatCard,
    MatCardContent,
    MatCardFooter,
    MatCardHeader,
    MatCardSubtitle,
    MatCardTitle,
    MatCardActions,
    NgComponentOutlet,
    NgIf
  ],
    templateUrl: './card-page-template.component.html',
    styleUrl: './card-page-template.component.css'
})
export class CardPageTemplateComponent extends BaseFormPageComponent {

  get titleComponent(): Type<any> | null {
    return typeof this.pageConfig.title === 'function' ? this.pageConfig.title : null;
  }

}
