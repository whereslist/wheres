export type AgendaEntryType = 'PLACE' | 'EVENT' | 'FREE';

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
  type: AgendaEntryType;
  aliasName?: string; // Para PLACE e EVENT
  title?: string; // Para FREE
  scheduledDate: string;
  scheduledStartTime?: string;
  scheduledEndTime?: string;
  locationName?: string;
  notes?: string;
}
