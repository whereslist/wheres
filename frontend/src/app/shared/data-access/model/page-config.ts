export class PageConfig {
  title: string = '';
  type: 'none' | 'accordion' | 'form' | 'table' | 'list' | 'card' = 'card';
  subtitle?: string;
  description?: string;
  footer?: string;
  body?: string;
  emptyMessage?: string;
}
