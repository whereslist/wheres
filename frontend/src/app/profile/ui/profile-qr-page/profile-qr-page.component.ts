import {Component, inject, OnInit, signal} from '@angular/core';
import {WheresLogoComponent} from "../../../shared/ui/text/wheres-logo/wheres-logo.component";
import {QRCodeComponent} from "angularx-qrcode";
import {ButtonComponent} from "../../../shared/ui/button/ui/button/button.component";
import {ActivatedRoute, Router} from "@angular/router";
import {AliasService} from "../../../alias/data-access/alias.service";
import {catchError, of} from "rxjs";
import {PersonService} from "../../../person/data-access/person.service";
import {PlaceService} from "../../../place/data-access/place.service";
import { CommunityApiService } from '../../../community/data-access/community-api.service';
import html2canvas from 'html2canvas';
import {TranslateModule, TranslateService} from '@ngx-translate/core';

@Component({
  selector: 'app-profile-qr-page',
  imports: [
    WheresLogoComponent,
    QRCodeComponent,
    ButtonComponent,
    TranslateModule
  ],
  templateUrl: './profile-qr-page.component.html',
  styleUrl: './profile-qr-page.component.css'
})
export class ProfileQrPageComponent implements OnInit {
  private route = inject(ActivatedRoute);
  private router = inject(Router);
  private aliasService = inject(AliasService);
  private personService = inject(PersonService);
  private placeService = inject(PlaceService);
  private communityApi = inject(CommunityApiService);

  profileData = signal<any>(null);

  qrData = signal<string>('');

  ngOnInit(): void {
    const aliasName = this.route.snapshot.paramMap.get('aliasName');

    if (aliasName) {
      this.fetchProfileData(aliasName);
    } else {
      this.router.navigate(['/']).then(r => {
      });
    }
  }

  fetchProfileData(aliasName: string) {
    this.aliasService.findAliasByName(aliasName)
      .pipe(
        catchError(err => {
          return of(null);
        })
      )
      .subscribe(aliasData => {
        if (aliasData) {
          this.qrData.set(`${window.location.origin}/${aliasData.aliasName}`);

          const type = String(aliasData.aliasType);

          if (type === 'PERSON') {
            this.personService.findByAliasName(aliasName).subscribe({
              next: (person) => {
                this.profileData.set(person);
              },
              error: (err) => console.error('Erro ao buscar pessoa:', err)
            });
          }
          else if (type === 'PLACE') {
            this.placeService.findByAliasName(aliasName).subscribe({
              next: (place) => {
                this.profileData.set(place);
              },
              error: (err) => console.error('Erro ao buscar lugar:', err)
            });
          }
          else if (type === 'COMMUNITY') {
            this.communityApi.getByAliasName(aliasName).subscribe({
              next: (community) => {
                this.profileData.set(community);
              },
              error: (err) => console.error('Erro ao buscar community:', err)
            });
          }
          else {
            this.profileData.set(null);
          }
        }
      });
  }

  printPage() {
    window.print();
  }

  async downloadImage() {
    const element = document.getElementById('qrCard') as HTMLElement;
    if (!element) return;

    try {
      const canvas = await html2canvas(element, {
        scale: 3,
        backgroundColor: '#ffffff',
        logging: false,
        useCORS: true
      });

      canvas.toBlob((blob) => {
        if (!blob) {
          return;
        }

        const url = URL.createObjectURL(blob);
        const link = document.createElement('a');

        const alias = this.profileData()?.aliasName || 'perfil';
        link.download = `wheres-qr-${alias}.png`;

        link.href = url;
        document.body.appendChild(link);
        link.click();

        document.body.removeChild(link);
        URL.revokeObjectURL(url);
      }, 'image/png', 1.0);

    } catch (error) {
      console.error('Erro ao processar captura de tela:', error);
    }
  }

  goBack(): void {

    const data = this.profileData();
    if (data && data.aliasName) {
      this.router.navigate(['/', data.aliasName]).then(r => {
      });
    }else {
      window.history.back();
    }
  }
}
