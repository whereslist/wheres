import {Type} from "@angular/core";

/**
 * Configuration for a single step in a stepper form.
 */
export interface StepConfigModel {
  /** The unique identifier for this step (0-indexed) */
  stepNumber: number;
  /** The title displayed for this step */
  title: string;
  /** Optional description shown below the step title */
  description?: string;
  /** Icon name to display next to the step title (Material Icon name) */
  icon?: string;
}

export class PageConfigModel {
  title: string | Type<any> | null = null;
  subtitle?: string;
  buttonMessage?: string;
  type: 'details' | 'table' | 'list' | 'card' | 'stepper' = 'card';
  description?: string;
  footer?: string;
  body?: string;
  emptyMessage?: string;
  
  /**
   * Configuration for stepper steps when type is 'stepper'.
   * Each step groups fields with matching step numbers from FormConfigModel.
   */
  steps?: StepConfigModel[];
}
