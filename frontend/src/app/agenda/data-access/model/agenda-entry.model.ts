export type AgendaEntryType = 'CONFIRMED_EVENT' | 'PLATFORM_PLACE' | 'EXTERNAL';

export interface AgendaEntry {
  id: string | null;
  type: AgendaEntryType;
  title: string;
  aliasName: string | null;
  photoUrl: string | null;
  scheduledDate: string;
  scheduledStartTime: string | null;
  locationLabel: string | null;
  notes: string | null;
}

export interface CreateAgendaItemDto {
  type: 'PLATFORM_PLACE' | 'EXTERNAL';
  placeAliasName?: string;
  title?: string;
  scheduledDate: string;
  scheduledStartTime?: string;
  locationName?: string;
  notes?: string;
}
