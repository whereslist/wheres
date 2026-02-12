import {Component, inject, Input, OnInit} from '@angular/core';
import {ReusableFormComponent} from "../../../form/feature/reusable-form/reusable-form.component";
import {ReactiveFormsModule} from "@angular/forms";
import {MatButton} from "@angular/material/button";
import {ButtonComponent} from "../../../shared/ui/button/ui/button/button.component";
import {NavigationService} from "../../../shared/data-access/navigation.service";
import {FormManager} from "../../../form/data-access/form-manager.service";
import {PageConfigModel} from "../../data-access/model/page-config.model";
import {Observable} from "rxjs";
import {FormConfigModel} from "../../../form/data-access/model/form-config.model";
import {TranslateModule} from "@ngx-translate/core";

@Component({
  selector: 'app-details-page-template',
  imports: [
    ReusableFormComponent,
    ReactiveFormsModule,
    MatButton,
    ButtonComponent,
    TranslateModule
  ],
  templateUrl: './details-page-template.component.html',
  styleUrl: './details-page-template.component.css',
  providers: [FormManager]
})
export class DetailsPageTemplateComponent implements OnInit {
  @Input() pageConfig!: PageConfigModel;
  @Input() formConfig!: FormConfigModel;
  @Input() initialData?: any;
  @Input() saveData!: (data: any) => Observable<any>;
  @Input() onSuccess?: () => void;
  @Input() pageSteps?: PageConfigModel[];
  @Input() formSteps?: FormConfigModel[];

  public formManager: FormManager = inject(FormManager);
  private navigationService: NavigationService = inject(NavigationService);

  ngOnInit(): void {
    this.formManager.initialize(this.formConfig.fields, this.initialData);
  }

  submit(): void {
    this.formManager.handleSubmit(this.formConfig, this.saveData, this.onSuccess);
  }

  goBack(): void {
    this.navigationService.back();
  }
}
