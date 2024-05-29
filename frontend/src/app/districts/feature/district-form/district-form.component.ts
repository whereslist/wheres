import { AsyncPipe } from '@angular/common';
import { Component, EventEmitter, OnInit, Output, inject } from '@angular/core';
import { FormGroup, NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatAutocompleteModule } from '@angular/material/autocomplete';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { Observable, map, startWith } from 'rxjs';
import { DistrictResponse } from '../../data-access/district-response';
import { DistrictService } from '../../data-access/district.service';

@Component({
  selector: 'district-form',
  standalone: true,
  imports: [
    ReactiveFormsModule,
    MatFormFieldModule,
    MatInputModule,
    MatAutocompleteModule,
    AsyncPipe
  ],
  templateUrl: './district-form.component.html',
  styleUrl: './district-form.component.css'
})
export class DistrictFormComponent implements OnInit {
  @Output() districtIdSelected = new EventEmitter<number>();
  districtForm!: FormGroup;
  filteredDistricts: Observable<DistrictResponse[]> = new Observable<DistrictResponse[]>();
  districts: DistrictResponse[] = [];
  private districtService = inject(DistrictService);

  constructor(private formBuilder: NonNullableFormBuilder) {
  }

  ngOnInit(): void {
    this.districtService.listByCity(1).subscribe(data => {
      this.districts = data;
    });

    this.districtForm = this.formBuilder.group({
      district: ['', [Validators.required]],
      districtId: []
    })

    this.filteredDistricts = this.districtForm.controls['district'].valueChanges.pipe(
      startWith(''),
      map(value => this._filter(value.name || ''))
    );
  }

  private _filter(value: string): DistrictResponse[] {

    const filterValue = value.toLowerCase();

    return this.districts.filter(district => district['name'].toLowerCase().includes(filterValue));
  }

  displayDistrict(data: DistrictResponse): string {
    return data && data.name ? data.name : '';
  }

  onDistrictSelected(event: any): void {
    const district = event.option.value;
    this.districtForm.get('countryId')!.setValue(district.id);
    this.districtIdSelected.emit(district.id);
  }

}