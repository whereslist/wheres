import { inject } from '@angular/core';
import { CanActivateFn } from '@angular/router';
import { LocationService } from '../../shared/data-access/location.service';

/**
 * Ensures search listing routes try to obtain user location before activation.
 * If permission is denied, route is still allowed and callers can handle empty-state UX.
 */
export const locationRequiredGuard: CanActivateFn = async () => {
  const locationService = inject(LocationService);

  if (locationService.hasLocation()) {
    return true;
  }

  await locationService.requestBrowserLocation();
  return true;
};
