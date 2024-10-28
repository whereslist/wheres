import {Component, EventEmitter, inject, Input, OnInit, Output} from '@angular/core';
import {FormGroup, FormsModule, NonNullableFormBuilder, ReactiveFormsModule, Validators} from '@angular/forms';
import {NationalityResponse} from '../../../core/data-access/model/nationality-response';
import {NationalityService} from '../../data-access/nationality.service';
import {MatFormFieldAppearance, MatFormFieldModule} from '@angular/material/form-field';
import {MatInputModule} from '@angular/material/input';
import {SharedLanguageService} from "../../../shared/data-access/shared-language.service";
import {debounceTime, distinctUntilChanged} from "rxjs";

@Component({
  selector: 'nationality-form',
  standalone: true,
  imports: [
    ReactiveFormsModule,
    FormsModule,
    MatFormFieldModule,
    MatInputModule
  ],
  templateUrl: './nationality-form.component.html',
  styleUrl: './nationality-form.component.css'
})
export class NationalityFormComponent implements OnInit {

  @Input() nationalityId?: number;
  @Input() appearance: MatFormFieldAppearance = 'outline';
  @Output() nationalityIdSubmit = new EventEmitter<number>();

  nationalities: NationalityResponse[] = [];
  form!: FormGroup;

  private nationalityService = inject(NationalityService);
  private sharedLanguageService = inject(SharedLanguageService);

  constructor(private formBuilder: NonNullableFormBuilder) {
    this.form = this.formBuilder.group({
      nationalityId: ['', Validators.required]
    });

    this.form.get('nationalityId')?.valueChanges.subscribe(value => {
      this.nationalityIdSubmit.emit(value);
    });
  }

  ngOnInit(): void {

    this.loadNationalities();

    this.sharedLanguageService.getLanguageChange().pipe(
      debounceTime(300),
      distinctUntilChanged()
    ).subscribe(() => {
      this.loadNationalities();
    });
  }

  private loadNationalities() {
    this.nationalityService.list().subscribe(data => {
      this.nationalities = data;

      if (this.nationalityId) {
        const initialNationality = this.nationalities.find(nationality => nationality.id === this.nationalityId);
        if (initialNationality) {
          this.form.get('nationalityId')!.setValue(initialNationality.id);
        }
      }
    });
  }
}
