import { Component, OnInit, signal } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { PersonService } from '../../data-access/person.service';
import { PersonResponse } from '../../data-access/person-response';
import { FormGroup, NonNullableFormBuilder, Validators } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { Title } from '@angular/platform-browser';
import { MatGridListModule } from '@angular/material/grid-list';
import { MatCardModule } from '@angular/material/card';
import { MatDividerModule } from '@angular/material/divider';
import { MatTabsModule } from '@angular/material/tabs';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { CommonModule, Location } from '@angular/common';
import { MatAccordion, MatExpansionModule } from '@angular/material/expansion';


@Component({
  selector: 'person-profile',
  standalone: true,
  imports: [CommonModule, MatGridListModule, MatCardModule, MatTabsModule, MatAccordion, MatExpansionModule, MatDividerModule, MatIconModule, MatButtonModule],
  templateUrl: './person-profile.component.html',
  styleUrl: './person-profile.component.css'
})
export class PersonProfileComponent implements OnInit {
  aliasName: string | null = null;
  person!: PersonResponse;
  formPerson!: FormGroup;
  readonly panelOpenState = signal(false);
  expandedPanel: string | null = null;
  activeButton: string | null = null;

  togglePanel(panel: string): void {
    if (this.activeButton === panel) {
      this.activeButton = null;
    } else {
      this.activeButton = panel;
    }
    this.expandedPanel = this.expandedPanel === panel ? null : panel;
  }

  constructor(
    private route: ActivatedRoute,
    private formBuilder: NonNullableFormBuilder,
    private router: Router,
    private personService: PersonService,
    private titleService: Title,
    private location: Location) {
    this.formPerson = this.formBuilder.group({
      id: ['', Validators.required],
      name: ['', Validators.required],
      aliasName: ['', Validators.required],
      description: ['']
    })
  }

  ngOnInit(): void {
    this.route.url.subscribe(urlSegments => {
      const path = urlSegments.map(segment => segment.path).join('/');
      if (path === 'profile') {
        this.loadCurrentPerson();
      } else {
        this.route.params.subscribe(params => {
          const aliasName = params['aliasName'];
          if (aliasName) {
            this.loadPersonByAliasName(aliasName);
          }
        });
      }
    });
  }

  private loadCurrentPerson(): void {
    this.personService.getCurrentPerson().subscribe({
      next: data => {
        this.person = data;
        this.aliasName = data.aliasName;
        this.titleService.setTitle(`${this.person.name} (&${this.aliasName}) / Wheres`);
        this.formPerson.patchValue({
          id: data.id,
          name: data.name,
          aliasName: data.aliasName,
          description: data.description
        });
        this.location.replaceState(`/${this.aliasName}`);
      },
      error: error => this.handleError(error)
    });
  }

  private loadPersonByAliasName(aliasName: string): void {
    this.personService.findByAliasName(aliasName).subscribe({
      next: data => this.handlePersonData(data, aliasName),
      error: error => this.handleError(error)
    });
  }

  private handlePersonData(data: PersonResponse, aliasName: string): void {
    this.person = data;
    this.titleService.setTitle(`${this.person.name} (&${aliasName}) / Wheres`);
    this.formPerson.patchValue({
      id: data.id,
      name: data.name,
      aliasName: data.aliasName,
      description: data.description
    });
  }

  private handleError(error: any): void {
    if (error instanceof HttpErrorResponse && error.status === 404) {
      this.router.navigate(['/page-not-found']);
    } else {
      this.router.navigate(['/page-not-found']);
    }
  }
}