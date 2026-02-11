import { Component } from '@angular/core';
import { WheresLogoComponent } from '../../../shared/ui/text/wheres-logo/wheres-logo.component';
import { TranslateModule } from "@ngx-translate/core";

@Component({
    selector: 'page-not-found',
    imports: [WheresLogoComponent, TranslateModule],
    templateUrl: './page-not-found.component.html',
    styleUrl: './page-not-found.component.css'
})
export class PageNotFoundComponent {

}
