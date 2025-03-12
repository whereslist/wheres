import {Component, Input, OnInit} from '@angular/core';
import {Observable} from "rxjs";
import {DynamicFormComponent} from "../form/dynamic-form/dynamic-form.component";
import {FormConfig} from "../../data-access/model/form-config";
import {GoBackButtonComponent} from "../go-back-button/go-back-button.component";
import {PageConfig} from "../../data-access/model/page-config";

@Component({
  selector: 'update-form',
  standalone: true,
  imports: [
    DynamicFormComponent,
    GoBackButtonComponent,
  ],
  templateUrl: './update-form.component.html',
  styleUrl: './update-form.component.css'
})
export class UpdateFormComponent implements OnInit {

  @Input() pageConfig!: PageConfig;
  @Input() formConfig!: FormConfig;
  @Input() fetchData!: (() => Observable<any>) | any;
  @Input() saveData!: (data: any) => Observable<any>;

  public data: any;

  ngOnInit(): void {
    if (typeof this.fetchData === 'function') {
      this.fetchData().subscribe((data: any) => this.data = data);
    } else {
      this.data = this.fetchData;
    }
  }

}
