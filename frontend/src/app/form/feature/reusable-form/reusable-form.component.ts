import { ControlMoneyComponent } from '../../ui/control-money/control-money.component';
import { FormGroup } from "@angular/forms";
import { Component, EventEmitter, Input, OnChanges, Output, SimpleChanges } from "@angular/core";
import { FormFieldModel } from "../../data-access/model/form-field.model";
import { ControlAutocompleteComponent } from "../../ui/control-autocomplete/control-autocomplete.component";
import { ControlCheckboxComponent } from "../../ui/control-checkbox/control-checkbox.component";
import { ControlPasswordComponent } from "../../ui/control-password/control-password.component";
import { ControlPhotoComponent } from "../../ui/control-photo/control-photo.component";
import { ControlRadioGroupComponent } from "../../ui/control-radio-group/control-radio-group.component";
import { ControlSelectComponent } from "../../ui/control-select/control-select.component";
import { ControlTextInputComponent } from "../../ui/control-text-input/control-text-input.component";
import { ControlMapPickerComponent } from "../../ui/control-map-picker/control-map-picker.component";
import { ControlStarRatingComponent } from "../../ui/control-star-rating/control-star-rating.component";
import { ControlTextAreaComponent } from "../../ui/control-text-area/control-text-area.component";
import { ControlSliderComponent } from "../../ui/control-slider/control-slider.component";

import { ControlToggleGroupComponent } from "../../ui/control-toggle-group/control-toggle-group.component";
import { ControlChipListComponent } from "../../ui/control-chip-list/control-chip-list.component";

@Component({
  selector: 'app-reusable-form',
  imports: [
    ControlAutocompleteComponent,
    ControlCheckboxComponent,
    ControlPasswordComponent,
    ControlPhotoComponent,
    ControlRadioGroupComponent,
    ControlSelectComponent,
    ControlTextInputComponent,
    ControlMapPickerComponent,
    ControlStarRatingComponent,
    ControlTextAreaComponent,
    ControlSliderComponent,
    ControlMoneyComponent,
    ControlToggleGroupComponent,
    ControlChipListComponent,
  ],
  templateUrl: './reusable-form.component.html',
  styleUrls: ['./reusable-form.component.css']
})
export class ReusableFormComponent implements OnChanges {

  @Input() form!: FormGroup;
  @Input() fields!: FormFieldModel | FormFieldModel[];

  @Output() photoSelected = new EventEmitter<File | null>();

  public fieldRows: FormFieldModel[][] = [];

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['fields']) {
      this.groupFieldsIntoRows(Array.isArray(this.fields) ? this.fields : [this.fields]);
    }
  }

  private groupFieldsIntoRows(fields: FormFieldModel[]): void {
    if (!fields) {
      this.fieldRows = [];
      return;
    }

    const groups = new Map<string, FormFieldModel[]>();

    fields.forEach(field => {
      const rowKey = field.row || field.name;

      if (!groups.has(rowKey)) {
        groups.set(rowKey, []);
      }
      groups.get(rowKey)!.push(field);
    });

    this.fieldRows = Array.from(groups.values());
  }

  public onPhotoSelected(file: File | null): void {
    this.photoSelected.emit(file);
  }

  public isFieldHidden(field: FormFieldModel): boolean {
    if (field.hide) return true;
    if (field.hideWhen) {
      return this.form?.get(field.hideWhen.field)?.value === field.hideWhen.value;
    }
    if (field.showWhen) {
      return this.form?.get(field.showWhen.field)?.value !== field.showWhen.value;
    }
    return false;
  }

}
