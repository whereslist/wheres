import { Component, EventEmitter, Input, OnChanges, OnInit, Output, SimpleChanges, inject } from '@angular/core';
import { StateResponse } from '../../data-access/state-response';
import { Observable, map, startWith } from 'rxjs';
import { FormGroup, NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { StateService } from '../../data-access/state.service';
import { AsyncPipe } from '@angular/common';
import { MatAutocompleteModule } from '@angular/material/autocomplete';
import { MatInputModule } from '@angular/material/input';
import { MatFormFieldModule } from '@angular/material/form-field';

@Component({
    selector: 'state-form',
    imports: [
        ReactiveFormsModule,
        MatFormFieldModule,
        MatInputModule,
        MatAutocompleteModule,
        AsyncPipe
    ],
    templateUrl: './state-form.component.html',
    styleUrl: './state-form.component.css'
})
export class StateFormComponent implements OnInit, OnChanges {
  @Output() stateIdSubmit= new EventEmitter<number>();
  @Input() countryId!: number;
  stateForm!: FormGroup;
  filteredStates: Observable<StateResponse[]> = new Observable<StateResponse[]>();
  states: StateResponse[] = [];
  private stateService = inject(StateService);

  constructor(private formBuilder: NonNullableFormBuilder) {
  }

  ngOnInit(): void {
    this.stateForm = this.formBuilder.group({
      state: [{ value: '', disabled: true }, Validators.required],
      stateId: []
    });

    this.filteredStates = this.stateForm.controls['state'].valueChanges.pipe(
      startWith(''),
      map(value => this._filter(value.name || ''))
    );
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (!this.stateForm) {
      return;
    }
    if (changes['countryId']) {
      if (this.countryId) {
        this.stateService.listByCountry(this.countryId).subscribe(data => {
          this.states = data;
          this.stateForm.get('state')?.enable();
        });
      } else {
        this.stateForm.get('state')?.disable();
        this.states = [];
      }
    }
  }

  private _filter(value: string): StateResponse[] {

    const filterValue = value.toLowerCase();

    return this.states.filter(state => state['name'].toLowerCase().includes(filterValue));
  }

  displayState(data: StateResponse): string {
    return data && data.name ? data.name : '';
  }

  onStateSubmit(event: any): void {
    const state = event.option.value;
    this.stateForm.get('stateId')!.setValue(state.id);
    this.stateIdSubmit.emit(state.id);
  }

}