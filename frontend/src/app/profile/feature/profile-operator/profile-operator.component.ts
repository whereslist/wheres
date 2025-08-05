import {Component, inject, OnInit} from '@angular/core';
import {AliasService} from '../../../alias/data-access/alias.service';
import {ActivatedRoute} from '@angular/router';
import {ProfilePersonComponent} from '../profile-person/profile-person.component';
import {ProfilePlaceComponent} from '../profile-place/profile-place.component';
import {NavigationService} from "../../../shared/data-access/navigation.service";

@Component({
  selector: 'profile-operator',
  standalone: true,
  imports: [
    ProfilePersonComponent,
    ProfilePlaceComponent
  ],
  templateUrl: './profile-operator.component.html',
  styleUrl: './profile-operator.component.css'
})
export class ProfileOperatorComponent implements OnInit {

  private aliasService = inject(AliasService);
  private navigationService = inject(NavigationService)

  aliasType!: string;

  constructor(private route: ActivatedRoute) {
  }

  ngOnInit(): void {
    this.route.params.subscribe(params => {
      const aliasName = params['aliasName'];
      this.aliasService.findAliasByName(aliasName).subscribe({
        next: data => {
          this.aliasType = data.aliasType
        },
        error: () => {
          this.navigationService.navigate('/page-not-found');
        }
      });
    });
  }
}
