import {Type} from "@angular/core";

export class PageConfig {
  title: string | Type<any> = '';
  subtitle?: string;
  buttonMessage?: string;
  type: 'details' | 'accordion' | 'table' | 'list' | 'card' = 'card';
  description?: string;
  footer?: string | Type<any>;
  body?: string;
  emptyMessage?: string;
}
