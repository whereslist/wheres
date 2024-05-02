import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { PersonService } from '../../data-access/person.service';
import { PersonResponse } from '../../data-access/person-response';
import { FormGroup, NonNullableFormBuilder, Validators } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { Title } from '@angular/platform-browser';
import { MatGridListModule } from '@angular/material/grid-list';

@Component({
  selector: 'person-profile',
  standalone: true,
  imports: [MatGridListModule],
  templateUrl: './person-profile.component.html',
  styleUrl: './person-profile.component.css'
})
export class PersonProfileComponent implements OnInit {
  aliasName: string | null = null;
  person!: PersonResponse;
  formPerson!: FormGroup;

  constructor(private route: ActivatedRoute, private formBuilder: NonNullableFormBuilder, private router: Router, private personService: PersonService, private titleService: Title) {
    this.formPerson = this.formBuilder.group({
      id: ['', Validators.required],
      name: ['', Validators.required],
      aliasName: ['', Validators.required],
      description: ['']
    })
  }

  ngOnInit(): void {
    this.route.params.subscribe(params => {
      const aliasName = params['aliasName'];

      this.personService.findByAliasName(aliasName).subscribe({
        next: data => {
          this.person = data;
          this.titleService.setTitle(`${this.person.name} (&${aliasName})`);
          this.formPerson.patchValue({
            name: data.name,
            aliasName: data.aliasName,
            description: data.description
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

