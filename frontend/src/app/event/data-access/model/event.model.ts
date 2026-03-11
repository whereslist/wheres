import { NewAddressDto } from '../../../address/data-access/model/new-address.dto';

export type EventType = 'ONLINE' | 'PRESENTIAL' | 'HYBRID';
export type EventStatus = 'ACTIVE' | 'CANCELLED' | 'PAST' | 'DRAFT';

export interface EventSummary {
    aliasName: string;
    name: string;
    photoUrl?: string | null;
    startDate?: string | null;
    endDate?: string | null;
    placeAliasName?: string | null;
    placeName?: string | null;
    addressFormatted?: string | null;
    eventType?: EventType;
    status?: EventStatus;
    isPast?: boolean;
    isFull?: boolean;
    confirmedCount?: number;
    featuredParticipants?: Array<{ name: string; photoUrl?: string | null }>;
}

export type EventCardData = EventSummary;
