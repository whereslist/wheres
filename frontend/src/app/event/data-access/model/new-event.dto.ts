import {EventType} from './event-type.enum';
import {NewAddressDto} from '../../../address/data-access/model/new-address.dto';

export interface NewEventDto {
  title: string;
  description?: string;
  startDate: string;
  endDate?: string;
  eventType: EventType;
  capacity?: number;
  externalUrl?: string;
  ownerAliasName?: string;
  placeId?: string;
  placeAliasName?: string;
  /** Full address from geocoding (when user selects a new address instead of a place) */
  address?: NewAddressDto;
}
