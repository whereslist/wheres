import {Type} from "@angular/core";

export class PageConfig {
  title: string | Type<any> | null = null;
  subtitle?: string;
  buttonMessage?: string;
  type: 'details' | 'accordion' | 'table' | 'list' | 'card' = 'card';
  description?: string;
  footer?: string;
  body?: string;
  emptyMessage?: string;
}
