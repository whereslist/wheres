import { Component, inject } from '@angular/core';
import { Observable, throwError, map } from "rxjs";
import { MatSnackBar } from '@angular/material/snack-bar';
import { PageConfigModel } from "../../../page/data-access/model/page-config.model";
import { FormConfigModel } from "../../../form/data-access/model/form-config.model";
import { DynamicPageComponent } from "../../../page/ui/dynamic-page/dynamic-page.component";
import { NavigationService } from 'src/app/shared/data-access/navigation.service';
import { EventService } from "../../data-access/event.service";
import { NewEventDto } from "../../data-access/model/new-event.dto";
import { EventType } from "../../data-access/model/event-type.enum";
import { SearchService } from "../../../search/data-access/search.service";

export interface EventTypeOption {
  value: EventType;
  label: string;
}

export const EVENT_TYPES: EventTypeOption[] = [
  { value: EventType.PRESENTIAL, label: 'Presencial' },
  { value: EventType.ONLINE, label: 'Online' },
  { value: EventType.HYBRID, label: 'Híbrido' }
];

@Component({
  selector: 'app-create-event',
  imports: [
    DynamicPageComponent
  ],
  templateUrl: './create-event.component.html',
  styleUrl: './create-event.component.css'
})
export class CreateEventComponent {

  private searchService = inject(SearchService);

  public readonly pageConfig: PageConfigModel = {
    type: 'details',
    title: 'Criar um evento',
    description: 'Preencha as informações para criar um novo evento.',
  };

  public readonly formConfig: FormConfigModel = {
    fields: [
      {
        name: 'title',
        type: 'text',
        label: 'Título do evento',
        hideLabel: true,
        appearance: 'fill',
        iconPrefix: 'event',
        validators: [
          { type: 'required' }
        ],
      },
      {
        name: 'description',
        type: 'textarea',
        label: 'Descrição (Opcional)',
        hideLabel: true,
        iconPrefix: 'description',
        appearance: 'fill',
        rows: 3
      },
      {
        name: 'eventType',
        type: 'select',
        label: 'Tipo de evento',
        iconPrefix: 'category',
        appearance: 'fill',
        dataSource: {
          type: 'static',
          data: EVENT_TYPES
        },
        trackBy: 'value',
        displayBy: 'label',
        validators: [
          { type: 'required' }
        ]
      },
      {
        name: 'place',
        type: 'autocomplete',
        label: 'Local do evento (Opcional)',
        iconPrefix: 'place',
        appearance: 'fill',
        placeholder: 'Buscar um lugar cadastrado...',
        dataSource: {
          type: 'remote-search',
          search: (query: string) => this.searchPlaces(query)
        },
        trackBy: 'aliasName',
        displayBy: 'name',
        hintText: 'Busque um lugar ou preencha o endereço manualmente abaixo'
      },
      {
        name: 'manualAddress',
        type: 'text',
        label: 'Endereço manual (se não encontrou um lugar)',
        hideLabel: true,
        iconPrefix: 'location_on',
        appearance: 'fill',
        placeholder: 'Ex: Rua das Flores, 123 - Centro, São Paulo'
      },
      {
        name: 'startDate',
        type: 'date',
        label: 'Data de início',
        iconPrefix: 'schedule',
        appearance: 'fill',
        validators: [
          { type: 'required' }
        ]
      },
      {
        name: 'endDate',
        type: 'date',
        label: 'Data de término (Opcional)',
        iconPrefix: 'schedule',
        appearance: 'fill'
      }
    ]
  };

  private eventService = inject(EventService);
  private navigationService = inject(NavigationService);
  private _snackBar = inject(MatSnackBar);

  private searchPlaces(query: string): Observable<any[]> {
    if (!query || query.trim().length < 2) {
      return new Observable(subscriber => subscriber.next([]));
    }
    return this.searchService.autoSuggestionSearch(query, 0).pipe(
      map(response => {
        // Filter only places from the search results
        return (response.results || []).filter((item: any) => item.type === 'places');
      })
    );
  }

  public saveData = (data: any): Observable<any> => {
    try {
      const eventDto: NewEventDto = this.transformFormData(data);
      return this.eventService.create(eventDto);
    } catch (err) {
      return throwError(() => err);
    }
  };

  private formatToIsoDateTime(value: any): string | undefined {
    if (!value) {
      return undefined;
    }

    const date = value instanceof Date ? value : new Date(value);
    if (isNaN(date.getTime())) {
      return undefined;
    }

    return date.toISOString();
  }

  private transformFormData(data: any): NewEventDto {
    const start = this.formatToIsoDateTime(data.startDate);
    if (!start) {
      // Ensure startDate is provided and valid; the DTO requires a string.
      throw new Error('Data de início inválida ou ausente');
    }

    // Normalize eventType: the select field may provide either the enum value
    // directly (EventType) or an option object { value, label }.
    const eventTypeValue = data?.eventType?.value ?? data?.eventType;
    if (!eventTypeValue) {
      // The backend expects an EventType value; reject if absent.
      throw new Error('Tipo de evento inválido ou ausente');
    }

    // Extract placeAliasName from the selected place object if present
    const placeAliasName = data?.place?.aliasName ?? undefined;

    // Use manual address if no place was selected
    const manualAddress = !placeAliasName && data?.manualAddress ? data.manualAddress : undefined;

    return {
      title: data.title,
      description: data.description,
      startDate: start,
      endDate: this.formatToIsoDateTime(data.endDate),
      eventType: eventTypeValue,
      capacity: data.capacity ? parseInt(data.capacity, 10) : undefined,
      externalUrl: data.externalUrl,
      placeAliasName: placeAliasName,
      manualAddress: manualAddress
    };
  }

  public onSuccess = () => {
    this._snackBar.open('Evento criado com sucesso.', 'Ok');
    this.navigationService.navigate('/feed');
  };

  public onError = () => {
    this._snackBar.open('Falha ao criar o evento.', 'Fechar');
  };
}
