import { Component, inject } from '@angular/core';
import { FormGroup, NonNullableFormBuilder, Validators } from '@angular/forms';
import { Title } from '@angular/platform-browser';
import { ActivatedRoute, Router } from '@angular/router';
import { PlaceService } from '../../data-access/place.service';
import { HttpErrorResponse } from '@angular/common/http';
import { PlaceResponse } from '../../data-access/place-response';

@Component({
  selector: 'place-profile',
  standalone: true,
  imports: [],
  templateUrl: './place-profile.component.html',
  styleUrl: './place-profile.component.css'
})
export class PlaceProfileComponent {
  aliasName: string | null = null;
  place!: PlaceResponse;
  form!: FormGroup;
  private placeServce = inject(PlaceService);

  constructor(private route: ActivatedRoute, private formBuilder: NonNullableFormBuilder, private router: Router, private titleService: Title) {
    this.form = this.formBuilder.group({
      id: ['', Validators.required],
      name: ['', Validators.required],
      aliasName: ['', Validators.required],
    })
  }

  ngOnInit(): void {
    this.route.params.subscribe(params => {
      const aliasName = params['aliasName'];

      this.placeServce.findByAliasName(aliasName).subscribe({
        next: data => {
          this.place = data;
          this.titleService.setTitle(`${this.place.name} (&${aliasName}) / Wheres`);
          this.form.patchValue({
            id: data.id,
            name: data.name,
            aliasName: data.aliasName,
          });
        },
        error: error => {
          if (error instanceof HttpErrorResponse && error.status === 404) {
            this.router.navigate(['/page-not-found']);
          } else {
            this.router.navigate(['/page-not-found']);
          }
        }
      });
    });
  }
}