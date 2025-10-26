// src/app/features/profile/guards/alias-type.resolver.ts
import {inject} from '@angular/core';
import {ResolveFn} from '@angular/router';
import {AliasService} from '../../alias/data-access/alias.service';
import {catchError, EMPTY, map} from 'rxjs';
import {NavigationService} from "../../shared/data-access/navigation.service";

export const aliasTypeResolver: ResolveFn<string> = (route, state) => {
  const aliasService = inject(AliasService);
  const navigation = inject(NavigationService);
  const aliasName = route.paramMap.get('aliasName');

  if (!aliasName) {
    navigation.navigate('/page-not-found');
    return EMPTY;
  }

  return aliasService.findAliasByName(aliasName).pipe(
    map(data => data.aliasType),
    catchError(() => {
      navigation.navigate('/page-not-found');
      return EMPTY;
    })
  );
};
