import { Component } from '@angular/core';

@Component({
    selector: 'app-header-footer',
    templateUrl: './header-footer.component.html',
    styleUrls: ['./header-footer.component.scss'],
    standalone: false
})
export class HeaderFooterComponent {
  version = 'version 0.7.0';
}