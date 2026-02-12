import {ChangeDetectionStrategy, Component, Inject} from '@angular/core';
import {MatButtonModule} from "@angular/material/button";
import {MAT_DIALOG_DATA, MatDialogModule, MatDialogRef} from "@angular/material/dialog";
import {MatIconModule} from "@angular/material/icon";
import {ModalLayoutComponent} from "../../../layout/ui/modal-layout/modal-layout.component";
import {FormBuilder, FormGroup, ReactiveFormsModule, Validators} from '@angular/forms';
import {MatFormFieldModule} from '@angular/material/form-field';
import {MatInputModule} from '@angular/material/input';
import {MatSelectModule} from '@angular/material/select';
import {TranslateModule, TranslateService} from '@ngx-translate/core';


export interface OpeningHourEntry {
  dayOfWeek: number;
  openingTime: string;
  closingTime: string;
}

@Component({
  selector: 'app-edit-opening-hours-modal',
  imports: [
    MatDialogModule,
    MatButtonModule,
    MatIconModule,
    ModalLayoutComponent,
    ReactiveFormsModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    TranslateModule
],
  templateUrl: './edit-opening-hours-modal.component.html',
  styleUrl: './edit-opening-hours-modal.component.css',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class EditOpeningHoursModalComponent {
  openingHours: OpeningHourEntry[] = [];
  addForm: FormGroup;

  private translate: TranslateService;

  get dayNames() {
    return [
      {value: 1, label: this.translate.instant('openingHours.days.sunday')},
      {value: 2, label: this.translate.instant('openingHours.days.monday')},
      {value: 3, label: this.translate.instant('openingHours.days.tuesday')},
      {value: 4, label: this.translate.instant('openingHours.days.wednesday')},
      {value: 5, label: this.translate.instant('openingHours.days.thursday')},
      {value: 6, label: this.translate.instant('openingHours.days.friday')},
      {value: 7, label: this.translate.instant('openingHours.days.saturday')}
    ];
  }

  constructor(
    @Inject(MAT_DIALOG_DATA) public data: { openingHoursByDay: Record<number, unknown[]> },
    private dialogRef: MatDialogRef<EditOpeningHoursModalComponent>,
    private fb: FormBuilder,
    translate: TranslateService
  ) {
    this.translate = translate;
    // Convert openingHoursByDay map to array
    if (data.openingHoursByDay) {
      for (const [day, hours] of Object.entries(data.openingHoursByDay)) {
        const dayNumber = parseInt(day, 10);
        for (const hour of hours as unknown[]) {
          const h = hour as { openingTime: string; closingTime: string };
          this.openingHours.push({
            dayOfWeek: dayNumber,
            openingTime: h.openingTime || '',
            closingTime: h.closingTime || ''
          });
        }
      }
    }

    this.addForm = this.fb.group({
      dayOfWeek: [1, Validators.required],
      openingTime: ['', Validators.required],
      closingTime: ['', Validators.required]
    });
  }

  getDayName(dayOfWeek: number): string {
    const day = this.dayNames.find(d => d.value === dayOfWeek);
    return day?.label || `Dia ${dayOfWeek}`;
  }

  addHour(): void {
    if (this.addForm.valid) {
      const value = this.addForm.value;
      this.openingHours.push({
        dayOfWeek: value.dayOfWeek,
        openingTime: value.openingTime,
        closingTime: value.closingTime
      });
      this.addForm.reset({dayOfWeek: 1, openingTime: '', closingTime: ''});
    }
  }

  removeHour(index: number): void {
    this.openingHours.splice(index, 1);
  }

  save(): void {
    this.dialogRef.close(this.openingHours);
  }

  cancel(): void {
    this.dialogRef.close(null);
  }
}
