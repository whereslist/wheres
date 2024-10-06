import {Component, inject, OnInit, signal} from '@angular/core';
import {ActivatedRoute} from '@angular/router';
import {PersonService} from '../../data-access/person.service';
import {PersonResponse} from '../../data-access/person-response';
import {FormGroup, NonNullableFormBuilder, Validators} from '@angular/forms';
import {Title} from '@angular/platform-browser';
import {MatGridListModule} from '@angular/material/grid-list';
import {MatCardModule} from '@angular/material/card';
import {MatDividerModule} from '@angular/material/divider';
import {MatTabsModule} from '@angular/material/tabs';
import {MatIconModule} from '@angular/material/icon';
import {MatButtonModule} from '@angular/material/button';
import {CommonModule, Location} from '@angular/common';
import {MatAccordion, MatExpansionModule} from '@angular/material/expansion';
import {NavigationService} from "../../../shared/data-access/navigation.service";

@Component({
  selector: 'person-profile',
  standalone: true,
  imports: [
    CommonModule,
    MatGridListModule,
    MatCardModule,
    MatTabsModule,
    MatAccordion,
    MatExpansionModule,
    MatDividerModule,
    MatIconModule,
    MatButtonModule
  ],
  templateUrl: './person-profile.component.html',
  styleUrl: './person-profile.component.css'
})
export class PersonProfileComponent implements OnInit {

  private personService = inject(PersonService);
  private titleService = inject(Title);
  private navigationService = inject(NavigationService);
  private locationService = inject(Location);

  readonly panelOpenState = signal(false);

  person!: PersonResponse;
  formPerson!: FormGroup;
  expandedPanel: string | null = null;
  activeButton: string | null = null;

  constructor(
    private route: ActivatedRoute,
    private formBuilder: NonNullableFormBuilder) {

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
        this.titleService.setTitle(`${this.person.name} (&${this.person.aliasName}) / Wheres`);

        this.formPerson.patchValue({
          id: data.id,
          name: data.name,
          aliasName: data.aliasName,
          description: data.description
        });

        this.locationService.replaceState(`/${this.person.aliasName}`);
      },
      error: error => this.handleError(error)
    });
  }

  private loadPersonByAliasName(aliasName: string): void {
    this.personService.findByAliasName(aliasName).subscribe({
      next: data => this.handlePersonData(data),
      error: error => this.handleError(error)
    });
  }

  private handlePersonData(data: PersonResponse): void {

    this.person = data;
    this.titleService.setTitle(`${this.person.name} (&${this.person.aliasName}) / Wheres`);

    this.formPerson.patchValue({
      id: data.id,
      name: data.name,
      aliasName: data.aliasName,
      description: data.description
    });
  }

  private handleError(error: any): void {
    this.navigationService.navigate('/page-not-found');
  }

  toGoBack(): void {
    return this.navigationService.back();
  }

  togglePanel(panel: string): void {
    if (this.activeButton === panel) {
      this.activeButton = null;
    } else {
      this.activeButton = panel;
    }
    this.expandedPanel = this.expandedPanel === panel ? null : panel;
  }

}
