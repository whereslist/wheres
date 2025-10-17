import {Type} from "@angular/core";

export class PageConfigModel {
  title: string | Type<any> | null = null;
  subtitle?: string;
  buttonMessage?: string;
  type: 'details' | 'table' | 'list' | 'card' = 'card';
  description?: string;
  footer?: string;
  body?: string;
  emptyMessage?: string;
}
