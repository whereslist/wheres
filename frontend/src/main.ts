
import { importProvidersFrom } from '@angular/core';
import { BrowserModule, bootstrapApplication } from '@angular/platform-browser';
import { provideAnimations } from '@angular/platform-browser/animations';
import { AppComponent } from './app/app.component';

import { provideHttpClient, withFetch, withInterceptors, withInterceptorsFromDi } from '@angular/common/http';
import {provideRouter, TitleStrategy} from '@angular/router';
import { APP_ROUTES } from './app/app.routes';
import { credentialInterceptor } from './app/core/data-access/credential.interceptor';
import {TemplatePageTitleStrategy} from "./app/shared/data-access/template-page-title-strategy";
import {authInterceptor} from "./app/core/data-access/auth.interceptor";

bootstrapApplication(AppComponent, {
    providers: [
        importProvidersFrom(BrowserModule),
        provideHttpClient(withFetch(), withInterceptors([credentialInterceptor, authInterceptor])),
        provideAnimations(),
        provideHttpClient(withInterceptorsFromDi()),
        provideRouter(APP_ROUTES), { provide: TitleStrategy, useClass: TemplatePageTitleStrategy }
    ]
})
    .catch(err => console.error(err));
