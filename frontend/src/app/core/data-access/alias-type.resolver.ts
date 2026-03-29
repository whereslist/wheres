import { inject } from '@angular/core';
import { ResolveFn } from '@angular/router';
import { AliasService } from '../../alias/data-access/alias.service';
import { catchError, EMPTY, map } from 'rxjs';
import { NavigationService } from "../../shared/data-access/navigation.service";

export const aliasTypeResolver: ResolveFn<string> = (route, state) => {
  const aliasService = inject(AliasService);
  const navigation = inject(NavigationService);
  const aliasName = route.paramMap.get('aliasName');

  if (!aliasName) {
    navigation.navigate('/page-not-found');
    return EMPTY;
  }

  return aliasService.findAliasByName(aliasName).pipe(
    map(data => {
      const code = String(data.aliasType);
      switch (code) {
        case 'PL':
        case 'PLACE':
          return 'PLACE';
        case 'PE':
        case 'PERSON':
          return 'PERSON';
        case 'EV':
        case 'EVENT':
          return 'EVENT';
        case 'SP':
        case 'SERVICE_PROVIDER':
          return 'SERVICE_PROVIDER';
        case 'CM':
        case 'COMMUNITY':
          return 'COMMUNITY';
        default:
          return String(data.aliasType);
      }
    }),
    catchError(() => {
      navigation.navigate('/page-not-found');
      return EMPTY;
    })
  );
};
