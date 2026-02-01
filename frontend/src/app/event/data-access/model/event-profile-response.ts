import {EventStatus} from './event-status.enum';
import {EventType} from './event-type.enum';

export interface EventProfileResponse {
  profile: {
    name: string;
    description: string | null;
    photoUrl: string | null;
  };
  aliasName: string;
  startDate: string;
  endDate: string | null;
  eventType: EventType;
  status: EventStatus;
  capacity: number | null;
  confirmedCount: number;
  externalUrl: string | null;
  placeAliasName: string | null;
  placeName: string | null;
  addressFormatted: string | null;
  isPast: boolean;
  isFull: boolean;
  isHappening: boolean;
  isFollowing: boolean;
  isConfirmed: boolean;
}
