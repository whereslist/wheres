import {EventType} from './event-type.enum';

export interface NewEventDto {
  title: string;
  description?: string;
  startDate: string;
  endDate?: string;
  eventType: EventType;
  capacity?: number;
  externalUrl?: string;
  placeId?: string;
  placeAliasName?: string;
  manualAddress?: string;
}
