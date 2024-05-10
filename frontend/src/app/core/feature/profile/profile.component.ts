import { Component, OnInit, inject } from '@angular/core';
import { AliasService } from '../../data-access/alias.service';
import { ActivatedRoute, Router } from '@angular/router';
import { PersonProfileComponent } from 'src/app/persons/feature/person-profile/person-profile.component';
import { PlaceProfileComponent } from 'src/app/places/feature/place-profile/place-profile.component';
import { Title } from '@angular/platform-browser';

@Component({
  selector: 'profile',
  standalone: true,
  imports: [PersonProfileComponent, PlaceProfileComponent],
  templateUrl: './profile.component.html',
  styleUrl: './profile.component.css'
})
export class ProfileComponent implements OnInit {
  aliasType!: string;
  private aliasService = inject(AliasService);

  constructor(private route: ActivatedRoute, private router: Router) {
  }

  ngOnInit(): void {
    this.route.params.subscribe(params => {
      const aliasName = params['aliasName'];
      this.aliasService.getAliasType(aliasName).subscribe({
        next: data => {
          this.aliasType = data
          console.log('Tipo de alias:', data);
        },
        error: error => {
          console.error('Erro ao obter o tipo de alias:', error);
          this.router.navigate(['/page-not-found']);
        }
      });
    });
  }
}
