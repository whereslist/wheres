export class PageConfig {
  title: string = '';
  type: 'details' | 'accordion' | 'table' | 'list' | 'card' = 'card';
  subtitle?: string;
  description?: string;
  footer?: string;
  body?: string;
  emptyMessage?: string;
}
