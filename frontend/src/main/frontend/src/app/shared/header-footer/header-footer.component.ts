import { Component } from '@angular/core';

export const APP_VERSION = 'version 0.7.0';

@Component({
    selector: 'app-header-footer',
    templateUrl: './header-footer.component.html',
    styleUrls: ['./header-footer.component.scss'],
    standalone: false
})
export class HeaderFooterComponent {
  version = APP_VERSION;
}