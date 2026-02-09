export interface ValidatorConfigModel {
  type: 'required' | 'requiredTrue' | 'email' | 'minLength' | 'maxLength' | 'pattern' | 'matchField' | 'passwordStrength' | 'min' | 'max';
  value?: any;
  message?: string;
  matchWith?: string;
}
