import {Component, inject} from '@angular/core';
import {HeaderComponent} from "../../../core/ui/header/header.component";
import {RouterOutlet} from "@angular/router";
import {LeftSidebarComponent} from "../../../core/ui/left-sidebar/left-sidebar.component";
import {RightSidebarComponent} from "../../../core/ui/right-sidebar/right-sidebar.component";
import {SharedAccountService} from "../../../account/data-access/shared-account.service";
import {AsyncPipe} from "@angular/common";
import {NavbarComponent} from "../../../core/ui/navbar/navbar.component";
import {LayoutService} from "../../data-access/layout.service";
import {Observable} from "rxjs";
import {BottomNavComponent} from "../../../core/ui/bottom-nav/bottom-nav.component";
import {FabButtonConfigModel} from "../../../shared/ui/button/data-access/model/fab-button-config.model";

@Component({
  selector: 'app-main-layout',
  imports: [
    HeaderComponent,
    RouterOutlet,
    LeftSidebarComponent,
    RightSidebarComponent,
    AsyncPipe,
    NavbarComponent,
    BottomNavComponent
  ],
  templateUrl: './main-layout.component.html',
  styleUrl: './main-layout.component.css'
})
export class MainLayoutComponent {

  private sharedAccountService = inject(SharedAccountService);
  private layoutService = inject(LayoutService);
  user$ = this.sharedAccountService.user$;
  isMobile$: Observable<boolean> = this.layoutService.isMobile$;

  public postActions: FabButtonConfigModel[] = [
    {id: 'create-post', icon: 'history_edu', label: 'Novo Post'}
  ];

  public mapActions: FabButtonConfigModel[] = [
    {id: 'create-place', icon: 'place', label: 'Adicionar Lugar'},
    {id: 'create-event', icon: 'event', label: 'Criar Evento'},
    {id: 'create-service', icon: 'store', label: 'Oferecer Serviço'},
    {id: 'create-post', icon: 'history_edu', label: 'Novo Post'}
  ];

  handleFabAction(actionId: string) {
    switch (actionId) {
      case 'create-post':
        console.log('Navegar para a página de criar post...');
        // this.router.navigate(['/posts/new']);
        break;
      case 'create-place':
        console.log('Abrir modal para adicionar lugar...');
        break;
      case 'create-event':
        console.log('Navegar para a página de criar evento...');
        break;
      case 'create-service':
        console.log('Navegar para a página de criar serviço...');
        break;
    }
  }
}
