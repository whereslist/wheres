import { Component, inject, Input, OnInit } from '@angular/core';
import { FormArray, FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatAutocompleteModule } from '@angular/material/autocomplete';
import { MatChipsModule } from '@angular/material/chips';
import { MatSnackBar } from '@angular/material/snack-bar';
import { Observable } from 'rxjs';
import { SearchService } from '../../../search/data-access/search.service';
import { ScheduleItemResponse } from '../../data-access/model/event-profile-response';
import { TranslateModule, TranslateService } from '@ngx-translate/core';

@Component({
  selector: 'app-edit-schedule-section',
  imports: [
    ReactiveFormsModule,
    MatIconModule,
    MatButtonModule,
    MatFormFieldModule,
    MatInputModule,
    MatAutocompleteModule,
    MatChipsModule,
    TranslateModule
  ],
  templateUrl: './edit-schedule-section.component.html',
  styleUrl: './edit-schedule-section.component.css'
})
export class EditScheduleSectionComponent implements OnInit {
  @Input() initialSchedule: ScheduleItemResponse[] = [];
  @Input() saveSchedule!: (items: any[]) => Observable<any>;
  @Input() eventStartDate: string | null = null;

  private fb = inject(FormBuilder);
  private searchService = inject(SearchService);
  private snackBar = inject(MatSnackBar);
  private translate = inject(TranslateService);

  scheduleArray!: FormArray;
  personSuggestions: Array<Array<any>> = [];
  selectedParticipants: Array<Array<{ aliasName: string | null; name: string; photoUrl?: string }>> = [];
  focusedScheduleIndex: number | null = null;
  expandedDescriptions = new Set<number>();
  isSaving = false;
  isDirty = false;
  private blurTimer: any = null;

  ngOnInit(): void {
    this.initializeForm();
  }

  private splitDateTime(isoStr: string | null | undefined): { date: string; time: string } {
    if (!isoStr) return { date: '', time: '' };
    const trimmed = isoStr.substring(0, 16);
    const [date, time] = trimmed.split('T');
    return { date: date || '', time: time || '' };
  }

  private initializeForm(): void {
    this.scheduleArray = this.fb.array(
      this.initialSchedule.map(it => {
        const start = this.splitDateTime(it.startDateTime);
        const end = this.splitDateTime(it.endDateTime);
        return this.fb.group({
          name: [it.name || '', Validators.required],
          description: [it.description || ''],
          date: [start.date],
          startTime: [start.time],
          endTime: [end.time],
          orderIndex: [it.orderIndex ?? null]
        });
      })
    );

    this.expandedDescriptions.clear();
    this.selectedParticipants = [];
    this.personSuggestions = [];
    for (let i = 0; i < this.initialSchedule.length; i++) {
      this.personSuggestions[i] = [];
      this.selectedParticipants[i] = (this.initialSchedule[i].participants || []).map(p => ({
        aliasName: p.aliasName || null,
        name: p.name,
        photoUrl: p.photoUrl || undefined
      }));
    }
  }

  toggleDescription(index: number): void {
    if (this.expandedDescriptions.has(index)) {
      this.expandedDescriptions.delete(index);
    } else {
      this.expandedDescriptions.add(index);
    }
  }

  hasDescription(index: number): boolean {
    const ctrl = this.scheduleArray.at(index);
    return !!ctrl?.get('description')?.value;
  }

  isDescriptionExpanded(index: number): boolean {
    return this.expandedDescriptions.has(index) || this.hasDescription(index);
  }

  addScheduleItem(): void {
    let defaultDate = '';
    if (this.scheduleArray.length > 0) {
      defaultDate = this.scheduleArray.at(this.scheduleArray.length - 1).get('date')?.value || '';
    }
    if (!defaultDate && this.eventStartDate) {
      defaultDate = this.eventStartDate.substring(0, 10);
    }
    const control = this.fb.group({
      name: ['', Validators.required],
      description: [''],
      date: [defaultDate],
      startTime: [''],
      endTime: [''],
      orderIndex: [this.scheduleArray.length]
    });
    this.scheduleArray.push(control);
    this.personSuggestions.push([]);
    this.selectedParticipants.push([]);
    this.isDirty = true;
  }

  removeScheduleItem(index: number): void {
    this.scheduleArray.removeAt(index);
    this.personSuggestions.splice(index, 1);
    this.selectedParticipants.splice(index, 1);
    this.expandedDescriptions.delete(index);
    this.isDirty = true;
  }

  moveUp(index: number): void {
    if (index <= 0) return;
    const arr = this.scheduleArray.controls.map(c => c.value);
    const tmp = arr[index - 1];
    arr[index - 1] = arr[index];
    arr[index] = tmp;
    const newFa = this.fb.array(arr.map(it => this.fb.group(it)));
    this.scheduleArray.clear();
    newFa.controls.forEach(c => this.scheduleArray.push(c));

    const tmpP = this.selectedParticipants[index - 1];
    this.selectedParticipants[index - 1] = this.selectedParticipants[index];
    this.selectedParticipants[index] = tmpP;
    this.isDirty = true;
  }

  moveDown(index: number): void {
    if (index >= this.scheduleArray.length - 1) return;
    this.moveUp(index + 1);
  }

  onPersonInput(index: number, value: string): void {
    if (!value || value.trim().length < 2) {
      this.personSuggestions[index] = [];
      return;
    }
    this.searchService.searchPersons(value, 0).subscribe({
      next: res => {
        const items = (res.results || []).map((r: any) => ({
          aliasName: r.aliasName,
          name: r.name || r.displayName || r.aliasName,
          photoUrl: r.profilePhoto || r.photoUrl || r.avatar
        }));
        this.personSuggestions[index] = items;
      },
      error: () => this.personSuggestions[index] = []
    });
  }

  addParticipant(scheduleIndex: number, person: any): void {
    if (this.blurTimer) {
      clearTimeout(this.blurTimer);
      this.blurTimer = null;
    }
    if (!this.selectedParticipants[scheduleIndex]) {
      this.selectedParticipants[scheduleIndex] = [];
    }
    const exists = this.selectedParticipants[scheduleIndex].some(p =>
      (p.aliasName && p.aliasName === person.aliasName) ||
      (!p.aliasName && !person.aliasName && p.name === person.name)
    );
    if (!exists) {
      this.selectedParticipants[scheduleIndex].push({
        aliasName: person.aliasName || null,
        name: person.name,
        photoUrl: person.photoUrl
      });
      this.isDirty = true;
    }
    this.personSuggestions[scheduleIndex] = [];
  }

  removeParticipant(scheduleIndex: number, participantIndex: number): void {
    this.selectedParticipants[scheduleIndex].splice(participantIndex, 1);
    this.isDirty = true;
  }

  onPersonBlur(index: number, inputEl: HTMLInputElement): void {
    const typedValue = inputEl.value;
    this.blurTimer = setTimeout(() => {
      this.blurTimer = null;
      if (typedValue && typedValue.trim()) {
        this.addParticipant(index, { aliasName: null, name: typedValue.trim() });
      }
      inputEl.value = '';
    }, 200);
  }

  save(): void {
    for (let i = 0; i < this.scheduleArray.length; i++) {
      const ctrl = this.scheduleArray.at(i);
      if (ctrl.get('name')?.invalid) {
        ctrl.get('name')?.markAsTouched();
        this.snackBar.open(
          this.translate.instant('editEvent.scheduleItemNameRequired'),
          this.translate.instant('form.close'),
          { duration: 3000 }
        );
        return;
      }
    }

    this.isSaving = true;
    const items = this.scheduleArray.controls.map((c, idx) => {
      const date = c.get('date')!.value;
      const startTime = c.get('startTime')!.value;
      const endTime = c.get('endTime')!.value;
      return {
      name: c.get('name')!.value,
      description: c.get('description')!.value || null,
      startDateTime: date && startTime ? `${date}T${startTime}` : null,
      endDateTime: date && endTime ? `${date}T${endTime}` : null,
      orderIndex: idx,
      participants: (this.selectedParticipants[idx] || []).map(p => ({
        personAliasName: p.aliasName || null,
        personName: p.name || null
      }))
      };
    });

    this.saveSchedule(items).subscribe({
      next: () => {
        this.isSaving = false;
        this.isDirty = false;
        this.snackBar.open(
          this.translate.instant('form.savedSuccess'),
          'Ok',
          { duration: 3000 }
        );
      },
      error: () => {
        this.isSaving = false;
        this.snackBar.open(
          this.translate.instant('form.saveError'),
          this.translate.instant('form.close'),
          { duration: 3000 }
        );
      }
    });
  }
}
