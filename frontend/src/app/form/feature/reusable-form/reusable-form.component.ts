import {FormGroup} from "@angular/forms";
import {Component, EventEmitter, Input, Output} from "@angular/core";
import {FormField} from "../../data-access/model/form-field";
import {ControlAutocompleteComponent} from "../../ui/control-autocomplete/control-autocomplete.component";
import {FormCheckboxComponent} from "../../ui/control-checkbox/form-checkbox.component";
import {ControlPasswordComponent} from "../../ui/control-password/control-password.component";
import {FormPhotoComponent} from "../../ui/control-photo/form-photo.component";
import {FormRadioGroupComponent} from "../../ui/control-radio-group/form-radio-group.component";
import {FormSelectComponent} from "../../ui/control-select/form-select.component";
import {ControlTextInputComponent} from "../../ui/control-text-input/control-text-input.component";

@Component({
    selector: 'app-reusable-form',
    imports: [
        ControlAutocompleteComponent,
        FormCheckboxComponent,
        ControlPasswordComponent,
        FormPhotoComponent,
        FormRadioGroupComponent,
        FormSelectComponent,
        ControlTextInputComponent
    ],
    templateUrl: './reusable-form.component.html',
    styleUrls: ['./reusable-form.component.css']
})
export class ReusableFormComponent {

  @Input() form!: FormGroup;
  @Input() fields!: FormField | FormField[];

  @Output() photoSelected = new EventEmitter<File | null>();

  protected readonly Array = Array;

  public onPhotoSelected(file: File | null): void {
    this.photoSelected.emit(file);
  }

}
