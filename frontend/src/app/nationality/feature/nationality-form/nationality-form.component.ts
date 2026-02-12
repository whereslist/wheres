import {Component, EventEmitter, inject, Input, OnInit, Output} from '@angular/core';
import {FormGroup, FormsModule, NonNullableFormBuilder, ReactiveFormsModule, Validators} from '@angular/forms';
import {NationalityDto} from '../../data-access/model/nationality.dto';
import {NationalityService} from '../../data-access/nationality.service';
import {MatFormFieldAppearance, MatFormFieldModule} from '@angular/material/form-field';
import {MatInputModule} from '@angular/material/input';
import {SharedLanguageService} from "../../../language/data-access/shared-language.service";
import {debounceTime, distinctUntilChanged} from "rxjs";
import {TranslateModule} from "@ngx-translate/core";

@Component({
    selector: 'nationality-form',
    imports: [
        ReactiveFormsModule,
        FormsModule,
        MatFormFieldModule,
        MatInputModule,
        TranslateModule
    ],
    templateUrl: './nationality-form.component.html',
    styleUrl: './nationality-form.component.css'
})
export class NationalityFormComponent implements OnInit {

  @Input() nationalityId?: number;
  @Input() appearance: MatFormFieldAppearance = 'outline';
  @Output() nationalityIdSubmit = new EventEmitter<number>();

  nationalities: NationalityDto[] = [];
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
    });
  }
}
