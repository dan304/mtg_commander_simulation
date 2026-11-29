import { EndpointMethod } from '../enums/EndpointMethod';

export interface EndpointInfo {
  method: EndpointMethod;
  path: string;
  description: string;
}
