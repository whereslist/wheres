import { Component, OnInit, inject } from '@angular/core';
import { AliasService } from '../../data-access/alias.service';
import { ActivatedRoute } from '@angular/router';
import { PersonProfileComponent } from 'src/app/persons/feature/person-profile/person-profile.component';
import { PlaceProfileComponent } from 'src/app/places/feature/place-profile/place-profile.component';
import {NavigationService} from "../../../shared/data-access/navigation.service";

@Component({
  selector: 'profile',
  standalone: true,
  imports: [PersonProfileComponent, PlaceProfileComponent],
  templateUrl: './profile.component.html',
  styleUrl: './profile.component.css'
})
export class ProfileComponent implements OnInit {

  private aliasService = inject(AliasService);
  private navigationService = inject(NavigationService)

  aliasType!: string;

  constructor(private route: ActivatedRoute) {
  }

  ngOnInit(): void {
    this.route.params.subscribe(params => {
      const aliasName = params['aliasName'];
      this.aliasService.getAliasType(aliasName).subscribe({
        next: data => {
          this.aliasType = data
        },
        error: error => {
          this.navigationService.navigate('/page-not-found');
        }
      });
    });
  }
}
