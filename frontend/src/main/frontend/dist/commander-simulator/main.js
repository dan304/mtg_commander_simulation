"use strict";
(self["webpackChunkcommander_simulator"] = self["webpackChunkcommander_simulator"] || []).push([[792],{

/***/ 92
/*!**********************************!*\
  !*** ./src/app/app.component.ts ***!
  \**********************************/
(__unused_webpack_module, __webpack_exports__, __webpack_require__) {

__webpack_require__.r(__webpack_exports__);
/* harmony export */ __webpack_require__.d(__webpack_exports__, {
/* harmony export */   AppComponent: () => (/* binding */ AppComponent)
/* harmony export */ });
/* harmony import */ var rxjs__WEBPACK_IMPORTED_MODULE_0__ = __webpack_require__(/*! rxjs */ 9452);
/* harmony import */ var rxjs__WEBPACK_IMPORTED_MODULE_1__ = __webpack_require__(/*! rxjs */ 1318);
/* harmony import */ var rxjs__WEBPACK_IMPORTED_MODULE_2__ = __webpack_require__(/*! rxjs */ 271);
/* harmony import */ var _shared_header_footer_header_footer_component__WEBPACK_IMPORTED_MODULE_3__ = __webpack_require__(/*! ./shared/header-footer/header-footer.component */ 2012);
/* harmony import */ var _angular_core__WEBPACK_IMPORTED_MODULE_4__ = __webpack_require__(/*! @angular/core */ 6124);
/* harmony import */ var _angular_core__WEBPACK_IMPORTED_MODULE_5__ = __webpack_require__(/*! @angular/core */ 4363);
/* harmony import */ var _angular_common_http__WEBPACK_IMPORTED_MODULE_6__ = __webpack_require__(/*! @angular/common/http */ 698);
/* harmony import */ var _angular_common__WEBPACK_IMPORTED_MODULE_7__ = __webpack_require__(/*! @angular/common */ 9748);
/* harmony import */ var _angular_router__WEBPACK_IMPORTED_MODULE_8__ = __webpack_require__(/*! @angular/router */ 3305);
/* harmony import */ var _angular_router__WEBPACK_IMPORTED_MODULE_9__ = __webpack_require__(/*! @angular/router */ 6264);






function AppComponent_Conditional_12_Template(rf, ctx) {
  if (rf & 1) {
    const _r1 = _angular_core__WEBPACK_IMPORTED_MODULE_4__["ɵɵgetCurrentView"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_4__["ɵɵelementStart"](0, "div", 7)(1, "a", 11);
    _angular_core__WEBPACK_IMPORTED_MODULE_4__["ɵɵlistener"]("click", function AppComponent_Conditional_12_Template_a_click_1_listener() {
      _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵrestoreView"](_r1);
      const ctx_r1 = _angular_core__WEBPACK_IMPORTED_MODULE_4__["ɵɵnextContext"]();
      return _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵresetView"](ctx_r1.closeAdminMenu());
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_4__["ɵɵtext"](2, "Deck Assignment");
    _angular_core__WEBPACK_IMPORTED_MODULE_4__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_4__["ɵɵelementStart"](3, "a", 12);
    _angular_core__WEBPACK_IMPORTED_MODULE_4__["ɵɵlistener"]("click", function AppComponent_Conditional_12_Template_a_click_3_listener() {
      _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵrestoreView"](_r1);
      const ctx_r1 = _angular_core__WEBPACK_IMPORTED_MODULE_4__["ɵɵnextContext"]();
      return _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵresetView"](ctx_r1.closeAdminMenu());
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_4__["ɵɵtext"](4, "Database Overview");
    _angular_core__WEBPACK_IMPORTED_MODULE_4__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_4__["ɵɵelementStart"](5, "a", 13);
    _angular_core__WEBPACK_IMPORTED_MODULE_4__["ɵɵlistener"]("click", function AppComponent_Conditional_12_Template_a_click_5_listener() {
      _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵrestoreView"](_r1);
      const ctx_r1 = _angular_core__WEBPACK_IMPORTED_MODULE_4__["ɵɵnextContext"]();
      return _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵresetView"](ctx_r1.closeAdminMenu());
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_4__["ɵɵtext"](6, "Card Area Preview");
    _angular_core__WEBPACK_IMPORTED_MODULE_4__["ɵɵelementEnd"]()();
  }
}
class AppComponent {
  title = 'commander-simulator';
  version;
  constructor(http) {
    this.version = http.get('http://localhost:8080/api/version').pipe((0,rxjs__WEBPACK_IMPORTED_MODULE_2__.map)(response => `version ${response.version}`), (0,rxjs__WEBPACK_IMPORTED_MODULE_1__.catchError)(() => (0,rxjs__WEBPACK_IMPORTED_MODULE_0__.of)(_shared_header_footer_header_footer_component__WEBPACK_IMPORTED_MODULE_3__.APP_VERSION)));
  }
  isDarkMode = false;
  adminMenuOpen = false;
  toggleAdminMenu() {
    this.adminMenuOpen = !this.adminMenuOpen;
  }
  closeAdminMenu() {
    this.adminMenuOpen = false;
  }
  toggleTheme() {
    this.isDarkMode = !this.isDarkMode;
  }
  static ɵfac = function AppComponent_Factory(__ngFactoryType__) {
    return new (__ngFactoryType__ || AppComponent)(_angular_core__WEBPACK_IMPORTED_MODULE_4__["ɵɵdirectiveInject"](_angular_common_http__WEBPACK_IMPORTED_MODULE_6__.HttpClient));
  };
  static ɵcmp = /*@__PURE__*/_angular_core__WEBPACK_IMPORTED_MODULE_4__["ɵɵdefineComponent"]({
    type: AppComponent,
    selectors: [["app-root"]],
    hostVars: 2,
    hostBindings: function AppComponent_HostBindings(rf, ctx) {
      if (rf & 2) {
        _angular_core__WEBPACK_IMPORTED_MODULE_4__["ɵɵclassProp"]("dark-mode", ctx.isDarkMode);
      }
    },
    standalone: false,
    decls: 18,
    vars: 9,
    consts: [[1, "app-navigation"], [1, "app-title"], [1, "nav-spacer"], ["routerLink", "/"], ["routerLink", "/cmdgame"], [1, "nav-menu"], ["type", "button", "aria-haspopup", "true", 1, "nav-menu-button", 3, "click"], ["role", "menu", "aria-label", "Administration", 1, "nav-menu-items"], ["routerLink", "/endpoints-overview"], ["type", "button", 1, "theme-toggle", 3, "click"], ["aria-hidden", "true", 3, "ngClass"], ["role", "menuitem", "routerLink", "/deckassignment", 3, "click"], ["role", "menuitem", "routerLink", "/database-overview", 3, "click"], ["role", "menuitem", "routerLink", "/cardAreaPreview", 3, "click"]],
    template: function AppComponent_Template(rf, ctx) {
      if (rf & 1) {
        _angular_core__WEBPACK_IMPORTED_MODULE_4__["ɵɵelementStart"](0, "nav", 0)(1, "span", 1);
        _angular_core__WEBPACK_IMPORTED_MODULE_4__["ɵɵtext"](2);
        _angular_core__WEBPACK_IMPORTED_MODULE_4__["ɵɵpipe"](3, "async");
        _angular_core__WEBPACK_IMPORTED_MODULE_4__["ɵɵelementEnd"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_4__["ɵɵelement"](4, "span", 2);
        _angular_core__WEBPACK_IMPORTED_MODULE_4__["ɵɵelementStart"](5, "a", 3);
        _angular_core__WEBPACK_IMPORTED_MODULE_4__["ɵɵtext"](6, "Home");
        _angular_core__WEBPACK_IMPORTED_MODULE_4__["ɵɵelementEnd"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_4__["ɵɵelementStart"](7, "a", 4);
        _angular_core__WEBPACK_IMPORTED_MODULE_4__["ɵɵtext"](8, "Game");
        _angular_core__WEBPACK_IMPORTED_MODULE_4__["ɵɵelementEnd"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_4__["ɵɵelementStart"](9, "div", 5)(10, "button", 6);
        _angular_core__WEBPACK_IMPORTED_MODULE_4__["ɵɵlistener"]("click", function AppComponent_Template_button_click_10_listener() {
          return ctx.toggleAdminMenu();
        });
        _angular_core__WEBPACK_IMPORTED_MODULE_4__["ɵɵtext"](11, " Administration ");
        _angular_core__WEBPACK_IMPORTED_MODULE_4__["ɵɵelementEnd"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_4__["ɵɵconditionalCreate"](12, AppComponent_Conditional_12_Template, 7, 0, "div", 7);
        _angular_core__WEBPACK_IMPORTED_MODULE_4__["ɵɵelementEnd"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_4__["ɵɵelementStart"](13, "a", 8);
        _angular_core__WEBPACK_IMPORTED_MODULE_4__["ɵɵtext"](14, "Endpoints Overview");
        _angular_core__WEBPACK_IMPORTED_MODULE_4__["ɵɵelementEnd"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_4__["ɵɵelementStart"](15, "button", 9);
        _angular_core__WEBPACK_IMPORTED_MODULE_4__["ɵɵlistener"]("click", function AppComponent_Template_button_click_15_listener() {
          return ctx.toggleTheme();
        });
        _angular_core__WEBPACK_IMPORTED_MODULE_4__["ɵɵelement"](16, "i", 10);
        _angular_core__WEBPACK_IMPORTED_MODULE_4__["ɵɵelementEnd"]()();
        _angular_core__WEBPACK_IMPORTED_MODULE_4__["ɵɵelement"](17, "router-outlet");
      }
      if (rf & 2) {
        _angular_core__WEBPACK_IMPORTED_MODULE_4__["ɵɵadvance"](2);
        _angular_core__WEBPACK_IMPORTED_MODULE_4__["ɵɵtextInterpolate1"]("Commander Simulator ", _angular_core__WEBPACK_IMPORTED_MODULE_4__["ɵɵpipeBind1"](3, 7, ctx.version));
        _angular_core__WEBPACK_IMPORTED_MODULE_4__["ɵɵadvance"](8);
        _angular_core__WEBPACK_IMPORTED_MODULE_4__["ɵɵattribute"]("aria-expanded", ctx.adminMenuOpen);
        _angular_core__WEBPACK_IMPORTED_MODULE_4__["ɵɵadvance"](2);
        _angular_core__WEBPACK_IMPORTED_MODULE_4__["ɵɵconditional"](ctx.adminMenuOpen ? 12 : -1);
        _angular_core__WEBPACK_IMPORTED_MODULE_4__["ɵɵadvance"](3);
        _angular_core__WEBPACK_IMPORTED_MODULE_4__["ɵɵattribute"]("aria-label", ctx.isDarkMode ? "Switch to light mode" : "Switch to dark mode")("title", ctx.isDarkMode ? "Switch to light mode" : "Switch to dark mode")("aria-pressed", ctx.isDarkMode);
        _angular_core__WEBPACK_IMPORTED_MODULE_4__["ɵɵadvance"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_4__["ɵɵproperty"]("ngClass", ctx.isDarkMode ? "pi pi-sun" : "pi pi-moon");
      }
    },
    dependencies: [_angular_common__WEBPACK_IMPORTED_MODULE_7__.NgClass, _angular_router__WEBPACK_IMPORTED_MODULE_8__.RouterOutlet, _angular_router__WEBPACK_IMPORTED_MODULE_9__.RouterLink, _angular_common__WEBPACK_IMPORTED_MODULE_7__.AsyncPipe],
    styles: ["\n.app-navigation[_ngcontent-%COMP%] {\n  background-color: #2c3e50;\n  padding: 0.5rem 1rem;\n  display: flex;\n  align-items: center;\n}\n\n.app-title[_ngcontent-%COMP%] {\n  color: white;\n  font-size: 1.25rem;\n  font-weight: bold;\n  white-space: nowrap;\n}\n\n.nav-spacer[_ngcontent-%COMP%] {\n  flex: 1 1 auto;\n}\n\n.app-navigation[_ngcontent-%COMP%]   a[_ngcontent-%COMP%] {\n  color: white;\n  text-decoration: none;\n  margin-left: 1rem;\n  padding: 0.5rem 1rem;\n  border-radius: 4px;\n  transition: background-color 0.3s;\n}\n\n.app-navigation[_ngcontent-%COMP%]   a[_ngcontent-%COMP%]:hover {\n  background-color: #34495e;\n}\n\n.nav-menu[_ngcontent-%COMP%] {\n  position: relative;\n  margin-left: 1rem;\n}\n\n.nav-menu-button[_ngcontent-%COMP%] {\n  padding: 0.5rem 1rem;\n  border: 0;\n  border-radius: 4px;\n  background: transparent;\n  color: white;\n  cursor: pointer;\n  font: inherit;\n}\n\n.nav-menu-button[_ngcontent-%COMP%]:hover {\n  background-color: #34495e;\n}\n\n.nav-menu-items[_ngcontent-%COMP%] {\n  position: absolute;\n  top: 100%;\n  left: 0;\n  z-index: 20;\n  display: flex;\n  flex-direction: column;\n  min-width: 12rem;\n  padding: 0.25rem;\n  border-radius: 4px;\n  background-color: #2c3e50;\n  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.35);\n}\n\n.nav-menu-items[_ngcontent-%COMP%]   a[_ngcontent-%COMP%] {\n  margin-left: 0;\n  white-space: nowrap;\n}\n\n.theme-toggle[_ngcontent-%COMP%] {\n  margin-left: 1rem;\n  padding: 0.5rem 0.75rem;\n  border: 0;\n  border-radius: 4px;\n  background-color: #3498db;\n  color: white;\n  cursor: pointer;\n  font-size: 1rem;\n}\n\n.theme-toggle[_ngcontent-%COMP%]:hover {\n  background-color: #2980b9;\n}\n\n.app-header[_ngcontent-%COMP%] {\n  background-color: #2c3e50;\n  color: white;\n  padding: 1rem;\n  display: flex;\n  justify-content: space-between;\n  align-items: center;\n}\n\n.app-header[_ngcontent-%COMP%]   h1[_ngcontent-%COMP%] {\n  margin: 0;\n}\n\n.app-header[_ngcontent-%COMP%]   nav[_ngcontent-%COMP%]   a[_ngcontent-%COMP%] {\n  color: white;\n  text-decoration: none;\n  margin-left: 1rem;\n  padding: 0.5rem 1rem;\n  border-radius: 4px;\n  transition: background-color 0.3s;\n}\n\n.app-header[_ngcontent-%COMP%]   nav[_ngcontent-%COMP%]   a[_ngcontent-%COMP%]:hover {\n  background-color: #34495e;\n}\n\n.main-content[_ngcontent-%COMP%] {\n  padding: 2rem;\n  max-width: 1200px;\n  margin: 0 auto;\n}\n\n.start-game-button[_ngcontent-%COMP%] {\n  margin: 0.5rem 0 1.5rem;\n  padding: 0.8rem 1.6rem;\n  border: 0;\n  border-radius: 6px;\n  background-color: #2563a6;\n  color: #fff;\n  font-size: 1.1rem;\n  font-weight: 600;\n  cursor: pointer;\n}\n\n.start-game-button[_ngcontent-%COMP%]:hover {\n  background-color: #1d4f85;\n}\n\n.features[_ngcontent-%COMP%]   ul[_ngcontent-%COMP%] {\n  margin: 1rem 0;\n  padding-left: 2rem;\n}\n\n.features[_ngcontent-%COMP%]   li[_ngcontent-%COMP%] {\n  margin-bottom: 0.5rem;\n}\n\n.app-footer[_ngcontent-%COMP%] {\n  background-color: #2c3e50;\n  color: white;\n  text-align: center;\n  padding: 1rem;\n  position: fixed;\n  bottom: 0;\n  width: 100%;\n  height: 40px;\n}\n/*# sourceMappingURL=data:application/json;base64,eyJ2ZXJzaW9uIjozLCJzb3VyY2VzIjpbImFwcC5jb21wb25lbnQuc2NzcyJdLCJuYW1lcyI6W10sIm1hcHBpbmdzIjoiQUFBQSw0QkFBQTtBQUVBO0VBQ0UseUJBQUE7RUFDQSxvQkFBQTtFQUNBLGFBQUE7RUFDQSxtQkFBQTtBQUFGOztBQUdBO0VBQ0UsWUFBQTtFQUNBLGtCQUFBO0VBQ0EsaUJBQUE7RUFDQSxtQkFBQTtBQUFGOztBQUdBO0VBQ0UsY0FBQTtBQUFGOztBQUdBO0VBQ0UsWUFBQTtFQUNBLHFCQUFBO0VBQ0EsaUJBQUE7RUFDQSxvQkFBQTtFQUNBLGtCQUFBO0VBQ0EsaUNBQUE7QUFBRjs7QUFHQTtFQUNFLHlCQUFBO0FBQUY7O0FBR0E7RUFDRSxrQkFBQTtFQUNBLGlCQUFBO0FBQUY7O0FBR0E7RUFDRSxvQkFBQTtFQUNBLFNBQUE7RUFDQSxrQkFBQTtFQUNBLHVCQUFBO0VBQ0EsWUFBQTtFQUNBLGVBQUE7RUFDQSxhQUFBO0FBQUY7O0FBR0E7RUFDRSx5QkFBQTtBQUFGOztBQUdBO0VBQ0Usa0JBQUE7RUFDQSxTQUFBO0VBQ0EsT0FBQTtFQUNBLFdBQUE7RUFDQSxhQUFBO0VBQ0Esc0JBQUE7RUFDQSxnQkFBQTtFQUNBLGdCQUFBO0VBQ0Esa0JBQUE7RUFDQSx5QkFBQTtFQUNBLDBDQUFBO0FBQUY7O0FBR0E7RUFDRSxjQUFBO0VBQ0EsbUJBQUE7QUFBRjs7QUFHQTtFQUNFLGlCQUFBO0VBQ0EsdUJBQUE7RUFDQSxTQUFBO0VBQ0Esa0JBQUE7RUFDQSx5QkFBQTtFQUNBLFlBQUE7RUFDQSxlQUFBO0VBQ0EsZUFBQTtBQUFGOztBQUdBO0VBQ0UseUJBQUE7QUFBRjs7QUFHQTtFQUNFLHlCQUFBO0VBQ0EsWUFBQTtFQUNBLGFBQUE7RUFDQSxhQUFBO0VBQ0EsOEJBQUE7RUFDQSxtQkFBQTtBQUFGOztBQUdBO0VBQ0UsU0FBQTtBQUFGOztBQUdBO0VBQ0UsWUFBQTtFQUNBLHFCQUFBO0VBQ0EsaUJBQUE7RUFDQSxvQkFBQTtFQUNBLGtCQUFBO0VBQ0EsaUNBQUE7QUFBRjs7QUFHQTtFQUNFLHlCQUFBO0FBQUY7O0FBR0E7RUFDRSxhQUFBO0VBQ0EsaUJBQUE7RUFDQSxjQUFBO0FBQUY7O0FBR0E7RUFDRSx1QkFBQTtFQUNBLHNCQUFBO0VBQ0EsU0FBQTtFQUNBLGtCQUFBO0VBQ0EseUJBQUE7RUFDQSxXQUFBO0VBQ0EsaUJBQUE7RUFDQSxnQkFBQTtFQUNBLGVBQUE7QUFBRjs7QUFHQTtFQUNFLHlCQUFBO0FBQUY7O0FBR0E7RUFDRSxjQUFBO0VBQ0Esa0JBQUE7QUFBRjs7QUFHQTtFQUNFLHFCQUFBO0FBQUY7O0FBR0E7RUFDRSx5QkFBQTtFQUNBLFlBQUE7RUFDQSxrQkFBQTtFQUNBLGFBQUE7RUFDQSxlQUFBO0VBQ0EsU0FBQTtFQUNBLFdBQUE7RUFDQSxZQUFBO0FBQUYiLCJmaWxlIjoiYXBwLmNvbXBvbmVudC5zY3NzIiwic291cmNlc0NvbnRlbnQiOlsiLyogTWFpbiBBcHBsaWNhdGlvbiBTdHlsZXMgKi9cclxuXHJcbi5hcHAtbmF2aWdhdGlvbiB7XHJcbiAgYmFja2dyb3VuZC1jb2xvcjogIzJjM2U1MDtcclxuICBwYWRkaW5nOiAwLjVyZW0gMXJlbTtcclxuICBkaXNwbGF5OiBmbGV4O1xyXG4gIGFsaWduLWl0ZW1zOiBjZW50ZXI7XHJcbn1cclxuXHJcbi5hcHAtdGl0bGUge1xyXG4gIGNvbG9yOiB3aGl0ZTtcclxuICBmb250LXNpemU6IDEuMjVyZW07XHJcbiAgZm9udC13ZWlnaHQ6IGJvbGQ7XHJcbiAgd2hpdGUtc3BhY2U6IG5vd3JhcDtcclxufVxyXG5cclxuLm5hdi1zcGFjZXIge1xyXG4gIGZsZXg6IDEgMSBhdXRvO1xyXG59XHJcblxyXG4uYXBwLW5hdmlnYXRpb24gYSB7XHJcbiAgY29sb3I6IHdoaXRlO1xyXG4gIHRleHQtZGVjb3JhdGlvbjogbm9uZTtcclxuICBtYXJnaW4tbGVmdDogMXJlbTtcclxuICBwYWRkaW5nOiAwLjVyZW0gMXJlbTtcclxuICBib3JkZXItcmFkaXVzOiA0cHg7XHJcbiAgdHJhbnNpdGlvbjogYmFja2dyb3VuZC1jb2xvciAwLjNzO1xyXG59XHJcblxyXG4uYXBwLW5hdmlnYXRpb24gYTpob3ZlciB7XHJcbiAgYmFja2dyb3VuZC1jb2xvcjogIzM0NDk1ZTtcclxufVxyXG5cclxuLm5hdi1tZW51IHtcclxuICBwb3NpdGlvbjogcmVsYXRpdmU7XHJcbiAgbWFyZ2luLWxlZnQ6IDFyZW07XHJcbn1cclxuXHJcbi5uYXYtbWVudS1idXR0b24ge1xyXG4gIHBhZGRpbmc6IDAuNXJlbSAxcmVtO1xyXG4gIGJvcmRlcjogMDtcclxuICBib3JkZXItcmFkaXVzOiA0cHg7XHJcbiAgYmFja2dyb3VuZDogdHJhbnNwYXJlbnQ7XHJcbiAgY29sb3I6IHdoaXRlO1xyXG4gIGN1cnNvcjogcG9pbnRlcjtcclxuICBmb250OiBpbmhlcml0O1xyXG59XHJcblxyXG4ubmF2LW1lbnUtYnV0dG9uOmhvdmVyIHtcclxuICBiYWNrZ3JvdW5kLWNvbG9yOiAjMzQ0OTVlO1xyXG59XHJcblxyXG4ubmF2LW1lbnUtaXRlbXMge1xyXG4gIHBvc2l0aW9uOiBhYnNvbHV0ZTtcclxuICB0b3A6IDEwMCU7XHJcbiAgbGVmdDogMDtcclxuICB6LWluZGV4OiAyMDtcclxuICBkaXNwbGF5OiBmbGV4O1xyXG4gIGZsZXgtZGlyZWN0aW9uOiBjb2x1bW47XHJcbiAgbWluLXdpZHRoOiAxMnJlbTtcclxuICBwYWRkaW5nOiAwLjI1cmVtO1xyXG4gIGJvcmRlci1yYWRpdXM6IDRweDtcclxuICBiYWNrZ3JvdW5kLWNvbG9yOiAjMmMzZTUwO1xyXG4gIGJveC1zaGFkb3c6IDAgNHB4IDEycHggcmdiYSgwLCAwLCAwLCAwLjM1KTtcclxufVxyXG5cclxuLm5hdi1tZW51LWl0ZW1zIGEge1xyXG4gIG1hcmdpbi1sZWZ0OiAwO1xyXG4gIHdoaXRlLXNwYWNlOiBub3dyYXA7XHJcbn1cclxuXHJcbi50aGVtZS10b2dnbGUge1xyXG4gIG1hcmdpbi1sZWZ0OiAxcmVtO1xyXG4gIHBhZGRpbmc6IDAuNXJlbSAwLjc1cmVtO1xyXG4gIGJvcmRlcjogMDtcclxuICBib3JkZXItcmFkaXVzOiA0cHg7XHJcbiAgYmFja2dyb3VuZC1jb2xvcjogIzM0OThkYjtcclxuICBjb2xvcjogd2hpdGU7XHJcbiAgY3Vyc29yOiBwb2ludGVyO1xyXG4gIGZvbnQtc2l6ZTogMXJlbTtcclxufVxyXG5cclxuLnRoZW1lLXRvZ2dsZTpob3ZlciB7XHJcbiAgYmFja2dyb3VuZC1jb2xvcjogIzI5ODBiOTtcclxufVxyXG5cclxuLmFwcC1oZWFkZXIge1xyXG4gIGJhY2tncm91bmQtY29sb3I6ICMyYzNlNTA7XHJcbiAgY29sb3I6IHdoaXRlO1xyXG4gIHBhZGRpbmc6IDFyZW07XHJcbiAgZGlzcGxheTogZmxleDtcclxuICBqdXN0aWZ5LWNvbnRlbnQ6IHNwYWNlLWJldHdlZW47XHJcbiAgYWxpZ24taXRlbXM6IGNlbnRlcjtcclxufVxyXG5cclxuLmFwcC1oZWFkZXIgaDEge1xyXG4gIG1hcmdpbjogMDtcclxufVxyXG5cclxuLmFwcC1oZWFkZXIgbmF2IGEge1xyXG4gIGNvbG9yOiB3aGl0ZTtcclxuICB0ZXh0LWRlY29yYXRpb246IG5vbmU7XHJcbiAgbWFyZ2luLWxlZnQ6IDFyZW07XHJcbiAgcGFkZGluZzogMC41cmVtIDFyZW07XHJcbiAgYm9yZGVyLXJhZGl1czogNHB4O1xyXG4gIHRyYW5zaXRpb246IGJhY2tncm91bmQtY29sb3IgMC4zcztcclxufVxyXG5cclxuLmFwcC1oZWFkZXIgbmF2IGE6aG92ZXIge1xyXG4gIGJhY2tncm91bmQtY29sb3I6ICMzNDQ5NWU7XHJcbn1cclxuXHJcbi5tYWluLWNvbnRlbnQge1xyXG4gIHBhZGRpbmc6IDJyZW07XHJcbiAgbWF4LXdpZHRoOiAxMjAwcHg7XHJcbiAgbWFyZ2luOiAwIGF1dG87XHJcbn1cclxuXHJcbi5zdGFydC1nYW1lLWJ1dHRvbiB7XHJcbiAgbWFyZ2luOiAwLjVyZW0gMCAxLjVyZW07XHJcbiAgcGFkZGluZzogMC44cmVtIDEuNnJlbTtcclxuICBib3JkZXI6IDA7XHJcbiAgYm9yZGVyLXJhZGl1czogNnB4O1xyXG4gIGJhY2tncm91bmQtY29sb3I6ICMyNTYzYTY7XHJcbiAgY29sb3I6ICNmZmY7XHJcbiAgZm9udC1zaXplOiAxLjFyZW07XHJcbiAgZm9udC13ZWlnaHQ6IDYwMDtcclxuICBjdXJzb3I6IHBvaW50ZXI7XHJcbn1cclxuXHJcbi5zdGFydC1nYW1lLWJ1dHRvbjpob3ZlciB7XHJcbiAgYmFja2dyb3VuZC1jb2xvcjogIzFkNGY4NTtcclxufVxyXG5cclxuLmZlYXR1cmVzIHVsIHtcclxuICBtYXJnaW46IDFyZW0gMDtcclxuICBwYWRkaW5nLWxlZnQ6IDJyZW07XHJcbn1cclxuXHJcbi5mZWF0dXJlcyBsaSB7XHJcbiAgbWFyZ2luLWJvdHRvbTogMC41cmVtO1xyXG59XHJcblxyXG4uYXBwLWZvb3RlciB7XHJcbiAgYmFja2dyb3VuZC1jb2xvcjogIzJjM2U1MDtcclxuICBjb2xvcjogd2hpdGU7XHJcbiAgdGV4dC1hbGlnbjogY2VudGVyO1xyXG4gIHBhZGRpbmc6IDFyZW07XHJcbiAgcG9zaXRpb246IGZpeGVkO1xyXG4gIGJvdHRvbTogMDtcclxuICB3aWR0aDogMTAwJTtcclxuICBoZWlnaHQ6IDQwcHg7XHJcbn0iXX0= */\n/*# sourceMappingURL=data:application/json;charset=utf-8;base64,eyJ2ZXJzaW9uIjozLCJzb3VyY2VzIjpbIndlYnBhY2s6Ly8uL3NyYy9hcHAvYXBwLmNvbXBvbmVudC5zY3NzIl0sIm5hbWVzIjpbXSwibWFwcGluZ3MiOiJBQUFBLDRCQUFBO0FBRUE7RUFDRSx5QkFBQTtFQUNBLG9CQUFBO0VBQ0EsYUFBQTtFQUNBLG1CQUFBO0FBQUY7O0FBR0E7RUFDRSxZQUFBO0VBQ0Esa0JBQUE7RUFDQSxpQkFBQTtFQUNBLG1CQUFBO0FBQUY7O0FBR0E7RUFDRSxjQUFBO0FBQUY7O0FBR0E7RUFDRSxZQUFBO0VBQ0EscUJBQUE7RUFDQSxpQkFBQTtFQUNBLG9CQUFBO0VBQ0Esa0JBQUE7RUFDQSxpQ0FBQTtBQUFGOztBQUdBO0VBQ0UseUJBQUE7QUFBRjs7QUFHQTtFQUNFLGtCQUFBO0VBQ0EsaUJBQUE7QUFBRjs7QUFHQTtFQUNFLG9CQUFBO0VBQ0EsU0FBQTtFQUNBLGtCQUFBO0VBQ0EsdUJBQUE7RUFDQSxZQUFBO0VBQ0EsZUFBQTtFQUNBLGFBQUE7QUFBRjs7QUFHQTtFQUNFLHlCQUFBO0FBQUY7O0FBR0E7RUFDRSxrQkFBQTtFQUNBLFNBQUE7RUFDQSxPQUFBO0VBQ0EsV0FBQTtFQUNBLGFBQUE7RUFDQSxzQkFBQTtFQUNBLGdCQUFBO0VBQ0EsZ0JBQUE7RUFDQSxrQkFBQTtFQUNBLHlCQUFBO0VBQ0EsMENBQUE7QUFBRjs7QUFHQTtFQUNFLGNBQUE7RUFDQSxtQkFBQTtBQUFGOztBQUdBO0VBQ0UsaUJBQUE7RUFDQSx1QkFBQTtFQUNBLFNBQUE7RUFDQSxrQkFBQTtFQUNBLHlCQUFBO0VBQ0EsWUFBQTtFQUNBLGVBQUE7RUFDQSxlQUFBO0FBQUY7O0FBR0E7RUFDRSx5QkFBQTtBQUFGOztBQUdBO0VBQ0UseUJBQUE7RUFDQSxZQUFBO0VBQ0EsYUFBQTtFQUNBLGFBQUE7RUFDQSw4QkFBQTtFQUNBLG1CQUFBO0FBQUY7O0FBR0E7RUFDRSxTQUFBO0FBQUY7O0FBR0E7RUFDRSxZQUFBO0VBQ0EscUJBQUE7RUFDQSxpQkFBQTtFQUNBLG9CQUFBO0VBQ0Esa0JBQUE7RUFDQSxpQ0FBQTtBQUFGOztBQUdBO0VBQ0UseUJBQUE7QUFBRjs7QUFHQTtFQUNFLGFBQUE7RUFDQSxpQkFBQTtFQUNBLGNBQUE7QUFBRjs7QUFHQTtFQUNFLHVCQUFBO0VBQ0Esc0JBQUE7RUFDQSxTQUFBO0VBQ0Esa0JBQUE7RUFDQSx5QkFBQTtFQUNBLFdBQUE7RUFDQSxpQkFBQTtFQUNBLGdCQUFBO0VBQ0EsZUFBQTtBQUFGOztBQUdBO0VBQ0UseUJBQUE7QUFBRjs7QUFHQTtFQUNFLGNBQUE7RUFDQSxrQkFBQTtBQUFGOztBQUdBO0VBQ0UscUJBQUE7QUFBRjs7QUFHQTtFQUNFLHlCQUFBO0VBQ0EsWUFBQTtFQUNBLGtCQUFBO0VBQ0EsYUFBQTtFQUNBLGVBQUE7RUFDQSxTQUFBO0VBQ0EsV0FBQTtFQUNBLFlBQUE7QUFBRjtBQUNBLDQ1S0FBNDVLIiwic291cmNlc0NvbnRlbnQiOlsiLyogTWFpbiBBcHBsaWNhdGlvbiBTdHlsZXMgKi9cclxuXHJcbi5hcHAtbmF2aWdhdGlvbiB7XHJcbiAgYmFja2dyb3VuZC1jb2xvcjogIzJjM2U1MDtcclxuICBwYWRkaW5nOiAwLjVyZW0gMXJlbTtcclxuICBkaXNwbGF5OiBmbGV4O1xyXG4gIGFsaWduLWl0ZW1zOiBjZW50ZXI7XHJcbn1cclxuXHJcbi5hcHAtdGl0bGUge1xyXG4gIGNvbG9yOiB3aGl0ZTtcclxuICBmb250LXNpemU6IDEuMjVyZW07XHJcbiAgZm9udC13ZWlnaHQ6IGJvbGQ7XHJcbiAgd2hpdGUtc3BhY2U6IG5vd3JhcDtcclxufVxyXG5cclxuLm5hdi1zcGFjZXIge1xyXG4gIGZsZXg6IDEgMSBhdXRvO1xyXG59XHJcblxyXG4uYXBwLW5hdmlnYXRpb24gYSB7XHJcbiAgY29sb3I6IHdoaXRlO1xyXG4gIHRleHQtZGVjb3JhdGlvbjogbm9uZTtcclxuICBtYXJnaW4tbGVmdDogMXJlbTtcclxuICBwYWRkaW5nOiAwLjVyZW0gMXJlbTtcclxuICBib3JkZXItcmFkaXVzOiA0cHg7XHJcbiAgdHJhbnNpdGlvbjogYmFja2dyb3VuZC1jb2xvciAwLjNzO1xyXG59XHJcblxyXG4uYXBwLW5hdmlnYXRpb24gYTpob3ZlciB7XHJcbiAgYmFja2dyb3VuZC1jb2xvcjogIzM0NDk1ZTtcclxufVxyXG5cclxuLm5hdi1tZW51IHtcclxuICBwb3NpdGlvbjogcmVsYXRpdmU7XHJcbiAgbWFyZ2luLWxlZnQ6IDFyZW07XHJcbn1cclxuXHJcbi5uYXYtbWVudS1idXR0b24ge1xyXG4gIHBhZGRpbmc6IDAuNXJlbSAxcmVtO1xyXG4gIGJvcmRlcjogMDtcclxuICBib3JkZXItcmFkaXVzOiA0cHg7XHJcbiAgYmFja2dyb3VuZDogdHJhbnNwYXJlbnQ7XHJcbiAgY29sb3I6IHdoaXRlO1xyXG4gIGN1cnNvcjogcG9pbnRlcjtcclxuICBmb250OiBpbmhlcml0O1xyXG59XHJcblxyXG4ubmF2LW1lbnUtYnV0dG9uOmhvdmVyIHtcclxuICBiYWNrZ3JvdW5kLWNvbG9yOiAjMzQ0OTVlO1xyXG59XHJcblxyXG4ubmF2LW1lbnUtaXRlbXMge1xyXG4gIHBvc2l0aW9uOiBhYnNvbHV0ZTtcclxuICB0b3A6IDEwMCU7XHJcbiAgbGVmdDogMDtcclxuICB6LWluZGV4OiAyMDtcclxuICBkaXNwbGF5OiBmbGV4O1xyXG4gIGZsZXgtZGlyZWN0aW9uOiBjb2x1bW47XHJcbiAgbWluLXdpZHRoOiAxMnJlbTtcclxuICBwYWRkaW5nOiAwLjI1cmVtO1xyXG4gIGJvcmRlci1yYWRpdXM6IDRweDtcclxuICBiYWNrZ3JvdW5kLWNvbG9yOiAjMmMzZTUwO1xyXG4gIGJveC1zaGFkb3c6IDAgNHB4IDEycHggcmdiYSgwLCAwLCAwLCAwLjM1KTtcclxufVxyXG5cclxuLm5hdi1tZW51LWl0ZW1zIGEge1xyXG4gIG1hcmdpbi1sZWZ0OiAwO1xyXG4gIHdoaXRlLXNwYWNlOiBub3dyYXA7XHJcbn1cclxuXHJcbi50aGVtZS10b2dnbGUge1xyXG4gIG1hcmdpbi1sZWZ0OiAxcmVtO1xyXG4gIHBhZGRpbmc6IDAuNXJlbSAwLjc1cmVtO1xyXG4gIGJvcmRlcjogMDtcclxuICBib3JkZXItcmFkaXVzOiA0cHg7XHJcbiAgYmFja2dyb3VuZC1jb2xvcjogIzM0OThkYjtcclxuICBjb2xvcjogd2hpdGU7XHJcbiAgY3Vyc29yOiBwb2ludGVyO1xyXG4gIGZvbnQtc2l6ZTogMXJlbTtcclxufVxyXG5cclxuLnRoZW1lLXRvZ2dsZTpob3ZlciB7XHJcbiAgYmFja2dyb3VuZC1jb2xvcjogIzI5ODBiOTtcclxufVxyXG5cclxuLmFwcC1oZWFkZXIge1xyXG4gIGJhY2tncm91bmQtY29sb3I6ICMyYzNlNTA7XHJcbiAgY29sb3I6IHdoaXRlO1xyXG4gIHBhZGRpbmc6IDFyZW07XHJcbiAgZGlzcGxheTogZmxleDtcclxuICBqdXN0aWZ5LWNvbnRlbnQ6IHNwYWNlLWJldHdlZW47XHJcbiAgYWxpZ24taXRlbXM6IGNlbnRlcjtcclxufVxyXG5cclxuLmFwcC1oZWFkZXIgaDEge1xyXG4gIG1hcmdpbjogMDtcclxufVxyXG5cclxuLmFwcC1oZWFkZXIgbmF2IGEge1xyXG4gIGNvbG9yOiB3aGl0ZTtcclxuICB0ZXh0LWRlY29yYXRpb246IG5vbmU7XHJcbiAgbWFyZ2luLWxlZnQ6IDFyZW07XHJcbiAgcGFkZGluZzogMC41cmVtIDFyZW07XHJcbiAgYm9yZGVyLXJhZGl1czogNHB4O1xyXG4gIHRyYW5zaXRpb246IGJhY2tncm91bmQtY29sb3IgMC4zcztcclxufVxyXG5cclxuLmFwcC1oZWFkZXIgbmF2IGE6aG92ZXIge1xyXG4gIGJhY2tncm91bmQtY29sb3I6ICMzNDQ5NWU7XHJcbn1cclxuXHJcbi5tYWluLWNvbnRlbnQge1xyXG4gIHBhZGRpbmc6IDJyZW07XHJcbiAgbWF4LXdpZHRoOiAxMjAwcHg7XHJcbiAgbWFyZ2luOiAwIGF1dG87XHJcbn1cclxuXHJcbi5zdGFydC1nYW1lLWJ1dHRvbiB7XHJcbiAgbWFyZ2luOiAwLjVyZW0gMCAxLjVyZW07XHJcbiAgcGFkZGluZzogMC44cmVtIDEuNnJlbTtcclxuICBib3JkZXI6IDA7XHJcbiAgYm9yZGVyLXJhZGl1czogNnB4O1xyXG4gIGJhY2tncm91bmQtY29sb3I6ICMyNTYzYTY7XHJcbiAgY29sb3I6ICNmZmY7XHJcbiAgZm9udC1zaXplOiAxLjFyZW07XHJcbiAgZm9udC13ZWlnaHQ6IDYwMDtcclxuICBjdXJzb3I6IHBvaW50ZXI7XHJcbn1cclxuXHJcbi5zdGFydC1nYW1lLWJ1dHRvbjpob3ZlciB7XHJcbiAgYmFja2dyb3VuZC1jb2xvcjogIzFkNGY4NTtcclxufVxyXG5cclxuLmZlYXR1cmVzIHVsIHtcclxuICBtYXJnaW46IDFyZW0gMDtcclxuICBwYWRkaW5nLWxlZnQ6IDJyZW07XHJcbn1cclxuXHJcbi5mZWF0dXJlcyBsaSB7XHJcbiAgbWFyZ2luLWJvdHRvbTogMC41cmVtO1xyXG59XHJcblxyXG4uYXBwLWZvb3RlciB7XHJcbiAgYmFja2dyb3VuZC1jb2xvcjogIzJjM2U1MDtcclxuICBjb2xvcjogd2hpdGU7XHJcbiAgdGV4dC1hbGlnbjogY2VudGVyO1xyXG4gIHBhZGRpbmc6IDFyZW07XHJcbiAgcG9zaXRpb246IGZpeGVkO1xyXG4gIGJvdHRvbTogMDtcclxuICB3aWR0aDogMTAwJTtcclxuICBoZWlnaHQ6IDQwcHg7XHJcbn0iXSwic291cmNlUm9vdCI6IiJ9 */"]
  });
}

/***/ },

/***/ 635
/*!*******************************!*\
  !*** ./src/app/app.module.ts ***!
  \*******************************/
(__unused_webpack_module, __webpack_exports__, __webpack_require__) {

__webpack_require__.r(__webpack_exports__);
/* harmony export */ __webpack_require__.d(__webpack_exports__, {
/* harmony export */   AppModule: () => (/* binding */ AppModule)
/* harmony export */ });
/* harmony import */ var _angular_platform_browser__WEBPACK_IMPORTED_MODULE_0__ = __webpack_require__(/*! @angular/platform-browser */ 4967);
/* harmony import */ var _angular_common_http__WEBPACK_IMPORTED_MODULE_1__ = __webpack_require__(/*! @angular/common/http */ 698);
/* harmony import */ var _primeuix_themes_aura__WEBPACK_IMPORTED_MODULE_2__ = __webpack_require__(/*! @primeuix/themes/aura */ 9104);
/* harmony import */ var primeng_config__WEBPACK_IMPORTED_MODULE_3__ = __webpack_require__(/*! primeng/config */ 2746);
/* harmony import */ var _app_component__WEBPACK_IMPORTED_MODULE_4__ = __webpack_require__(/*! ./app.component */ 92);
/* harmony import */ var _home_component__WEBPACK_IMPORTED_MODULE_5__ = __webpack_require__(/*! ./home.component */ 9974);
/* harmony import */ var _game_page_game_page_component__WEBPACK_IMPORTED_MODULE_6__ = __webpack_require__(/*! ./game-page/game-page.component */ 6227);
/* harmony import */ var _database_overview_database_overview_component__WEBPACK_IMPORTED_MODULE_7__ = __webpack_require__(/*! ./database-overview/database-overview.component */ 9496);
/* harmony import */ var _card_area_preview_card_area_preview_component__WEBPACK_IMPORTED_MODULE_8__ = __webpack_require__(/*! ./card-area-preview/card-area-preview.component */ 1048);
/* harmony import */ var _game_page_game_page_module__WEBPACK_IMPORTED_MODULE_9__ = __webpack_require__(/*! ./game-page/game-page.module */ 7439);
/* harmony import */ var _database_overview_database_overview_module__WEBPACK_IMPORTED_MODULE_10__ = __webpack_require__(/*! ./database-overview/database-overview.module */ 7303);
/* harmony import */ var _card_area_preview_card_area_preview_module__WEBPACK_IMPORTED_MODULE_11__ = __webpack_require__(/*! ./card-area-preview/card-area-preview.module */ 9239);
/* harmony import */ var _shared_header_footer_header_footer_module__WEBPACK_IMPORTED_MODULE_12__ = __webpack_require__(/*! ./shared/header-footer/header-footer.module */ 4699);
/* harmony import */ var _deck_assignment_deck_assignment_module__WEBPACK_IMPORTED_MODULE_13__ = __webpack_require__(/*! ./deck-assignment/deck-assignment.module */ 2515);
/* harmony import */ var _angular_router__WEBPACK_IMPORTED_MODULE_14__ = __webpack_require__(/*! @angular/router */ 6264);
/* harmony import */ var _deck_assignment_deck_assignment_page_component__WEBPACK_IMPORTED_MODULE_15__ = __webpack_require__(/*! ./deck-assignment/deck-assignment-page.component */ 912);
/* harmony import */ var _endpoints_overview_endpoints_overview_module__WEBPACK_IMPORTED_MODULE_16__ = __webpack_require__(/*! ./endpoints-overview/endpoints-overview.module */ 5117);
/* harmony import */ var _endpoints_overview_endpoints_overview_component__WEBPACK_IMPORTED_MODULE_17__ = __webpack_require__(/*! ./endpoints-overview/endpoints-overview.component */ 7754);
/* harmony import */ var _angular_core__WEBPACK_IMPORTED_MODULE_18__ = __webpack_require__(/*! @angular/core */ 6124);
/* harmony import */ var _angular_core__WEBPACK_IMPORTED_MODULE_19__ = __webpack_require__(/*! @angular/core */ 4363);




















const routes = [{
  path: '',
  component: _home_component__WEBPACK_IMPORTED_MODULE_5__.HomeComponent
}, {
  path: 'cmdgame',
  component: _game_page_game_page_component__WEBPACK_IMPORTED_MODULE_6__.GamePageComponent
}, {
  path: 'database-overview',
  component: _database_overview_database_overview_component__WEBPACK_IMPORTED_MODULE_7__.DatabaseOverviewComponent
}, {
  path: 'deckassignment',
  component: _deck_assignment_deck_assignment_page_component__WEBPACK_IMPORTED_MODULE_15__.DeckAssignmentPageComponent
}, {
  path: 'cardAreaPreview',
  component: _card_area_preview_card_area_preview_component__WEBPACK_IMPORTED_MODULE_8__.CardAreaPreviewComponent
}, {
  path: 'endpoints-overview',
  component: _endpoints_overview_endpoints_overview_component__WEBPACK_IMPORTED_MODULE_17__.EndpointsOverviewComponent
}, {
  path: '**',
  redirectTo: ''
}];
class AppModule {
  static ɵfac = function AppModule_Factory(__ngFactoryType__) {
    return new (__ngFactoryType__ || AppModule)();
  };
  static ɵmod = /*@__PURE__*/_angular_core__WEBPACK_IMPORTED_MODULE_18__["ɵɵdefineNgModule"]({
    type: AppModule,
    bootstrap: [_app_component__WEBPACK_IMPORTED_MODULE_4__.AppComponent]
  });
  static ɵinj = /*@__PURE__*/_angular_core__WEBPACK_IMPORTED_MODULE_19__["ɵɵdefineInjector"]({
    providers: [(0,_angular_common_http__WEBPACK_IMPORTED_MODULE_1__.provideHttpClient)((0,_angular_common_http__WEBPACK_IMPORTED_MODULE_1__.withInterceptorsFromDi)()), (0,primeng_config__WEBPACK_IMPORTED_MODULE_3__.providePrimeNG)({
      theme: {
        preset: _primeuix_themes_aura__WEBPACK_IMPORTED_MODULE_2__["default"],
        options: {
          darkModeSelector: '.dark-mode'
        }
      }
    })],
    imports: [_angular_platform_browser__WEBPACK_IMPORTED_MODULE_0__.BrowserModule, _game_page_game_page_module__WEBPACK_IMPORTED_MODULE_9__.GamePageModule, _database_overview_database_overview_module__WEBPACK_IMPORTED_MODULE_10__.DatabaseOverviewModule, _card_area_preview_card_area_preview_module__WEBPACK_IMPORTED_MODULE_11__.CardAreaPreviewModule, _deck_assignment_deck_assignment_module__WEBPACK_IMPORTED_MODULE_13__.DeckAssignmentModule, _endpoints_overview_endpoints_overview_module__WEBPACK_IMPORTED_MODULE_16__.EndpointsOverviewModule, _shared_header_footer_header_footer_module__WEBPACK_IMPORTED_MODULE_12__.HeaderFooterModule, _angular_router__WEBPACK_IMPORTED_MODULE_14__.RouterModule.forRoot(routes)]
  });
}
(function () {
  (typeof ngJitMode === "undefined" || ngJitMode) && _angular_core__WEBPACK_IMPORTED_MODULE_18__["ɵɵsetNgModuleScope"](AppModule, {
    declarations: [_app_component__WEBPACK_IMPORTED_MODULE_4__.AppComponent, _home_component__WEBPACK_IMPORTED_MODULE_5__.HomeComponent],
    imports: [_angular_platform_browser__WEBPACK_IMPORTED_MODULE_0__.BrowserModule, _game_page_game_page_module__WEBPACK_IMPORTED_MODULE_9__.GamePageModule, _database_overview_database_overview_module__WEBPACK_IMPORTED_MODULE_10__.DatabaseOverviewModule, _card_area_preview_card_area_preview_module__WEBPACK_IMPORTED_MODULE_11__.CardAreaPreviewModule, _deck_assignment_deck_assignment_module__WEBPACK_IMPORTED_MODULE_13__.DeckAssignmentModule, _endpoints_overview_endpoints_overview_module__WEBPACK_IMPORTED_MODULE_16__.EndpointsOverviewModule, _shared_header_footer_header_footer_module__WEBPACK_IMPORTED_MODULE_12__.HeaderFooterModule, _angular_router__WEBPACK_IMPORTED_MODULE_14__.RouterModule]
  });
})();

/***/ },

/***/ 1048
/*!******************************************************************!*\
  !*** ./src/app/card-area-preview/card-area-preview.component.ts ***!
  \******************************************************************/
(__unused_webpack_module, __webpack_exports__, __webpack_require__) {

__webpack_require__.r(__webpack_exports__);
/* harmony export */ __webpack_require__.d(__webpack_exports__, {
/* harmony export */   CardAreaPreviewComponent: () => (/* binding */ CardAreaPreviewComponent)
/* harmony export */ });
/* harmony import */ var _entities_Card__WEBPACK_IMPORTED_MODULE_0__ = __webpack_require__(/*! ../../entities/Card */ 2116);
/* harmony import */ var _angular_core__WEBPACK_IMPORTED_MODULE_1__ = __webpack_require__(/*! @angular/core */ 6124);
/* harmony import */ var _shared_card_area_card_area_component__WEBPACK_IMPORTED_MODULE_2__ = __webpack_require__(/*! ../shared/card-area/card-area.component */ 7952);
/* harmony import */ var _shared_card_detail_viewer_card_detail_viewer_component__WEBPACK_IMPORTED_MODULE_3__ = __webpack_require__(/*! ../shared/card-detail-viewer/card-detail-viewer.component */ 196);
/* harmony import */ var _shared_header_footer_header_footer_component__WEBPACK_IMPORTED_MODULE_4__ = __webpack_require__(/*! ../shared/header-footer/header-footer.component */ 2012);





class CardAreaPreviewComponent {
  cards = [new _entities_Card__WEBPACK_IMPORTED_MODULE_0__.Card('Sol Ring', 'Tap: Add two colorless mana.', '{1}', ['Artifact']), new _entities_Card__WEBPACK_IMPORTED_MODULE_0__.Card('Lightning Bolt', 'Deal 3 damage to any target.', '{R}', ['Instant']), new _entities_Card__WEBPACK_IMPORTED_MODULE_0__.Card('Serra Angel', 'Flying, vigilance.', '{3}{W}{W}', ['Creature'], 4, 4), new _entities_Card__WEBPACK_IMPORTED_MODULE_0__.Card('Llanowar Elves', 'Tap: Add G.', '{G}', ['Creature'], 1, 1), new _entities_Card__WEBPACK_IMPORTED_MODULE_0__.Card('Counterspell', 'Counter target spell.', '{U}{U}', ['Instant']), new _entities_Card__WEBPACK_IMPORTED_MODULE_0__.Card('Command Tower', 'Add one mana of any color in your commander’s color identity.', '', ['Land']), new _entities_Card__WEBPACK_IMPORTED_MODULE_0__.Card('Swords to Plowshares', 'Exile target creature.', '{W}', ['Instant']), new _entities_Card__WEBPACK_IMPORTED_MODULE_0__.Card('Arcane Signet', 'Tap: Add one mana of any color in your commander’s color identity.', '{2}', ['Artifact']), new _entities_Card__WEBPACK_IMPORTED_MODULE_0__.Card('Doom Blade', 'Destroy target nonblack creature.', '{1}{B}', ['Instant']), new _entities_Card__WEBPACK_IMPORTED_MODULE_0__.Card('Shivan Dragon', 'Flying. {R}: Shivan Dragon gets +1/+0 until end of turn.', '{4}{R}{R}', ['Creature'], 5, 5)];
  selectedCard = null;
  selectedPlayerName = '';
  selectCard(card) {
    this.selectedCard = card;
    this.selectedPlayerName = 'Demonstration';
  }
  static ɵfac = function CardAreaPreviewComponent_Factory(__ngFactoryType__) {
    return new (__ngFactoryType__ || CardAreaPreviewComponent)();
  };
  static ɵcmp = /*@__PURE__*/_angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵdefineComponent"]({
    type: CardAreaPreviewComponent,
    selectors: [["app-card-area-preview"]],
    standalone: false,
    decls: 6,
    vars: 7,
    consts: [[1, "preview-layout"], ["aria-label", "Card area demonstration", 1, "card-area-panel"], ["areaTitle", "Demonstration", "playerName", "Demonstration", 3, "cardSelected", "expanded", "cards", "playerHand", "selectedCard"], ["aria-label", "Selected card details", 1, "detail-view"], [3, "card", "playerName", "battlefieldCards"]],
    template: function CardAreaPreviewComponent_Template(rf, ctx) {
      if (rf & 1) {
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelement"](0, "app-header-footer");
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementStart"](1, "main", 0)(2, "section", 1)(3, "app-card-area", 2);
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵlistener"]("cardSelected", function CardAreaPreviewComponent_Template_app_card_area_cardSelected_3_listener($event) {
          return ctx.selectCard($event);
        });
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementEnd"]()();
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementStart"](4, "aside", 3);
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelement"](5, "app-card-detail-viewer", 4);
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementEnd"]()();
      }
      if (rf & 2) {
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵadvance"](3);
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵproperty"]("expanded", true)("cards", ctx.cards)("playerHand", ctx.cards)("selectedCard", ctx.selectedCard);
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵadvance"](2);
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵproperty"]("card", ctx.selectedCard)("playerName", ctx.selectedPlayerName)("battlefieldCards", ctx.cards);
      }
    },
    dependencies: [_shared_card_area_card_area_component__WEBPACK_IMPORTED_MODULE_2__.CardAreaComponent, _shared_card_detail_viewer_card_detail_viewer_component__WEBPACK_IMPORTED_MODULE_3__.CardDetailViewerComponent, _shared_header_footer_header_footer_component__WEBPACK_IMPORTED_MODULE_4__.HeaderFooterComponent],
    styles: ["[_nghost-%COMP%] {\n  display: block;\n}\n\n.preview-layout[_ngcontent-%COMP%] {\n  box-sizing: border-box;\n  display: grid;\n  grid-template-columns: minmax(0, 3fr) minmax(240px, 1fr);\n  align-items: center;\n  gap: 1rem;\n  min-height: calc(100vh - 200px);\n  padding: 1rem;\n}\n\n.card-area-panel[_ngcontent-%COMP%] {\n  display: flex;\n  align-items: center;\n  min-width: 0;\n  min-height: 100%;\n}\n\n.card-area-panel[_ngcontent-%COMP%]   app-card-area[_ngcontent-%COMP%] {\n  width: 100%;\n}\n\n.detail-view[_ngcontent-%COMP%] {\n  display: flex;\n  flex-direction: column;\n  min-width: 0;\n  max-height: calc(100vh - 220px);\n  overflow-x: hidden;\n  overflow-y: auto;\n}\n\n@media (max-width: 760px) {\n  .preview-layout[_ngcontent-%COMP%] {\n    grid-template-columns: minmax(0, 1fr);\n    align-items: start;\n  }\n  .detail-view[_ngcontent-%COMP%] {\n    max-height: none;\n  }\n}\n/*# sourceMappingURL=data:application/json;base64,eyJ2ZXJzaW9uIjozLCJzb3VyY2VzIjpbImNhcmQtYXJlYS1wcmV2aWV3LmNvbXBvbmVudC5zY3NzIl0sIm5hbWVzIjpbXSwibWFwcGluZ3MiOiJBQUFBO0VBQ0UsY0FBQTtBQUNGOztBQUVBO0VBQ0Usc0JBQUE7RUFDQSxhQUFBO0VBQ0Esd0RBQUE7RUFDQSxtQkFBQTtFQUNBLFNBQUE7RUFDQSwrQkFBQTtFQUNBLGFBQUE7QUFDRjs7QUFFQTtFQUNFLGFBQUE7RUFDQSxtQkFBQTtFQUNBLFlBQUE7RUFDQSxnQkFBQTtBQUNGOztBQUVBO0VBQ0UsV0FBQTtBQUNGOztBQUVBO0VBQ0UsYUFBQTtFQUNBLHNCQUFBO0VBQ0EsWUFBQTtFQUNBLCtCQUFBO0VBQ0Esa0JBQUE7RUFDQSxnQkFBQTtBQUNGOztBQUVBO0VBQ0U7SUFDRSxxQ0FBQTtJQUNBLGtCQUFBO0VBQ0Y7RUFFQTtJQUNFLGdCQUFBO0VBQUY7QUFDRiIsImZpbGUiOiJjYXJkLWFyZWEtcHJldmlldy5jb21wb25lbnQuc2NzcyIsInNvdXJjZXNDb250ZW50IjpbIjpob3N0IHtcclxuICBkaXNwbGF5OiBibG9jaztcclxufVxyXG5cclxuLnByZXZpZXctbGF5b3V0IHtcclxuICBib3gtc2l6aW5nOiBib3JkZXItYm94O1xyXG4gIGRpc3BsYXk6IGdyaWQ7XHJcbiAgZ3JpZC10ZW1wbGF0ZS1jb2x1bW5zOiBtaW5tYXgoMCwgM2ZyKSBtaW5tYXgoMjQwcHgsIDFmcik7XHJcbiAgYWxpZ24taXRlbXM6IGNlbnRlcjtcclxuICBnYXA6IDFyZW07XHJcbiAgbWluLWhlaWdodDogY2FsYygxMDB2aCAtIDIwMHB4KTtcclxuICBwYWRkaW5nOiAxcmVtO1xyXG59XHJcblxyXG4uY2FyZC1hcmVhLXBhbmVsIHtcclxuICBkaXNwbGF5OiBmbGV4O1xyXG4gIGFsaWduLWl0ZW1zOiBjZW50ZXI7XHJcbiAgbWluLXdpZHRoOiAwO1xyXG4gIG1pbi1oZWlnaHQ6IDEwMCU7XHJcbn1cclxuXHJcbi5jYXJkLWFyZWEtcGFuZWwgYXBwLWNhcmQtYXJlYSB7XHJcbiAgd2lkdGg6IDEwMCU7XHJcbn1cclxuXHJcbi5kZXRhaWwtdmlldyB7XHJcbiAgZGlzcGxheTogZmxleDtcclxuICBmbGV4LWRpcmVjdGlvbjogY29sdW1uO1xyXG4gIG1pbi13aWR0aDogMDtcclxuICBtYXgtaGVpZ2h0OiBjYWxjKDEwMHZoIC0gMjIwcHgpO1xyXG4gIG92ZXJmbG93LXg6IGhpZGRlbjtcclxuICBvdmVyZmxvdy15OiBhdXRvO1xyXG59XHJcblxyXG5AbWVkaWEgKG1heC13aWR0aDogNzYwcHgpIHtcclxuICAucHJldmlldy1sYXlvdXQge1xyXG4gICAgZ3JpZC10ZW1wbGF0ZS1jb2x1bW5zOiBtaW5tYXgoMCwgMWZyKTtcclxuICAgIGFsaWduLWl0ZW1zOiBzdGFydDtcclxuICB9XHJcblxyXG4gIC5kZXRhaWwtdmlldyB7XHJcbiAgICBtYXgtaGVpZ2h0OiBub25lO1xyXG4gIH1cclxufVxyXG4iXX0= */\n/*# sourceMappingURL=data:application/json;charset=utf-8;base64,eyJ2ZXJzaW9uIjozLCJzb3VyY2VzIjpbIndlYnBhY2s6Ly8uL3NyYy9hcHAvY2FyZC1hcmVhLXByZXZpZXcvY2FyZC1hcmVhLXByZXZpZXcuY29tcG9uZW50LnNjc3MiXSwibmFtZXMiOltdLCJtYXBwaW5ncyI6IkFBQUE7RUFDRSxjQUFBO0FBQ0Y7O0FBRUE7RUFDRSxzQkFBQTtFQUNBLGFBQUE7RUFDQSx3REFBQTtFQUNBLG1CQUFBO0VBQ0EsU0FBQTtFQUNBLCtCQUFBO0VBQ0EsYUFBQTtBQUNGOztBQUVBO0VBQ0UsYUFBQTtFQUNBLG1CQUFBO0VBQ0EsWUFBQTtFQUNBLGdCQUFBO0FBQ0Y7O0FBRUE7RUFDRSxXQUFBO0FBQ0Y7O0FBRUE7RUFDRSxhQUFBO0VBQ0Esc0JBQUE7RUFDQSxZQUFBO0VBQ0EsK0JBQUE7RUFDQSxrQkFBQTtFQUNBLGdCQUFBO0FBQ0Y7O0FBRUE7RUFDRTtJQUNFLHFDQUFBO0lBQ0Esa0JBQUE7RUFDRjtFQUVBO0lBQ0UsZ0JBQUE7RUFBRjtBQUNGO0FBQ0Esb3dEQUFvd0QiLCJzb3VyY2VzQ29udGVudCI6WyI6aG9zdCB7XHJcbiAgZGlzcGxheTogYmxvY2s7XHJcbn1cclxuXHJcbi5wcmV2aWV3LWxheW91dCB7XHJcbiAgYm94LXNpemluZzogYm9yZGVyLWJveDtcclxuICBkaXNwbGF5OiBncmlkO1xyXG4gIGdyaWQtdGVtcGxhdGUtY29sdW1uczogbWlubWF4KDAsIDNmcikgbWlubWF4KDI0MHB4LCAxZnIpO1xyXG4gIGFsaWduLWl0ZW1zOiBjZW50ZXI7XHJcbiAgZ2FwOiAxcmVtO1xyXG4gIG1pbi1oZWlnaHQ6IGNhbGMoMTAwdmggLSAyMDBweCk7XHJcbiAgcGFkZGluZzogMXJlbTtcclxufVxyXG5cclxuLmNhcmQtYXJlYS1wYW5lbCB7XHJcbiAgZGlzcGxheTogZmxleDtcclxuICBhbGlnbi1pdGVtczogY2VudGVyO1xyXG4gIG1pbi13aWR0aDogMDtcclxuICBtaW4taGVpZ2h0OiAxMDAlO1xyXG59XHJcblxyXG4uY2FyZC1hcmVhLXBhbmVsIGFwcC1jYXJkLWFyZWEge1xyXG4gIHdpZHRoOiAxMDAlO1xyXG59XHJcblxyXG4uZGV0YWlsLXZpZXcge1xyXG4gIGRpc3BsYXk6IGZsZXg7XHJcbiAgZmxleC1kaXJlY3Rpb246IGNvbHVtbjtcclxuICBtaW4td2lkdGg6IDA7XHJcbiAgbWF4LWhlaWdodDogY2FsYygxMDB2aCAtIDIyMHB4KTtcclxuICBvdmVyZmxvdy14OiBoaWRkZW47XHJcbiAgb3ZlcmZsb3cteTogYXV0bztcclxufVxyXG5cclxuQG1lZGlhIChtYXgtd2lkdGg6IDc2MHB4KSB7XHJcbiAgLnByZXZpZXctbGF5b3V0IHtcclxuICAgIGdyaWQtdGVtcGxhdGUtY29sdW1uczogbWlubWF4KDAsIDFmcik7XHJcbiAgICBhbGlnbi1pdGVtczogc3RhcnQ7XHJcbiAgfVxyXG5cclxuICAuZGV0YWlsLXZpZXcge1xyXG4gICAgbWF4LWhlaWdodDogbm9uZTtcclxuICB9XHJcbn1cclxuIl0sInNvdXJjZVJvb3QiOiIifQ== */"]
  });
}

/***/ },

/***/ 9239
/*!***************************************************************!*\
  !*** ./src/app/card-area-preview/card-area-preview.module.ts ***!
  \***************************************************************/
(__unused_webpack_module, __webpack_exports__, __webpack_require__) {

__webpack_require__.r(__webpack_exports__);
/* harmony export */ __webpack_require__.d(__webpack_exports__, {
/* harmony export */   CardAreaPreviewModule: () => (/* binding */ CardAreaPreviewModule)
/* harmony export */ });
/* harmony import */ var _angular_common__WEBPACK_IMPORTED_MODULE_0__ = __webpack_require__(/*! @angular/common */ 9748);
/* harmony import */ var _card_area_preview_component__WEBPACK_IMPORTED_MODULE_1__ = __webpack_require__(/*! ./card-area-preview.component */ 1048);
/* harmony import */ var _shared_card_area_card_area_module__WEBPACK_IMPORTED_MODULE_2__ = __webpack_require__(/*! ../shared/card-area/card-area.module */ 7487);
/* harmony import */ var _shared_card_detail_viewer_card_detail_viewer_module__WEBPACK_IMPORTED_MODULE_3__ = __webpack_require__(/*! ../shared/card-detail-viewer/card-detail-viewer.module */ 5571);
/* harmony import */ var _shared_header_footer_header_footer_module__WEBPACK_IMPORTED_MODULE_4__ = __webpack_require__(/*! ../shared/header-footer/header-footer.module */ 4699);
/* harmony import */ var _angular_core__WEBPACK_IMPORTED_MODULE_5__ = __webpack_require__(/*! @angular/core */ 6124);
/* harmony import */ var _angular_core__WEBPACK_IMPORTED_MODULE_6__ = __webpack_require__(/*! @angular/core */ 4363);






class CardAreaPreviewModule {
  static ɵfac = function CardAreaPreviewModule_Factory(__ngFactoryType__) {
    return new (__ngFactoryType__ || CardAreaPreviewModule)();
  };
  static ɵmod = /*@__PURE__*/_angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵdefineNgModule"]({
    type: CardAreaPreviewModule
  });
  static ɵinj = /*@__PURE__*/_angular_core__WEBPACK_IMPORTED_MODULE_6__["ɵɵdefineInjector"]({
    imports: [_angular_common__WEBPACK_IMPORTED_MODULE_0__.CommonModule, _shared_card_area_card_area_module__WEBPACK_IMPORTED_MODULE_2__.CardAreaModule, _shared_card_detail_viewer_card_detail_viewer_module__WEBPACK_IMPORTED_MODULE_3__.CardDetailViewerModule, _shared_header_footer_header_footer_module__WEBPACK_IMPORTED_MODULE_4__.HeaderFooterModule]
  });
}
(function () {
  (typeof ngJitMode === "undefined" || ngJitMode) && _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵsetNgModuleScope"](CardAreaPreviewModule, {
    declarations: [_card_area_preview_component__WEBPACK_IMPORTED_MODULE_1__.CardAreaPreviewComponent],
    imports: [_angular_common__WEBPACK_IMPORTED_MODULE_0__.CommonModule, _shared_card_area_card_area_module__WEBPACK_IMPORTED_MODULE_2__.CardAreaModule, _shared_card_detail_viewer_card_detail_viewer_module__WEBPACK_IMPORTED_MODULE_3__.CardDetailViewerModule, _shared_header_footer_header_footer_module__WEBPACK_IMPORTED_MODULE_4__.HeaderFooterModule],
    exports: [_card_area_preview_component__WEBPACK_IMPORTED_MODULE_1__.CardAreaPreviewComponent]
  });
})();

/***/ },

/***/ 9496
/*!******************************************************************!*\
  !*** ./src/app/database-overview/database-overview.component.ts ***!
  \******************************************************************/
(__unused_webpack_module, __webpack_exports__, __webpack_require__) {

__webpack_require__.r(__webpack_exports__);
/* harmony export */ __webpack_require__.d(__webpack_exports__, {
/* harmony export */   DatabaseOverviewComponent: () => (/* binding */ DatabaseOverviewComponent)
/* harmony export */ });
/* harmony import */ var _angular_common_http__WEBPACK_IMPORTED_MODULE_0__ = __webpack_require__(/*! @angular/common/http */ 698);
/* harmony import */ var rxjs__WEBPACK_IMPORTED_MODULE_1__ = __webpack_require__(/*! rxjs */ 1873);
/* harmony import */ var _angular_core__WEBPACK_IMPORTED_MODULE_2__ = __webpack_require__(/*! @angular/core */ 6124);
/* harmony import */ var _import_service__WEBPACK_IMPORTED_MODULE_3__ = __webpack_require__(/*! ../import.service */ 8460);
/* harmony import */ var _angular_common__WEBPACK_IMPORTED_MODULE_4__ = __webpack_require__(/*! @angular/common */ 9748);
/* harmony import */ var _shared_header_footer_header_footer_component__WEBPACK_IMPORTED_MODULE_5__ = __webpack_require__(/*! ../shared/header-footer/header-footer.component */ 2012);






function DatabaseOverviewComponent_p_56_Template(rf, ctx) {
  if (rf & 1) {
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](0, "p", 12);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtext"](1);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]();
  }
  if (rf & 2) {
    const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵnextContext"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtextInterpolate"](ctx_r0.importMessage);
  }
}
function DatabaseOverviewComponent_p_57_Template(rf, ctx) {
  if (rf & 1) {
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](0, "p", 13);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtext"](1);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]();
  }
  if (rf & 2) {
    const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵnextContext"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtextInterpolate"](ctx_r0.importError);
  }
}
class DatabaseOverviewComponent {
  importService;
  cardCount = 0;
  playerCount = 0;
  potentialCommandersCount = 0;
  lastImportDate = 'never';
  cardsImported = 0;
  uniqueTypesImported = 0;
  importInProgress = false;
  importMessage = '';
  importError = '';
  preparedDeckFile = null;
  lastDeckImportDate = 'never';
  deckCardsImported = 0;
  deckUniqueTypesImported = 0;
  constructor(importService) {
    this.importService = importService;
  }
  ngOnInit() {
    this.loadDatabaseStats();
  }
  loadDatabaseStats() {
    ;(0,rxjs__WEBPACK_IMPORTED_MODULE_1__.forkJoin)({
      overview: this.importService.getDatabaseOverview(),
      deck: this.importService.getImportStats(true)
    }).subscribe({
      next: ({
        overview,
        deck
      }) => {
        this.cardCount = overview.cardCount;
        this.playerCount = overview.playerCount;
        this.potentialCommandersCount = overview.potentialCommandersCount;
        this.lastImportDate = overview.lastImportStats.importDate ?? 'never';
        this.cardsImported = overview.lastImportStats.cardsImported;
        this.uniqueTypesImported = overview.lastImportStats.uniqueTypesImported;
        this.lastDeckImportDate = deck.importDate ?? 'never';
        this.deckCardsImported = deck.cardsImported;
        this.deckUniqueTypesImported = deck.uniqueTypesImported;
      },
      error: error => this.importError = this.getErrorMessage(error)
    });
  }
  startImport() {
    this.importInProgress = true;
    this.importMessage = '';
    this.importError = '';
    this.importService.importCards(0).subscribe({
      next: response => {
        this.importMessage = response;
        this.importInProgress = false;
        this.loadDatabaseStats();
      },
      error: error => {
        this.importError = this.getErrorMessage(error);
        this.importInProgress = false;
      }
    });
  }
  onPrepareDeckFileChanged(event) {
    const input = event.target;
    if (input.files && input.files.length > 0) {
      this.preparedDeckFile = input.files[0];
    } else {
      this.preparedDeckFile = null;
    }
  }
  startDeckImport() {
    if (!this.preparedDeckFile) {
      this.importError = 'No prepared deck file selected.';
      return;
    }
    this.importInProgress = true;
    this.importMessage = '';
    this.importError = '';
    this.importService.importDeck(this.preparedDeckFile).subscribe({
      next: response => {
        this.importMessage = response;
        this.importInProgress = false;
        this.loadDatabaseStats();
      },
      error: error => {
        this.importError = this.getErrorMessage(error);
        this.importInProgress = false;
      }
    });
  }
  getErrorMessage(error) {
    if (error instanceof _angular_common_http__WEBPACK_IMPORTED_MODULE_0__.HttpErrorResponse) {
      return typeof error.error === 'string' ? error.error : error.message;
    }
    return error instanceof Error ? error.message : 'An unknown import error occurred.';
  }
  static ɵfac = function DatabaseOverviewComponent_Factory(__ngFactoryType__) {
    return new (__ngFactoryType__ || DatabaseOverviewComponent)(_angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵdirectiveInject"](_import_service__WEBPACK_IMPORTED_MODULE_3__.ImportService));
  };
  static ɵcmp = /*@__PURE__*/_angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵdefineComponent"]({
    type: DatabaseOverviewComponent,
    selectors: [["app-database-overview"]],
    standalone: false,
    decls: 83,
    vars: 15,
    consts: [[1, "main-content"], [1, "stats-container"], [1, "stats-table"], [1, "import-stats-container"], [1, "import-controls"], [1, "import-btn", 3, "click", "disabled"], ["type", "file", 1, "import-file", 3, "change", "disabled"], ["role", "status", 4, "ngIf"], ["role", "alert", 4, "ngIf"], [1, "import-decks-stats-container"], [1, "actions"], [1, "refresh-btn", 3, "click"], ["role", "status"], ["role", "alert"]],
    template: function DatabaseOverviewComponent_Template(rf, ctx) {
      if (rf & 1) {
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelement"](0, "app-header-footer");
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](1, "main", 0)(2, "h2");
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtext"](3, "Database Overview");
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](4, "div", 1)(5, "h3");
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtext"](6, "Database Statistics");
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](7, "table", 2)(8, "tr")(9, "td")(10, "strong");
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtext"](11, "Total Cards:");
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]()();
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](12, "td");
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtext"](13);
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]()();
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](14, "tr")(15, "td")(16, "strong");
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtext"](17, "Players:");
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]()();
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](18, "td");
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtext"](19);
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]()();
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](20, "tr")(21, "td")(22, "strong");
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtext"](23, "Potential Commanders (Creatures + Legendary):");
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]()();
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](24, "td");
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtext"](25);
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]()()()();
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](26, "div", 3)(27, "h3");
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtext"](28, "Last Import Attempt");
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](29, "table", 2)(30, "tr")(31, "td")(32, "strong");
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtext"](33, "Import Date:");
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]()();
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](34, "td");
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtext"](35);
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]()();
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](36, "tr")(37, "td")(38, "strong");
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtext"](39, "Cards Imported:");
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]()();
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](40, "td");
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtext"](41);
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]()();
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](42, "tr")(43, "td")(44, "strong");
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtext"](45, "Unique Types Imported:");
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]()();
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](46, "td");
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtext"](47);
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]()()()();
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](48, "div", 4)(49, "h3");
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtext"](50, "Import Controls");
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](51, "button", 5);
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵlistener"]("click", function DatabaseOverviewComponent_Template_button_click_51_listener() {
          return ctx.startImport();
        });
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtext"](52, " Start Full Import ");
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](53, "input", 6);
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵlistener"]("change", function DatabaseOverviewComponent_Template_input_change_53_listener($event) {
          return ctx.onPrepareDeckFileChanged($event);
        });
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](54, "button", 5);
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵlistener"]("click", function DatabaseOverviewComponent_Template_button_click_54_listener() {
          return ctx.startDeckImport();
        });
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtext"](55);
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]()();
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtemplate"](56, DatabaseOverviewComponent_p_56_Template, 2, 1, "p", 7)(57, DatabaseOverviewComponent_p_57_Template, 2, 1, "p", 8);
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](58, "div", 9)(59, "h3");
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtext"](60, "Last Deck Import Attempt");
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](61, "table", 2)(62, "tr")(63, "td")(64, "strong");
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtext"](65, "Import Date:");
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]()();
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](66, "td");
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtext"](67);
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]()();
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](68, "tr")(69, "td")(70, "strong");
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtext"](71, "Cards Imported:");
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]()();
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](72, "td");
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtext"](73);
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]()();
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](74, "tr")(75, "td")(76, "strong");
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtext"](77, "Unique Types Imported:");
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]()();
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](78, "td");
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtext"](79);
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]()()()();
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](80, "div", 10)(81, "button", 11);
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵlistener"]("click", function DatabaseOverviewComponent_Template_button_click_81_listener() {
          return ctx.loadDatabaseStats();
        });
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtext"](82, "Refresh Statistics");
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]()()();
      }
      if (rf & 2) {
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"](13);
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtextInterpolate"](ctx.cardCount);
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"](6);
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtextInterpolate"](ctx.playerCount);
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"](6);
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtextInterpolate"](ctx.potentialCommandersCount);
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"](10);
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtextInterpolate"](ctx.lastImportDate);
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"](6);
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtextInterpolate"](ctx.cardsImported);
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"](6);
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtextInterpolate"](ctx.uniqueTypesImported);
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"](4);
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵproperty"]("disabled", true);
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"](2);
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵproperty"]("disabled", ctx.importInProgress);
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵproperty"]("disabled", ctx.importInProgress);
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtextInterpolate1"](" ", ctx.importInProgress ? "Importing..." : "Start Deck Import", " ");
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵproperty"]("ngIf", ctx.importMessage);
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵproperty"]("ngIf", ctx.importError);
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"](10);
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtextInterpolate"](ctx.lastDeckImportDate);
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"](6);
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtextInterpolate"](ctx.deckCardsImported);
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"](6);
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtextInterpolate"](ctx.deckUniqueTypesImported);
      }
    },
    dependencies: [_angular_common__WEBPACK_IMPORTED_MODULE_4__.NgIf, _shared_header_footer_header_footer_component__WEBPACK_IMPORTED_MODULE_5__.HeaderFooterComponent],
    styles: ["\n.app-header[_ngcontent-%COMP%] {\n  background-color: #2c3e50;\n  color: white;\n  padding: 1rem;\n  display: flex;\n  justify-content: space-between;\n  align-items: center;\n}\n\n.app-header[_ngcontent-%COMP%]   h1[_ngcontent-%COMP%] {\n  margin: 0;\n}\n\n.app-header[_ngcontent-%COMP%]   nav[_ngcontent-%COMP%]   a[_ngcontent-%COMP%] {\n  color: white;\n  text-decoration: none;\n  margin-left: 1rem;\n  padding: 0.5rem 1rem;\n  border-radius: 4px;\n  transition: background-color 0.3s;\n}\n\n.app-header[_ngcontent-%COMP%]   nav[_ngcontent-%COMP%]   a[_ngcontent-%COMP%]:hover {\n  background-color: #34495e;\n}\n\n.main-content[_ngcontent-%COMP%] {\n  padding: 2rem;\n  max-width: 1200px;\n  margin: 0 auto;\n}\n\n.stats-container[_ngcontent-%COMP%], .import-stats-container[_ngcontent-%COMP%], .import-controls[_ngcontent-%COMP%] {\n  background-color: var(--theme-surface-muted);\n  color: var(--theme-text);\n  border-radius: 8px;\n  padding: 1rem;\n  margin-bottom: 2rem;\n}\n\n.stats-container[_ngcontent-%COMP%]   h3[_ngcontent-%COMP%], .import-stats-container[_ngcontent-%COMP%]   h3[_ngcontent-%COMP%], .import-controls[_ngcontent-%COMP%]   h3[_ngcontent-%COMP%] {\n  margin-top: 0;\n  color: var(--theme-text-strong);\n}\n\n.stats-table[_ngcontent-%COMP%] {\n  width: 100%;\n  border-collapse: collapse;\n  margin-top: 1rem;\n}\n\n.stats-table[_ngcontent-%COMP%]   td[_ngcontent-%COMP%] {\n  padding: 0.75rem;\n  border-bottom: 1px solid var(--theme-border);\n}\n\n.stats-table[_ngcontent-%COMP%]   tr[_ngcontent-%COMP%]:nth-child(even) {\n  background-color: var(--theme-row-alternate);\n}\n\n.import-controls[_ngcontent-%COMP%] {\n  margin-top: 2rem;\n}\n\n.import-btn[_ngcontent-%COMP%] {\n  background-color: #3498db;\n  color: white;\n  border: none;\n  padding: 0.75rem 1.5rem;\n  border-radius: 4px;\n  cursor: pointer;\n  font-size: 1rem;\n  margin-right: 1rem;\n  transition: background-color 0.3s;\n  margin-bottom: 1rem;\n}\n\n.import-btn[_ngcontent-%COMP%]:hover:not(:disabled) {\n  background-color: #2980b9;\n}\n\n.import-btn[_ngcontent-%COMP%]:disabled {\n  background-color: #bdc3c7;\n  cursor: not-allowed;\n}\n\n.refresh-btn[_ngcontent-%COMP%] {\n  background-color: #3498db;\n  color: white;\n  border: none;\n  padding: 0.75rem 1.5rem;\n  border-radius: 4px;\n  cursor: pointer;\n  font-size: 1rem;\n  transition: background-color 0.3s;\n}\n\n.refresh-btn[_ngcontent-%COMP%]:hover {\n  background-color: #2980b9;\n}\n\n.app-footer[_ngcontent-%COMP%] {\n  background-color: #2c3e50;\n  color: white;\n  text-align: center;\n  padding: 1rem;\n  position: fixed;\n  bottom: 0;\n  width: 100%;\n  height: 40px;\n}\n/*# sourceMappingURL=data:application/json;base64,eyJ2ZXJzaW9uIjozLCJzb3VyY2VzIjpbImRhdGFiYXNlLW92ZXJ2aWV3LmNvbXBvbmVudC5zY3NzIl0sIm5hbWVzIjpbXSwibWFwcGluZ3MiOiJBQUFBLDZCQUFBO0FBRUE7RUFDRSx5QkFBQTtFQUNBLFlBQUE7RUFDQSxhQUFBO0VBQ0EsYUFBQTtFQUNBLDhCQUFBO0VBQ0EsbUJBQUE7QUFBRjs7QUFHQTtFQUNFLFNBQUE7QUFBRjs7QUFHQTtFQUNFLFlBQUE7RUFDQSxxQkFBQTtFQUNBLGlCQUFBO0VBQ0Esb0JBQUE7RUFDQSxrQkFBQTtFQUNBLGlDQUFBO0FBQUY7O0FBR0E7RUFDRSx5QkFBQTtBQUFGOztBQUdBO0VBQ0UsYUFBQTtFQUNBLGlCQUFBO0VBQ0EsY0FBQTtBQUFGOztBQUdBO0VBQ0UsNENBQUE7RUFDQSx3QkFBQTtFQUNBLGtCQUFBO0VBQ0EsYUFBQTtFQUNBLG1CQUFBO0FBQUY7O0FBR0E7RUFDRSxhQUFBO0VBQ0EsK0JBQUE7QUFBRjs7QUFHQTtFQUNFLFdBQUE7RUFDQSx5QkFBQTtFQUNBLGdCQUFBO0FBQUY7O0FBR0E7RUFDRSxnQkFBQTtFQUNBLDRDQUFBO0FBQUY7O0FBR0E7RUFDRSw0Q0FBQTtBQUFGOztBQUdBO0VBQ0UsZ0JBQUE7QUFBRjs7QUFHQTtFQUNFLHlCQUFBO0VBQ0EsWUFBQTtFQUNBLFlBQUE7RUFDQSx1QkFBQTtFQUNBLGtCQUFBO0VBQ0EsZUFBQTtFQUNBLGVBQUE7RUFDQSxrQkFBQTtFQUNBLGlDQUFBO0VBQ0EsbUJBQUE7QUFBRjs7QUFHQTtFQUNFLHlCQUFBO0FBQUY7O0FBR0E7RUFDRSx5QkFBQTtFQUNBLG1CQUFBO0FBQUY7O0FBR0E7RUFDRSx5QkFBQTtFQUNBLFlBQUE7RUFDQSxZQUFBO0VBQ0EsdUJBQUE7RUFDQSxrQkFBQTtFQUNBLGVBQUE7RUFDQSxlQUFBO0VBQ0EsaUNBQUE7QUFBRjs7QUFHQTtFQUNFLHlCQUFBO0FBQUY7O0FBR0E7RUFDRSx5QkFBQTtFQUNBLFlBQUE7RUFDQSxrQkFBQTtFQUNBLGFBQUE7RUFDQSxlQUFBO0VBQ0EsU0FBQTtFQUNBLFdBQUE7RUFDQSxZQUFBO0FBQUYiLCJmaWxlIjoiZGF0YWJhc2Utb3ZlcnZpZXcuY29tcG9uZW50LnNjc3MiLCJzb3VyY2VzQ29udGVudCI6WyIvKiBEYXRhYmFzZSBPdmVydmlldyBTdHlsZXMgKi9cblxuLmFwcC1oZWFkZXIge1xuICBiYWNrZ3JvdW5kLWNvbG9yOiAjMmMzZTUwO1xuICBjb2xvcjogd2hpdGU7XG4gIHBhZGRpbmc6IDFyZW07XG4gIGRpc3BsYXk6IGZsZXg7XG4gIGp1c3RpZnktY29udGVudDogc3BhY2UtYmV0d2VlbjtcbiAgYWxpZ24taXRlbXM6IGNlbnRlcjtcbn1cblxuLmFwcC1oZWFkZXIgaDEge1xuICBtYXJnaW46IDA7XG59XG5cbi5hcHAtaGVhZGVyIG5hdiBhIHtcbiAgY29sb3I6IHdoaXRlO1xuICB0ZXh0LWRlY29yYXRpb246IG5vbmU7XG4gIG1hcmdpbi1sZWZ0OiAxcmVtO1xuICBwYWRkaW5nOiAwLjVyZW0gMXJlbTtcbiAgYm9yZGVyLXJhZGl1czogNHB4O1xuICB0cmFuc2l0aW9uOiBiYWNrZ3JvdW5kLWNvbG9yIDAuM3M7XG59XG5cbi5hcHAtaGVhZGVyIG5hdiBhOmhvdmVyIHtcbiAgYmFja2dyb3VuZC1jb2xvcjogIzM0NDk1ZTtcbn1cblxuLm1haW4tY29udGVudCB7XG4gIHBhZGRpbmc6IDJyZW07XG4gIG1heC13aWR0aDogMTIwMHB4O1xuICBtYXJnaW46IDAgYXV0bztcbn1cblxuLnN0YXRzLWNvbnRhaW5lciwgLmltcG9ydC1zdGF0cy1jb250YWluZXIsIC5pbXBvcnQtY29udHJvbHMge1xuICBiYWNrZ3JvdW5kLWNvbG9yOiB2YXIoLS10aGVtZS1zdXJmYWNlLW11dGVkKTtcbiAgY29sb3I6IHZhcigtLXRoZW1lLXRleHQpO1xuICBib3JkZXItcmFkaXVzOiA4cHg7XG4gIHBhZGRpbmc6IDFyZW07XG4gIG1hcmdpbi1ib3R0b206IDJyZW07XG59XG5cbi5zdGF0cy1jb250YWluZXIgaDMsIC5pbXBvcnQtc3RhdHMtY29udGFpbmVyIGgzLCAuaW1wb3J0LWNvbnRyb2xzIGgzIHtcbiAgbWFyZ2luLXRvcDogMDtcbiAgY29sb3I6IHZhcigtLXRoZW1lLXRleHQtc3Ryb25nKTtcbn1cblxuLnN0YXRzLXRhYmxlIHtcbiAgd2lkdGg6IDEwMCU7XG4gIGJvcmRlci1jb2xsYXBzZTogY29sbGFwc2U7XG4gIG1hcmdpbi10b3A6IDFyZW07XG59XG5cbi5zdGF0cy10YWJsZSB0ZCB7XG4gIHBhZGRpbmc6IDAuNzVyZW07XG4gIGJvcmRlci1ib3R0b206IDFweCBzb2xpZCB2YXIoLS10aGVtZS1ib3JkZXIpO1xufVxuXG4uc3RhdHMtdGFibGUgdHI6bnRoLWNoaWxkKGV2ZW4pIHtcbiAgYmFja2dyb3VuZC1jb2xvcjogdmFyKC0tdGhlbWUtcm93LWFsdGVybmF0ZSk7XG59XG5cbi5pbXBvcnQtY29udHJvbHMge1xuICBtYXJnaW4tdG9wOiAycmVtO1xufVxuXG4uaW1wb3J0LWJ0biB7XG4gIGJhY2tncm91bmQtY29sb3I6ICMzNDk4ZGI7XG4gIGNvbG9yOiB3aGl0ZTtcbiAgYm9yZGVyOiBub25lO1xuICBwYWRkaW5nOiAwLjc1cmVtIDEuNXJlbTtcbiAgYm9yZGVyLXJhZGl1czogNHB4O1xuICBjdXJzb3I6IHBvaW50ZXI7XG4gIGZvbnQtc2l6ZTogMXJlbTtcbiAgbWFyZ2luLXJpZ2h0OiAxcmVtO1xuICB0cmFuc2l0aW9uOiBiYWNrZ3JvdW5kLWNvbG9yIDAuM3M7XG4gIG1hcmdpbi1ib3R0b206IDFyZW07XG59XG5cbi5pbXBvcnQtYnRuOmhvdmVyOm5vdCg6ZGlzYWJsZWQpIHtcbiAgYmFja2dyb3VuZC1jb2xvcjogIzI5ODBiOTtcbn1cblxuLmltcG9ydC1idG46ZGlzYWJsZWQge1xuICBiYWNrZ3JvdW5kLWNvbG9yOiAjYmRjM2M3O1xuICBjdXJzb3I6IG5vdC1hbGxvd2VkO1xufVxuXG4ucmVmcmVzaC1idG4ge1xuICBiYWNrZ3JvdW5kLWNvbG9yOiAjMzQ5OGRiO1xuICBjb2xvcjogd2hpdGU7XG4gIGJvcmRlcjogbm9uZTtcbiAgcGFkZGluZzogMC43NXJlbSAxLjVyZW07XG4gIGJvcmRlci1yYWRpdXM6IDRweDtcbiAgY3Vyc29yOiBwb2ludGVyO1xuICBmb250LXNpemU6IDFyZW07XG4gIHRyYW5zaXRpb246IGJhY2tncm91bmQtY29sb3IgMC4zcztcbn1cblxuLnJlZnJlc2gtYnRuOmhvdmVyIHtcbiAgYmFja2dyb3VuZC1jb2xvcjogIzI5ODBiOTtcbn1cblxuLmFwcC1mb290ZXIge1xuICBiYWNrZ3JvdW5kLWNvbG9yOiAjMmMzZTUwO1xuICBjb2xvcjogd2hpdGU7XG4gIHRleHQtYWxpZ246IGNlbnRlcjtcbiAgcGFkZGluZzogMXJlbTtcbiAgcG9zaXRpb246IGZpeGVkO1xuICBib3R0b206IDA7XG4gIHdpZHRoOiAxMDAlO1xuICBoZWlnaHQ6IDQwcHg7XG59Il19 */\n/*# sourceMappingURL=data:application/json;charset=utf-8;base64,eyJ2ZXJzaW9uIjozLCJzb3VyY2VzIjpbIndlYnBhY2s6Ly8uL3NyYy9hcHAvZGF0YWJhc2Utb3ZlcnZpZXcvZGF0YWJhc2Utb3ZlcnZpZXcuY29tcG9uZW50LnNjc3MiXSwibmFtZXMiOltdLCJtYXBwaW5ncyI6IkFBQUEsNkJBQUE7QUFFQTtFQUNFLHlCQUFBO0VBQ0EsWUFBQTtFQUNBLGFBQUE7RUFDQSxhQUFBO0VBQ0EsOEJBQUE7RUFDQSxtQkFBQTtBQUFGOztBQUdBO0VBQ0UsU0FBQTtBQUFGOztBQUdBO0VBQ0UsWUFBQTtFQUNBLHFCQUFBO0VBQ0EsaUJBQUE7RUFDQSxvQkFBQTtFQUNBLGtCQUFBO0VBQ0EsaUNBQUE7QUFBRjs7QUFHQTtFQUNFLHlCQUFBO0FBQUY7O0FBR0E7RUFDRSxhQUFBO0VBQ0EsaUJBQUE7RUFDQSxjQUFBO0FBQUY7O0FBR0E7RUFDRSw0Q0FBQTtFQUNBLHdCQUFBO0VBQ0Esa0JBQUE7RUFDQSxhQUFBO0VBQ0EsbUJBQUE7QUFBRjs7QUFHQTtFQUNFLGFBQUE7RUFDQSwrQkFBQTtBQUFGOztBQUdBO0VBQ0UsV0FBQTtFQUNBLHlCQUFBO0VBQ0EsZ0JBQUE7QUFBRjs7QUFHQTtFQUNFLGdCQUFBO0VBQ0EsNENBQUE7QUFBRjs7QUFHQTtFQUNFLDRDQUFBO0FBQUY7O0FBR0E7RUFDRSxnQkFBQTtBQUFGOztBQUdBO0VBQ0UseUJBQUE7RUFDQSxZQUFBO0VBQ0EsWUFBQTtFQUNBLHVCQUFBO0VBQ0Esa0JBQUE7RUFDQSxlQUFBO0VBQ0EsZUFBQTtFQUNBLGtCQUFBO0VBQ0EsaUNBQUE7RUFDQSxtQkFBQTtBQUFGOztBQUdBO0VBQ0UseUJBQUE7QUFBRjs7QUFHQTtFQUNFLHlCQUFBO0VBQ0EsbUJBQUE7QUFBRjs7QUFHQTtFQUNFLHlCQUFBO0VBQ0EsWUFBQTtFQUNBLFlBQUE7RUFDQSx1QkFBQTtFQUNBLGtCQUFBO0VBQ0EsZUFBQTtFQUNBLGVBQUE7RUFDQSxpQ0FBQTtBQUFGOztBQUdBO0VBQ0UseUJBQUE7QUFBRjs7QUFHQTtFQUNFLHlCQUFBO0VBQ0EsWUFBQTtFQUNBLGtCQUFBO0VBQ0EsYUFBQTtFQUNBLGVBQUE7RUFDQSxTQUFBO0VBQ0EsV0FBQTtFQUNBLFlBQUE7QUFBRjtBQUNBLG9pSUFBb2lJIiwic291cmNlc0NvbnRlbnQiOlsiLyogRGF0YWJhc2UgT3ZlcnZpZXcgU3R5bGVzICovXG5cbi5hcHAtaGVhZGVyIHtcbiAgYmFja2dyb3VuZC1jb2xvcjogIzJjM2U1MDtcbiAgY29sb3I6IHdoaXRlO1xuICBwYWRkaW5nOiAxcmVtO1xuICBkaXNwbGF5OiBmbGV4O1xuICBqdXN0aWZ5LWNvbnRlbnQ6IHNwYWNlLWJldHdlZW47XG4gIGFsaWduLWl0ZW1zOiBjZW50ZXI7XG59XG5cbi5hcHAtaGVhZGVyIGgxIHtcbiAgbWFyZ2luOiAwO1xufVxuXG4uYXBwLWhlYWRlciBuYXYgYSB7XG4gIGNvbG9yOiB3aGl0ZTtcbiAgdGV4dC1kZWNvcmF0aW9uOiBub25lO1xuICBtYXJnaW4tbGVmdDogMXJlbTtcbiAgcGFkZGluZzogMC41cmVtIDFyZW07XG4gIGJvcmRlci1yYWRpdXM6IDRweDtcbiAgdHJhbnNpdGlvbjogYmFja2dyb3VuZC1jb2xvciAwLjNzO1xufVxuXG4uYXBwLWhlYWRlciBuYXYgYTpob3ZlciB7XG4gIGJhY2tncm91bmQtY29sb3I6ICMzNDQ5NWU7XG59XG5cbi5tYWluLWNvbnRlbnQge1xuICBwYWRkaW5nOiAycmVtO1xuICBtYXgtd2lkdGg6IDEyMDBweDtcbiAgbWFyZ2luOiAwIGF1dG87XG59XG5cbi5zdGF0cy1jb250YWluZXIsIC5pbXBvcnQtc3RhdHMtY29udGFpbmVyLCAuaW1wb3J0LWNvbnRyb2xzIHtcbiAgYmFja2dyb3VuZC1jb2xvcjogdmFyKC0tdGhlbWUtc3VyZmFjZS1tdXRlZCk7XG4gIGNvbG9yOiB2YXIoLS10aGVtZS10ZXh0KTtcbiAgYm9yZGVyLXJhZGl1czogOHB4O1xuICBwYWRkaW5nOiAxcmVtO1xuICBtYXJnaW4tYm90dG9tOiAycmVtO1xufVxuXG4uc3RhdHMtY29udGFpbmVyIGgzLCAuaW1wb3J0LXN0YXRzLWNvbnRhaW5lciBoMywgLmltcG9ydC1jb250cm9scyBoMyB7XG4gIG1hcmdpbi10b3A6IDA7XG4gIGNvbG9yOiB2YXIoLS10aGVtZS10ZXh0LXN0cm9uZyk7XG59XG5cbi5zdGF0cy10YWJsZSB7XG4gIHdpZHRoOiAxMDAlO1xuICBib3JkZXItY29sbGFwc2U6IGNvbGxhcHNlO1xuICBtYXJnaW4tdG9wOiAxcmVtO1xufVxuXG4uc3RhdHMtdGFibGUgdGQge1xuICBwYWRkaW5nOiAwLjc1cmVtO1xuICBib3JkZXItYm90dG9tOiAxcHggc29saWQgdmFyKC0tdGhlbWUtYm9yZGVyKTtcbn1cblxuLnN0YXRzLXRhYmxlIHRyOm50aC1jaGlsZChldmVuKSB7XG4gIGJhY2tncm91bmQtY29sb3I6IHZhcigtLXRoZW1lLXJvdy1hbHRlcm5hdGUpO1xufVxuXG4uaW1wb3J0LWNvbnRyb2xzIHtcbiAgbWFyZ2luLXRvcDogMnJlbTtcbn1cblxuLmltcG9ydC1idG4ge1xuICBiYWNrZ3JvdW5kLWNvbG9yOiAjMzQ5OGRiO1xuICBjb2xvcjogd2hpdGU7XG4gIGJvcmRlcjogbm9uZTtcbiAgcGFkZGluZzogMC43NXJlbSAxLjVyZW07XG4gIGJvcmRlci1yYWRpdXM6IDRweDtcbiAgY3Vyc29yOiBwb2ludGVyO1xuICBmb250LXNpemU6IDFyZW07XG4gIG1hcmdpbi1yaWdodDogMXJlbTtcbiAgdHJhbnNpdGlvbjogYmFja2dyb3VuZC1jb2xvciAwLjNzO1xuICBtYXJnaW4tYm90dG9tOiAxcmVtO1xufVxuXG4uaW1wb3J0LWJ0bjpob3Zlcjpub3QoOmRpc2FibGVkKSB7XG4gIGJhY2tncm91bmQtY29sb3I6ICMyOTgwYjk7XG59XG5cbi5pbXBvcnQtYnRuOmRpc2FibGVkIHtcbiAgYmFja2dyb3VuZC1jb2xvcjogI2JkYzNjNztcbiAgY3Vyc29yOiBub3QtYWxsb3dlZDtcbn1cblxuLnJlZnJlc2gtYnRuIHtcbiAgYmFja2dyb3VuZC1jb2xvcjogIzM0OThkYjtcbiAgY29sb3I6IHdoaXRlO1xuICBib3JkZXI6IG5vbmU7XG4gIHBhZGRpbmc6IDAuNzVyZW0gMS41cmVtO1xuICBib3JkZXItcmFkaXVzOiA0cHg7XG4gIGN1cnNvcjogcG9pbnRlcjtcbiAgZm9udC1zaXplOiAxcmVtO1xuICB0cmFuc2l0aW9uOiBiYWNrZ3JvdW5kLWNvbG9yIDAuM3M7XG59XG5cbi5yZWZyZXNoLWJ0bjpob3ZlciB7XG4gIGJhY2tncm91bmQtY29sb3I6ICMyOTgwYjk7XG59XG5cbi5hcHAtZm9vdGVyIHtcbiAgYmFja2dyb3VuZC1jb2xvcjogIzJjM2U1MDtcbiAgY29sb3I6IHdoaXRlO1xuICB0ZXh0LWFsaWduOiBjZW50ZXI7XG4gIHBhZGRpbmc6IDFyZW07XG4gIHBvc2l0aW9uOiBmaXhlZDtcbiAgYm90dG9tOiAwO1xuICB3aWR0aDogMTAwJTtcbiAgaGVpZ2h0OiA0MHB4O1xufSJdLCJzb3VyY2VSb290IjoiIn0= */"]
  });
}

/***/ },

/***/ 7303
/*!***************************************************************!*\
  !*** ./src/app/database-overview/database-overview.module.ts ***!
  \***************************************************************/
(__unused_webpack_module, __webpack_exports__, __webpack_require__) {

__webpack_require__.r(__webpack_exports__);
/* harmony export */ __webpack_require__.d(__webpack_exports__, {
/* harmony export */   DatabaseOverviewModule: () => (/* binding */ DatabaseOverviewModule)
/* harmony export */ });
/* harmony import */ var _angular_common__WEBPACK_IMPORTED_MODULE_0__ = __webpack_require__(/*! @angular/common */ 9748);
/* harmony import */ var _database_overview_component__WEBPACK_IMPORTED_MODULE_1__ = __webpack_require__(/*! ./database-overview.component */ 9496);
/* harmony import */ var _shared_header_footer_header_footer_module__WEBPACK_IMPORTED_MODULE_2__ = __webpack_require__(/*! ../shared/header-footer/header-footer.module */ 4699);
/* harmony import */ var _angular_core__WEBPACK_IMPORTED_MODULE_3__ = __webpack_require__(/*! @angular/core */ 6124);
/* harmony import */ var _angular_core__WEBPACK_IMPORTED_MODULE_4__ = __webpack_require__(/*! @angular/core */ 4363);




class DatabaseOverviewModule {
  static ɵfac = function DatabaseOverviewModule_Factory(__ngFactoryType__) {
    return new (__ngFactoryType__ || DatabaseOverviewModule)();
  };
  static ɵmod = /*@__PURE__*/_angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵdefineNgModule"]({
    type: DatabaseOverviewModule
  });
  static ɵinj = /*@__PURE__*/_angular_core__WEBPACK_IMPORTED_MODULE_4__["ɵɵdefineInjector"]({
    imports: [_angular_common__WEBPACK_IMPORTED_MODULE_0__.CommonModule, _shared_header_footer_header_footer_module__WEBPACK_IMPORTED_MODULE_2__.HeaderFooterModule]
  });
}
(function () {
  (typeof ngJitMode === "undefined" || ngJitMode) && _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵsetNgModuleScope"](DatabaseOverviewModule, {
    declarations: [_database_overview_component__WEBPACK_IMPORTED_MODULE_1__.DatabaseOverviewComponent],
    imports: [_angular_common__WEBPACK_IMPORTED_MODULE_0__.CommonModule, _shared_header_footer_header_footer_module__WEBPACK_IMPORTED_MODULE_2__.HeaderFooterModule],
    exports: [_database_overview_component__WEBPACK_IMPORTED_MODULE_1__.DatabaseOverviewComponent]
  });
})();

/***/ },

/***/ 912
/*!*******************************************************************!*\
  !*** ./src/app/deck-assignment/deck-assignment-page.component.ts ***!
  \*******************************************************************/
(__unused_webpack_module, __webpack_exports__, __webpack_require__) {

__webpack_require__.r(__webpack_exports__);
/* harmony export */ __webpack_require__.d(__webpack_exports__, {
/* harmony export */   DeckAssignmentPageComponent: () => (/* binding */ DeckAssignmentPageComponent)
/* harmony export */ });
/* harmony import */ var _angular_common_http__WEBPACK_IMPORTED_MODULE_0__ = __webpack_require__(/*! @angular/common/http */ 698);
/* harmony import */ var rxjs__WEBPACK_IMPORTED_MODULE_1__ = __webpack_require__(/*! rxjs */ 1873);
/* harmony import */ var _angular_core__WEBPACK_IMPORTED_MODULE_2__ = __webpack_require__(/*! @angular/core */ 6124);
/* harmony import */ var _angular_core__WEBPACK_IMPORTED_MODULE_3__ = __webpack_require__(/*! @angular/core */ 4363);
/* harmony import */ var _services_PreparedDeckApiService__WEBPACK_IMPORTED_MODULE_4__ = __webpack_require__(/*! ../../services/PreparedDeckApiService */ 9444);
/* harmony import */ var _services_PlayerSeatApiService__WEBPACK_IMPORTED_MODULE_5__ = __webpack_require__(/*! ../../services/PlayerSeatApiService */ 5388);
/* harmony import */ var _angular_forms__WEBPACK_IMPORTED_MODULE_6__ = __webpack_require__(/*! @angular/forms */ 4456);
/* harmony import */ var _shared_header_footer_header_footer_component__WEBPACK_IMPORTED_MODULE_7__ = __webpack_require__(/*! ../shared/header-footer/header-footer.component */ 2012);
/* harmony import */ var _deck_detail_viewer_component__WEBPACK_IMPORTED_MODULE_8__ = __webpack_require__(/*! ./deck-detail-viewer.component */ 9845);








const _forTrack0 = ($index, $item) => $item.id;
const _forTrack1 = ($index, $item) => $item.playerId;
function DeckAssignmentPageComponent_Conditional_6_Template(rf, ctx) {
  if (rf & 1) {
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](0, "p", 1);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtext"](1, "Loading prepared decks\u2026");
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]();
  }
}
function DeckAssignmentPageComponent_Conditional_7_Template(rf, ctx) {
  if (rf & 1) {
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](0, "p", 2);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtext"](1);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]();
  }
  if (rf & 2) {
    const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵnextContext"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtextInterpolate"](ctx_r0.errorMessage);
  }
}
function DeckAssignmentPageComponent_Conditional_8_Template(rf, ctx) {
  if (rf & 1) {
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](0, "p", 3);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtext"](1);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]();
  }
  if (rf & 2) {
    const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵnextContext"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtextInterpolate"](ctx_r0.statusMessage);
  }
}
function DeckAssignmentPageComponent_Conditional_9_For_2_For_7_Template(rf, ctx) {
  if (rf & 1) {
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](0, "option", 9);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtext"](1);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]();
  }
  if (rf & 2) {
    const deck_r5 = ctx.$implicit;
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵproperty"]("ngValue", deck_r5.id)("title", deck_r5.commanderName ? "Commander: " + deck_r5.commanderName : "");
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtextInterpolate"](deck_r5.name);
  }
}
function DeckAssignmentPageComponent_Conditional_9_For_2_Template(rf, ctx) {
  if (rf & 1) {
    const _r3 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵgetCurrentView"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](0, "div", 14)(1, "label", 16);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtext"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](3, "select", 17);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtwoWayListener"]("ngModelChange", function DeckAssignmentPageComponent_Conditional_9_For_2_Template_select_ngModelChange_3_listener($event) {
      const assignment_r4 = _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵrestoreView"](_r3).$implicit;
      _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtwoWayBindingSet"](assignment_r4.preparedDeckId, $event) || (assignment_r4.preparedDeckId = $event);
      return _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵresetView"]($event);
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](4, "option", 8);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtext"](5, "\u2014 not assigned \u2014");
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵrepeaterCreate"](6, DeckAssignmentPageComponent_Conditional_9_For_2_For_7_Template, 2, 3, "option", 9, _forTrack0);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](8, "button", 18);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵlistener"]("click", function DeckAssignmentPageComponent_Conditional_9_For_2_Template_button_click_8_listener() {
      const assignment_r4 = _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵrestoreView"](_r3).$implicit;
      const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵnextContext"](2);
      return _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵresetView"](ctx_r0.openDetails(assignment_r4.preparedDeckId, true));
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtext"](9, " View details ");
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](10, "div", 19)(11, "label", 20)(12, "input", 21);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵlistener"]("change", function DeckAssignmentPageComponent_Conditional_9_For_2_Template_input_change_12_listener($event) {
      const assignment_r4 = _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵrestoreView"](_r3).$implicit;
      const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵnextContext"](2);
      return _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵresetView"](ctx_r0.onHumanChange(assignment_r4.playerId, $event));
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtext"](13, " Human ");
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](14, "button", 22);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵlistener"]("click", function DeckAssignmentPageComponent_Conditional_9_For_2_Template_button_click_14_listener() {
      const assignment_r4 = _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵrestoreView"](_r3).$implicit;
      const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵnextContext"](2);
      return _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵresetView"](ctx_r0.regenerateKey(assignment_r4.playerId));
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtext"](15, " ApiKey neu generieren ");
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](16, "button", 23);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵlistener"]("click", function DeckAssignmentPageComponent_Conditional_9_For_2_Template_button_click_16_listener() {
      const assignment_r4 = _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵrestoreView"](_r3).$implicit;
      const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵnextContext"](2);
      return _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵresetView"](ctx_r0.showKey(assignment_r4.playerId));
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelement"](17, "i", 24);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]()()();
  }
  if (rf & 2) {
    const assignment_r4 = ctx.$implicit;
    const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵnextContext"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵproperty"]("for", "deck-player-" + assignment_r4.playerId);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtextInterpolate1"](" ", assignment_r4.playerName || "Player " + assignment_r4.playerId, " ");
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵproperty"]("id", "deck-player-" + assignment_r4.playerId);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtwoWayProperty"]("ngModel", assignment_r4.preparedDeckId);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵproperty"]("title", ctx_r0.commanderTitle(assignment_r4.preparedDeckId))("disabled", ctx_r0.isSaving);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵproperty"]("ngValue", null);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵrepeater"](ctx_r0.decks);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵproperty"]("disabled", assignment_r4.preparedDeckId === null);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"](4);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵproperty"]("checked", ctx_r0.isHuman(assignment_r4.playerId))("disabled", ctx_r0.isSaving);
  }
}
function DeckAssignmentPageComponent_Conditional_9_Template(rf, ctx) {
  if (rf & 1) {
    const _r2 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵgetCurrentView"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](0, "section", 13);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵrepeaterCreate"](1, DeckAssignmentPageComponent_Conditional_9_For_2_Template, 18, 10, "div", 14, _forTrack1);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](3, "button", 15);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵlistener"]("click", function DeckAssignmentPageComponent_Conditional_9_Template_button_click_3_listener() {
      _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵrestoreView"](_r2);
      const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵnextContext"]();
      return _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵresetView"](ctx_r0.save());
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtext"](4);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]();
  }
  if (rf & 2) {
    const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵnextContext"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵrepeater"](ctx_r0.assignments);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵproperty"]("disabled", !ctx_r0.canSave);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtextInterpolate1"](" ", ctx_r0.isSaving ? "Saving\u2026" : "Save assignments", " ");
  }
}
function DeckAssignmentPageComponent_Conditional_10_Template(rf, ctx) {
  if (rf & 1) {
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](0, "p");
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtext"](1, "No player assignments are available.");
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]();
  }
}
function DeckAssignmentPageComponent_For_21_Template(rf, ctx) {
  if (rf & 1) {
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](0, "option", 9);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtext"](1);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]();
  }
  if (rf & 2) {
    const deck_r6 = ctx.$implicit;
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵproperty"]("ngValue", deck_r6.id)("title", deck_r6.commanderName ? "Commander: " + deck_r6.commanderName : "");
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtextInterpolate2"]("#", deck_r6.id, " \u00B7 ", deck_r6.name);
  }
}
function DeckAssignmentPageComponent_Conditional_24_Template(rf, ctx) {
  if (rf & 1) {
    const _r7 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵgetCurrentView"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](0, "div", 25);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵlistener"]("click", function DeckAssignmentPageComponent_Conditional_24_Template_div_click_0_listener() {
      _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵrestoreView"](_r7);
      const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵnextContext"]();
      return _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵresetView"](ctx_r0.closeKeyDialog());
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](1, "div", 26);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵlistener"]("click", function DeckAssignmentPageComponent_Conditional_24_Template_div_click_1_listener($event) {
      return $event.stopPropagation();
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](2, "h3");
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtext"](3);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](4, "p");
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtext"](5);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](6, "input", 27);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵlistener"]("focus", function DeckAssignmentPageComponent_Conditional_24_Template_input_focus_6_listener($event) {
      return $event.target.select();
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](7, "button", 22);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵlistener"]("click", function DeckAssignmentPageComponent_Conditional_24_Template_button_click_7_listener() {
      _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵrestoreView"](_r7);
      const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵnextContext"]();
      return _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵresetView"](ctx_r0.closeKeyDialog());
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtext"](8, "Close");
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]()()();
  }
  if (rf & 2) {
    const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵnextContext"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"](3);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtextInterpolate1"]("Api key of player ", ctx_r0.keyDialog.seat);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtextInterpolate"](ctx_r0.keyDialog.copied ? "The key was copied to the clipboard." : "Copy the key manually (clipboard not available).");
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵproperty"]("value", ctx_r0.keyDialog.apiKey);
  }
}
function DeckAssignmentPageComponent_Conditional_25_Template(rf, ctx) {
  if (rf & 1) {
    const _r8 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵgetCurrentView"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](0, "app-deck-detail-viewer", 28);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵlistener"]("closed", function DeckAssignmentPageComponent_Conditional_25_Template_app_deck_detail_viewer_closed_0_listener() {
      _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵrestoreView"](_r8);
      const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵnextContext"]();
      return _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵresetView"](ctx_r0.closeDetails());
    })("deckDeleted", function DeckAssignmentPageComponent_Conditional_25_Template_app_deck_detail_viewer_deckDeleted_0_listener($event) {
      _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵrestoreView"](_r8);
      const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵnextContext"]();
      return _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵresetView"](ctx_r0.onDeckDeleted($event));
    })("deckUpdated", function DeckAssignmentPageComponent_Conditional_25_Template_app_deck_detail_viewer_deckUpdated_0_listener($event) {
      _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵrestoreView"](_r8);
      const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵnextContext"]();
      return _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵresetView"](ctx_r0.updateDeckSummary($event));
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]();
  }
  if (rf & 2) {
    const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵnextContext"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵproperty"]("deckId", ctx_r0.selectedDeckId)("readonly", ctx_r0.readOnly);
  }
}
class DeckAssignmentPageComponent {
  deckApi;
  seatApi;
  decks = [];
  assignments = [];
  selectedDeckId = null;
  isLoading = false;
  isSaving = false;
  errorMessage = '';
  statusMessage = '';
  readOnly = false;
  deckIdToEdit = null;
  seats = [];
  keyDialog = null;
  constructor(deckApi, seatApi) {
    this.deckApi = deckApi;
    this.seatApi = seatApi;
  }
  isHuman(seat) {
    return this.seats.find(entry => entry.seat === seat)?.human ?? true;
  }
  onHumanChange(seat, event) {
    const checkbox = event.target;
    const human = checkbox.checked;
    this.errorMessage = '';
    this.seatApi.setHuman(seat, human).subscribe({
      next: updated => {
        this.seats = this.seats.map(entry => entry.seat === seat ? updated : entry);
      },
      error: error => {
        checkbox.checked = !human;
        this.errorMessage = this.getErrorMessage(error, 'Could not save the human flag.');
      }
    });
  }
  regenerateKey(seat) {
    if (!window.confirm(`Generate a new api key for player ${seat}? The old key stops working.`)) {
      return;
    }
    this.errorMessage = '';
    this.seatApi.regenerateApiKey(seat).subscribe({
      next: ({
        apiKey
      }) => this.presentKey(seat, apiKey),
      error: error => this.errorMessage = this.getErrorMessage(error, 'Could not generate a new api key.')
    });
  }
  showKey(seat) {
    this.errorMessage = '';
    this.seatApi.getApiKey(seat).subscribe({
      next: ({
        apiKey
      }) => this.presentKey(seat, apiKey),
      error: error => this.errorMessage = this.getErrorMessage(error, 'Could not load the api key.')
    });
  }
  closeKeyDialog() {
    this.keyDialog = null;
  }
  presentKey(seat, apiKey) {
    this.keyDialog = {
      seat,
      apiKey,
      copied: false
    };
    navigator.clipboard?.writeText(apiKey).then(() => {
      if (this.keyDialog?.apiKey === apiKey) {
        this.keyDialog.copied = true;
      }
    }, () => undefined);
  }
  ngOnInit() {
    this.load();
  }
  load() {
    this.isLoading = true;
    this.errorMessage = '';
    (0,rxjs__WEBPACK_IMPORTED_MODULE_1__.forkJoin)({
      decks: this.deckApi.listDecks(),
      assignments: this.deckApi.getAssignments(),
      seats: this.seatApi.listSeats()
    }).subscribe({
      next: ({
        decks,
        assignments,
        seats
      }) => {
        this.decks = decks;
        this.assignments = assignments;
        this.seats = seats;
        this.isLoading = false;
      },
      error: error => {
        this.errorMessage = this.getErrorMessage(error, 'Could not load prepared decks and player assignments.');
        this.isLoading = false;
      }
    });
  }
  get canSave() {
    return !this.isLoading && !this.isSaving && this.assignments.length === 4 && this.assignments.every(assignment => this.decks.some(deck => deck.id === assignment.preparedDeckId));
  }
  save() {
    if (!this.canSave) {
      return;
    }
    this.isSaving = true;
    this.errorMessage = '';
    this.statusMessage = '';
    this.deckApi.saveAssignments(this.assignments).subscribe({
      next: assignments => {
        this.assignments = assignments;
        this.statusMessage = 'Deck assignments saved for the next new game.';
        this.isSaving = false;
      },
      error: error => {
        this.errorMessage = this.getErrorMessage(error, 'Could not save player deck assignments.');
        this.isSaving = false;
      }
    });
  }
  openDetails(deckId, readonly) {
    if (deckId === null) {
      return;
    }
    this.selectedDeckId = deckId;
    this.readOnly = readonly;
  }
  closeDetails() {
    this.selectedDeckId = null;
  }
  onDeckDeleted(deletedId) {
    this.selectedDeckId = null;
    if (this.deckIdToEdit === deletedId) {
      this.deckIdToEdit = null;
    }
    this.statusMessage = 'Deck deleted. Players that used it are now unassigned.';
    this.load();
  }
  commanderTitle(deckId) {
    const name = this.decks.find(deck => deck.id === deckId)?.commanderName;
    return name ? 'Commander: ' + name : '';
  }
  updateDeckSummary(updated) {
    this.decks = this.decks.map(deck => deck.id === updated.id ? updated : deck);
  }
  getErrorMessage(error, fallback) {
    if (error instanceof _angular_common_http__WEBPACK_IMPORTED_MODULE_0__.HttpErrorResponse && error.error?.message) {
      return error.error.message;
    }
    return error instanceof Error ? error.message : fallback;
  }
  static ɵfac = function DeckAssignmentPageComponent_Factory(__ngFactoryType__) {
    return new (__ngFactoryType__ || DeckAssignmentPageComponent)(_angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵdirectiveInject"](_services_PreparedDeckApiService__WEBPACK_IMPORTED_MODULE_4__.PreparedDeckApiService), _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵdirectiveInject"](_services_PlayerSeatApiService__WEBPACK_IMPORTED_MODULE_5__.PlayerSeatApiService));
  };
  static ɵcmp = /*@__PURE__*/_angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵdefineComponent"]({
    type: DeckAssignmentPageComponent,
    selectors: [["app-deck-assignment-page"]],
    standalone: false,
    decls: 26,
    vars: 12,
    consts: [[1, "deck-assignment-page"], ["role", "status"], ["role", "alert", 1, "message", "error"], ["role", "status", 1, "message", "status"], ["aria-labelledby", "deck-editing-title", 1, "deck-editing"], ["id", "deck-editing-title"], [1, "deck-editing-controls"], ["id", "deck-dropdown", "aria-label", "Prepared deck to edit", 3, "ngModelChange", "ngModel", "title", "disabled"], [3, "ngValue"], [3, "ngValue", "title"], ["id", "deck-detail-edit", "type", "button", 1, "secondary-button", 3, "click", "disabled"], [1, "key-backdrop"], [3, "deckId", "readonly"], ["aria-label", "Player deck assignments", 1, "assignment-list"], [1, "assignment-row"], ["type", "button", 1, "save-button", 3, "click", "disabled"], [3, "for"], [3, "ngModelChange", "id", "ngModel", "title", "disabled"], ["type", "button", 1, "secondary-button", 3, "click", "disabled"], [1, "seat-controls"], [1, "human-toggle"], ["type", "checkbox", 3, "change", "checked", "disabled"], ["type", "button", 1, "secondary-button", 3, "click"], ["type", "button", "title", "Copy Apikey", "aria-label", "Copy Apikey", 1, "secondary-button", "icon-button", 3, "click"], ["aria-hidden", "true", 1, "fa-solid", "fa-copy"], [1, "key-backdrop", 3, "click"], ["role", "dialog", "aria-modal", "true", "aria-label", "Api key", 1, "key-dialog", 3, "click"], ["type", "text", "readonly", "", 1, "key-value", 3, "focus", "value"], [3, "closed", "deckDeleted", "deckUpdated", "deckId", "readonly"]],
    template: function DeckAssignmentPageComponent_Template(rf, ctx) {
      if (rf & 1) {
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelement"](0, "app-header-footer");
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](1, "main", 0)(2, "h2");
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtext"](3, "Assign decks to players");
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](4, "p");
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtext"](5, "Select the prepared deck each player should use when the next new game is created.");
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵconditionalCreate"](6, DeckAssignmentPageComponent_Conditional_6_Template, 2, 0, "p", 1);
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵconditionalCreate"](7, DeckAssignmentPageComponent_Conditional_7_Template, 2, 1, "p", 2);
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵconditionalCreate"](8, DeckAssignmentPageComponent_Conditional_8_Template, 2, 1, "p", 3);
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵconditionalCreate"](9, DeckAssignmentPageComponent_Conditional_9_Template, 5, 2);
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵconditionalCreate"](10, DeckAssignmentPageComponent_Conditional_10_Template, 2, 0, "p");
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](11, "section", 4)(12, "h3", 5);
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtext"](13, "Edit prepared deck");
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](14, "p");
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtext"](15, "Choose any prepared deck to rename, edit or delete it.");
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](16, "div", 6)(17, "select", 7);
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtwoWayListener"]("ngModelChange", function DeckAssignmentPageComponent_Template_select_ngModelChange_17_listener($event) {
          _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtwoWayBindingSet"](ctx.deckIdToEdit, $event) || (ctx.deckIdToEdit = $event);
          return $event;
        });
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](18, "option", 8);
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtext"](19, "\u2014 choose a deck \u2014");
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵrepeaterCreate"](20, DeckAssignmentPageComponent_For_21_Template, 2, 4, "option", 9, _forTrack0);
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](22, "button", 10);
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵlistener"]("click", function DeckAssignmentPageComponent_Template_button_click_22_listener() {
          return ctx.openDetails(ctx.deckIdToEdit, false);
        });
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtext"](23, " Edit Deck ");
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]()()()();
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵconditionalCreate"](24, DeckAssignmentPageComponent_Conditional_24_Template, 9, 3, "div", 11);
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵconditionalCreate"](25, DeckAssignmentPageComponent_Conditional_25_Template, 1, 2, "app-deck-detail-viewer", 12);
      }
      if (rf & 2) {
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"](6);
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵconditional"](ctx.isLoading ? 6 : -1);
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵconditional"](ctx.errorMessage ? 7 : -1);
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵconditional"](ctx.statusMessage ? 8 : -1);
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵconditional"](!ctx.isLoading && ctx.assignments.length > 0 ? 9 : -1);
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵconditional"](!ctx.isLoading && ctx.assignments.length === 0 && !ctx.errorMessage ? 10 : -1);
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"](7);
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtwoWayProperty"]("ngModel", ctx.deckIdToEdit);
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵproperty"]("title", ctx.commanderTitle(ctx.deckIdToEdit))("disabled", ctx.isSaving);
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵproperty"]("ngValue", null);
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"](2);
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵrepeater"](ctx.decks);
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"](2);
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵproperty"]("disabled", ctx.deckIdToEdit === null);
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"](2);
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵconditional"](ctx.keyDialog ? 24 : -1);
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵconditional"](ctx.selectedDeckId !== null ? 25 : -1);
      }
    },
    dependencies: [_angular_forms__WEBPACK_IMPORTED_MODULE_6__.NgSelectOption, _angular_forms__WEBPACK_IMPORTED_MODULE_6__["ɵNgSelectMultipleOption"], _angular_forms__WEBPACK_IMPORTED_MODULE_6__.SelectControlValueAccessor, _angular_forms__WEBPACK_IMPORTED_MODULE_6__.NgControlStatus, _angular_forms__WEBPACK_IMPORTED_MODULE_6__.NgModel, _shared_header_footer_header_footer_component__WEBPACK_IMPORTED_MODULE_7__.HeaderFooterComponent, _deck_detail_viewer_component__WEBPACK_IMPORTED_MODULE_8__.DeckDetailViewerComponent],
    styles: [".deck-assignment-page[_ngcontent-%COMP%] {\n  max-width: 900px;\n  margin: 0 auto;\n  padding: 2rem;\n}\n\n.assignment-list[_ngcontent-%COMP%] {\n  display: grid;\n  gap: 1rem;\n  margin: 1.5rem 0;\n}\n\n.assignment-row[_ngcontent-%COMP%] {\n  display: grid;\n  grid-template-columns: minmax(120px, 1fr) minmax(220px, 2fr) auto;\n  align-items: center;\n  gap: 1rem;\n  padding: 1rem;\n  border: 1px solid #d5dbe0;\n  border-radius: 6px;\n}\n\n.assignment-row[_ngcontent-%COMP%]   select[_ngcontent-%COMP%], \n.assignment-row[_ngcontent-%COMP%]   button[_ngcontent-%COMP%], \n.save-button[_ngcontent-%COMP%] {\n  min-height: 2.5rem;\n}\n\n.assignment-row[_ngcontent-%COMP%]   select[_ngcontent-%COMP%] {\n  min-width: 0;\n  padding: 0.4rem;\n}\n\n.save-button[_ngcontent-%COMP%], \n.secondary-button[_ngcontent-%COMP%] {\n  border: 0;\n  border-radius: 4px;\n  padding: 0.55rem 1rem;\n  color: #fff;\n  background: #2563a6;\n  cursor: pointer;\n}\n\n.secondary-button[_ngcontent-%COMP%] {\n  background: #526579;\n}\n\nbutton[_ngcontent-%COMP%]:disabled {\n  cursor: not-allowed;\n  opacity: 0.55;\n}\n\n.message[_ngcontent-%COMP%] {\n  padding: 0.75rem 1rem;\n  border-radius: 4px;\n}\n\n.error[_ngcontent-%COMP%] {\n  color: #8b1e1e;\n  background: #fde8e8;\n}\n\n.status[_ngcontent-%COMP%] {\n  color: #165b35;\n  background: #e5f5eb;\n}\n\n.deck-editing[_ngcontent-%COMP%] {\n  margin-top: 2.5rem;\n  padding: 1rem 1.25rem;\n  border: 1px dashed var(--theme-border);\n  border-top: 3px solid var(--theme-link);\n  border-radius: 6px;\n  background: var(--theme-surface-muted);\n}\n\n.deck-editing[_ngcontent-%COMP%]   h3[_ngcontent-%COMP%] {\n  margin-top: 0;\n}\n\n.deck-editing-controls[_ngcontent-%COMP%] {\n  display: flex;\n  flex-wrap: wrap;\n  gap: 1rem;\n}\n\n.deck-editing-controls[_ngcontent-%COMP%]   select[_ngcontent-%COMP%] {\n  flex: 1 1 260px;\n  min-height: 2.5rem;\n  padding: 0.4rem;\n}\n\n.seat-controls[_ngcontent-%COMP%] {\n  grid-column: 1/-1;\n  display: flex;\n  flex-wrap: wrap;\n  align-items: center;\n  gap: 0.75rem;\n  padding-top: 0.5rem;\n  border-top: 1px solid var(--theme-border);\n}\n\n.human-toggle[_ngcontent-%COMP%] {\n  display: inline-flex;\n  align-items: center;\n  gap: 0.4rem;\n  cursor: pointer;\n}\n\n.icon-button[_ngcontent-%COMP%] {\n  padding: 0.55rem 0.8rem;\n}\n\n.key-backdrop[_ngcontent-%COMP%] {\n  position: fixed;\n  inset: 0;\n  z-index: 1000;\n  display: flex;\n  align-items: center;\n  justify-content: center;\n  background: rgba(0, 0, 0, 0.55);\n}\n\n.key-dialog[_ngcontent-%COMP%] {\n  width: min(520px, 92vw);\n  padding: 1.25rem;\n  border: 1px solid var(--theme-border);\n  border-radius: 8px;\n  background: var(--theme-surface);\n  color: var(--theme-text);\n  display: grid;\n  gap: 0.75rem;\n}\n\n.key-dialog[_ngcontent-%COMP%]   h3[_ngcontent-%COMP%], \n.key-dialog[_ngcontent-%COMP%]   p[_ngcontent-%COMP%] {\n  margin: 0;\n}\n\n.key-value[_ngcontent-%COMP%] {\n  width: 100%;\n  padding: 0.5rem;\n  font-family: monospace;\n  box-sizing: border-box;\n}\n\n@media (max-width: 650px) {\n  .assignment-row[_ngcontent-%COMP%] {\n    grid-template-columns: 1fr;\n  }\n}\n/*# sourceMappingURL=data:application/json;base64,eyJ2ZXJzaW9uIjozLCJzb3VyY2VzIjpbImRlY2stYXNzaWdubWVudC1wYWdlLmNvbXBvbmVudC5zY3NzIl0sIm5hbWVzIjpbXSwibWFwcGluZ3MiOiJBQUFBO0VBQ0UsZ0JBQUE7RUFDQSxjQUFBO0VBQ0EsYUFBQTtBQUNGOztBQUVBO0VBQ0UsYUFBQTtFQUNBLFNBQUE7RUFDQSxnQkFBQTtBQUNGOztBQUVBO0VBQ0UsYUFBQTtFQUNBLGlFQUFBO0VBQ0EsbUJBQUE7RUFDQSxTQUFBO0VBQ0EsYUFBQTtFQUNBLHlCQUFBO0VBQ0Esa0JBQUE7QUFDRjs7QUFFQTs7O0VBR0Usa0JBQUE7QUFDRjs7QUFFQTtFQUNFLFlBQUE7RUFDQSxlQUFBO0FBQ0Y7O0FBRUE7O0VBRUUsU0FBQTtFQUNBLGtCQUFBO0VBQ0EscUJBQUE7RUFDQSxXQUFBO0VBQ0EsbUJBQUE7RUFDQSxlQUFBO0FBQ0Y7O0FBRUE7RUFDRSxtQkFBQTtBQUNGOztBQUVBO0VBQ0UsbUJBQUE7RUFDQSxhQUFBO0FBQ0Y7O0FBRUE7RUFDRSxxQkFBQTtFQUNBLGtCQUFBO0FBQ0Y7O0FBRUE7RUFDRSxjQUFBO0VBQ0EsbUJBQUE7QUFDRjs7QUFFQTtFQUNFLGNBQUE7RUFDQSxtQkFBQTtBQUNGOztBQUVBO0VBQ0Usa0JBQUE7RUFDQSxxQkFBQTtFQUNBLHNDQUFBO0VBQ0EsdUNBQUE7RUFDQSxrQkFBQTtFQUNBLHNDQUFBO0FBQ0Y7O0FBRUE7RUFDRSxhQUFBO0FBQ0Y7O0FBRUE7RUFDRSxhQUFBO0VBQ0EsZUFBQTtFQUNBLFNBQUE7QUFDRjs7QUFFQTtFQUNFLGVBQUE7RUFDQSxrQkFBQTtFQUNBLGVBQUE7QUFDRjs7QUFFQTtFQUNFLGlCQUFBO0VBQ0EsYUFBQTtFQUNBLGVBQUE7RUFDQSxtQkFBQTtFQUNBLFlBQUE7RUFDQSxtQkFBQTtFQUNBLHlDQUFBO0FBQ0Y7O0FBRUE7RUFDRSxvQkFBQTtFQUNBLG1CQUFBO0VBQ0EsV0FBQTtFQUNBLGVBQUE7QUFDRjs7QUFFQTtFQUNFLHVCQUFBO0FBQ0Y7O0FBRUE7RUFDRSxlQUFBO0VBQ0EsUUFBQTtFQUNBLGFBQUE7RUFDQSxhQUFBO0VBQ0EsbUJBQUE7RUFDQSx1QkFBQTtFQUNBLCtCQUFBO0FBQ0Y7O0FBRUE7RUFDRSx1QkFBQTtFQUNBLGdCQUFBO0VBQ0EscUNBQUE7RUFDQSxrQkFBQTtFQUNBLGdDQUFBO0VBQ0Esd0JBQUE7RUFDQSxhQUFBO0VBQ0EsWUFBQTtBQUNGOztBQUVBOztFQUVFLFNBQUE7QUFDRjs7QUFFQTtFQUNFLFdBQUE7RUFDQSxlQUFBO0VBQ0Esc0JBQUE7RUFDQSxzQkFBQTtBQUNGOztBQUVBO0VBQ0U7SUFDRSwwQkFBQTtFQUNGO0FBQ0YiLCJmaWxlIjoiZGVjay1hc3NpZ25tZW50LXBhZ2UuY29tcG9uZW50LnNjc3MiLCJzb3VyY2VzQ29udGVudCI6WyIuZGVjay1hc3NpZ25tZW50LXBhZ2Uge1xyXG4gIG1heC13aWR0aDogOTAwcHg7XHJcbiAgbWFyZ2luOiAwIGF1dG87XHJcbiAgcGFkZGluZzogMnJlbTtcclxufVxyXG5cclxuLmFzc2lnbm1lbnQtbGlzdCB7XHJcbiAgZGlzcGxheTogZ3JpZDtcclxuICBnYXA6IDFyZW07XHJcbiAgbWFyZ2luOiAxLjVyZW0gMDtcclxufVxyXG5cclxuLmFzc2lnbm1lbnQtcm93IHtcclxuICBkaXNwbGF5OiBncmlkO1xyXG4gIGdyaWQtdGVtcGxhdGUtY29sdW1uczogbWlubWF4KDEyMHB4LCAxZnIpIG1pbm1heCgyMjBweCwgMmZyKSBhdXRvO1xyXG4gIGFsaWduLWl0ZW1zOiBjZW50ZXI7XHJcbiAgZ2FwOiAxcmVtO1xyXG4gIHBhZGRpbmc6IDFyZW07XHJcbiAgYm9yZGVyOiAxcHggc29saWQgI2Q1ZGJlMDtcclxuICBib3JkZXItcmFkaXVzOiA2cHg7XHJcbn1cclxuXHJcbi5hc3NpZ25tZW50LXJvdyBzZWxlY3QsXHJcbi5hc3NpZ25tZW50LXJvdyBidXR0b24sXHJcbi5zYXZlLWJ1dHRvbiB7XHJcbiAgbWluLWhlaWdodDogMi41cmVtO1xyXG59XHJcblxyXG4uYXNzaWdubWVudC1yb3cgc2VsZWN0IHtcclxuICBtaW4td2lkdGg6IDA7XHJcbiAgcGFkZGluZzogMC40cmVtO1xyXG59XHJcblxyXG4uc2F2ZS1idXR0b24sXHJcbi5zZWNvbmRhcnktYnV0dG9uIHtcclxuICBib3JkZXI6IDA7XHJcbiAgYm9yZGVyLXJhZGl1czogNHB4O1xyXG4gIHBhZGRpbmc6IDAuNTVyZW0gMXJlbTtcclxuICBjb2xvcjogI2ZmZjtcclxuICBiYWNrZ3JvdW5kOiAjMjU2M2E2O1xyXG4gIGN1cnNvcjogcG9pbnRlcjtcclxufVxyXG5cclxuLnNlY29uZGFyeS1idXR0b24ge1xyXG4gIGJhY2tncm91bmQ6ICM1MjY1Nzk7XHJcbn1cclxuXHJcbmJ1dHRvbjpkaXNhYmxlZCB7XHJcbiAgY3Vyc29yOiBub3QtYWxsb3dlZDtcclxuICBvcGFjaXR5OiAwLjU1O1xyXG59XHJcblxyXG4ubWVzc2FnZSB7XHJcbiAgcGFkZGluZzogMC43NXJlbSAxcmVtO1xyXG4gIGJvcmRlci1yYWRpdXM6IDRweDtcclxufVxyXG5cclxuLmVycm9yIHtcclxuICBjb2xvcjogIzhiMWUxZTtcclxuICBiYWNrZ3JvdW5kOiAjZmRlOGU4O1xyXG59XHJcblxyXG4uc3RhdHVzIHtcclxuICBjb2xvcjogIzE2NWIzNTtcclxuICBiYWNrZ3JvdW5kOiAjZTVmNWViO1xyXG59XHJcblxyXG4uZGVjay1lZGl0aW5nIHtcclxuICBtYXJnaW4tdG9wOiAyLjVyZW07XHJcbiAgcGFkZGluZzogMXJlbSAxLjI1cmVtO1xyXG4gIGJvcmRlcjogMXB4IGRhc2hlZCB2YXIoLS10aGVtZS1ib3JkZXIpO1xyXG4gIGJvcmRlci10b3A6IDNweCBzb2xpZCB2YXIoLS10aGVtZS1saW5rKTtcclxuICBib3JkZXItcmFkaXVzOiA2cHg7XHJcbiAgYmFja2dyb3VuZDogdmFyKC0tdGhlbWUtc3VyZmFjZS1tdXRlZCk7XHJcbn1cclxuXHJcbi5kZWNrLWVkaXRpbmcgaDMge1xyXG4gIG1hcmdpbi10b3A6IDA7XHJcbn1cclxuXHJcbi5kZWNrLWVkaXRpbmctY29udHJvbHMge1xyXG4gIGRpc3BsYXk6IGZsZXg7XHJcbiAgZmxleC13cmFwOiB3cmFwO1xyXG4gIGdhcDogMXJlbTtcclxufVxyXG5cclxuLmRlY2stZWRpdGluZy1jb250cm9scyBzZWxlY3Qge1xyXG4gIGZsZXg6IDEgMSAyNjBweDtcclxuICBtaW4taGVpZ2h0OiAyLjVyZW07XHJcbiAgcGFkZGluZzogMC40cmVtO1xyXG59XHJcblxyXG4uc2VhdC1jb250cm9scyB7XHJcbiAgZ3JpZC1jb2x1bW46IDEgLyAtMTtcclxuICBkaXNwbGF5OiBmbGV4O1xyXG4gIGZsZXgtd3JhcDogd3JhcDtcclxuICBhbGlnbi1pdGVtczogY2VudGVyO1xyXG4gIGdhcDogMC43NXJlbTtcclxuICBwYWRkaW5nLXRvcDogMC41cmVtO1xyXG4gIGJvcmRlci10b3A6IDFweCBzb2xpZCB2YXIoLS10aGVtZS1ib3JkZXIpO1xyXG59XHJcblxyXG4uaHVtYW4tdG9nZ2xlIHtcclxuICBkaXNwbGF5OiBpbmxpbmUtZmxleDtcclxuICBhbGlnbi1pdGVtczogY2VudGVyO1xyXG4gIGdhcDogMC40cmVtO1xyXG4gIGN1cnNvcjogcG9pbnRlcjtcclxufVxyXG5cclxuLmljb24tYnV0dG9uIHtcclxuICBwYWRkaW5nOiAwLjU1cmVtIDAuOHJlbTtcclxufVxyXG5cclxuLmtleS1iYWNrZHJvcCB7XHJcbiAgcG9zaXRpb246IGZpeGVkO1xyXG4gIGluc2V0OiAwO1xyXG4gIHotaW5kZXg6IDEwMDA7XHJcbiAgZGlzcGxheTogZmxleDtcclxuICBhbGlnbi1pdGVtczogY2VudGVyO1xyXG4gIGp1c3RpZnktY29udGVudDogY2VudGVyO1xyXG4gIGJhY2tncm91bmQ6IHJnYmEoMCwgMCwgMCwgMC41NSk7XHJcbn1cclxuXHJcbi5rZXktZGlhbG9nIHtcclxuICB3aWR0aDogbWluKDUyMHB4LCA5MnZ3KTtcclxuICBwYWRkaW5nOiAxLjI1cmVtO1xyXG4gIGJvcmRlcjogMXB4IHNvbGlkIHZhcigtLXRoZW1lLWJvcmRlcik7XHJcbiAgYm9yZGVyLXJhZGl1czogOHB4O1xyXG4gIGJhY2tncm91bmQ6IHZhcigtLXRoZW1lLXN1cmZhY2UpO1xyXG4gIGNvbG9yOiB2YXIoLS10aGVtZS10ZXh0KTtcclxuICBkaXNwbGF5OiBncmlkO1xyXG4gIGdhcDogMC43NXJlbTtcclxufVxyXG5cclxuLmtleS1kaWFsb2cgaDMsXHJcbi5rZXktZGlhbG9nIHAge1xyXG4gIG1hcmdpbjogMDtcclxufVxyXG5cclxuLmtleS12YWx1ZSB7XHJcbiAgd2lkdGg6IDEwMCU7XHJcbiAgcGFkZGluZzogMC41cmVtO1xyXG4gIGZvbnQtZmFtaWx5OiBtb25vc3BhY2U7XHJcbiAgYm94LXNpemluZzogYm9yZGVyLWJveDtcclxufVxyXG5cclxuQG1lZGlhIChtYXgtd2lkdGg6IDY1MHB4KSB7XHJcbiAgLmFzc2lnbm1lbnQtcm93IHtcclxuICAgIGdyaWQtdGVtcGxhdGUtY29sdW1uczogMWZyO1xyXG4gIH1cclxufVxyXG4iXX0= */\n/*# sourceMappingURL=data:application/json;charset=utf-8;base64,eyJ2ZXJzaW9uIjozLCJzb3VyY2VzIjpbIndlYnBhY2s6Ly8uL3NyYy9hcHAvZGVjay1hc3NpZ25tZW50L2RlY2stYXNzaWdubWVudC1wYWdlLmNvbXBvbmVudC5zY3NzIl0sIm5hbWVzIjpbXSwibWFwcGluZ3MiOiJBQUFBO0VBQ0UsZ0JBQUE7RUFDQSxjQUFBO0VBQ0EsYUFBQTtBQUNGOztBQUVBO0VBQ0UsYUFBQTtFQUNBLFNBQUE7RUFDQSxnQkFBQTtBQUNGOztBQUVBO0VBQ0UsYUFBQTtFQUNBLGlFQUFBO0VBQ0EsbUJBQUE7RUFDQSxTQUFBO0VBQ0EsYUFBQTtFQUNBLHlCQUFBO0VBQ0Esa0JBQUE7QUFDRjs7QUFFQTs7O0VBR0Usa0JBQUE7QUFDRjs7QUFFQTtFQUNFLFlBQUE7RUFDQSxlQUFBO0FBQ0Y7O0FBRUE7O0VBRUUsU0FBQTtFQUNBLGtCQUFBO0VBQ0EscUJBQUE7RUFDQSxXQUFBO0VBQ0EsbUJBQUE7RUFDQSxlQUFBO0FBQ0Y7O0FBRUE7RUFDRSxtQkFBQTtBQUNGOztBQUVBO0VBQ0UsbUJBQUE7RUFDQSxhQUFBO0FBQ0Y7O0FBRUE7RUFDRSxxQkFBQTtFQUNBLGtCQUFBO0FBQ0Y7O0FBRUE7RUFDRSxjQUFBO0VBQ0EsbUJBQUE7QUFDRjs7QUFFQTtFQUNFLGNBQUE7RUFDQSxtQkFBQTtBQUNGOztBQUVBO0VBQ0Usa0JBQUE7RUFDQSxxQkFBQTtFQUNBLHNDQUFBO0VBQ0EsdUNBQUE7RUFDQSxrQkFBQTtFQUNBLHNDQUFBO0FBQ0Y7O0FBRUE7RUFDRSxhQUFBO0FBQ0Y7O0FBRUE7RUFDRSxhQUFBO0VBQ0EsZUFBQTtFQUNBLFNBQUE7QUFDRjs7QUFFQTtFQUNFLGVBQUE7RUFDQSxrQkFBQTtFQUNBLGVBQUE7QUFDRjs7QUFFQTtFQUNFLGlCQUFBO0VBQ0EsYUFBQTtFQUNBLGVBQUE7RUFDQSxtQkFBQTtFQUNBLFlBQUE7RUFDQSxtQkFBQTtFQUNBLHlDQUFBO0FBQ0Y7O0FBRUE7RUFDRSxvQkFBQTtFQUNBLG1CQUFBO0VBQ0EsV0FBQTtFQUNBLGVBQUE7QUFDRjs7QUFFQTtFQUNFLHVCQUFBO0FBQ0Y7O0FBRUE7RUFDRSxlQUFBO0VBQ0EsUUFBQTtFQUNBLGFBQUE7RUFDQSxhQUFBO0VBQ0EsbUJBQUE7RUFDQSx1QkFBQTtFQUNBLCtCQUFBO0FBQ0Y7O0FBRUE7RUFDRSx1QkFBQTtFQUNBLGdCQUFBO0VBQ0EscUNBQUE7RUFDQSxrQkFBQTtFQUNBLGdDQUFBO0VBQ0Esd0JBQUE7RUFDQSxhQUFBO0VBQ0EsWUFBQTtBQUNGOztBQUVBOztFQUVFLFNBQUE7QUFDRjs7QUFFQTtFQUNFLFdBQUE7RUFDQSxlQUFBO0VBQ0Esc0JBQUE7RUFDQSxzQkFBQTtBQUNGOztBQUVBO0VBQ0U7SUFDRSwwQkFBQTtFQUNGO0FBQ0Y7QUFDQSxneUtBQWd5SyIsInNvdXJjZXNDb250ZW50IjpbIi5kZWNrLWFzc2lnbm1lbnQtcGFnZSB7XHJcbiAgbWF4LXdpZHRoOiA5MDBweDtcclxuICBtYXJnaW46IDAgYXV0bztcclxuICBwYWRkaW5nOiAycmVtO1xyXG59XHJcblxyXG4uYXNzaWdubWVudC1saXN0IHtcclxuICBkaXNwbGF5OiBncmlkO1xyXG4gIGdhcDogMXJlbTtcclxuICBtYXJnaW46IDEuNXJlbSAwO1xyXG59XHJcblxyXG4uYXNzaWdubWVudC1yb3cge1xyXG4gIGRpc3BsYXk6IGdyaWQ7XHJcbiAgZ3JpZC10ZW1wbGF0ZS1jb2x1bW5zOiBtaW5tYXgoMTIwcHgsIDFmcikgbWlubWF4KDIyMHB4LCAyZnIpIGF1dG87XHJcbiAgYWxpZ24taXRlbXM6IGNlbnRlcjtcclxuICBnYXA6IDFyZW07XHJcbiAgcGFkZGluZzogMXJlbTtcclxuICBib3JkZXI6IDFweCBzb2xpZCAjZDVkYmUwO1xyXG4gIGJvcmRlci1yYWRpdXM6IDZweDtcclxufVxyXG5cclxuLmFzc2lnbm1lbnQtcm93IHNlbGVjdCxcclxuLmFzc2lnbm1lbnQtcm93IGJ1dHRvbixcclxuLnNhdmUtYnV0dG9uIHtcclxuICBtaW4taGVpZ2h0OiAyLjVyZW07XHJcbn1cclxuXHJcbi5hc3NpZ25tZW50LXJvdyBzZWxlY3Qge1xyXG4gIG1pbi13aWR0aDogMDtcclxuICBwYWRkaW5nOiAwLjRyZW07XHJcbn1cclxuXHJcbi5zYXZlLWJ1dHRvbixcclxuLnNlY29uZGFyeS1idXR0b24ge1xyXG4gIGJvcmRlcjogMDtcclxuICBib3JkZXItcmFkaXVzOiA0cHg7XHJcbiAgcGFkZGluZzogMC41NXJlbSAxcmVtO1xyXG4gIGNvbG9yOiAjZmZmO1xyXG4gIGJhY2tncm91bmQ6ICMyNTYzYTY7XHJcbiAgY3Vyc29yOiBwb2ludGVyO1xyXG59XHJcblxyXG4uc2Vjb25kYXJ5LWJ1dHRvbiB7XHJcbiAgYmFja2dyb3VuZDogIzUyNjU3OTtcclxufVxyXG5cclxuYnV0dG9uOmRpc2FibGVkIHtcclxuICBjdXJzb3I6IG5vdC1hbGxvd2VkO1xyXG4gIG9wYWNpdHk6IDAuNTU7XHJcbn1cclxuXHJcbi5tZXNzYWdlIHtcclxuICBwYWRkaW5nOiAwLjc1cmVtIDFyZW07XHJcbiAgYm9yZGVyLXJhZGl1czogNHB4O1xyXG59XHJcblxyXG4uZXJyb3Ige1xyXG4gIGNvbG9yOiAjOGIxZTFlO1xyXG4gIGJhY2tncm91bmQ6ICNmZGU4ZTg7XHJcbn1cclxuXHJcbi5zdGF0dXMge1xyXG4gIGNvbG9yOiAjMTY1YjM1O1xyXG4gIGJhY2tncm91bmQ6ICNlNWY1ZWI7XHJcbn1cclxuXHJcbi5kZWNrLWVkaXRpbmcge1xyXG4gIG1hcmdpbi10b3A6IDIuNXJlbTtcclxuICBwYWRkaW5nOiAxcmVtIDEuMjVyZW07XHJcbiAgYm9yZGVyOiAxcHggZGFzaGVkIHZhcigtLXRoZW1lLWJvcmRlcik7XHJcbiAgYm9yZGVyLXRvcDogM3B4IHNvbGlkIHZhcigtLXRoZW1lLWxpbmspO1xyXG4gIGJvcmRlci1yYWRpdXM6IDZweDtcclxuICBiYWNrZ3JvdW5kOiB2YXIoLS10aGVtZS1zdXJmYWNlLW11dGVkKTtcclxufVxyXG5cclxuLmRlY2stZWRpdGluZyBoMyB7XHJcbiAgbWFyZ2luLXRvcDogMDtcclxufVxyXG5cclxuLmRlY2stZWRpdGluZy1jb250cm9scyB7XHJcbiAgZGlzcGxheTogZmxleDtcclxuICBmbGV4LXdyYXA6IHdyYXA7XHJcbiAgZ2FwOiAxcmVtO1xyXG59XHJcblxyXG4uZGVjay1lZGl0aW5nLWNvbnRyb2xzIHNlbGVjdCB7XHJcbiAgZmxleDogMSAxIDI2MHB4O1xyXG4gIG1pbi1oZWlnaHQ6IDIuNXJlbTtcclxuICBwYWRkaW5nOiAwLjRyZW07XHJcbn1cclxuXHJcbi5zZWF0LWNvbnRyb2xzIHtcclxuICBncmlkLWNvbHVtbjogMSAvIC0xO1xyXG4gIGRpc3BsYXk6IGZsZXg7XHJcbiAgZmxleC13cmFwOiB3cmFwO1xyXG4gIGFsaWduLWl0ZW1zOiBjZW50ZXI7XHJcbiAgZ2FwOiAwLjc1cmVtO1xyXG4gIHBhZGRpbmctdG9wOiAwLjVyZW07XHJcbiAgYm9yZGVyLXRvcDogMXB4IHNvbGlkIHZhcigtLXRoZW1lLWJvcmRlcik7XHJcbn1cclxuXHJcbi5odW1hbi10b2dnbGUge1xyXG4gIGRpc3BsYXk6IGlubGluZS1mbGV4O1xyXG4gIGFsaWduLWl0ZW1zOiBjZW50ZXI7XHJcbiAgZ2FwOiAwLjRyZW07XHJcbiAgY3Vyc29yOiBwb2ludGVyO1xyXG59XHJcblxyXG4uaWNvbi1idXR0b24ge1xyXG4gIHBhZGRpbmc6IDAuNTVyZW0gMC44cmVtO1xyXG59XHJcblxyXG4ua2V5LWJhY2tkcm9wIHtcclxuICBwb3NpdGlvbjogZml4ZWQ7XHJcbiAgaW5zZXQ6IDA7XHJcbiAgei1pbmRleDogMTAwMDtcclxuICBkaXNwbGF5OiBmbGV4O1xyXG4gIGFsaWduLWl0ZW1zOiBjZW50ZXI7XHJcbiAganVzdGlmeS1jb250ZW50OiBjZW50ZXI7XHJcbiAgYmFja2dyb3VuZDogcmdiYSgwLCAwLCAwLCAwLjU1KTtcclxufVxyXG5cclxuLmtleS1kaWFsb2cge1xyXG4gIHdpZHRoOiBtaW4oNTIwcHgsIDkydncpO1xyXG4gIHBhZGRpbmc6IDEuMjVyZW07XHJcbiAgYm9yZGVyOiAxcHggc29saWQgdmFyKC0tdGhlbWUtYm9yZGVyKTtcclxuICBib3JkZXItcmFkaXVzOiA4cHg7XHJcbiAgYmFja2dyb3VuZDogdmFyKC0tdGhlbWUtc3VyZmFjZSk7XHJcbiAgY29sb3I6IHZhcigtLXRoZW1lLXRleHQpO1xyXG4gIGRpc3BsYXk6IGdyaWQ7XHJcbiAgZ2FwOiAwLjc1cmVtO1xyXG59XHJcblxyXG4ua2V5LWRpYWxvZyBoMyxcclxuLmtleS1kaWFsb2cgcCB7XHJcbiAgbWFyZ2luOiAwO1xyXG59XHJcblxyXG4ua2V5LXZhbHVlIHtcclxuICB3aWR0aDogMTAwJTtcclxuICBwYWRkaW5nOiAwLjVyZW07XHJcbiAgZm9udC1mYW1pbHk6IG1vbm9zcGFjZTtcclxuICBib3gtc2l6aW5nOiBib3JkZXItYm94O1xyXG59XHJcblxyXG5AbWVkaWEgKG1heC13aWR0aDogNjUwcHgpIHtcclxuICAuYXNzaWdubWVudC1yb3cge1xyXG4gICAgZ3JpZC10ZW1wbGF0ZS1jb2x1bW5zOiAxZnI7XHJcbiAgfVxyXG59XHJcbiJdLCJzb3VyY2VSb290IjoiIn0= */"]
  });
}

/***/ },

/***/ 2515
/*!***********************************************************!*\
  !*** ./src/app/deck-assignment/deck-assignment.module.ts ***!
  \***********************************************************/
(__unused_webpack_module, __webpack_exports__, __webpack_require__) {

__webpack_require__.r(__webpack_exports__);
/* harmony export */ __webpack_require__.d(__webpack_exports__, {
/* harmony export */   DeckAssignmentModule: () => (/* binding */ DeckAssignmentModule)
/* harmony export */ });
/* harmony import */ var _angular_common__WEBPACK_IMPORTED_MODULE_0__ = __webpack_require__(/*! @angular/common */ 9748);
/* harmony import */ var _angular_forms__WEBPACK_IMPORTED_MODULE_1__ = __webpack_require__(/*! @angular/forms */ 4456);
/* harmony import */ var _angular_router__WEBPACK_IMPORTED_MODULE_2__ = __webpack_require__(/*! @angular/router */ 6264);
/* harmony import */ var _shared_header_footer_header_footer_module__WEBPACK_IMPORTED_MODULE_3__ = __webpack_require__(/*! ../shared/header-footer/header-footer.module */ 4699);
/* harmony import */ var _deck_assignment_page_component__WEBPACK_IMPORTED_MODULE_4__ = __webpack_require__(/*! ./deck-assignment-page.component */ 912);
/* harmony import */ var _deck_detail_viewer_component__WEBPACK_IMPORTED_MODULE_5__ = __webpack_require__(/*! ./deck-detail-viewer.component */ 9845);
/* harmony import */ var _angular_core__WEBPACK_IMPORTED_MODULE_6__ = __webpack_require__(/*! @angular/core */ 6124);
/* harmony import */ var _angular_core__WEBPACK_IMPORTED_MODULE_7__ = __webpack_require__(/*! @angular/core */ 4363);







class DeckAssignmentModule {
  static ɵfac = function DeckAssignmentModule_Factory(__ngFactoryType__) {
    return new (__ngFactoryType__ || DeckAssignmentModule)();
  };
  static ɵmod = /*@__PURE__*/_angular_core__WEBPACK_IMPORTED_MODULE_6__["ɵɵdefineNgModule"]({
    type: DeckAssignmentModule
  });
  static ɵinj = /*@__PURE__*/_angular_core__WEBPACK_IMPORTED_MODULE_7__["ɵɵdefineInjector"]({
    imports: [_angular_common__WEBPACK_IMPORTED_MODULE_0__.CommonModule, _angular_forms__WEBPACK_IMPORTED_MODULE_1__.FormsModule, _angular_router__WEBPACK_IMPORTED_MODULE_2__.RouterModule, _shared_header_footer_header_footer_module__WEBPACK_IMPORTED_MODULE_3__.HeaderFooterModule]
  });
}
(function () {
  (typeof ngJitMode === "undefined" || ngJitMode) && _angular_core__WEBPACK_IMPORTED_MODULE_6__["ɵɵsetNgModuleScope"](DeckAssignmentModule, {
    declarations: [_deck_assignment_page_component__WEBPACK_IMPORTED_MODULE_4__.DeckAssignmentPageComponent, _deck_detail_viewer_component__WEBPACK_IMPORTED_MODULE_5__.DeckDetailViewerComponent],
    imports: [_angular_common__WEBPACK_IMPORTED_MODULE_0__.CommonModule, _angular_forms__WEBPACK_IMPORTED_MODULE_1__.FormsModule, _angular_router__WEBPACK_IMPORTED_MODULE_2__.RouterModule, _shared_header_footer_header_footer_module__WEBPACK_IMPORTED_MODULE_3__.HeaderFooterModule],
    exports: [_deck_assignment_page_component__WEBPACK_IMPORTED_MODULE_4__.DeckAssignmentPageComponent]
  });
})();

/***/ },

/***/ 9845
/*!*****************************************************************!*\
  !*** ./src/app/deck-assignment/deck-detail-viewer.component.ts ***!
  \*****************************************************************/
(__unused_webpack_module, __webpack_exports__, __webpack_require__) {

__webpack_require__.r(__webpack_exports__);
/* harmony export */ __webpack_require__.d(__webpack_exports__, {
/* harmony export */   DeckDetailViewerComponent: () => (/* binding */ DeckDetailViewerComponent)
/* harmony export */ });
/* harmony import */ var _angular_common_http__WEBPACK_IMPORTED_MODULE_0__ = __webpack_require__(/*! @angular/common/http */ 698);
/* harmony import */ var _angular_core__WEBPACK_IMPORTED_MODULE_1__ = __webpack_require__(/*! @angular/core */ 4363);
/* harmony import */ var _angular_core__WEBPACK_IMPORTED_MODULE_2__ = __webpack_require__(/*! @angular/core */ 6124);
/* harmony import */ var _services_PreparedDeckApiService__WEBPACK_IMPORTED_MODULE_3__ = __webpack_require__(/*! ../../services/PreparedDeckApiService */ 9444);
/* harmony import */ var _angular_forms__WEBPACK_IMPORTED_MODULE_4__ = __webpack_require__(/*! @angular/forms */ 4456);





const _forTrack0 = ($index, $item) => $item.id;
function DeckDetailViewerComponent_Conditional_7_Template(rf, ctx) {
  if (rf & 1) {
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](0, "p", 5);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtext"](1, "Loading deck\u2026");
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]();
  }
}
function DeckDetailViewerComponent_Conditional_8_Template(rf, ctx) {
  if (rf & 1) {
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](0, "p", 6);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtext"](1);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]();
  }
  if (rf & 2) {
    const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵnextContext"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtextInterpolate"](ctx_r0.errorMessage);
  }
}
function DeckDetailViewerComponent_Conditional_9_For_22_Conditional_4_Template(rf, ctx) {
  if (rf & 1) {
    const _r3 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵgetCurrentView"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](0, "input", 23);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵlistener"]("ngModelChange", function DeckDetailViewerComponent_Conditional_9_For_22_Conditional_4_Template_input_ngModelChange_0_listener($event) {
      _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵrestoreView"](_r3);
      const card_r4 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵnextContext"]().$implicit;
      const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵnextContext"](2);
      return _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵresetView"](ctx_r0.changeAmount(card_r4, $event));
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]();
  }
  if (rf & 2) {
    const card_r4 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵnextContext"]().$implicit;
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵproperty"]("name", "amount-" + card_r4.id)("ngModel", card_r4.amount);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵattribute"]("aria-label", "Amount of " + card_r4.cardName);
  }
}
function DeckDetailViewerComponent_Conditional_9_For_22_Conditional_5_Template(rf, ctx) {
  if (rf & 1) {
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtext"](0);
  }
  if (rf & 2) {
    const card_r4 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵnextContext"]().$implicit;
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtextInterpolate1"](" ", card_r4.amount, " ");
  }
}
function DeckDetailViewerComponent_Conditional_9_For_22_Conditional_7_Template(rf, ctx) {
  if (rf & 1) {
    const _r5 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵgetCurrentView"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](0, "button", 24);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵlistener"]("click", function DeckDetailViewerComponent_Conditional_9_For_22_Conditional_7_Template_button_click_0_listener() {
      _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵrestoreView"](_r5);
      const card_r4 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵnextContext"]().$implicit;
      const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵnextContext"](2);
      return _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵresetView"](ctx_r0.toggleAmountEdit(card_r4));
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelement"](1, "i", 25);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]();
  }
  if (rf & 2) {
    const card_r4 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵnextContext"]().$implicit;
    const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵnextContext"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵproperty"]("disabled", ctx_r0.isSaving);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵattribute"]("aria-label", "Edit amount of " + card_r4.cardName);
  }
}
function DeckDetailViewerComponent_Conditional_9_For_22_Conditional_8_Template(rf, ctx) {
  if (rf & 1) {
    const _r6 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵgetCurrentView"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](0, "button", 26);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵlistener"]("click", function DeckDetailViewerComponent_Conditional_9_For_22_Conditional_8_Template_button_click_0_listener() {
      _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵrestoreView"](_r6);
      const card_r4 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵnextContext"]().$implicit;
      const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵnextContext"](2);
      return _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵresetView"](ctx_r0.removeCard(card_r4));
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelement"](1, "i", 27);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]();
  }
  if (rf & 2) {
    const card_r4 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵnextContext"]().$implicit;
    const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵnextContext"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵproperty"]("disabled", ctx_r0.isSaving);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵattribute"]("aria-label", "Remove " + card_r4.cardName + " from the deck");
  }
}
function DeckDetailViewerComponent_Conditional_9_For_22_Template(rf, ctx) {
  if (rf & 1) {
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](0, "tr")(1, "td");
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtext"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](3, "td");
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵconditionalCreate"](4, DeckDetailViewerComponent_Conditional_9_For_22_Conditional_4_Template, 1, 3, "input", 19)(5, DeckDetailViewerComponent_Conditional_9_For_22_Conditional_5_Template, 1, 1);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](6, "td", 20);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵconditionalCreate"](7, DeckDetailViewerComponent_Conditional_9_For_22_Conditional_7_Template, 2, 2, "button", 21);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵconditionalCreate"](8, DeckDetailViewerComponent_Conditional_9_For_22_Conditional_8_Template, 2, 2, "button", 22);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]()();
  }
  if (rf & 2) {
    const card_r4 = ctx.$implicit;
    const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵnextContext"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵclassProp"]("commander", card_r4.commander);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtextInterpolate"](card_r4.cardName);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵconditional"](ctx_r0.editingCardId === card_r4.id ? 4 : 5);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"](3);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵconditional"](card_r4.basicLand && !ctx_r0.readOnly ? 7 : -1);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵconditional"](!card_r4.commander && !ctx_r0.readOnly ? 8 : -1);
  }
}
function DeckDetailViewerComponent_Conditional_9_Conditional_23_Template(rf, ctx) {
  if (rf & 1) {
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](0, "p", 16);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtext"](1, "Card changes are applied when you press \"Save deck details\".");
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]();
  }
}
function DeckDetailViewerComponent_Conditional_9_Conditional_24_Template(rf, ctx) {
  if (rf & 1) {
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](0, "p", 16);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtext"](1);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]();
  }
  if (rf & 2) {
    const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵnextContext"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtextInterpolate"](ctx_r0.statusMessage);
  }
}
function DeckDetailViewerComponent_Conditional_9_Conditional_26_Conditional_0_Conditional_2_Template(rf, ctx) {
  if (rf & 1) {
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtext"](0);
  }
  if (rf & 2) {
    const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵnextContext"](4);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtextInterpolate1"](" Assigned to: ", ctx_r0.usage.assignedPlayers.join(", "), ". ");
  }
}
function DeckDetailViewerComponent_Conditional_9_Conditional_26_Conditional_0_Conditional_3_Template(rf, ctx) {
  if (rf & 1) {
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtext"](0);
  }
  if (rf & 2) {
    const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵnextContext"](4);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtextInterpolate1"](" Referenced by saves: ", ctx_r0.usage.sessionTitles.join(", "), ". ");
  }
}
function DeckDetailViewerComponent_Conditional_9_Conditional_26_Conditional_0_Template(rf, ctx) {
  if (rf & 1) {
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](0, "p", 28);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtext"](1, " Warning: This deck is still in use. ");
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵconditionalCreate"](2, DeckDetailViewerComponent_Conditional_9_Conditional_26_Conditional_0_Conditional_2_Template, 1, 1);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵconditionalCreate"](3, DeckDetailViewerComponent_Conditional_9_Conditional_26_Conditional_0_Conditional_3_Template, 1, 1);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtext"](4, " Deleting it leaves these players without a deck. ");
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]();
  }
  if (rf & 2) {
    const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵnextContext"](3);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵconditional"](ctx_r0.usage.assignedPlayers.length > 0 ? 2 : -1);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵconditional"](ctx_r0.usage.sessionTitles.length > 0 ? 3 : -1);
  }
}
function DeckDetailViewerComponent_Conditional_9_Conditional_26_Template(rf, ctx) {
  if (rf & 1) {
    const _r7 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵgetCurrentView"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵconditionalCreate"](0, DeckDetailViewerComponent_Conditional_9_Conditional_26_Conditional_0_Template, 5, 2, "p", 28);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](1, "div", 29)(2, "label", 30)(3, "input", 31);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtwoWayListener"]("ngModelChange", function DeckDetailViewerComponent_Conditional_9_Conditional_26_Template_input_ngModelChange_3_listener($event) {
      _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵrestoreView"](_r7);
      const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵnextContext"](2);
      _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtwoWayBindingSet"](ctx_r0.confirmDelete, $event) || (ctx_r0.confirmDelete = $event);
      return _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵresetView"]($event);
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtext"](4, " Confirm ");
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](5, "button", 32);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵlistener"]("click", function DeckDetailViewerComponent_Conditional_9_Conditional_26_Template_button_click_5_listener() {
      _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵrestoreView"](_r7);
      const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵnextContext"](2);
      return _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵresetView"](ctx_r0.deleteDeck());
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtext"](6);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]()();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](7, "button", 33);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtext"](8);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]();
  }
  if (rf & 2) {
    const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵnextContext"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵconditional"](ctx_r0.isInUse && ctx_r0.usage ? 0 : -1);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"](3);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtwoWayProperty"]("ngModel", ctx_r0.confirmDelete);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵproperty"]("disabled", ctx_r0.isSaving || ctx_r0.isDeleting);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵproperty"]("disabled", !ctx_r0.confirmDelete || ctx_r0.isSaving || ctx_r0.isDeleting);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtextInterpolate1"](" ", ctx_r0.isDeleting ? "Deleting\u2026" : "Delete Deck", " ");
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵproperty"]("disabled", ctx_r0.isSaving || ctx_r0.isDeleting || ctx_r0.name.trim().length === 0);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtextInterpolate1"](" ", ctx_r0.isSaving ? "Saving\u2026" : "Save deck details", " ");
  }
}
function DeckDetailViewerComponent_Conditional_9_Template(rf, ctx) {
  if (rf & 1) {
    const _r2 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵgetCurrentView"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](0, "form", 7);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵlistener"]("ngSubmit", function DeckDetailViewerComponent_Conditional_9_Template_form_ngSubmit_0_listener() {
      _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵrestoreView"](_r2);
      const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵnextContext"]();
      return _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵresetView"](ctx_r0.save());
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](1, "label", 8);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtext"](2, " Deck name ");
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](3, "input", 9);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtwoWayListener"]("ngModelChange", function DeckDetailViewerComponent_Conditional_9_Template_input_ngModelChange_3_listener($event) {
      _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵrestoreView"](_r2);
      const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵnextContext"]();
      _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtwoWayBindingSet"](ctx_r0.name, $event) || (ctx_r0.name = $event);
      return _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵresetView"]($event);
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]()();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](4, "label", 8);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtext"](5, " Description ");
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](6, "textarea", 10);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtwoWayListener"]("ngModelChange", function DeckDetailViewerComponent_Conditional_9_Template_textarea_ngModelChange_6_listener($event) {
      _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵrestoreView"](_r2);
      const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵnextContext"]();
      _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtwoWayBindingSet"](ctx_r0.description, $event) || (ctx_r0.description = $event);
      return _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵresetView"]($event);
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]()();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](7, "h3");
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtext"](8);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](9, "div", 11)(10, "table")(11, "thead")(12, "tr")(13, "th", 12);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtext"](14, "Card");
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](15, "th", 12);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtext"](16, "Amount");
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](17, "th", 13)(18, "span", 14);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtext"](19, "Actions");
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]()()()();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](20, "tbody");
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵrepeaterCreate"](21, DeckDetailViewerComponent_Conditional_9_For_22_Template, 9, 6, "tr", 15, _forTrack0);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]()()();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵconditionalCreate"](23, DeckDetailViewerComponent_Conditional_9_Conditional_23_Template, 2, 0, "p", 16);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵconditionalCreate"](24, DeckDetailViewerComponent_Conditional_9_Conditional_24_Template, 2, 1, "p", 16);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](25, "footer", 17);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵconditionalCreate"](26, DeckDetailViewerComponent_Conditional_9_Conditional_26_Template, 9, 7);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](27, "button", 18);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵlistener"]("click", function DeckDetailViewerComponent_Conditional_9_Template_button_click_27_listener() {
      _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵrestoreView"](_r2);
      const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵnextContext"]();
      return _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵresetView"](ctx_r0.closed.emit());
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtext"](28, "Close");
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]()()();
  }
  if (rf & 2) {
    const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵnextContext"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"](3);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtwoWayProperty"]("ngModel", ctx_r0.name);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵproperty"]("disabled", ctx_r0.isSaving || ctx_r0.readOnly);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"](3);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtwoWayProperty"]("ngModel", ctx_r0.description);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵproperty"]("disabled", ctx_r0.isSaving || ctx_r0.readOnly);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtextInterpolate2"]("Cards (", ctx_r0.individualCardCount, " individual | ", ctx_r0.totalCardCount, " total)");
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"](13);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵrepeater"](ctx_r0.cards);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵconditional"](ctx_r0.cardsChanged ? 23 : -1);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵconditional"](ctx_r0.statusMessage ? 24 : -1);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵconditional"](!ctx_r0.readOnly ? 26 : -1);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵproperty"]("disabled", ctx_r0.isSaving);
  }
}
class DeckDetailViewerComponent {
  deckApi;
  deckId;
  readOnly = false;
  closed = new _angular_core__WEBPACK_IMPORTED_MODULE_1__.EventEmitter();
  deckUpdated = new _angular_core__WEBPACK_IMPORTED_MODULE_1__.EventEmitter();
  deckDeleted = new _angular_core__WEBPACK_IMPORTED_MODULE_1__.EventEmitter();
  deck = null;
  cards = [];
  editingCardId = null;
  cardsChanged = false;
  confirmDelete = false;
  isDeleting = false;
  name = '';
  description = '';
  isLoading = false;
  isSaving = false;
  errorMessage = '';
  statusMessage = '';
  usage = null;
  get isInUse() {
    return !!this.usage && (this.usage.assignedPlayers.length > 0 || this.usage.sessionTitles.length > 0);
  }
  get individualCardCount() {
    return this.cards.length;
  }
  get totalCardCount() {
    return this.cards.reduce((total, card) => total + card.amount, 0);
  }
  constructor(deckApi) {
    this.deckApi = deckApi;
  }
  ngOnChanges(changes) {
    if (changes['deckId']) {
      this.load();
    }
  }
  load() {
    this.isLoading = true;
    this.errorMessage = '';
    this.statusMessage = '';
    this.usage = null;
    if (!this.readOnly) {
      this.deckApi.getDeckUsage(this.deckId).subscribe({
        next: usage => this.usage = usage,
        error: () => this.usage = null
      });
    }
    this.deckApi.getDeckDetails(this.deckId).subscribe({
      next: deck => {
        this.applyDeck(deck);
        this.isLoading = false;
      },
      error: error => {
        this.errorMessage = this.getErrorMessage(error, 'Could not load deck details.');
        this.isLoading = false;
      }
    });
  }
  applyDeck(deck) {
    this.deck = deck;
    this.cards = deck.cards.map(card => ({
      ...card
    })).sort((a, b) => Number(b.commander) - Number(a.commander));
    this.cardsChanged = false;
    this.editingCardId = null;
    this.confirmDelete = false;
    this.name = deck.name;
    this.description = deck.description ?? '';
  }
  removeCard(card) {
    if (this.readOnly) {
      return;
    }
    this.cards = this.cards.filter(entry => entry.id !== card.id);
    this.cardsChanged = true;
    this.statusMessage = '';
  }
  toggleAmountEdit(card) {
    if (this.readOnly) {
      return;
    }
    this.editingCardId = this.editingCardId === card.id ? null : card.id;
  }
  changeAmount(card, value) {
    const amount = Math.floor(Number(value));
    if (!this.readOnly && Number.isFinite(amount) && amount >= 1 && amount !== card.amount) {
      card.amount = amount;
      this.cardsChanged = true;
      this.statusMessage = '';
    }
  }
  deleteDeck() {
    if (this.readOnly || !this.deck || !this.confirmDelete || this.isDeleting) {
      return;
    }
    this.isDeleting = true;
    this.errorMessage = '';
    this.deckApi.deleteDeck(this.deck.id).subscribe({
      next: () => {
        this.isDeleting = false;
        this.deckDeleted.emit(this.deckId);
      },
      error: error => {
        this.errorMessage = this.getErrorMessage(error, 'Could not delete the deck.');
        this.isDeleting = false;
      }
    });
  }
  save() {
    if (this.readOnly || !this.deck || this.name.trim().length === 0 || this.isSaving) {
      return;
    }
    this.isSaving = true;
    this.errorMessage = '';
    this.statusMessage = '';
    const cards = this.cardsChanged ? this.cards.map(card => ({
      id: card.id,
      amount: card.amount
    })) : undefined;
    this.deckApi.updateDeckDetails(this.deck.id, this.name, this.description, cards).subscribe({
      next: deck => {
        this.applyDeck(deck);
        this.deckUpdated.emit({
          id: deck.id,
          name: deck.name,
          description: deck.description,
          commanderName: deck.cards.filter(card => card.commander).map(card => card.cardName).join(' / ') || null
        });
        this.statusMessage = 'Deck details saved.';
        this.isSaving = false;
      },
      error: error => {
        this.errorMessage = this.getErrorMessage(error, 'Could not save deck details.');
        this.isSaving = false;
      }
    });
  }
  getErrorMessage(error, fallback) {
    if (error instanceof _angular_common_http__WEBPACK_IMPORTED_MODULE_0__.HttpErrorResponse && error.error?.message) {
      return error.error.message;
    }
    return error instanceof Error ? error.message : fallback;
  }
  static ɵfac = function DeckDetailViewerComponent_Factory(__ngFactoryType__) {
    return new (__ngFactoryType__ || DeckDetailViewerComponent)(_angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵdirectiveInject"](_services_PreparedDeckApiService__WEBPACK_IMPORTED_MODULE_3__.PreparedDeckApiService));
  };
  static ɵcmp = /*@__PURE__*/_angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵdefineComponent"]({
    type: DeckDetailViewerComponent,
    selectors: [["app-deck-detail-viewer"]],
    inputs: {
      deckId: "deckId",
      readOnly: [0, "readonly", "readOnly"]
    },
    outputs: {
      closed: "closed",
      deckUpdated: "deckUpdated",
      deckDeleted: "deckDeleted"
    },
    standalone: false,
    features: [_angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵNgOnChangesFeature"]],
    decls: 10,
    vars: 3,
    consts: [[1, "dialog-backdrop", 3, "click"], ["role", "dialog", "aria-modal", "true", "aria-labelledby", "deck-detail-title", 1, "deck-dialog", 3, "click"], [1, "dialog-header"], ["id", "deck-detail-title"], ["type", "button", "aria-label", "Close deck details", 1, "close-button", 3, "click"], ["role", "status"], ["role", "alert", 1, "message", "error"], [3, "ngSubmit"], [1, "field"], ["name", "name", "required", "", "maxlength", "255", 3, "ngModelChange", "ngModel", "disabled"], ["name", "description", "rows", "4", 3, "ngModelChange", "ngModel", "disabled"], [1, "card-table-scroll"], ["scope", "col"], ["scope", "col", 1, "actions-column"], [1, "visually-hidden"], [3, "commander"], ["role", "status", 1, "message", "status"], [1, "dialog-actions"], ["type", "button", 1, "cancel-button", 3, "click", "disabled"], ["type", "number", "min", "1", "step", "1", 1, "amount-input", 3, "name", "ngModel"], [1, "row-actions"], ["type", "button", "title", "Edit amount", 1, "icon-button", "edit-button", 3, "disabled"], ["type", "button", "title", "Remove card", 1, "icon-button", "trash-button", 3, "disabled"], ["type", "number", "min", "1", "step", "1", 1, "amount-input", 3, "ngModelChange", "name", "ngModel"], ["type", "button", "title", "Edit amount", 1, "icon-button", "edit-button", 3, "click", "disabled"], ["aria-hidden", "true", 1, "fa-solid", "fa-pen"], ["type", "button", "title", "Remove card", 1, "icon-button", "trash-button", 3, "click", "disabled"], ["aria-hidden", "true", 1, "fa-solid", "fa-trash-can"], ["role", "alert", 1, "message", "error", "delete-warning"], [1, "delete-group"], [1, "delete-confirm"], ["type", "checkbox", "name", "confirmDelete", 3, "ngModelChange", "ngModel", "disabled"], ["type", "button", 1, "delete-button", 3, "click", "disabled"], ["type", "submit", 1, "save-button", 3, "disabled"]],
    template: function DeckDetailViewerComponent_Template(rf, ctx) {
      if (rf & 1) {
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](0, "div", 0);
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵlistener"]("click", function DeckDetailViewerComponent_Template_div_click_0_listener() {
          return ctx.closed.emit();
        });
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](1, "section", 1);
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵlistener"]("click", function DeckDetailViewerComponent_Template_section_click_1_listener($event) {
          return $event.stopPropagation();
        });
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](2, "header", 2)(3, "h2", 3);
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtext"](4, "Deck details");
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](5, "button", 4);
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵlistener"]("click", function DeckDetailViewerComponent_Template_button_click_5_listener() {
          return ctx.closed.emit();
        });
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtext"](6, "\u00D7");
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]()();
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵconditionalCreate"](7, DeckDetailViewerComponent_Conditional_7_Template, 2, 0, "p", 5);
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵconditionalCreate"](8, DeckDetailViewerComponent_Conditional_8_Template, 2, 1, "p", 6);
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵconditionalCreate"](9, DeckDetailViewerComponent_Conditional_9_Template, 29, 10, "form");
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]()();
      }
      if (rf & 2) {
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"](7);
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵconditional"](ctx.isLoading ? 7 : -1);
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵconditional"](ctx.errorMessage ? 8 : -1);
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵconditional"](ctx.deck && !ctx.isLoading ? 9 : -1);
      }
    },
    dependencies: [_angular_forms__WEBPACK_IMPORTED_MODULE_4__["ɵNgNoValidate"], _angular_forms__WEBPACK_IMPORTED_MODULE_4__.DefaultValueAccessor, _angular_forms__WEBPACK_IMPORTED_MODULE_4__.NumberValueAccessor, _angular_forms__WEBPACK_IMPORTED_MODULE_4__.CheckboxControlValueAccessor, _angular_forms__WEBPACK_IMPORTED_MODULE_4__.NgControlStatus, _angular_forms__WEBPACK_IMPORTED_MODULE_4__.NgControlStatusGroup, _angular_forms__WEBPACK_IMPORTED_MODULE_4__.RequiredValidator, _angular_forms__WEBPACK_IMPORTED_MODULE_4__.MaxLengthValidator, _angular_forms__WEBPACK_IMPORTED_MODULE_4__.MinValidator, _angular_forms__WEBPACK_IMPORTED_MODULE_4__.NgModel, _angular_forms__WEBPACK_IMPORTED_MODULE_4__.NgForm],
    styles: [".dialog-backdrop[_ngcontent-%COMP%] {\n  position: fixed;\n  inset: 0;\n  z-index: 1000;\n  display: grid;\n  place-items: center;\n  padding: 1rem;\n  background: rgba(0, 0, 0, 0.55);\n}\n\n.deck-dialog[_ngcontent-%COMP%] {\n  width: min(760px, 100%);\n  max-height: 90vh;\n  overflow: auto;\n  padding: 1.25rem;\n  border-radius: 8px;\n  background: var(--theme-surface);\n  color: var(--theme-text);\n  box-shadow: 0 12px 40px rgba(0, 0, 0, 0.3);\n}\n\n[_nghost-%COMP%] {\n  --commander-highlight: #2563a6;\n}\n\n.dark-mode[_nghost-%COMP%], .dark-mode   [_nghost-%COMP%] {\n  --commander-highlight: #d4af37;\n}\n\ntr.commander[_ngcontent-%COMP%]   td[_ngcontent-%COMP%] {\n  border-top: 2px solid var(--commander-highlight);\n  border-bottom: 2px solid var(--commander-highlight);\n  font-weight: 700;\n}\n\ntr.commander[_ngcontent-%COMP%]   td[_ngcontent-%COMP%]:first-child {\n  border-left: 2px solid var(--commander-highlight);\n  text-decoration: underline;\n}\n\ntr.commander[_ngcontent-%COMP%]   td[_ngcontent-%COMP%]:last-child {\n  border-right: 2px solid var(--commander-highlight);\n}\n\n.dialog-header[_ngcontent-%COMP%], \n.dialog-actions[_ngcontent-%COMP%] {\n  display: flex;\n  align-items: center;\n  justify-content: space-between;\n  gap: 0.75rem;\n}\n\n.dialog-header[_ngcontent-%COMP%]   h2[_ngcontent-%COMP%] {\n  margin: 0 0 1rem;\n}\n\n.close-button[_ngcontent-%COMP%] {\n  align-self: flex-start;\n  border: 0;\n  background: transparent;\n  color: var(--theme-text);\n  font-size: 1.6rem;\n  cursor: pointer;\n}\n\n.field[_ngcontent-%COMP%] {\n  display: grid;\n  gap: 0.4rem;\n  margin: 0.9rem 0;\n  font-weight: 600;\n}\n\n.field[_ngcontent-%COMP%]   input[_ngcontent-%COMP%], \n.field[_ngcontent-%COMP%]   textarea[_ngcontent-%COMP%] {\n  width: 100%;\n  box-sizing: border-box;\n  padding: 0.6rem;\n  border: 1px solid var(--theme-border);\n  border-radius: 4px;\n  background: var(--theme-surface-muted);\n  color: var(--theme-text);\n  font: inherit;\n  font-weight: 400;\n}\n\n.field[_ngcontent-%COMP%]   textarea[_ngcontent-%COMP%] {\n  resize: vertical;\n}\n\n.card-table-scroll[_ngcontent-%COMP%] {\n  max-height: 35vh;\n  overflow: auto;\n  border: 1px solid var(--theme-border);\n}\n\ntable[_ngcontent-%COMP%] {\n  width: 100%;\n  border-collapse: collapse;\n}\n\nth[_ngcontent-%COMP%], \ntd[_ngcontent-%COMP%] {\n  padding: 0.55rem;\n  border-bottom: 1px solid var(--theme-border);\n  text-align: left;\n}\n\nth[_ngcontent-%COMP%] {\n  position: sticky;\n  top: 0;\n  background: var(--theme-surface-alt);\n}\n\n.dialog-actions[_ngcontent-%COMP%] {\n  flex-wrap: wrap;\n  justify-content: flex-end;\n  margin-top: 1rem;\n}\n\n.delete-warning[_ngcontent-%COMP%] {\n  flex: 1 1 100%;\n  margin: 0;\n  padding: 0.5rem 0.75rem;\n  border: 1px solid #c0392b;\n  border-radius: 4px;\n  color: var(--theme-text);\n}\n\n.delete-group[_ngcontent-%COMP%] {\n  display: flex;\n  align-items: center;\n  gap: 0.5rem;\n  margin-right: auto;\n}\n\n.delete-confirm[_ngcontent-%COMP%] {\n  display: flex;\n  align-items: center;\n  gap: 0.35rem;\n}\n\n.delete-button[_ngcontent-%COMP%] {\n  min-height: 2.5rem;\n  padding: 0.5rem 0.9rem;\n  border: 0;\n  border-radius: 4px;\n  color: #fff;\n  background: #b42318;\n  cursor: pointer;\n}\n\n.actions-column[_ngcontent-%COMP%] {\n  width: 5.5rem;\n}\n\n.row-actions[_ngcontent-%COMP%] {\n  white-space: nowrap;\n  text-align: right;\n}\n\n.icon-button[_ngcontent-%COMP%] {\n  border: 0;\n  background: transparent;\n  color: var(--theme-text);\n  cursor: pointer;\n  padding: 0.25rem 0.4rem;\n}\n\n.trash-button[_ngcontent-%COMP%] {\n  color: #d92d20;\n}\n\n.amount-input[_ngcontent-%COMP%] {\n  width: 4.5rem;\n  padding: 0.25rem;\n  border: 1px solid var(--theme-border);\n  border-radius: 4px;\n  background: var(--theme-surface-muted);\n  color: var(--theme-text);\n}\n\n.visually-hidden[_ngcontent-%COMP%] {\n  position: absolute;\n  width: 1px;\n  height: 1px;\n  overflow: hidden;\n  clip-path: inset(50%);\n}\n\n.save-button[_ngcontent-%COMP%], \n.cancel-button[_ngcontent-%COMP%] {\n  min-height: 2.5rem;\n  padding: 0.5rem 0.9rem;\n  border: 0;\n  border-radius: 4px;\n  color: #fff;\n  background: #2563a6;\n  cursor: pointer;\n}\n\n.cancel-button[_ngcontent-%COMP%] {\n  background: #526579;\n}\n\nbutton[_ngcontent-%COMP%]:disabled {\n  cursor: not-allowed;\n  opacity: 0.55;\n}\n\n.message[_ngcontent-%COMP%] {\n  padding: 0.7rem;\n  border-radius: 4px;\n}\n\n.error[_ngcontent-%COMP%] {\n  color: #8b1e1e;\n  background: #fde8e8;\n}\n\n.status[_ngcontent-%COMP%] {\n  color: #165b35;\n  background: #e5f5eb;\n}\n/*# sourceMappingURL=data:application/json;base64,eyJ2ZXJzaW9uIjozLCJzb3VyY2VzIjpbImRlY2stZGV0YWlsLXZpZXdlci5jb21wb25lbnQuc2NzcyJdLCJuYW1lcyI6W10sIm1hcHBpbmdzIjoiQUFBQTtFQUNFLGVBQUE7RUFDQSxRQUFBO0VBQ0EsYUFBQTtFQUNBLGFBQUE7RUFDQSxtQkFBQTtFQUNBLGFBQUE7RUFDQSwrQkFBQTtBQUNGOztBQUVBO0VBQ0UsdUJBQUE7RUFDQSxnQkFBQTtFQUNBLGNBQUE7RUFDQSxnQkFBQTtFQUNBLGtCQUFBO0VBQ0EsZ0NBQUE7RUFDQSx3QkFBQTtFQUNBLDBDQUFBO0FBQ0Y7O0FBRUE7RUFDRSw4QkFBQTtBQUNGOztBQUVBO0VBQ0UsOEJBQUE7QUFDRjs7QUFFQTtFQUNFLGdEQUFBO0VBQ0EsbURBQUE7RUFDQSxnQkFBQTtBQUNGOztBQUVBO0VBQ0UsaURBQUE7RUFDQSwwQkFBQTtBQUNGOztBQUVBO0VBQ0Usa0RBQUE7QUFDRjs7QUFFQTs7RUFFRSxhQUFBO0VBQ0EsbUJBQUE7RUFDQSw4QkFBQTtFQUNBLFlBQUE7QUFDRjs7QUFFQTtFQUNFLGdCQUFBO0FBQ0Y7O0FBRUE7RUFDRSxzQkFBQTtFQUNBLFNBQUE7RUFDQSx1QkFBQTtFQUNBLHdCQUFBO0VBQ0EsaUJBQUE7RUFDQSxlQUFBO0FBQ0Y7O0FBRUE7RUFDRSxhQUFBO0VBQ0EsV0FBQTtFQUNBLGdCQUFBO0VBQ0EsZ0JBQUE7QUFDRjs7QUFFQTs7RUFFRSxXQUFBO0VBQ0Esc0JBQUE7RUFDQSxlQUFBO0VBQ0EscUNBQUE7RUFDQSxrQkFBQTtFQUNBLHNDQUFBO0VBQ0Esd0JBQUE7RUFDQSxhQUFBO0VBQ0EsZ0JBQUE7QUFDRjs7QUFFQTtFQUNFLGdCQUFBO0FBQ0Y7O0FBRUE7RUFDRSxnQkFBQTtFQUNBLGNBQUE7RUFDQSxxQ0FBQTtBQUNGOztBQUVBO0VBQ0UsV0FBQTtFQUNBLHlCQUFBO0FBQ0Y7O0FBRUE7O0VBRUUsZ0JBQUE7RUFDQSw0Q0FBQTtFQUNBLGdCQUFBO0FBQ0Y7O0FBRUE7RUFDRSxnQkFBQTtFQUNBLE1BQUE7RUFDQSxvQ0FBQTtBQUNGOztBQUVBO0VBQ0UsZUFBQTtFQUNBLHlCQUFBO0VBQ0EsZ0JBQUE7QUFDRjs7QUFFQTtFQUNFLGNBQUE7RUFDQSxTQUFBO0VBQ0EsdUJBQUE7RUFDQSx5QkFBQTtFQUNBLGtCQUFBO0VBQ0Esd0JBQUE7QUFDRjs7QUFFQTtFQUNFLGFBQUE7RUFDQSxtQkFBQTtFQUNBLFdBQUE7RUFDQSxrQkFBQTtBQUNGOztBQUVBO0VBQ0UsYUFBQTtFQUNBLG1CQUFBO0VBQ0EsWUFBQTtBQUNGOztBQUVBO0VBQ0Usa0JBQUE7RUFDQSxzQkFBQTtFQUNBLFNBQUE7RUFDQSxrQkFBQTtFQUNBLFdBQUE7RUFDQSxtQkFBQTtFQUNBLGVBQUE7QUFDRjs7QUFFQTtFQUNFLGFBQUE7QUFDRjs7QUFFQTtFQUNFLG1CQUFBO0VBQ0EsaUJBQUE7QUFDRjs7QUFFQTtFQUNFLFNBQUE7RUFDQSx1QkFBQTtFQUNBLHdCQUFBO0VBQ0EsZUFBQTtFQUNBLHVCQUFBO0FBQ0Y7O0FBRUE7RUFDRSxjQUFBO0FBQ0Y7O0FBRUE7RUFDRSxhQUFBO0VBQ0EsZ0JBQUE7RUFDQSxxQ0FBQTtFQUNBLGtCQUFBO0VBQ0Esc0NBQUE7RUFDQSx3QkFBQTtBQUNGOztBQUVBO0VBQ0Usa0JBQUE7RUFDQSxVQUFBO0VBQ0EsV0FBQTtFQUNBLGdCQUFBO0VBQ0EscUJBQUE7QUFDRjs7QUFFQTs7RUFFRSxrQkFBQTtFQUNBLHNCQUFBO0VBQ0EsU0FBQTtFQUNBLGtCQUFBO0VBQ0EsV0FBQTtFQUNBLG1CQUFBO0VBQ0EsZUFBQTtBQUNGOztBQUVBO0VBQ0UsbUJBQUE7QUFDRjs7QUFFQTtFQUNFLG1CQUFBO0VBQ0EsYUFBQTtBQUNGOztBQUVBO0VBQ0UsZUFBQTtFQUNBLGtCQUFBO0FBQ0Y7O0FBRUE7RUFDRSxjQUFBO0VBQ0EsbUJBQUE7QUFDRjs7QUFFQTtFQUNFLGNBQUE7RUFDQSxtQkFBQTtBQUNGIiwiZmlsZSI6ImRlY2stZGV0YWlsLXZpZXdlci5jb21wb25lbnQuc2NzcyIsInNvdXJjZXNDb250ZW50IjpbIi5kaWFsb2ctYmFja2Ryb3Age1xyXG4gIHBvc2l0aW9uOiBmaXhlZDtcclxuICBpbnNldDogMDtcclxuICB6LWluZGV4OiAxMDAwO1xyXG4gIGRpc3BsYXk6IGdyaWQ7XHJcbiAgcGxhY2UtaXRlbXM6IGNlbnRlcjtcclxuICBwYWRkaW5nOiAxcmVtO1xyXG4gIGJhY2tncm91bmQ6IHJnYigwIDAgMCAvIDU1JSk7XHJcbn1cclxuXHJcbi5kZWNrLWRpYWxvZyB7XHJcbiAgd2lkdGg6IG1pbig3NjBweCwgMTAwJSk7XHJcbiAgbWF4LWhlaWdodDogOTB2aDtcclxuICBvdmVyZmxvdzogYXV0bztcclxuICBwYWRkaW5nOiAxLjI1cmVtO1xyXG4gIGJvcmRlci1yYWRpdXM6IDhweDtcclxuICBiYWNrZ3JvdW5kOiB2YXIoLS10aGVtZS1zdXJmYWNlKTtcclxuICBjb2xvcjogdmFyKC0tdGhlbWUtdGV4dCk7XHJcbiAgYm94LXNoYWRvdzogMCAxMnB4IDQwcHggcmdiKDAgMCAwIC8gMzAlKTtcclxufVxyXG5cclxuOmhvc3Qge1xyXG4gIC0tY29tbWFuZGVyLWhpZ2hsaWdodDogIzI1NjNhNjtcclxufVxyXG5cclxuOmhvc3QtY29udGV4dCguZGFyay1tb2RlKSB7XHJcbiAgLS1jb21tYW5kZXItaGlnaGxpZ2h0OiAjZDRhZjM3O1xyXG59XHJcblxyXG50ci5jb21tYW5kZXIgdGQge1xyXG4gIGJvcmRlci10b3A6IDJweCBzb2xpZCB2YXIoLS1jb21tYW5kZXItaGlnaGxpZ2h0KTtcclxuICBib3JkZXItYm90dG9tOiAycHggc29saWQgdmFyKC0tY29tbWFuZGVyLWhpZ2hsaWdodCk7XHJcbiAgZm9udC13ZWlnaHQ6IDcwMDtcclxufVxyXG5cclxudHIuY29tbWFuZGVyIHRkOmZpcnN0LWNoaWxkIHtcclxuICBib3JkZXItbGVmdDogMnB4IHNvbGlkIHZhcigtLWNvbW1hbmRlci1oaWdobGlnaHQpO1xyXG4gIHRleHQtZGVjb3JhdGlvbjogdW5kZXJsaW5lO1xyXG59XHJcblxyXG50ci5jb21tYW5kZXIgdGQ6bGFzdC1jaGlsZCB7XHJcbiAgYm9yZGVyLXJpZ2h0OiAycHggc29saWQgdmFyKC0tY29tbWFuZGVyLWhpZ2hsaWdodCk7XHJcbn1cclxuXHJcbi5kaWFsb2ctaGVhZGVyLFxyXG4uZGlhbG9nLWFjdGlvbnMge1xyXG4gIGRpc3BsYXk6IGZsZXg7XHJcbiAgYWxpZ24taXRlbXM6IGNlbnRlcjtcclxuICBqdXN0aWZ5LWNvbnRlbnQ6IHNwYWNlLWJldHdlZW47XHJcbiAgZ2FwOiAwLjc1cmVtO1xyXG59XHJcblxyXG4uZGlhbG9nLWhlYWRlciBoMiB7XHJcbiAgbWFyZ2luOiAwIDAgMXJlbTtcclxufVxyXG5cclxuLmNsb3NlLWJ1dHRvbiB7XHJcbiAgYWxpZ24tc2VsZjogZmxleC1zdGFydDtcclxuICBib3JkZXI6IDA7XHJcbiAgYmFja2dyb3VuZDogdHJhbnNwYXJlbnQ7XHJcbiAgY29sb3I6IHZhcigtLXRoZW1lLXRleHQpO1xyXG4gIGZvbnQtc2l6ZTogMS42cmVtO1xyXG4gIGN1cnNvcjogcG9pbnRlcjtcclxufVxyXG5cclxuLmZpZWxkIHtcclxuICBkaXNwbGF5OiBncmlkO1xyXG4gIGdhcDogMC40cmVtO1xyXG4gIG1hcmdpbjogMC45cmVtIDA7XHJcbiAgZm9udC13ZWlnaHQ6IDYwMDtcclxufVxyXG5cclxuLmZpZWxkIGlucHV0LFxyXG4uZmllbGQgdGV4dGFyZWEge1xyXG4gIHdpZHRoOiAxMDAlO1xyXG4gIGJveC1zaXppbmc6IGJvcmRlci1ib3g7XHJcbiAgcGFkZGluZzogMC42cmVtO1xyXG4gIGJvcmRlcjogMXB4IHNvbGlkIHZhcigtLXRoZW1lLWJvcmRlcik7XHJcbiAgYm9yZGVyLXJhZGl1czogNHB4O1xyXG4gIGJhY2tncm91bmQ6IHZhcigtLXRoZW1lLXN1cmZhY2UtbXV0ZWQpO1xyXG4gIGNvbG9yOiB2YXIoLS10aGVtZS10ZXh0KTtcclxuICBmb250OiBpbmhlcml0O1xyXG4gIGZvbnQtd2VpZ2h0OiA0MDA7XHJcbn1cclxuXHJcbi5maWVsZCB0ZXh0YXJlYSB7XHJcbiAgcmVzaXplOiB2ZXJ0aWNhbDtcclxufVxyXG5cclxuLmNhcmQtdGFibGUtc2Nyb2xsIHtcclxuICBtYXgtaGVpZ2h0OiAzNXZoO1xyXG4gIG92ZXJmbG93OiBhdXRvO1xyXG4gIGJvcmRlcjogMXB4IHNvbGlkIHZhcigtLXRoZW1lLWJvcmRlcik7XHJcbn1cclxuXHJcbnRhYmxlIHtcclxuICB3aWR0aDogMTAwJTtcclxuICBib3JkZXItY29sbGFwc2U6IGNvbGxhcHNlO1xyXG59XHJcblxyXG50aCxcclxudGQge1xyXG4gIHBhZGRpbmc6IDAuNTVyZW07XHJcbiAgYm9yZGVyLWJvdHRvbTogMXB4IHNvbGlkIHZhcigtLXRoZW1lLWJvcmRlcik7XHJcbiAgdGV4dC1hbGlnbjogbGVmdDtcclxufVxyXG5cclxudGgge1xyXG4gIHBvc2l0aW9uOiBzdGlja3k7XHJcbiAgdG9wOiAwO1xyXG4gIGJhY2tncm91bmQ6IHZhcigtLXRoZW1lLXN1cmZhY2UtYWx0KTtcclxufVxyXG5cclxuLmRpYWxvZy1hY3Rpb25zIHtcclxuICBmbGV4LXdyYXA6IHdyYXA7XHJcbiAganVzdGlmeS1jb250ZW50OiBmbGV4LWVuZDtcclxuICBtYXJnaW4tdG9wOiAxcmVtO1xyXG59XHJcblxyXG4uZGVsZXRlLXdhcm5pbmcge1xyXG4gIGZsZXg6IDEgMSAxMDAlO1xyXG4gIG1hcmdpbjogMDtcclxuICBwYWRkaW5nOiAwLjVyZW0gMC43NXJlbTtcclxuICBib3JkZXI6IDFweCBzb2xpZCAjYzAzOTJiO1xyXG4gIGJvcmRlci1yYWRpdXM6IDRweDtcclxuICBjb2xvcjogdmFyKC0tdGhlbWUtdGV4dCk7XHJcbn1cclxuXHJcbi5kZWxldGUtZ3JvdXAge1xyXG4gIGRpc3BsYXk6IGZsZXg7XHJcbiAgYWxpZ24taXRlbXM6IGNlbnRlcjtcclxuICBnYXA6IDAuNXJlbTtcclxuICBtYXJnaW4tcmlnaHQ6IGF1dG87XHJcbn1cclxuXHJcbi5kZWxldGUtY29uZmlybSB7XHJcbiAgZGlzcGxheTogZmxleDtcclxuICBhbGlnbi1pdGVtczogY2VudGVyO1xyXG4gIGdhcDogMC4zNXJlbTtcclxufVxyXG5cclxuLmRlbGV0ZS1idXR0b24ge1xyXG4gIG1pbi1oZWlnaHQ6IDIuNXJlbTtcclxuICBwYWRkaW5nOiAwLjVyZW0gMC45cmVtO1xyXG4gIGJvcmRlcjogMDtcclxuICBib3JkZXItcmFkaXVzOiA0cHg7XHJcbiAgY29sb3I6ICNmZmY7XHJcbiAgYmFja2dyb3VuZDogI2I0MjMxODtcclxuICBjdXJzb3I6IHBvaW50ZXI7XHJcbn1cclxuXHJcbi5hY3Rpb25zLWNvbHVtbiB7XHJcbiAgd2lkdGg6IDUuNXJlbTtcclxufVxyXG5cclxuLnJvdy1hY3Rpb25zIHtcclxuICB3aGl0ZS1zcGFjZTogbm93cmFwO1xyXG4gIHRleHQtYWxpZ246IHJpZ2h0O1xyXG59XHJcblxyXG4uaWNvbi1idXR0b24ge1xyXG4gIGJvcmRlcjogMDtcclxuICBiYWNrZ3JvdW5kOiB0cmFuc3BhcmVudDtcclxuICBjb2xvcjogdmFyKC0tdGhlbWUtdGV4dCk7XHJcbiAgY3Vyc29yOiBwb2ludGVyO1xyXG4gIHBhZGRpbmc6IDAuMjVyZW0gMC40cmVtO1xyXG59XHJcblxyXG4udHJhc2gtYnV0dG9uIHtcclxuICBjb2xvcjogI2Q5MmQyMDtcclxufVxyXG5cclxuLmFtb3VudC1pbnB1dCB7XHJcbiAgd2lkdGg6IDQuNXJlbTtcclxuICBwYWRkaW5nOiAwLjI1cmVtO1xyXG4gIGJvcmRlcjogMXB4IHNvbGlkIHZhcigtLXRoZW1lLWJvcmRlcik7XHJcbiAgYm9yZGVyLXJhZGl1czogNHB4O1xyXG4gIGJhY2tncm91bmQ6IHZhcigtLXRoZW1lLXN1cmZhY2UtbXV0ZWQpO1xyXG4gIGNvbG9yOiB2YXIoLS10aGVtZS10ZXh0KTtcclxufVxyXG5cclxuLnZpc3VhbGx5LWhpZGRlbiB7XHJcbiAgcG9zaXRpb246IGFic29sdXRlO1xyXG4gIHdpZHRoOiAxcHg7XHJcbiAgaGVpZ2h0OiAxcHg7XHJcbiAgb3ZlcmZsb3c6IGhpZGRlbjtcclxuICBjbGlwLXBhdGg6IGluc2V0KDUwJSk7XHJcbn1cclxuXHJcbi5zYXZlLWJ1dHRvbixcclxuLmNhbmNlbC1idXR0b24ge1xyXG4gIG1pbi1oZWlnaHQ6IDIuNXJlbTtcclxuICBwYWRkaW5nOiAwLjVyZW0gMC45cmVtO1xyXG4gIGJvcmRlcjogMDtcclxuICBib3JkZXItcmFkaXVzOiA0cHg7XHJcbiAgY29sb3I6ICNmZmY7XHJcbiAgYmFja2dyb3VuZDogIzI1NjNhNjtcclxuICBjdXJzb3I6IHBvaW50ZXI7XHJcbn1cclxuXHJcbi5jYW5jZWwtYnV0dG9uIHtcclxuICBiYWNrZ3JvdW5kOiAjNTI2NTc5O1xyXG59XHJcblxyXG5idXR0b246ZGlzYWJsZWQge1xyXG4gIGN1cnNvcjogbm90LWFsbG93ZWQ7XHJcbiAgb3BhY2l0eTogMC41NTtcclxufVxyXG5cclxuLm1lc3NhZ2Uge1xyXG4gIHBhZGRpbmc6IDAuN3JlbTtcclxuICBib3JkZXItcmFkaXVzOiA0cHg7XHJcbn1cclxuXHJcbi5lcnJvciB7XHJcbiAgY29sb3I6ICM4YjFlMWU7XHJcbiAgYmFja2dyb3VuZDogI2ZkZThlODtcclxufVxyXG5cclxuLnN0YXR1cyB7XHJcbiAgY29sb3I6ICMxNjViMzU7XHJcbiAgYmFja2dyb3VuZDogI2U1ZjVlYjtcclxufVxyXG4iXX0= */\n/*# sourceMappingURL=data:application/json;charset=utf-8;base64,eyJ2ZXJzaW9uIjozLCJzb3VyY2VzIjpbIndlYnBhY2s6Ly8uL3NyYy9hcHAvZGVjay1hc3NpZ25tZW50L2RlY2stZGV0YWlsLXZpZXdlci5jb21wb25lbnQuc2NzcyJdLCJuYW1lcyI6W10sIm1hcHBpbmdzIjoiQUFBQTtFQUNFLGVBQUE7RUFDQSxRQUFBO0VBQ0EsYUFBQTtFQUNBLGFBQUE7RUFDQSxtQkFBQTtFQUNBLGFBQUE7RUFDQSwrQkFBQTtBQUNGOztBQUVBO0VBQ0UsdUJBQUE7RUFDQSxnQkFBQTtFQUNBLGNBQUE7RUFDQSxnQkFBQTtFQUNBLGtCQUFBO0VBQ0EsZ0NBQUE7RUFDQSx3QkFBQTtFQUNBLDBDQUFBO0FBQ0Y7O0FBRUE7RUFDRSw4QkFBQTtBQUNGOztBQUVBO0VBQ0UsOEJBQUE7QUFDRjs7QUFFQTtFQUNFLGdEQUFBO0VBQ0EsbURBQUE7RUFDQSxnQkFBQTtBQUNGOztBQUVBO0VBQ0UsaURBQUE7RUFDQSwwQkFBQTtBQUNGOztBQUVBO0VBQ0Usa0RBQUE7QUFDRjs7QUFFQTs7RUFFRSxhQUFBO0VBQ0EsbUJBQUE7RUFDQSw4QkFBQTtFQUNBLFlBQUE7QUFDRjs7QUFFQTtFQUNFLGdCQUFBO0FBQ0Y7O0FBRUE7RUFDRSxzQkFBQTtFQUNBLFNBQUE7RUFDQSx1QkFBQTtFQUNBLHdCQUFBO0VBQ0EsaUJBQUE7RUFDQSxlQUFBO0FBQ0Y7O0FBRUE7RUFDRSxhQUFBO0VBQ0EsV0FBQTtFQUNBLGdCQUFBO0VBQ0EsZ0JBQUE7QUFDRjs7QUFFQTs7RUFFRSxXQUFBO0VBQ0Esc0JBQUE7RUFDQSxlQUFBO0VBQ0EscUNBQUE7RUFDQSxrQkFBQTtFQUNBLHNDQUFBO0VBQ0Esd0JBQUE7RUFDQSxhQUFBO0VBQ0EsZ0JBQUE7QUFDRjs7QUFFQTtFQUNFLGdCQUFBO0FBQ0Y7O0FBRUE7RUFDRSxnQkFBQTtFQUNBLGNBQUE7RUFDQSxxQ0FBQTtBQUNGOztBQUVBO0VBQ0UsV0FBQTtFQUNBLHlCQUFBO0FBQ0Y7O0FBRUE7O0VBRUUsZ0JBQUE7RUFDQSw0Q0FBQTtFQUNBLGdCQUFBO0FBQ0Y7O0FBRUE7RUFDRSxnQkFBQTtFQUNBLE1BQUE7RUFDQSxvQ0FBQTtBQUNGOztBQUVBO0VBQ0UsZUFBQTtFQUNBLHlCQUFBO0VBQ0EsZ0JBQUE7QUFDRjs7QUFFQTtFQUNFLGNBQUE7RUFDQSxTQUFBO0VBQ0EsdUJBQUE7RUFDQSx5QkFBQTtFQUNBLGtCQUFBO0VBQ0Esd0JBQUE7QUFDRjs7QUFFQTtFQUNFLGFBQUE7RUFDQSxtQkFBQTtFQUNBLFdBQUE7RUFDQSxrQkFBQTtBQUNGOztBQUVBO0VBQ0UsYUFBQTtFQUNBLG1CQUFBO0VBQ0EsWUFBQTtBQUNGOztBQUVBO0VBQ0Usa0JBQUE7RUFDQSxzQkFBQTtFQUNBLFNBQUE7RUFDQSxrQkFBQTtFQUNBLFdBQUE7RUFDQSxtQkFBQTtFQUNBLGVBQUE7QUFDRjs7QUFFQTtFQUNFLGFBQUE7QUFDRjs7QUFFQTtFQUNFLG1CQUFBO0VBQ0EsaUJBQUE7QUFDRjs7QUFFQTtFQUNFLFNBQUE7RUFDQSx1QkFBQTtFQUNBLHdCQUFBO0VBQ0EsZUFBQTtFQUNBLHVCQUFBO0FBQ0Y7O0FBRUE7RUFDRSxjQUFBO0FBQ0Y7O0FBRUE7RUFDRSxhQUFBO0VBQ0EsZ0JBQUE7RUFDQSxxQ0FBQTtFQUNBLGtCQUFBO0VBQ0Esc0NBQUE7RUFDQSx3QkFBQTtBQUNGOztBQUVBO0VBQ0Usa0JBQUE7RUFDQSxVQUFBO0VBQ0EsV0FBQTtFQUNBLGdCQUFBO0VBQ0EscUJBQUE7QUFDRjs7QUFFQTs7RUFFRSxrQkFBQTtFQUNBLHNCQUFBO0VBQ0EsU0FBQTtFQUNBLGtCQUFBO0VBQ0EsV0FBQTtFQUNBLG1CQUFBO0VBQ0EsZUFBQTtBQUNGOztBQUVBO0VBQ0UsbUJBQUE7QUFDRjs7QUFFQTtFQUNFLG1CQUFBO0VBQ0EsYUFBQTtBQUNGOztBQUVBO0VBQ0UsZUFBQTtFQUNBLGtCQUFBO0FBQ0Y7O0FBRUE7RUFDRSxjQUFBO0VBQ0EsbUJBQUE7QUFDRjs7QUFFQTtFQUNFLGNBQUE7RUFDQSxtQkFBQTtBQUNGO0FBQ0EsZ3pQQUFnelAiLCJzb3VyY2VzQ29udGVudCI6WyIuZGlhbG9nLWJhY2tkcm9wIHtcclxuICBwb3NpdGlvbjogZml4ZWQ7XHJcbiAgaW5zZXQ6IDA7XHJcbiAgei1pbmRleDogMTAwMDtcclxuICBkaXNwbGF5OiBncmlkO1xyXG4gIHBsYWNlLWl0ZW1zOiBjZW50ZXI7XHJcbiAgcGFkZGluZzogMXJlbTtcclxuICBiYWNrZ3JvdW5kOiByZ2IoMCAwIDAgLyA1NSUpO1xyXG59XHJcblxyXG4uZGVjay1kaWFsb2cge1xyXG4gIHdpZHRoOiBtaW4oNzYwcHgsIDEwMCUpO1xyXG4gIG1heC1oZWlnaHQ6IDkwdmg7XHJcbiAgb3ZlcmZsb3c6IGF1dG87XHJcbiAgcGFkZGluZzogMS4yNXJlbTtcclxuICBib3JkZXItcmFkaXVzOiA4cHg7XHJcbiAgYmFja2dyb3VuZDogdmFyKC0tdGhlbWUtc3VyZmFjZSk7XHJcbiAgY29sb3I6IHZhcigtLXRoZW1lLXRleHQpO1xyXG4gIGJveC1zaGFkb3c6IDAgMTJweCA0MHB4IHJnYigwIDAgMCAvIDMwJSk7XHJcbn1cclxuXHJcbjpob3N0IHtcclxuICAtLWNvbW1hbmRlci1oaWdobGlnaHQ6ICMyNTYzYTY7XHJcbn1cclxuXHJcbjpob3N0LWNvbnRleHQoLmRhcmstbW9kZSkge1xyXG4gIC0tY29tbWFuZGVyLWhpZ2hsaWdodDogI2Q0YWYzNztcclxufVxyXG5cclxudHIuY29tbWFuZGVyIHRkIHtcclxuICBib3JkZXItdG9wOiAycHggc29saWQgdmFyKC0tY29tbWFuZGVyLWhpZ2hsaWdodCk7XHJcbiAgYm9yZGVyLWJvdHRvbTogMnB4IHNvbGlkIHZhcigtLWNvbW1hbmRlci1oaWdobGlnaHQpO1xyXG4gIGZvbnQtd2VpZ2h0OiA3MDA7XHJcbn1cclxuXHJcbnRyLmNvbW1hbmRlciB0ZDpmaXJzdC1jaGlsZCB7XHJcbiAgYm9yZGVyLWxlZnQ6IDJweCBzb2xpZCB2YXIoLS1jb21tYW5kZXItaGlnaGxpZ2h0KTtcclxuICB0ZXh0LWRlY29yYXRpb246IHVuZGVybGluZTtcclxufVxyXG5cclxudHIuY29tbWFuZGVyIHRkOmxhc3QtY2hpbGQge1xyXG4gIGJvcmRlci1yaWdodDogMnB4IHNvbGlkIHZhcigtLWNvbW1hbmRlci1oaWdobGlnaHQpO1xyXG59XHJcblxyXG4uZGlhbG9nLWhlYWRlcixcclxuLmRpYWxvZy1hY3Rpb25zIHtcclxuICBkaXNwbGF5OiBmbGV4O1xyXG4gIGFsaWduLWl0ZW1zOiBjZW50ZXI7XHJcbiAganVzdGlmeS1jb250ZW50OiBzcGFjZS1iZXR3ZWVuO1xyXG4gIGdhcDogMC43NXJlbTtcclxufVxyXG5cclxuLmRpYWxvZy1oZWFkZXIgaDIge1xyXG4gIG1hcmdpbjogMCAwIDFyZW07XHJcbn1cclxuXHJcbi5jbG9zZS1idXR0b24ge1xyXG4gIGFsaWduLXNlbGY6IGZsZXgtc3RhcnQ7XHJcbiAgYm9yZGVyOiAwO1xyXG4gIGJhY2tncm91bmQ6IHRyYW5zcGFyZW50O1xyXG4gIGNvbG9yOiB2YXIoLS10aGVtZS10ZXh0KTtcclxuICBmb250LXNpemU6IDEuNnJlbTtcclxuICBjdXJzb3I6IHBvaW50ZXI7XHJcbn1cclxuXHJcbi5maWVsZCB7XHJcbiAgZGlzcGxheTogZ3JpZDtcclxuICBnYXA6IDAuNHJlbTtcclxuICBtYXJnaW46IDAuOXJlbSAwO1xyXG4gIGZvbnQtd2VpZ2h0OiA2MDA7XHJcbn1cclxuXHJcbi5maWVsZCBpbnB1dCxcclxuLmZpZWxkIHRleHRhcmVhIHtcclxuICB3aWR0aDogMTAwJTtcclxuICBib3gtc2l6aW5nOiBib3JkZXItYm94O1xyXG4gIHBhZGRpbmc6IDAuNnJlbTtcclxuICBib3JkZXI6IDFweCBzb2xpZCB2YXIoLS10aGVtZS1ib3JkZXIpO1xyXG4gIGJvcmRlci1yYWRpdXM6IDRweDtcclxuICBiYWNrZ3JvdW5kOiB2YXIoLS10aGVtZS1zdXJmYWNlLW11dGVkKTtcclxuICBjb2xvcjogdmFyKC0tdGhlbWUtdGV4dCk7XHJcbiAgZm9udDogaW5oZXJpdDtcclxuICBmb250LXdlaWdodDogNDAwO1xyXG59XHJcblxyXG4uZmllbGQgdGV4dGFyZWEge1xyXG4gIHJlc2l6ZTogdmVydGljYWw7XHJcbn1cclxuXHJcbi5jYXJkLXRhYmxlLXNjcm9sbCB7XHJcbiAgbWF4LWhlaWdodDogMzV2aDtcclxuICBvdmVyZmxvdzogYXV0bztcclxuICBib3JkZXI6IDFweCBzb2xpZCB2YXIoLS10aGVtZS1ib3JkZXIpO1xyXG59XHJcblxyXG50YWJsZSB7XHJcbiAgd2lkdGg6IDEwMCU7XHJcbiAgYm9yZGVyLWNvbGxhcHNlOiBjb2xsYXBzZTtcclxufVxyXG5cclxudGgsXHJcbnRkIHtcclxuICBwYWRkaW5nOiAwLjU1cmVtO1xyXG4gIGJvcmRlci1ib3R0b206IDFweCBzb2xpZCB2YXIoLS10aGVtZS1ib3JkZXIpO1xyXG4gIHRleHQtYWxpZ246IGxlZnQ7XHJcbn1cclxuXHJcbnRoIHtcclxuICBwb3NpdGlvbjogc3RpY2t5O1xyXG4gIHRvcDogMDtcclxuICBiYWNrZ3JvdW5kOiB2YXIoLS10aGVtZS1zdXJmYWNlLWFsdCk7XHJcbn1cclxuXHJcbi5kaWFsb2ctYWN0aW9ucyB7XHJcbiAgZmxleC13cmFwOiB3cmFwO1xyXG4gIGp1c3RpZnktY29udGVudDogZmxleC1lbmQ7XHJcbiAgbWFyZ2luLXRvcDogMXJlbTtcclxufVxyXG5cclxuLmRlbGV0ZS13YXJuaW5nIHtcclxuICBmbGV4OiAxIDEgMTAwJTtcclxuICBtYXJnaW46IDA7XHJcbiAgcGFkZGluZzogMC41cmVtIDAuNzVyZW07XHJcbiAgYm9yZGVyOiAxcHggc29saWQgI2MwMzkyYjtcclxuICBib3JkZXItcmFkaXVzOiA0cHg7XHJcbiAgY29sb3I6IHZhcigtLXRoZW1lLXRleHQpO1xyXG59XHJcblxyXG4uZGVsZXRlLWdyb3VwIHtcclxuICBkaXNwbGF5OiBmbGV4O1xyXG4gIGFsaWduLWl0ZW1zOiBjZW50ZXI7XHJcbiAgZ2FwOiAwLjVyZW07XHJcbiAgbWFyZ2luLXJpZ2h0OiBhdXRvO1xyXG59XHJcblxyXG4uZGVsZXRlLWNvbmZpcm0ge1xyXG4gIGRpc3BsYXk6IGZsZXg7XHJcbiAgYWxpZ24taXRlbXM6IGNlbnRlcjtcclxuICBnYXA6IDAuMzVyZW07XHJcbn1cclxuXHJcbi5kZWxldGUtYnV0dG9uIHtcclxuICBtaW4taGVpZ2h0OiAyLjVyZW07XHJcbiAgcGFkZGluZzogMC41cmVtIDAuOXJlbTtcclxuICBib3JkZXI6IDA7XHJcbiAgYm9yZGVyLXJhZGl1czogNHB4O1xyXG4gIGNvbG9yOiAjZmZmO1xyXG4gIGJhY2tncm91bmQ6ICNiNDIzMTg7XHJcbiAgY3Vyc29yOiBwb2ludGVyO1xyXG59XHJcblxyXG4uYWN0aW9ucy1jb2x1bW4ge1xyXG4gIHdpZHRoOiA1LjVyZW07XHJcbn1cclxuXHJcbi5yb3ctYWN0aW9ucyB7XHJcbiAgd2hpdGUtc3BhY2U6IG5vd3JhcDtcclxuICB0ZXh0LWFsaWduOiByaWdodDtcclxufVxyXG5cclxuLmljb24tYnV0dG9uIHtcclxuICBib3JkZXI6IDA7XHJcbiAgYmFja2dyb3VuZDogdHJhbnNwYXJlbnQ7XHJcbiAgY29sb3I6IHZhcigtLXRoZW1lLXRleHQpO1xyXG4gIGN1cnNvcjogcG9pbnRlcjtcclxuICBwYWRkaW5nOiAwLjI1cmVtIDAuNHJlbTtcclxufVxyXG5cclxuLnRyYXNoLWJ1dHRvbiB7XHJcbiAgY29sb3I6ICNkOTJkMjA7XHJcbn1cclxuXHJcbi5hbW91bnQtaW5wdXQge1xyXG4gIHdpZHRoOiA0LjVyZW07XHJcbiAgcGFkZGluZzogMC4yNXJlbTtcclxuICBib3JkZXI6IDFweCBzb2xpZCB2YXIoLS10aGVtZS1ib3JkZXIpO1xyXG4gIGJvcmRlci1yYWRpdXM6IDRweDtcclxuICBiYWNrZ3JvdW5kOiB2YXIoLS10aGVtZS1zdXJmYWNlLW11dGVkKTtcclxuICBjb2xvcjogdmFyKC0tdGhlbWUtdGV4dCk7XHJcbn1cclxuXHJcbi52aXN1YWxseS1oaWRkZW4ge1xyXG4gIHBvc2l0aW9uOiBhYnNvbHV0ZTtcclxuICB3aWR0aDogMXB4O1xyXG4gIGhlaWdodDogMXB4O1xyXG4gIG92ZXJmbG93OiBoaWRkZW47XHJcbiAgY2xpcC1wYXRoOiBpbnNldCg1MCUpO1xyXG59XHJcblxyXG4uc2F2ZS1idXR0b24sXHJcbi5jYW5jZWwtYnV0dG9uIHtcclxuICBtaW4taGVpZ2h0OiAyLjVyZW07XHJcbiAgcGFkZGluZzogMC41cmVtIDAuOXJlbTtcclxuICBib3JkZXI6IDA7XHJcbiAgYm9yZGVyLXJhZGl1czogNHB4O1xyXG4gIGNvbG9yOiAjZmZmO1xyXG4gIGJhY2tncm91bmQ6ICMyNTYzYTY7XHJcbiAgY3Vyc29yOiBwb2ludGVyO1xyXG59XHJcblxyXG4uY2FuY2VsLWJ1dHRvbiB7XHJcbiAgYmFja2dyb3VuZDogIzUyNjU3OTtcclxufVxyXG5cclxuYnV0dG9uOmRpc2FibGVkIHtcclxuICBjdXJzb3I6IG5vdC1hbGxvd2VkO1xyXG4gIG9wYWNpdHk6IDAuNTU7XHJcbn1cclxuXHJcbi5tZXNzYWdlIHtcclxuICBwYWRkaW5nOiAwLjdyZW07XHJcbiAgYm9yZGVyLXJhZGl1czogNHB4O1xyXG59XHJcblxyXG4uZXJyb3Ige1xyXG4gIGNvbG9yOiAjOGIxZTFlO1xyXG4gIGJhY2tncm91bmQ6ICNmZGU4ZTg7XHJcbn1cclxuXHJcbi5zdGF0dXMge1xyXG4gIGNvbG9yOiAjMTY1YjM1O1xyXG4gIGJhY2tncm91bmQ6ICNlNWY1ZWI7XHJcbn1cclxuIl0sInNvdXJjZVJvb3QiOiIifQ== */"]
  });
}

/***/ },

/***/ 7754
/*!********************************************************************!*\
  !*** ./src/app/endpoints-overview/endpoints-overview.component.ts ***!
  \********************************************************************/
(__unused_webpack_module, __webpack_exports__, __webpack_require__) {

__webpack_require__.r(__webpack_exports__);
/* harmony export */ __webpack_require__.d(__webpack_exports__, {
/* harmony export */   EndpointsOverviewComponent: () => (/* binding */ EndpointsOverviewComponent)
/* harmony export */ });
/* harmony import */ var _enums_AccessLeaseStatus__WEBPACK_IMPORTED_MODULE_0__ = __webpack_require__(/*! ../../enums/AccessLeaseStatus */ 5897);
/* harmony import */ var _enums_AccessRequestFilter__WEBPACK_IMPORTED_MODULE_1__ = __webpack_require__(/*! ../../enums/AccessRequestFilter */ 2818);
/* harmony import */ var _enums_AccessScope__WEBPACK_IMPORTED_MODULE_2__ = __webpack_require__(/*! ../../enums/AccessScope */ 5517);
/* harmony import */ var _enums_AccessZone__WEBPACK_IMPORTED_MODULE_3__ = __webpack_require__(/*! ../../enums/AccessZone */ 6983);
/* harmony import */ var _enums_EndpointMethod__WEBPACK_IMPORTED_MODULE_4__ = __webpack_require__(/*! ../../enums/EndpointMethod */ 6363);
/* harmony import */ var _angular_core__WEBPACK_IMPORTED_MODULE_5__ = __webpack_require__(/*! @angular/core */ 6124);
/* harmony import */ var _angular_core__WEBPACK_IMPORTED_MODULE_6__ = __webpack_require__(/*! @angular/core */ 4363);
/* harmony import */ var _services_AiAccessAdminApiService__WEBPACK_IMPORTED_MODULE_7__ = __webpack_require__(/*! ../../services/AiAccessAdminApiService */ 7119);
/* harmony import */ var _angular_forms__WEBPACK_IMPORTED_MODULE_8__ = __webpack_require__(/*! @angular/forms */ 4456);
/* harmony import */ var _angular_common__WEBPACK_IMPORTED_MODULE_9__ = __webpack_require__(/*! @angular/common */ 9748);









const _forTrack0 = ($index, $item) => $item.title;
const _forTrack1 = ($index, $item) => $item.id;
const _forTrack2 = ($index, $item) => $item.path;
function EndpointsOverviewComponent_For_5_For_7_Template(rf, ctx) {
  if (rf & 1) {
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](0, "li")(1, "span", 13);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtext"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](3, "code");
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtext"](4);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](5, "span", 14);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtext"](6);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]()();
  }
  if (rf & 2) {
    const endpoint_r1 = ctx.$implicit;
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵadvance"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtextInterpolate"](endpoint_r1.method);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵadvance"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtextInterpolate"](endpoint_r1.path);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵadvance"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtextInterpolate"](endpoint_r1.description);
  }
}
function EndpointsOverviewComponent_For_5_Template(rf, ctx) {
  if (rf & 1) {
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](0, "section", 2)(1, "h2");
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtext"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](3, "p", 12);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtext"](4);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](5, "ul");
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵrepeaterCreate"](6, EndpointsOverviewComponent_For_5_For_7_Template, 7, 3, "li", null, _forTrack2);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]()();
  }
  if (rf & 2) {
    const category_r2 = ctx.$implicit;
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵattribute"]("aria-label", category_r2.title + " endpoints");
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵadvance"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtextInterpolate"](category_r2.title);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵadvance"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtextInterpolate"](category_r2.summary);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵadvance"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵrepeater"](category_r2.endpoints);
  }
}
function EndpointsOverviewComponent_Conditional_11_Template(rf, ctx) {
  if (rf & 1) {
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](0, "p", 5);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtext"](1);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]();
  }
  if (rf & 2) {
    const ctx_r2 = _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵnextContext"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtextInterpolate"](ctx_r2.error);
  }
}
function EndpointsOverviewComponent_Conditional_14_Template(rf, ctx) {
  if (rf & 1) {
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](0, "p", 6);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtext"](1, "No pending requests.");
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]();
  }
}
function EndpointsOverviewComponent_For_16_Conditional_0_Template(rf, ctx) {
  if (rf & 1) {
    const _r4 = _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵgetCurrentView"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](0, "article", 15)(1, "p")(2, "strong");
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtext"](3);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtext"](4, " requests ");
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](5, "strong");
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtext"](6);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtext"](7, " on seat ");
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](8, "strong");
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtext"](9);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtext"](10);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](11, "p");
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtext"](12);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](13, "p");
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtext"](14);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](15, "div", 16)(16, "label");
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtext"](17, "Max amount ");
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](18, "input", 17);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtwoWayListener"]("ngModelChange", function EndpointsOverviewComponent_For_16_Conditional_0_Template_input_ngModelChange_18_listener($event) {
      const form_r5 = _angular_core__WEBPACK_IMPORTED_MODULE_6__["ɵɵrestoreView"](_r4);
      _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtwoWayBindingSet"](form_r5.maxAmount, $event) || (form_r5.maxAmount = $event);
      return _angular_core__WEBPACK_IMPORTED_MODULE_6__["ɵɵresetView"]($event);
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]()();
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](19, "label");
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtext"](20, "Allowed zones ");
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](21, "input", 18);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtwoWayListener"]("ngModelChange", function EndpointsOverviewComponent_For_16_Conditional_0_Template_input_ngModelChange_21_listener($event) {
      const form_r5 = _angular_core__WEBPACK_IMPORTED_MODULE_6__["ɵɵrestoreView"](_r4);
      _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtwoWayBindingSet"](form_r5.allowedZones, $event) || (form_r5.allowedZones = $event);
      return _angular_core__WEBPACK_IMPORTED_MODULE_6__["ɵɵresetView"]($event);
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]()();
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](22, "label");
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtext"](23, "Card filter ");
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](24, "input", 19);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtwoWayListener"]("ngModelChange", function EndpointsOverviewComponent_For_16_Conditional_0_Template_input_ngModelChange_24_listener($event) {
      const form_r5 = _angular_core__WEBPACK_IMPORTED_MODULE_6__["ɵɵrestoreView"](_r4);
      _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtwoWayBindingSet"](form_r5.cardFilter, $event) || (form_r5.cardFilter = $event);
      return _angular_core__WEBPACK_IMPORTED_MODULE_6__["ɵɵresetView"]($event);
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]()();
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](25, "label");
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtext"](26, "Valid minutes ");
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](27, "input", 20);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtwoWayListener"]("ngModelChange", function EndpointsOverviewComponent_For_16_Conditional_0_Template_input_ngModelChange_27_listener($event) {
      const form_r5 = _angular_core__WEBPACK_IMPORTED_MODULE_6__["ɵɵrestoreView"](_r4);
      _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtwoWayBindingSet"](form_r5.validMinutes, $event) || (form_r5.validMinutes = $event);
      return _angular_core__WEBPACK_IMPORTED_MODULE_6__["ɵɵresetView"]($event);
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]()();
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](28, "label");
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtext"](29, "Uses ");
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](30, "input", 21);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtwoWayListener"]("ngModelChange", function EndpointsOverviewComponent_For_16_Conditional_0_Template_input_ngModelChange_30_listener($event) {
      const form_r5 = _angular_core__WEBPACK_IMPORTED_MODULE_6__["ɵɵrestoreView"](_r4);
      _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtwoWayBindingSet"](form_r5.maxUses, $event) || (form_r5.maxUses = $event);
      return _angular_core__WEBPACK_IMPORTED_MODULE_6__["ɵɵresetView"]($event);
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]()();
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](31, "label");
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtext"](32, "Deny reason ");
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](33, "input", 19);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtwoWayListener"]("ngModelChange", function EndpointsOverviewComponent_For_16_Conditional_0_Template_input_ngModelChange_33_listener($event) {
      const form_r5 = _angular_core__WEBPACK_IMPORTED_MODULE_6__["ɵɵrestoreView"](_r4);
      _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtwoWayBindingSet"](form_r5.denyReason, $event) || (form_r5.denyReason = $event);
      return _angular_core__WEBPACK_IMPORTED_MODULE_6__["ɵɵresetView"]($event);
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]()()();
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](34, "div", 22)(35, "button", 23);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵlistener"]("click", function EndpointsOverviewComponent_For_16_Conditional_0_Template_button_click_35_listener() {
      _angular_core__WEBPACK_IMPORTED_MODULE_6__["ɵɵrestoreView"](_r4);
      const request_r6 = _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵnextContext"]().$implicit;
      const ctx_r2 = _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵnextContext"]();
      return _angular_core__WEBPACK_IMPORTED_MODULE_6__["ɵɵresetView"](ctx_r2.approve(request_r6));
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtext"](36, "Approve");
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](37, "button", 24);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵlistener"]("click", function EndpointsOverviewComponent_For_16_Conditional_0_Template_button_click_37_listener() {
      _angular_core__WEBPACK_IMPORTED_MODULE_6__["ɵɵrestoreView"](_r4);
      const request_r6 = _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵnextContext"]().$implicit;
      const ctx_r2 = _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵnextContext"]();
      return _angular_core__WEBPACK_IMPORTED_MODULE_6__["ɵɵresetView"](ctx_r2.deny(request_r6));
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtext"](38, "Deny");
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]()()();
  }
  if (rf & 2) {
    const form_r5 = ctx;
    const request_r6 = _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵnextContext"]().$implicit;
    const ctx_r2 = _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵnextContext"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵadvance"](3);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtextInterpolate1"]("Seat ", request_r6.requesterSeat);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵadvance"](3);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtextInterpolate"](request_r6.scope);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵadvance"](3);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtextInterpolate"](request_r6.targetSeat);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtextInterpolate1"](" (amount ", request_r6.requestedAmount, ") ");
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵadvance"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtextInterpolate1"]("Source card: ", request_r6.sourceCardName);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵadvance"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtextInterpolate1"]("Reason: ", request_r6.reason);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵadvance"](4);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtwoWayProperty"]("ngModel", form_r5.maxAmount);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵadvance"](3);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵproperty"]("placeholder", ctx_r2.allowedZoneValues.join(","));
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtwoWayProperty"]("ngModel", form_r5.allowedZones);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵadvance"](3);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtwoWayProperty"]("ngModel", form_r5.cardFilter);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵadvance"](3);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtwoWayProperty"]("ngModel", form_r5.validMinutes);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵadvance"](3);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtwoWayProperty"]("ngModel", form_r5.maxUses);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵadvance"](3);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtwoWayProperty"]("ngModel", form_r5.denyReason);
  }
}
function EndpointsOverviewComponent_For_16_Template(rf, ctx) {
  if (rf & 1) {
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵconditionalCreate"](0, EndpointsOverviewComponent_For_16_Conditional_0_Template, 39, 13, "article", 15);
  }
  if (rf & 2) {
    let tmp_10_0;
    const request_r6 = ctx.$implicit;
    const ctx_r2 = _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵnextContext"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵconditional"]((tmp_10_0 = ctx_r2.forms.get(request_r6.id)) ? 0 : -1, tmp_10_0);
  }
}
function EndpointsOverviewComponent_For_50_Conditional_19_Template(rf, ctx) {
  if (rf & 1) {
    const _r7 = _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵgetCurrentView"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](0, "button", 4);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵlistener"]("click", function EndpointsOverviewComponent_For_50_Conditional_19_Template_button_click_0_listener() {
      _angular_core__WEBPACK_IMPORTED_MODULE_6__["ɵɵrestoreView"](_r7);
      const lease_r8 = _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵnextContext"]().$implicit;
      const ctx_r2 = _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵnextContext"]();
      return _angular_core__WEBPACK_IMPORTED_MODULE_6__["ɵɵresetView"](ctx_r2.revoke(lease_r8));
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtext"](1, "Revoke");
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]();
  }
}
function EndpointsOverviewComponent_For_50_Template(rf, ctx) {
  if (rf & 1) {
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](0, "tr")(1, "td");
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtext"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](3, "td");
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtext"](4);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](5, "td");
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtext"](6);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](7, "td");
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtext"](8);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](9, "td");
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtext"](10);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](11, "td");
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtext"](12);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](13, "td");
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtext"](14);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](15, "td");
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtext"](16);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵpipe"](17, "date");
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](18, "td");
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵconditionalCreate"](19, EndpointsOverviewComponent_For_50_Conditional_19_Template, 2, 0, "button", 25);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]()();
  }
  if (rf & 2) {
    const lease_r8 = ctx.$implicit;
    const ctx_r2 = _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵnextContext"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵadvance"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtextInterpolate"](lease_r8.id);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵadvance"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtextInterpolate"](lease_r8.gameSessionId);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵadvance"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtextInterpolate1"]("Seat ", lease_r8.requesterSeat);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵadvance"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtextInterpolate1"]("Seat ", lease_r8.targetSeat);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵadvance"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtextInterpolate"](lease_r8.scope);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵadvance"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtextInterpolate2"]("", lease_r8.usesConsumed, " / ", lease_r8.maxUses);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵadvance"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtextInterpolate"](lease_r8.status);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵadvance"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtextInterpolate"](_angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵpipeBind2"](17, 10, lease_r8.expiresAt, "short"));
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵadvance"](3);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵconditional"](lease_r8.status === ctx_r2.activeLeaseStatus ? 19 : -1);
  }
}
function EndpointsOverviewComponent_For_72_Template(rf, ctx) {
  if (rf & 1) {
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](0, "tr")(1, "td");
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtext"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](3, "td");
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtext"](4);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](5, "td");
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtext"](6);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](7, "td");
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtext"](8);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](9, "td");
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtext"](10);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](11, "td");
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtext"](12);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](13, "td");
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtext"](14);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵpipe"](15, "date");
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]()();
  }
  if (rf & 2) {
    const request_r9 = ctx.$implicit;
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵadvance"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtextInterpolate"](request_r9.id);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵadvance"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtextInterpolate1"]("Seat ", request_r9.requesterSeat);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵadvance"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtextInterpolate1"]("Seat ", request_r9.targetSeat);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵadvance"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtextInterpolate"](request_r9.scope);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵadvance"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtextInterpolate"](request_r9.sourceCardName);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵadvance"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtextInterpolate"](request_r9.status);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵadvance"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtextInterpolate"](_angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵpipeBind2"](15, 7, request_r9.createdAt, "short"));
  }
}
function EndpointsOverviewComponent_For_116_Template(rf, ctx) {
  if (rf & 1) {
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](0, "tr")(1, "td");
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtext"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵpipe"](3, "date");
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](4, "td");
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtext"](5);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](6, "td");
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtext"](7);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](8, "td");
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtext"](9);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](10, "td");
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtext"](11);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](12, "td");
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtext"](13);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](14, "td");
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtext"](15);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](16, "td");
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtext"](17);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](18, "td");
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtext"](19);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]()();
  }
  if (rf & 2) {
    const event_r10 = ctx.$implicit;
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵadvance"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtextInterpolate"](_angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵpipeBind2"](3, 10, event_r10.createdAt, "medium"));
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵadvance"](3);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtextInterpolate"](event_r10.gameSessionId);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵadvance"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtextInterpolate"](event_r10.turnNumber);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵadvance"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtextInterpolate"](event_r10.eventType);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵadvance"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtextInterpolate2"]("", event_r10.actorType, "", event_r10.actorSeat ? " (seat " + event_r10.actorSeat + ")" : "");
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵadvance"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtextInterpolate"](event_r10.requestId);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵadvance"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtextInterpolate"](event_r10.leaseId);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵadvance"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtextInterpolate"](event_r10.targetSeat);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵadvance"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtextInterpolate"](event_r10.scope);
  }
}
class EndpointsOverviewComponent {
  api;
  activeLeaseStatus = _enums_AccessLeaseStatus__WEBPACK_IMPORTED_MODULE_0__.AccessLeaseStatus.ACTIVE;
  allowedZoneValues = Object.values(_enums_AccessZone__WEBPACK_IMPORTED_MODULE_3__.AccessZone);
  pendingRequestFilter = _enums_AccessRequestFilter__WEBPACK_IMPORTED_MODULE_1__.AccessRequestFilter.PENDING;
  allRequestFilter = _enums_AccessRequestFilter__WEBPACK_IMPORTED_MODULE_1__.AccessRequestFilter.ALL;
  categories = [{
    title: 'Public',
    summary: 'Readable by anyone; face-down cards are redacted and hidden zones expose counts only.',
    endpoints: [{
      method: _enums_EndpointMethod__WEBPACK_IMPORTED_MODULE_4__.EndpointMethod.GET,
      path: '/api/ai/v1/game/state',
      description: 'Turn, phase, current player, version'
    }, {
      method: _enums_EndpointMethod__WEBPACK_IMPORTED_MODULE_4__.EndpointMethod.GET,
      path: '/api/ai/v1/game/players',
      description: 'Life, poison, commander damage, zone counts'
    }, {
      method: _enums_EndpointMethod__WEBPACK_IMPORTED_MODULE_4__.EndpointMethod.GET,
      path: '/api/ai/v1/game/battlefield',
      description: 'Battlefield cards of all seats'
    }, {
      method: _enums_EndpointMethod__WEBPACK_IMPORTED_MODULE_4__.EndpointMethod.GET,
      path: '/api/ai/v1/game/graveyards',
      description: 'Graveyards of all seats'
    }, {
      method: _enums_EndpointMethod__WEBPACK_IMPORTED_MODULE_4__.EndpointMethod.GET,
      path: '/api/ai/v1/game/command-zones',
      description: 'Command zones of all seats'
    }, {
      method: _enums_EndpointMethod__WEBPACK_IMPORTED_MODULE_4__.EndpointMethod.GET,
      path: '/api/ai/v1/game/exile',
      description: 'Exile; foretold cards appear as "Foretold"'
    }, {
      method: _enums_EndpointMethod__WEBPACK_IMPORTED_MODULE_4__.EndpointMethod.GET,
      path: '/api/ai/v1/game/lands',
      description: 'Lands of all seats'
    }, {
      method: _enums_EndpointMethod__WEBPACK_IMPORTED_MODULE_4__.EndpointMethod.GET,
      path: '/availableAttackers/{playerId}',
      description: 'Untapped, not summoning sick creatures without Stun'
    }]
  }, {
    title: 'Private',
    summary: 'Needs the seat\'s X-Api-Key; only the key owner\'s own information is returned.',
    endpoints: [{
      method: _enums_EndpointMethod__WEBPACK_IMPORTED_MODULE_4__.EndpointMethod.GET,
      path: '/api/ai/v1/me/hand',
      description: 'Own hand'
    }, {
      method: _enums_EndpointMethod__WEBPACK_IMPORTED_MODULE_4__.EndpointMethod.GET,
      path: '/api/ai/v1/me/foretold-cards',
      description: 'Own foretold cards with identity'
    }, {
      method: _enums_EndpointMethod__WEBPACK_IMPORTED_MODULE_4__.EndpointMethod.POST,
      path: '/api/ai/v1/access-requests',
      description: 'Ask the human for a lease'
    }, {
      method: _enums_EndpointMethod__WEBPACK_IMPORTED_MODULE_4__.EndpointMethod.GET,
      path: '/api/ai/v1/access-requests/{id}',
      description: 'Status of an own request'
    }, {
      method: _enums_EndpointMethod__WEBPACK_IMPORTED_MODULE_4__.EndpointMethod.POST,
      path: '/api/ai/v1/access-requests/{id}/cancel',
      description: 'Cancel an own pending request'
    }, {
      method: _enums_EndpointMethod__WEBPACK_IMPORTED_MODULE_4__.EndpointMethod.POST,
      path: '/api/ai/v1/leases/{leaseId}/consume',
      description: 'Spend a read lease once to reveal the approved cards'
    }, {
      method: _enums_EndpointMethod__WEBPACK_IMPORTED_MODULE_4__.EndpointMethod.POST,
      path: '/api/ai/v1/leases/{leaseId}/resolve',
      description: 'Spend an action lease once (draw, discard, scry, surveil, search)'
    }]
  }, {
    title: 'Hidden',
    summary: 'Other seats\' hidden information; only available through a human-approved, expiring lease.',
    endpoints: [{
      method: _enums_EndpointMethod__WEBPACK_IMPORTED_MODULE_4__.EndpointMethod.LEASE,
      path: _enums_AccessScope__WEBPACK_IMPORTED_MODULE_2__.AccessScope.HAND_VIEW,
      description: 'Look at an opponent\'s hand'
    }, {
      method: _enums_EndpointMethod__WEBPACK_IMPORTED_MODULE_4__.EndpointMethod.LEASE,
      path: _enums_AccessScope__WEBPACK_IMPORTED_MODULE_2__.AccessScope.LIBRARY_TOP_N,
      description: 'Look at the top N cards of a library'
    }, {
      method: _enums_EndpointMethod__WEBPACK_IMPORTED_MODULE_4__.EndpointMethod.LEASE,
      path: _enums_AccessScope__WEBPACK_IMPORTED_MODULE_2__.AccessScope.LIBRARY_SEARCH,
      description: 'Search a library with a filter'
    }, {
      method: _enums_EndpointMethod__WEBPACK_IMPORTED_MODULE_4__.EndpointMethod.LEASE,
      path: `${_enums_AccessScope__WEBPACK_IMPORTED_MODULE_2__.AccessScope.DRAW} / ${_enums_AccessScope__WEBPACK_IMPORTED_MODULE_2__.AccessScope.DISCARD}`,
      description: 'Move cards between library, hand and graveyard'
    }, {
      method: _enums_EndpointMethod__WEBPACK_IMPORTED_MODULE_4__.EndpointMethod.LEASE,
      path: `${_enums_AccessScope__WEBPACK_IMPORTED_MODULE_2__.AccessScope.SCRY} / ${_enums_AccessScope__WEBPACK_IMPORTED_MODULE_2__.AccessScope.SURVEIL} / ${_enums_AccessScope__WEBPACK_IMPORTED_MODULE_2__.AccessScope.SEARCH_AND_MOVE}`,
      description: 'Reorder or move library cards'
    }]
  }, {
    title: 'Additional information',
    summary: 'Derived game insights computed from public information.',
    endpoints: [{
      method: _enums_EndpointMethod__WEBPACK_IMPORTED_MODULE_4__.EndpointMethod.GET,
      path: '/api/ai/v1/game/insights',
      description: 'Biggest board, greatest threat, total artifacts, highest-power creature'
    }]
  }];
  pendingRequests = [];
  historyRequests = [];
  leases = [];
  audit = [];
  forms = new Map();
  error = '';
  leaseGameSessionId = null;
  leaseSeat = null;
  auditGameSessionId = null;
  auditTurnNumber = null;
  auditSeat = null;
  auditFrom = '';
  auditTo = '';
  constructor(api) {
    this.api = api;
  }
  ngOnInit() {
    this.reload();
  }
  reload() {
    this.error = '';
    this.api.listRequests(this.pendingRequestFilter).subscribe({
      next: requests => {
        this.pendingRequests = requests;
        requests.forEach(request => {
          if (!this.forms.has(request.id)) {
            this.forms.set(request.id, {
              maxAmount: request.requestedAmount,
              allowedZones: '',
              cardFilter: request.cardFilter ?? '',
              validMinutes: 10,
              maxUses: 1,
              denyReason: ''
            });
          }
        });
      },
      error: error => this.fail(error)
    });
    this.api.listRequests(this.allRequestFilter).subscribe({
      next: requests => this.historyRequests = requests,
      error: error => this.fail(error)
    });
    this.refreshLeases();
    this.refreshAudit();
  }
  refreshLeases() {
    if (this.leaseGameSessionId !== null && !this.positiveNumber(this.leaseGameSessionId) || this.leaseSeat !== null && !this.validSeat(this.leaseSeat)) {
      this.error = 'Game ID must be positive and seat must be between 1 and 4.';
      return;
    }
    const filters = {
      gameSessionId: this.positiveNumber(this.leaseGameSessionId),
      seat: this.validSeat(this.leaseSeat)
    };
    this.api.listLeases(filters).subscribe({
      next: leases => this.leases = leases,
      error: error => this.fail(error)
    });
  }
  refreshAudit() {
    const from = this.toIso(this.auditFrom);
    const to = this.toIso(this.auditTo);
    if (this.auditFrom && !from || this.auditTo && !to) {
      this.error = 'Enter a valid start and end date.';
      return;
    }
    if (this.auditGameSessionId !== null && !this.positiveNumber(this.auditGameSessionId) || this.auditTurnNumber !== null && !this.positiveNumber(this.auditTurnNumber) || this.auditSeat !== null && !this.validSeat(this.auditSeat)) {
      this.error = 'Game ID and turn must be positive; seat must be between 1 and 4.';
      return;
    }
    const filters = {
      gameSessionId: this.positiveNumber(this.auditGameSessionId),
      turnNumber: this.positiveNumber(this.auditTurnNumber),
      seat: this.validSeat(this.auditSeat),
      from,
      to
    };
    this.api.listAudit(filters).subscribe({
      next: audit => this.audit = audit,
      error: error => this.fail(error)
    });
  }
  approve(request) {
    const form = this.forms.get(request.id);
    if (!form) {
      return;
    }
    const grant = {
      scope: request.scope,
      targetSeat: request.targetSeat,
      maxAmount: form.maxAmount,
      allowedZones: form.allowedZones.trim() || null,
      cardFilter: form.cardFilter.trim() || null,
      validMinutes: form.validMinutes,
      maxUses: form.maxUses
    };
    this.api.approve(request.id, [grant]).subscribe({
      next: () => this.reload(),
      error: error => this.fail(error)
    });
  }
  deny(request) {
    const reason = this.forms.get(request.id)?.denyReason ?? '';
    this.api.deny(request.id, reason).subscribe({
      next: () => this.reload(),
      error: error => this.fail(error)
    });
  }
  revoke(lease) {
    this.api.revokeLease(lease.id).subscribe({
      next: () => this.reload(),
      error: error => this.fail(error)
    });
  }
  fail(error) {
    this.error = error?.error?.message || error?.message || 'The request failed.';
  }
  positiveNumber(value) {
    return value !== null && Number.isInteger(value) && value > 0 ? value : undefined;
  }
  validSeat(value) {
    return value !== null && Number.isInteger(value) && value >= 1 && value <= 4 ? value : undefined;
  }
  toIso(value) {
    if (!value) {
      return undefined;
    }
    const date = new Date(value);
    return Number.isNaN(date.getTime()) ? undefined : date.toISOString();
  }
  static ɵfac = function EndpointsOverviewComponent_Factory(__ngFactoryType__) {
    return new (__ngFactoryType__ || EndpointsOverviewComponent)(_angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵdirectiveInject"](_services_AiAccessAdminApiService__WEBPACK_IMPORTED_MODULE_7__.AiAccessAdminApiService));
  };
  static ɵcmp = /*@__PURE__*/_angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵdefineComponent"]({
    type: EndpointsOverviewComponent,
    selectors: [["app-endpoints-overview"]],
    standalone: false,
    decls: 117,
    vars: 10,
    consts: [[1, "endpoints-overview"], [1, "category-grid"], [1, "category-panel"], ["aria-label", "Access review", 1, "review"], ["type", "button", 3, "click"], ["role", "alert", 1, "error"], [1, "empty"], ["aria-label", "Active lease filters", 1, "filters"], ["type", "number", "min", "1", 3, "ngModelChange", "ngModel"], ["type", "number", "min", "1", "max", "4", 3, "ngModelChange", "ngModel"], ["aria-label", "Audit history filters", 1, "filters"], ["type", "datetime-local", 3, "ngModelChange", "ngModel"], [1, "summary"], [1, "method"], [1, "description"], [1, "request-card"], [1, "review-form"], ["type", "number", "min", "1", "max", "100", 3, "ngModelChange", "ngModel"], ["type", "text", 3, "ngModelChange", "placeholder", "ngModel"], ["type", "text", 3, "ngModelChange", "ngModel"], ["type", "number", "min", "1", "max", "60", 3, "ngModelChange", "ngModel"], ["type", "number", "min", "1", "max", "10", 3, "ngModelChange", "ngModel"], [1, "actions"], ["type", "button", 1, "approve", 3, "click"], ["type", "button", 1, "deny", 3, "click"], ["type", "button"]],
    template: function EndpointsOverviewComponent_Template(rf, ctx) {
      if (rf & 1) {
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](0, "main", 0)(1, "h1");
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtext"](2, "Endpoints Overview");
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](3, "div", 1);
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵrepeaterCreate"](4, EndpointsOverviewComponent_For_5_Template, 8, 3, "section", 2, _forTrack0);
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](6, "section", 3)(7, "h2");
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtext"](8, "Access review ");
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](9, "button", 4);
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵlistener"]("click", function EndpointsOverviewComponent_Template_button_click_9_listener() {
          return ctx.reload();
        });
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtext"](10, "Refresh");
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]()();
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵconditionalCreate"](11, EndpointsOverviewComponent_Conditional_11_Template, 2, 1, "p", 5);
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](12, "h3");
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtext"](13);
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵconditionalCreate"](14, EndpointsOverviewComponent_Conditional_14_Template, 2, 0, "p", 6);
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵrepeaterCreate"](15, EndpointsOverviewComponent_For_16_Template, 1, 1, null, null, _forTrack1);
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](17, "h3");
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtext"](18, "Active leases");
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](19, "div", 7)(20, "label");
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtext"](21, "Game session ID ");
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](22, "input", 8);
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtwoWayListener"]("ngModelChange", function EndpointsOverviewComponent_Template_input_ngModelChange_22_listener($event) {
          _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtwoWayBindingSet"](ctx.leaseGameSessionId, $event) || (ctx.leaseGameSessionId = $event);
          return $event;
        });
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]()();
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](23, "label");
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtext"](24, "Requester or target seat ");
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](25, "input", 9);
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtwoWayListener"]("ngModelChange", function EndpointsOverviewComponent_Template_input_ngModelChange_25_listener($event) {
          _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtwoWayBindingSet"](ctx.leaseSeat, $event) || (ctx.leaseSeat = $event);
          return $event;
        });
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]()();
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](26, "button", 4);
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵlistener"]("click", function EndpointsOverviewComponent_Template_button_click_26_listener() {
          return ctx.refreshLeases();
        });
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtext"](27, "Apply filters");
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]()();
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](28, "table")(29, "thead")(30, "tr")(31, "th");
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtext"](32, "ID");
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](33, "th");
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtext"](34, "Game");
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](35, "th");
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtext"](36, "Requester");
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](37, "th");
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtext"](38, "Target");
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](39, "th");
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtext"](40, "Scope");
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](41, "th");
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtext"](42, "Uses");
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](43, "th");
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtext"](44, "Status");
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](45, "th");
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtext"](46, "Expires");
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelement"](47, "th");
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]()();
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](48, "tbody");
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵrepeaterCreate"](49, EndpointsOverviewComponent_For_50_Template, 20, 13, "tr", null, _forTrack1);
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]()();
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](51, "h3");
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtext"](52, "Request history");
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](53, "table")(54, "thead")(55, "tr")(56, "th");
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtext"](57, "ID");
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](58, "th");
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtext"](59, "Requester");
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](60, "th");
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtext"](61, "Target");
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](62, "th");
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtext"](63, "Scope");
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](64, "th");
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtext"](65, "Card");
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](66, "th");
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtext"](67, "Status");
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](68, "th");
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtext"](69, "Created");
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]()()();
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](70, "tbody");
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵrepeaterCreate"](71, EndpointsOverviewComponent_For_72_Template, 16, 10, "tr", null, _forTrack1);
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]()();
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](73, "h3");
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtext"](74, "Audit log (most recent 200 matching events)");
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](75, "div", 10)(76, "label");
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtext"](77, "Game session ID ");
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](78, "input", 8);
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtwoWayListener"]("ngModelChange", function EndpointsOverviewComponent_Template_input_ngModelChange_78_listener($event) {
          _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtwoWayBindingSet"](ctx.auditGameSessionId, $event) || (ctx.auditGameSessionId = $event);
          return $event;
        });
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]()();
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](79, "label");
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtext"](80, "Turn ");
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](81, "input", 8);
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtwoWayListener"]("ngModelChange", function EndpointsOverviewComponent_Template_input_ngModelChange_81_listener($event) {
          _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtwoWayBindingSet"](ctx.auditTurnNumber, $event) || (ctx.auditTurnNumber = $event);
          return $event;
        });
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]()();
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](82, "label");
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtext"](83, "Seat (actor or target) ");
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](84, "input", 9);
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtwoWayListener"]("ngModelChange", function EndpointsOverviewComponent_Template_input_ngModelChange_84_listener($event) {
          _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtwoWayBindingSet"](ctx.auditSeat, $event) || (ctx.auditSeat = $event);
          return $event;
        });
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]()();
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](85, "label");
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtext"](86, "From ");
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](87, "input", 11);
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtwoWayListener"]("ngModelChange", function EndpointsOverviewComponent_Template_input_ngModelChange_87_listener($event) {
          _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtwoWayBindingSet"](ctx.auditFrom, $event) || (ctx.auditFrom = $event);
          return $event;
        });
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]()();
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](88, "label");
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtext"](89, "To ");
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](90, "input", 11);
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtwoWayListener"]("ngModelChange", function EndpointsOverviewComponent_Template_input_ngModelChange_90_listener($event) {
          _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtwoWayBindingSet"](ctx.auditTo, $event) || (ctx.auditTo = $event);
          return $event;
        });
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]()();
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](91, "button", 4);
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵlistener"]("click", function EndpointsOverviewComponent_Template_button_click_91_listener() {
          return ctx.refreshAudit();
        });
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtext"](92, "Apply filters");
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]()();
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](93, "table")(94, "thead")(95, "tr")(96, "th");
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtext"](97, "Time");
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](98, "th");
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtext"](99, "Game");
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](100, "th");
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtext"](101, "Turn");
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](102, "th");
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtext"](103, "Event");
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](104, "th");
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtext"](105, "Actor");
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](106, "th");
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtext"](107, "Request");
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](108, "th");
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtext"](109, "Lease");
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](110, "th");
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtext"](111, "Target");
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](112, "th");
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtext"](113, "Scope");
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]()()();
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementStart"](114, "tbody");
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵrepeaterCreate"](115, EndpointsOverviewComponent_For_116_Template, 20, 13, "tr", null, _forTrack1);
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵelementEnd"]()()()();
      }
      if (rf & 2) {
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵadvance"](4);
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵrepeater"](ctx.categories);
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵadvance"](7);
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵconditional"](ctx.error ? 11 : -1);
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵadvance"](2);
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtextInterpolate1"]("Pending requests (", ctx.pendingRequests.length, ")");
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵadvance"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵconditional"](ctx.pendingRequests.length === 0 ? 14 : -1);
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵadvance"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵrepeater"](ctx.pendingRequests);
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵadvance"](7);
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtwoWayProperty"]("ngModel", ctx.leaseGameSessionId);
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵadvance"](3);
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtwoWayProperty"]("ngModel", ctx.leaseSeat);
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵadvance"](24);
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵrepeater"](ctx.leases);
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵadvance"](22);
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵrepeater"](ctx.historyRequests);
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵadvance"](7);
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtwoWayProperty"]("ngModel", ctx.auditGameSessionId);
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵadvance"](3);
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtwoWayProperty"]("ngModel", ctx.auditTurnNumber);
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵadvance"](3);
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtwoWayProperty"]("ngModel", ctx.auditSeat);
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵadvance"](3);
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtwoWayProperty"]("ngModel", ctx.auditFrom);
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵadvance"](3);
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵtwoWayProperty"]("ngModel", ctx.auditTo);
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵadvance"](25);
        _angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵrepeater"](ctx.audit);
      }
    },
    dependencies: [_angular_forms__WEBPACK_IMPORTED_MODULE_8__.DefaultValueAccessor, _angular_forms__WEBPACK_IMPORTED_MODULE_8__.NumberValueAccessor, _angular_forms__WEBPACK_IMPORTED_MODULE_8__.NgControlStatus, _angular_forms__WEBPACK_IMPORTED_MODULE_8__.MinValidator, _angular_forms__WEBPACK_IMPORTED_MODULE_8__.MaxValidator, _angular_forms__WEBPACK_IMPORTED_MODULE_8__.NgModel, _angular_common__WEBPACK_IMPORTED_MODULE_9__.DatePipe],
    styles: [".endpoints-overview[_ngcontent-%COMP%] {\n  max-width: 1200px;\n  margin: 0 auto;\n  padding: 2rem 2rem 4rem;\n}\n\n.category-grid[_ngcontent-%COMP%] {\n  display: grid;\n  grid-template-columns: repeat(auto-fit, minmax(420px, 1fr));\n  gap: 1rem;\n}\n\n.category-panel[_ngcontent-%COMP%], \n.request-card[_ngcontent-%COMP%] {\n  padding: 1rem;\n  border: 1px solid #d5dbe0;\n  border-radius: 6px;\n}\n\n.category-panel[_ngcontent-%COMP%]   ul[_ngcontent-%COMP%] {\n  list-style: none;\n  margin: 0;\n  padding: 0;\n}\n\n.category-panel[_ngcontent-%COMP%]   li[_ngcontent-%COMP%] {\n  display: flex;\n  flex-wrap: wrap;\n  gap: 0.5rem;\n  align-items: baseline;\n  margin-bottom: 0.5rem;\n}\n\n.method[_ngcontent-%COMP%] {\n  min-width: 3.5rem;\n  padding: 0 0.4rem;\n  border-radius: 4px;\n  background: #2563a6;\n  color: #fff;\n  font-size: 0.75rem;\n  font-weight: 700;\n  text-align: center;\n}\n\n.summary[_ngcontent-%COMP%], \n.description[_ngcontent-%COMP%], \n.empty[_ngcontent-%COMP%] {\n  color: #5d6a75;\n}\n\n.review[_ngcontent-%COMP%] {\n  margin-top: 2rem;\n}\n\n.review-form[_ngcontent-%COMP%] {\n  display: grid;\n  grid-template-columns: repeat(auto-fit, minmax(160px, 1fr));\n  gap: 0.75rem;\n}\n\n.filters[_ngcontent-%COMP%] {\n  display: flex;\n  flex-wrap: wrap;\n  align-items: end;\n  gap: 0.75rem;\n  margin: 0.75rem 0;\n}\n\n.filters[_ngcontent-%COMP%]   label[_ngcontent-%COMP%] {\n  display: grid;\n  gap: 0.25rem;\n  font-size: 0.85rem;\n}\n\n.review-form[_ngcontent-%COMP%]   label[_ngcontent-%COMP%] {\n  display: grid;\n  gap: 0.25rem;\n  font-size: 0.85rem;\n}\n\n.actions[_ngcontent-%COMP%] {\n  display: flex;\n  gap: 0.5rem;\n  margin-top: 0.75rem;\n}\n\n.approve[_ngcontent-%COMP%] {\n  background: #2e7d32;\n  color: #fff;\n}\n\n.deny[_ngcontent-%COMP%] {\n  background: #b3261e;\n  color: #fff;\n}\n\n.request-card[_ngcontent-%COMP%] {\n  margin-bottom: 1rem;\n}\n\n.error[_ngcontent-%COMP%] {\n  color: #b3261e;\n}\n\ntable[_ngcontent-%COMP%] {\n  width: 100%;\n  margin-bottom: 1rem;\n  border-collapse: collapse;\n}\n\nth[_ngcontent-%COMP%], \ntd[_ngcontent-%COMP%] {\n  padding: 0.35rem 0.5rem;\n  border-bottom: 1px solid #d5dbe0;\n  text-align: left;\n}\n/*# sourceMappingURL=data:application/json;base64,eyJ2ZXJzaW9uIjozLCJzb3VyY2VzIjpbImVuZHBvaW50cy1vdmVydmlldy5jb21wb25lbnQuc2NzcyJdLCJuYW1lcyI6W10sIm1hcHBpbmdzIjoiQUFBQTtFQUNFLGlCQUFBO0VBQ0EsY0FBQTtFQUNBLHVCQUFBO0FBQ0Y7O0FBRUE7RUFDRSxhQUFBO0VBQ0EsMkRBQUE7RUFDQSxTQUFBO0FBQ0Y7O0FBRUE7O0VBRUUsYUFBQTtFQUNBLHlCQUFBO0VBQ0Esa0JBQUE7QUFDRjs7QUFFQTtFQUNFLGdCQUFBO0VBQ0EsU0FBQTtFQUNBLFVBQUE7QUFDRjs7QUFFQTtFQUNFLGFBQUE7RUFDQSxlQUFBO0VBQ0EsV0FBQTtFQUNBLHFCQUFBO0VBQ0EscUJBQUE7QUFDRjs7QUFFQTtFQUNFLGlCQUFBO0VBQ0EsaUJBQUE7RUFDQSxrQkFBQTtFQUNBLG1CQUFBO0VBQ0EsV0FBQTtFQUNBLGtCQUFBO0VBQ0EsZ0JBQUE7RUFDQSxrQkFBQTtBQUNGOztBQUVBOzs7RUFHRSxjQUFBO0FBQ0Y7O0FBRUE7RUFDRSxnQkFBQTtBQUNGOztBQUVBO0VBQ0UsYUFBQTtFQUNBLDJEQUFBO0VBQ0EsWUFBQTtBQUNGOztBQUVBO0VBQ0UsYUFBQTtFQUNBLGVBQUE7RUFDQSxnQkFBQTtFQUNBLFlBQUE7RUFDQSxpQkFBQTtBQUNGOztBQUVBO0VBQ0UsYUFBQTtFQUNBLFlBQUE7RUFDQSxrQkFBQTtBQUNGOztBQUVBO0VBQ0UsYUFBQTtFQUNBLFlBQUE7RUFDQSxrQkFBQTtBQUNGOztBQUVBO0VBQ0UsYUFBQTtFQUNBLFdBQUE7RUFDQSxtQkFBQTtBQUNGOztBQUVBO0VBQ0UsbUJBQUE7RUFDQSxXQUFBO0FBQ0Y7O0FBRUE7RUFDRSxtQkFBQTtFQUNBLFdBQUE7QUFDRjs7QUFFQTtFQUNFLG1CQUFBO0FBQ0Y7O0FBRUE7RUFDRSxjQUFBO0FBQ0Y7O0FBRUE7RUFDRSxXQUFBO0VBQ0EsbUJBQUE7RUFDQSx5QkFBQTtBQUNGOztBQUVBOztFQUVFLHVCQUFBO0VBQ0EsZ0NBQUE7RUFDQSxnQkFBQTtBQUNGIiwiZmlsZSI6ImVuZHBvaW50cy1vdmVydmlldy5jb21wb25lbnQuc2NzcyIsInNvdXJjZXNDb250ZW50IjpbIi5lbmRwb2ludHMtb3ZlcnZpZXcge1xyXG4gIG1heC13aWR0aDogMTIwMHB4O1xyXG4gIG1hcmdpbjogMCBhdXRvO1xyXG4gIHBhZGRpbmc6IDJyZW0gMnJlbSA0cmVtO1xyXG59XHJcblxyXG4uY2F0ZWdvcnktZ3JpZCB7XHJcbiAgZGlzcGxheTogZ3JpZDtcclxuICBncmlkLXRlbXBsYXRlLWNvbHVtbnM6IHJlcGVhdChhdXRvLWZpdCwgbWlubWF4KDQyMHB4LCAxZnIpKTtcclxuICBnYXA6IDFyZW07XHJcbn1cclxuXHJcbi5jYXRlZ29yeS1wYW5lbCxcclxuLnJlcXVlc3QtY2FyZCB7XHJcbiAgcGFkZGluZzogMXJlbTtcclxuICBib3JkZXI6IDFweCBzb2xpZCAjZDVkYmUwO1xyXG4gIGJvcmRlci1yYWRpdXM6IDZweDtcclxufVxyXG5cclxuLmNhdGVnb3J5LXBhbmVsIHVsIHtcclxuICBsaXN0LXN0eWxlOiBub25lO1xyXG4gIG1hcmdpbjogMDtcclxuICBwYWRkaW5nOiAwO1xyXG59XHJcblxyXG4uY2F0ZWdvcnktcGFuZWwgbGkge1xyXG4gIGRpc3BsYXk6IGZsZXg7XHJcbiAgZmxleC13cmFwOiB3cmFwO1xyXG4gIGdhcDogMC41cmVtO1xyXG4gIGFsaWduLWl0ZW1zOiBiYXNlbGluZTtcclxuICBtYXJnaW4tYm90dG9tOiAwLjVyZW07XHJcbn1cclxuXHJcbi5tZXRob2Qge1xyXG4gIG1pbi13aWR0aDogMy41cmVtO1xyXG4gIHBhZGRpbmc6IDAgMC40cmVtO1xyXG4gIGJvcmRlci1yYWRpdXM6IDRweDtcclxuICBiYWNrZ3JvdW5kOiAjMjU2M2E2O1xyXG4gIGNvbG9yOiAjZmZmO1xyXG4gIGZvbnQtc2l6ZTogMC43NXJlbTtcclxuICBmb250LXdlaWdodDogNzAwO1xyXG4gIHRleHQtYWxpZ246IGNlbnRlcjtcclxufVxyXG5cclxuLnN1bW1hcnksXHJcbi5kZXNjcmlwdGlvbixcclxuLmVtcHR5IHtcclxuICBjb2xvcjogIzVkNmE3NTtcclxufVxyXG5cclxuLnJldmlldyB7XHJcbiAgbWFyZ2luLXRvcDogMnJlbTtcclxufVxyXG5cclxuLnJldmlldy1mb3JtIHtcclxuICBkaXNwbGF5OiBncmlkO1xyXG4gIGdyaWQtdGVtcGxhdGUtY29sdW1uczogcmVwZWF0KGF1dG8tZml0LCBtaW5tYXgoMTYwcHgsIDFmcikpO1xyXG4gIGdhcDogMC43NXJlbTtcclxufVxyXG5cclxuLmZpbHRlcnMge1xyXG4gIGRpc3BsYXk6IGZsZXg7XHJcbiAgZmxleC13cmFwOiB3cmFwO1xyXG4gIGFsaWduLWl0ZW1zOiBlbmQ7XHJcbiAgZ2FwOiAwLjc1cmVtO1xyXG4gIG1hcmdpbjogMC43NXJlbSAwO1xyXG59XHJcblxyXG4uZmlsdGVycyBsYWJlbCB7XHJcbiAgZGlzcGxheTogZ3JpZDtcclxuICBnYXA6IDAuMjVyZW07XHJcbiAgZm9udC1zaXplOiAwLjg1cmVtO1xyXG59XHJcblxyXG4ucmV2aWV3LWZvcm0gbGFiZWwge1xyXG4gIGRpc3BsYXk6IGdyaWQ7XHJcbiAgZ2FwOiAwLjI1cmVtO1xyXG4gIGZvbnQtc2l6ZTogMC44NXJlbTtcclxufVxyXG5cclxuLmFjdGlvbnMge1xyXG4gIGRpc3BsYXk6IGZsZXg7XHJcbiAgZ2FwOiAwLjVyZW07XHJcbiAgbWFyZ2luLXRvcDogMC43NXJlbTtcclxufVxyXG5cclxuLmFwcHJvdmUge1xyXG4gIGJhY2tncm91bmQ6ICMyZTdkMzI7XHJcbiAgY29sb3I6ICNmZmY7XHJcbn1cclxuXHJcbi5kZW55IHtcclxuICBiYWNrZ3JvdW5kOiAjYjMyNjFlO1xyXG4gIGNvbG9yOiAjZmZmO1xyXG59XHJcblxyXG4ucmVxdWVzdC1jYXJkIHtcclxuICBtYXJnaW4tYm90dG9tOiAxcmVtO1xyXG59XHJcblxyXG4uZXJyb3Ige1xyXG4gIGNvbG9yOiAjYjMyNjFlO1xyXG59XHJcblxyXG50YWJsZSB7XHJcbiAgd2lkdGg6IDEwMCU7XHJcbiAgbWFyZ2luLWJvdHRvbTogMXJlbTtcclxuICBib3JkZXItY29sbGFwc2U6IGNvbGxhcHNlO1xyXG59XHJcblxyXG50aCxcclxudGQge1xyXG4gIHBhZGRpbmc6IDAuMzVyZW0gMC41cmVtO1xyXG4gIGJvcmRlci1ib3R0b206IDFweCBzb2xpZCAjZDVkYmUwO1xyXG4gIHRleHQtYWxpZ246IGxlZnQ7XHJcbn1cclxuIl19 */\n/*# sourceMappingURL=data:application/json;charset=utf-8;base64,eyJ2ZXJzaW9uIjozLCJzb3VyY2VzIjpbIndlYnBhY2s6Ly8uL3NyYy9hcHAvZW5kcG9pbnRzLW92ZXJ2aWV3L2VuZHBvaW50cy1vdmVydmlldy5jb21wb25lbnQuc2NzcyJdLCJuYW1lcyI6W10sIm1hcHBpbmdzIjoiQUFBQTtFQUNFLGlCQUFBO0VBQ0EsY0FBQTtFQUNBLHVCQUFBO0FBQ0Y7O0FBRUE7RUFDRSxhQUFBO0VBQ0EsMkRBQUE7RUFDQSxTQUFBO0FBQ0Y7O0FBRUE7O0VBRUUsYUFBQTtFQUNBLHlCQUFBO0VBQ0Esa0JBQUE7QUFDRjs7QUFFQTtFQUNFLGdCQUFBO0VBQ0EsU0FBQTtFQUNBLFVBQUE7QUFDRjs7QUFFQTtFQUNFLGFBQUE7RUFDQSxlQUFBO0VBQ0EsV0FBQTtFQUNBLHFCQUFBO0VBQ0EscUJBQUE7QUFDRjs7QUFFQTtFQUNFLGlCQUFBO0VBQ0EsaUJBQUE7RUFDQSxrQkFBQTtFQUNBLG1CQUFBO0VBQ0EsV0FBQTtFQUNBLGtCQUFBO0VBQ0EsZ0JBQUE7RUFDQSxrQkFBQTtBQUNGOztBQUVBOzs7RUFHRSxjQUFBO0FBQ0Y7O0FBRUE7RUFDRSxnQkFBQTtBQUNGOztBQUVBO0VBQ0UsYUFBQTtFQUNBLDJEQUFBO0VBQ0EsWUFBQTtBQUNGOztBQUVBO0VBQ0UsYUFBQTtFQUNBLGVBQUE7RUFDQSxnQkFBQTtFQUNBLFlBQUE7RUFDQSxpQkFBQTtBQUNGOztBQUVBO0VBQ0UsYUFBQTtFQUNBLFlBQUE7RUFDQSxrQkFBQTtBQUNGOztBQUVBO0VBQ0UsYUFBQTtFQUNBLFlBQUE7RUFDQSxrQkFBQTtBQUNGOztBQUVBO0VBQ0UsYUFBQTtFQUNBLFdBQUE7RUFDQSxtQkFBQTtBQUNGOztBQUVBO0VBQ0UsbUJBQUE7RUFDQSxXQUFBO0FBQ0Y7O0FBRUE7RUFDRSxtQkFBQTtFQUNBLFdBQUE7QUFDRjs7QUFFQTtFQUNFLG1CQUFBO0FBQ0Y7O0FBRUE7RUFDRSxjQUFBO0FBQ0Y7O0FBRUE7RUFDRSxXQUFBO0VBQ0EsbUJBQUE7RUFDQSx5QkFBQTtBQUNGOztBQUVBOztFQUVFLHVCQUFBO0VBQ0EsZ0NBQUE7RUFDQSxnQkFBQTtBQUNGO0FBQ0Esd3hIQUF3eEgiLCJzb3VyY2VzQ29udGVudCI6WyIuZW5kcG9pbnRzLW92ZXJ2aWV3IHtcclxuICBtYXgtd2lkdGg6IDEyMDBweDtcclxuICBtYXJnaW46IDAgYXV0bztcclxuICBwYWRkaW5nOiAycmVtIDJyZW0gNHJlbTtcclxufVxyXG5cclxuLmNhdGVnb3J5LWdyaWQge1xyXG4gIGRpc3BsYXk6IGdyaWQ7XHJcbiAgZ3JpZC10ZW1wbGF0ZS1jb2x1bW5zOiByZXBlYXQoYXV0by1maXQsIG1pbm1heCg0MjBweCwgMWZyKSk7XHJcbiAgZ2FwOiAxcmVtO1xyXG59XHJcblxyXG4uY2F0ZWdvcnktcGFuZWwsXHJcbi5yZXF1ZXN0LWNhcmQge1xyXG4gIHBhZGRpbmc6IDFyZW07XHJcbiAgYm9yZGVyOiAxcHggc29saWQgI2Q1ZGJlMDtcclxuICBib3JkZXItcmFkaXVzOiA2cHg7XHJcbn1cclxuXHJcbi5jYXRlZ29yeS1wYW5lbCB1bCB7XHJcbiAgbGlzdC1zdHlsZTogbm9uZTtcclxuICBtYXJnaW46IDA7XHJcbiAgcGFkZGluZzogMDtcclxufVxyXG5cclxuLmNhdGVnb3J5LXBhbmVsIGxpIHtcclxuICBkaXNwbGF5OiBmbGV4O1xyXG4gIGZsZXgtd3JhcDogd3JhcDtcclxuICBnYXA6IDAuNXJlbTtcclxuICBhbGlnbi1pdGVtczogYmFzZWxpbmU7XHJcbiAgbWFyZ2luLWJvdHRvbTogMC41cmVtO1xyXG59XHJcblxyXG4ubWV0aG9kIHtcclxuICBtaW4td2lkdGg6IDMuNXJlbTtcclxuICBwYWRkaW5nOiAwIDAuNHJlbTtcclxuICBib3JkZXItcmFkaXVzOiA0cHg7XHJcbiAgYmFja2dyb3VuZDogIzI1NjNhNjtcclxuICBjb2xvcjogI2ZmZjtcclxuICBmb250LXNpemU6IDAuNzVyZW07XHJcbiAgZm9udC13ZWlnaHQ6IDcwMDtcclxuICB0ZXh0LWFsaWduOiBjZW50ZXI7XHJcbn1cclxuXHJcbi5zdW1tYXJ5LFxyXG4uZGVzY3JpcHRpb24sXHJcbi5lbXB0eSB7XHJcbiAgY29sb3I6ICM1ZDZhNzU7XHJcbn1cclxuXHJcbi5yZXZpZXcge1xyXG4gIG1hcmdpbi10b3A6IDJyZW07XHJcbn1cclxuXHJcbi5yZXZpZXctZm9ybSB7XHJcbiAgZGlzcGxheTogZ3JpZDtcclxuICBncmlkLXRlbXBsYXRlLWNvbHVtbnM6IHJlcGVhdChhdXRvLWZpdCwgbWlubWF4KDE2MHB4LCAxZnIpKTtcclxuICBnYXA6IDAuNzVyZW07XHJcbn1cclxuXHJcbi5maWx0ZXJzIHtcclxuICBkaXNwbGF5OiBmbGV4O1xyXG4gIGZsZXgtd3JhcDogd3JhcDtcclxuICBhbGlnbi1pdGVtczogZW5kO1xyXG4gIGdhcDogMC43NXJlbTtcclxuICBtYXJnaW46IDAuNzVyZW0gMDtcclxufVxyXG5cclxuLmZpbHRlcnMgbGFiZWwge1xyXG4gIGRpc3BsYXk6IGdyaWQ7XHJcbiAgZ2FwOiAwLjI1cmVtO1xyXG4gIGZvbnQtc2l6ZTogMC44NXJlbTtcclxufVxyXG5cclxuLnJldmlldy1mb3JtIGxhYmVsIHtcclxuICBkaXNwbGF5OiBncmlkO1xyXG4gIGdhcDogMC4yNXJlbTtcclxuICBmb250LXNpemU6IDAuODVyZW07XHJcbn1cclxuXHJcbi5hY3Rpb25zIHtcclxuICBkaXNwbGF5OiBmbGV4O1xyXG4gIGdhcDogMC41cmVtO1xyXG4gIG1hcmdpbi10b3A6IDAuNzVyZW07XHJcbn1cclxuXHJcbi5hcHByb3ZlIHtcclxuICBiYWNrZ3JvdW5kOiAjMmU3ZDMyO1xyXG4gIGNvbG9yOiAjZmZmO1xyXG59XHJcblxyXG4uZGVueSB7XHJcbiAgYmFja2dyb3VuZDogI2IzMjYxZTtcclxuICBjb2xvcjogI2ZmZjtcclxufVxyXG5cclxuLnJlcXVlc3QtY2FyZCB7XHJcbiAgbWFyZ2luLWJvdHRvbTogMXJlbTtcclxufVxyXG5cclxuLmVycm9yIHtcclxuICBjb2xvcjogI2IzMjYxZTtcclxufVxyXG5cclxudGFibGUge1xyXG4gIHdpZHRoOiAxMDAlO1xyXG4gIG1hcmdpbi1ib3R0b206IDFyZW07XHJcbiAgYm9yZGVyLWNvbGxhcHNlOiBjb2xsYXBzZTtcclxufVxyXG5cclxudGgsXHJcbnRkIHtcclxuICBwYWRkaW5nOiAwLjM1cmVtIDAuNXJlbTtcclxuICBib3JkZXItYm90dG9tOiAxcHggc29saWQgI2Q1ZGJlMDtcclxuICB0ZXh0LWFsaWduOiBsZWZ0O1xyXG59XHJcbiJdLCJzb3VyY2VSb290IjoiIn0= */"]
  });
}

/***/ },

/***/ 5117
/*!*****************************************************************!*\
  !*** ./src/app/endpoints-overview/endpoints-overview.module.ts ***!
  \*****************************************************************/
(__unused_webpack_module, __webpack_exports__, __webpack_require__) {

__webpack_require__.r(__webpack_exports__);
/* harmony export */ __webpack_require__.d(__webpack_exports__, {
/* harmony export */   EndpointsOverviewModule: () => (/* binding */ EndpointsOverviewModule)
/* harmony export */ });
/* harmony import */ var _angular_common__WEBPACK_IMPORTED_MODULE_0__ = __webpack_require__(/*! @angular/common */ 9748);
/* harmony import */ var _angular_forms__WEBPACK_IMPORTED_MODULE_1__ = __webpack_require__(/*! @angular/forms */ 4456);
/* harmony import */ var _endpoints_overview_component__WEBPACK_IMPORTED_MODULE_2__ = __webpack_require__(/*! ./endpoints-overview.component */ 7754);
/* harmony import */ var _angular_core__WEBPACK_IMPORTED_MODULE_3__ = __webpack_require__(/*! @angular/core */ 6124);
/* harmony import */ var _angular_core__WEBPACK_IMPORTED_MODULE_4__ = __webpack_require__(/*! @angular/core */ 4363);




class EndpointsOverviewModule {
  static ɵfac = function EndpointsOverviewModule_Factory(__ngFactoryType__) {
    return new (__ngFactoryType__ || EndpointsOverviewModule)();
  };
  static ɵmod = /*@__PURE__*/_angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵdefineNgModule"]({
    type: EndpointsOverviewModule
  });
  static ɵinj = /*@__PURE__*/_angular_core__WEBPACK_IMPORTED_MODULE_4__["ɵɵdefineInjector"]({
    imports: [_angular_common__WEBPACK_IMPORTED_MODULE_0__.CommonModule, _angular_forms__WEBPACK_IMPORTED_MODULE_1__.FormsModule]
  });
}
(function () {
  (typeof ngJitMode === "undefined" || ngJitMode) && _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵsetNgModuleScope"](EndpointsOverviewModule, {
    declarations: [_endpoints_overview_component__WEBPACK_IMPORTED_MODULE_2__.EndpointsOverviewComponent],
    imports: [_angular_common__WEBPACK_IMPORTED_MODULE_0__.CommonModule, _angular_forms__WEBPACK_IMPORTED_MODULE_1__.FormsModule],
    exports: [_endpoints_overview_component__WEBPACK_IMPORTED_MODULE_2__.EndpointsOverviewComponent]
  });
})();

/***/ },

/***/ 928
/*!******************************************************************************!*\
  !*** ./src/app/game-page/game-header-footer/game-header-footer.component.ts ***!
  \******************************************************************************/
(__unused_webpack_module, __webpack_exports__, __webpack_require__) {

__webpack_require__.r(__webpack_exports__);
/* harmony export */ __webpack_require__.d(__webpack_exports__, {
/* harmony export */   GameHeaderFooterComponent: () => (/* binding */ GameHeaderFooterComponent)
/* harmony export */ });
/* harmony import */ var _angular_core__WEBPACK_IMPORTED_MODULE_0__ = __webpack_require__(/*! @angular/core */ 4363);
/* harmony import */ var _entities_GameSession__WEBPACK_IMPORTED_MODULE_1__ = __webpack_require__(/*! ../../../entities/GameSession */ 1842);
/* harmony import */ var _entities_Phase__WEBPACK_IMPORTED_MODULE_2__ = __webpack_require__(/*! ../../../entities/Phase */ 9519);
/* harmony import */ var _angular_core__WEBPACK_IMPORTED_MODULE_3__ = __webpack_require__(/*! @angular/core */ 6124);
/* harmony import */ var _angular_common__WEBPACK_IMPORTED_MODULE_4__ = __webpack_require__(/*! @angular/common */ 9748);
/* harmony import */ var _angular_forms__WEBPACK_IMPORTED_MODULE_5__ = __webpack_require__(/*! @angular/forms */ 4456);






const _c0 = a0 => ({
  "current-phase": a0
});
function GameHeaderFooterComponent_For_3_Template(rf, ctx) {
  if (rf & 1) {
    const _r1 = _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵgetCurrentView"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](0, "button", 12);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵlistener"]("click", function GameHeaderFooterComponent_For_3_Template_button_click_0_listener() {
      const phase_r2 = _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵrestoreView"](_r1).$implicit;
      const ctx_r2 = _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵnextContext"]();
      return _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵresetView"](ctx_r2.setPhase(phase_r2));
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtext"](1);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementEnd"]();
  }
  if (rf & 2) {
    const phase_r2 = ctx.$implicit;
    const ctx_r2 = _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵnextContext"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵproperty"]("ngClass", _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵpureFunction1"](2, _c0, ctx_r2.currentPhase === phase_r2));
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtextInterpolate"](phase_r2);
  }
}
function GameHeaderFooterComponent_Conditional_6_Template(rf, ctx) {
  if (rf & 1) {
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](0, "span", 4);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtext"](1);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementEnd"]();
  }
  if (rf & 2) {
    const ctx_r2 = _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵnextContext"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtextInterpolate1"]("Peace time: ", ctx_r2.peaceTimeTurns - ctx_r2.turnNumber + 1, " turn(s)");
  }
}
function GameHeaderFooterComponent_ng_container_11_Template(rf, ctx) {
  if (rf & 1) {
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementContainerStart"](0);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](1, "option", 9);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtext"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementContainerEnd"]();
  }
  if (rf & 2) {
    const slot_r4 = ctx.$implicit;
    const ctx_r2 = _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵnextContext"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵproperty"]("value", slot_r4.slotKey);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtextInterpolate"](ctx_r2.slotLabel(slot_r4));
  }
}
function GameHeaderFooterComponent_Conditional_20_Conditional_14_Template(rf, ctx) {
  if (rf & 1) {
    const _r6 = _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵgetCurrentView"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](0, "label");
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtext"](1, " Players ");
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](2, "select", 28);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtwoWayListener"]("ngModelChange", function GameHeaderFooterComponent_Conditional_20_Conditional_14_Template_select_ngModelChange_2_listener($event) {
      _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵrestoreView"](_r6);
      const ctx_r2 = _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵnextContext"](2);
      _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtwoWayBindingSet"](ctx_r2.playerCount, $event) || (ctx_r2.playerCount = $event);
      return _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵresetView"]($event);
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](3, "option", 29);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtext"](4, "2");
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](5, "option", 29);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtext"](6, "3");
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](7, "option", 29);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtext"](8, "4");
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementEnd"]()()();
  }
  if (rf & 2) {
    const ctx_r2 = _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵnextContext"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵadvance"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtwoWayProperty"]("ngModel", ctx_r2.playerCount);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵproperty"]("ngValue", 2);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵadvance"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵproperty"]("ngValue", 3);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵadvance"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵproperty"]("ngValue", 4);
  }
}
function GameHeaderFooterComponent_Conditional_20_Conditional_15_Template(rf, ctx) {}
function GameHeaderFooterComponent_Conditional_20_Template(rf, ctx) {
  if (rf & 1) {
    const _r5 = _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵgetCurrentView"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](0, "div", 13);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵlistener"]("click", function GameHeaderFooterComponent_Conditional_20_Template_div_click_0_listener() {
      _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵrestoreView"](_r5);
      const ctx_r2 = _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵnextContext"]();
      return _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵresetView"](ctx_r2.closeDialog());
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](1, "form", 14);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵlistener"]("click", function GameHeaderFooterComponent_Conditional_20_Template_form_click_1_listener($event) {
      return $event.stopPropagation();
    })("ngSubmit", function GameHeaderFooterComponent_Conditional_20_Template_form_ngSubmit_1_listener() {
      _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵrestoreView"](_r5);
      const ctx_r2 = _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵnextContext"]();
      return _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵresetView"](ctx_r2.confirmNewSave());
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](2, "label");
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtext"](3, " Name of the new save ");
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](4, "input", 15);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtwoWayListener"]("ngModelChange", function GameHeaderFooterComponent_Conditional_20_Template_input_ngModelChange_4_listener($event) {
      _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵrestoreView"](_r5);
      const ctx_r2 = _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵnextContext"]();
      _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtwoWayBindingSet"](ctx_r2.newSaveTitle, $event) || (ctx_r2.newSaveTitle = $event);
      return _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵresetView"]($event);
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementEnd"]()();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](5, "label");
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtext"](6, " Game mode ");
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](7, "select", 16);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtwoWayListener"]("ngModelChange", function GameHeaderFooterComponent_Conditional_20_Template_select_ngModelChange_7_listener($event) {
      _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵrestoreView"](_r5);
      const ctx_r2 = _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵnextContext"]();
      _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtwoWayBindingSet"](ctx_r2.newGameMode, $event) || (ctx_r2.newGameMode = $event);
      return _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵresetView"]($event);
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵlistener"]("ngModelChange", function GameHeaderFooterComponent_Conditional_20_Template_select_ngModelChange_7_listener() {
      _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵrestoreView"](_r5);
      const ctx_r2 = _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵnextContext"]();
      return _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵresetView"](ctx_r2.onGameModeChange());
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](8, "option", 17);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtext"](9, "Commander");
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](10, "option", 18);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtext"](11, "Brawl");
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](12, "option", 19);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtext"](13, "Custom");
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementEnd"]()()();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵconditionalCreate"](14, GameHeaderFooterComponent_Conditional_20_Conditional_14_Template, 9, 4, "label")(15, GameHeaderFooterComponent_Conditional_20_Conditional_15_Template, 0, 0);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](16, "label");
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtext"](17, " Starting life ");
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](18, "input", 20);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtwoWayListener"]("ngModelChange", function GameHeaderFooterComponent_Conditional_20_Template_input_ngModelChange_18_listener($event) {
      _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵrestoreView"](_r5);
      const ctx_r2 = _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵnextContext"]();
      _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtwoWayBindingSet"](ctx_r2.startingLife, $event) || (ctx_r2.startingLife = $event);
      return _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵresetView"]($event);
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementEnd"]()();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](19, "label");
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtext"](20, " Mana rule ");
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](21, "select", 21);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtwoWayListener"]("ngModelChange", function GameHeaderFooterComponent_Conditional_20_Template_select_ngModelChange_21_listener($event) {
      _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵrestoreView"](_r5);
      const ctx_r2 = _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵnextContext"]();
      _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtwoWayBindingSet"](ctx_r2.manaRule, $event) || (ctx_r2.manaRule = $event);
      return _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵresetView"]($event);
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](22, "option", 22);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtext"](23, "Magic: The Gathering");
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](24, "option", 23);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtext"](25, "Hearthstone-style mana crystals");
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementEnd"]()()();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](26, "label");
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtext"](27, " Peace time (turns) ");
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](28, "input", 24);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtwoWayListener"]("ngModelChange", function GameHeaderFooterComponent_Conditional_20_Template_input_ngModelChange_28_listener($event) {
      _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵrestoreView"](_r5);
      const ctx_r2 = _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵnextContext"]();
      _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtwoWayBindingSet"](ctx_r2.newPeaceTimeTurns, $event) || (ctx_r2.newPeaceTimeTurns = $event);
      return _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵresetView"]($event);
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementEnd"]()();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](29, "div", 25)(30, "button", 26);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtext"](31, "Ok");
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](32, "button", 27);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵlistener"]("click", function GameHeaderFooterComponent_Conditional_20_Template_button_click_32_listener() {
      _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵrestoreView"](_r5);
      const ctx_r2 = _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵnextContext"]();
      return _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵresetView"](ctx_r2.closeDialog());
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtext"](33, "Cancel");
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementEnd"]()()()();
  }
  if (rf & 2) {
    const ctx_r2 = _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵnextContext"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵadvance"](4);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtwoWayProperty"]("ngModel", ctx_r2.newSaveTitle);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵadvance"](3);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtwoWayProperty"]("ngModel", ctx_r2.newGameMode);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵadvance"](7);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵconditional"](ctx_r2.newGameMode === "CUSTOM" ? 14 : 15);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵadvance"](4);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtwoWayProperty"]("ngModel", ctx_r2.startingLife);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵadvance"](3);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtwoWayProperty"]("ngModel", ctx_r2.manaRule);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵadvance"](7);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtwoWayProperty"]("ngModel", ctx_r2.newPeaceTimeTurns);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵadvance"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵproperty"]("disabled", !ctx_r2.newSaveTitle.trim());
  }
}
function GameHeaderFooterComponent_Conditional_21_Template(rf, ctx) {
  if (rf & 1) {
    const _r7 = _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵgetCurrentView"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](0, "div", 13);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵlistener"]("click", function GameHeaderFooterComponent_Conditional_21_Template_div_click_0_listener() {
      _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵrestoreView"](_r7);
      const ctx_r2 = _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵnextContext"]();
      return _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵresetView"](ctx_r2.closeDialog());
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](1, "div", 30);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵlistener"]("click", function GameHeaderFooterComponent_Conditional_21_Template_div_click_1_listener($event) {
      return $event.stopPropagation();
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](2, "p");
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtext"](3);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](4, "div", 25)(5, "button", 27);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵlistener"]("click", function GameHeaderFooterComponent_Conditional_21_Template_button_click_5_listener() {
      _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵrestoreView"](_r7);
      const ctx_r2 = _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵnextContext"]();
      return _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵresetView"](ctx_r2.confirmLoad());
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtext"](6, "Load");
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](7, "button", 27);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵlistener"]("click", function GameHeaderFooterComponent_Conditional_21_Template_button_click_7_listener() {
      _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵrestoreView"](_r7);
      const ctx_r2 = _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵnextContext"]();
      return _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵresetView"](ctx_r2.closeDialog());
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtext"](8, "Cancel");
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementEnd"]()()()();
  }
  if (rf & 2) {
    const ctx_r2 = _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵnextContext"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵadvance"](3);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtextInterpolate1"]("Are you sure you want to load Save ", ctx_r2.selectedSlotLabel, "?");
  }
}
class GameHeaderFooterComponent {
  currentPhase = _entities_Phase__WEBPACK_IMPORTED_MODULE_2__.Phase.UPKEEP;
  turnNumber = 1;
  saveSlot = '';
  saveSlots = [];
  isSaving = false;
  isLoading = false;
  canSave = false;
  canInteract = false;
  gameMode = 'COMMANDER';
  peaceTimeTurns = 0;
  phaseChange = new _angular_core__WEBPACK_IMPORTED_MODULE_0__.EventEmitter();
  nextTurn = new _angular_core__WEBPACK_IMPORTED_MODULE_0__.EventEmitter();
  saveSlotChange = new _angular_core__WEBPACK_IMPORTED_MODULE_0__.EventEmitter();
  saveGame = new _angular_core__WEBPACK_IMPORTED_MODULE_0__.EventEmitter();
  saveNewGame = new _angular_core__WEBPACK_IMPORTED_MODULE_0__.EventEmitter();
  loadGame = new _angular_core__WEBPACK_IMPORTED_MODULE_0__.EventEmitter();
  newSaveSlot = _entities_GameSession__WEBPACK_IMPORTED_MODULE_1__.NEW_SAVE_SLOT;
  dialog = null;
  newSaveTitle = '';
  newGameMode = 'COMMANDER';
  playerCount = 4;
  startingLife = 40;
  manaRule = 'MTG';
  newPeaceTimeTurns = 0;
  phases = [_entities_Phase__WEBPACK_IMPORTED_MODULE_2__.Phase.UPKEEP, _entities_Phase__WEBPACK_IMPORTED_MODULE_2__.Phase.DRAW, _entities_Phase__WEBPACK_IMPORTED_MODULE_2__.Phase.MAIN, _entities_Phase__WEBPACK_IMPORTED_MODULE_2__.Phase.COMBAT, _entities_Phase__WEBPACK_IMPORTED_MODULE_2__.Phase.MAIN_2, _entities_Phase__WEBPACK_IMPORTED_MODULE_2__.Phase.END_STEP];
  slotLabel(slot) {
    const label = slot.defaultTemplate ? 'Default' : slot.sessionTitle?.trim() ? slot.sessionTitle : `Save-${slot.id}`;
    return slot.activeGame ? `${label} (Active)` : label;
  }
  get selectedSlotLabel() {
    const slot = this.saveSlots.find(item => item.slotKey === this.saveSlot);
    return slot ? this.slotLabel(slot) : '';
  }
  onSave() {
    if (this.saveSlot === _entities_GameSession__WEBPACK_IMPORTED_MODULE_1__.NEW_SAVE_SLOT) {
      this.newSaveTitle = '';
      this.newGameMode = 'COMMANDER';
      this.playerCount = 4;
      this.startingLife = 40;
      this.manaRule = 'MTG';
      this.newPeaceTimeTurns = 0;
      this.dialog = 'save';
    } else {
      this.saveGame.emit();
    }
  }
  onLoad() {
    this.dialog = 'load';
  }
  confirmNewSave() {
    const title = this.newSaveTitle.trim();
    if (!title) {
      return;
    }
    this.dialog = null;
    const playerCount = this.newGameMode === 'BRAWL' ? 2 : this.newGameMode === 'COMMANDER' ? 4 : this.playerCount;
    this.saveNewGame.emit({
      title,
      rules: {
        gameMode: this.newGameMode,
        playerCount,
        startingLife: this.startingLife,
        manaRule: this.manaRule,
        peaceTimeTurns: this.newPeaceTimeTurns
      }
    });
  }
  confirmLoad() {
    this.dialog = null;
    this.loadGame.emit();
  }
  closeDialog() {
    this.dialog = null;
  }
  onGameModeChange() {
    if (this.newGameMode === 'COMMANDER') {
      this.playerCount = 4;
      this.startingLife = 40;
    } else if (this.newGameMode === 'BRAWL') {
      this.playerCount = 2;
      this.startingLife = 25;
    }
  }
  setPhase(phase) {
    this.phaseChange.emit(phase);
  }
  endTurn() {
    this.nextTurn.emit();
  }
  static ɵfac = function GameHeaderFooterComponent_Factory(__ngFactoryType__) {
    return new (__ngFactoryType__ || GameHeaderFooterComponent)();
  };
  static ɵcmp = /*@__PURE__*/_angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵdefineComponent"]({
    type: GameHeaderFooterComponent,
    selectors: [["app-game-footer"]],
    inputs: {
      currentPhase: "currentPhase",
      turnNumber: "turnNumber",
      saveSlot: "saveSlot",
      saveSlots: "saveSlots",
      isSaving: "isSaving",
      isLoading: "isLoading",
      canSave: "canSave",
      canInteract: "canInteract",
      gameMode: "gameMode",
      peaceTimeTurns: "peaceTimeTurns"
    },
    outputs: {
      phaseChange: "phaseChange",
      nextTurn: "nextTurn",
      saveSlotChange: "saveSlotChange",
      saveGame: "saveGame",
      saveNewGame: "saveNewGame",
      loadGame: "loadGame"
    },
    standalone: false,
    decls: 22,
    vars: 11,
    consts: [[1, "game-footer"], [1, "phase-info"], [1, "phase-button", 3, "ngClass"], [1, "turn-info"], [1, "peace-time-status"], [1, "footer-controls"], [1, "save-slot-label"], ["id", "save-dropdown", 3, "ngModelChange", "ngModel", "disabled"], [4, "ngFor", "ngForOf"], [3, "value"], ["type", "button", 3, "click", "disabled"], [1, "dialog-backdrop"], [1, "phase-button", 3, "click", "ngClass"], [1, "dialog-backdrop", 3, "click"], ["role", "dialog", "aria-modal", "true", 1, "dialog", 3, "click", "ngSubmit"], ["name", "title", "type", "text", "maxlength", "255", "autofocus", "", 3, "ngModelChange", "ngModel"], ["name", "gameMode", 3, "ngModelChange", "ngModel"], ["value", "COMMANDER"], ["value", "BRAWL"], ["value", "CUSTOM"], ["name", "startingLife", "type", "number", "min", "1", "max", "999", 3, "ngModelChange", "ngModel"], ["name", "manaRule", 3, "ngModelChange", "ngModel"], ["value", "MTG"], ["value", "HEARTSTONE"], ["name", "peaceTimeTurns", "type", "number", "min", "0", "max", "9", 3, "ngModelChange", "ngModel"], [1, "dialog-buttons"], ["type", "submit", 3, "disabled"], ["type", "button", 3, "click"], ["name", "playerCount", 3, "ngModelChange", "ngModel"], [3, "ngValue"], ["role", "dialog", "aria-modal", "true", 1, "dialog", 3, "click"]],
    template: function GameHeaderFooterComponent_Template(rf, ctx) {
      if (rf & 1) {
        _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](0, "footer", 0)(1, "div", 1);
        _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵrepeaterCreate"](2, GameHeaderFooterComponent_For_3_Template, 2, 4, "button", 2, _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵrepeaterTrackByIdentity"]);
        _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementEnd"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](4, "div", 3);
        _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtext"](5);
        _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵconditionalCreate"](6, GameHeaderFooterComponent_Conditional_6_Template, 2, 1, "span", 4);
        _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementEnd"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](7, "div", 5)(8, "label", 6);
        _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtext"](9, " Save ");
        _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](10, "select", 7);
        _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵlistener"]("ngModelChange", function GameHeaderFooterComponent_Template_select_ngModelChange_10_listener($event) {
          return ctx.saveSlotChange.emit($event);
        });
        _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtemplate"](11, GameHeaderFooterComponent_ng_container_11_Template, 3, 2, "ng-container", 8);
        _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](12, "option", 9);
        _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtext"](13, "New Save");
        _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementEnd"]()()();
        _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](14, "button", 10);
        _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵlistener"]("click", function GameHeaderFooterComponent_Template_button_click_14_listener() {
          return ctx.onSave();
        });
        _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtext"](15, "Save");
        _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementEnd"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](16, "button", 10);
        _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵlistener"]("click", function GameHeaderFooterComponent_Template_button_click_16_listener() {
          return ctx.onLoad();
        });
        _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtext"](17, "Load");
        _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementEnd"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](18, "button", 10);
        _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵlistener"]("click", function GameHeaderFooterComponent_Template_button_click_18_listener() {
          return ctx.endTurn();
        });
        _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtext"](19, "End Turn");
        _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementEnd"]()()();
        _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵconditionalCreate"](20, GameHeaderFooterComponent_Conditional_20_Template, 34, 7, "div", 11);
        _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵconditionalCreate"](21, GameHeaderFooterComponent_Conditional_21_Template, 9, 1, "div", 11);
      }
      if (rf & 2) {
        _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵadvance"](2);
        _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵrepeater"](ctx.phases);
        _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵadvance"](3);
        _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtextInterpolate1"](" Turn: ", ctx.turnNumber, " ");
        _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵadvance"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵconditional"](ctx.peaceTimeTurns > 0 && ctx.turnNumber <= ctx.peaceTimeTurns ? 6 : -1);
        _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵadvance"](4);
        _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵproperty"]("ngModel", ctx.saveSlot)("disabled", ctx.isSaving || ctx.isLoading);
        _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵadvance"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵproperty"]("ngForOf", ctx.saveSlots);
        _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵadvance"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵproperty"]("value", ctx.newSaveSlot);
        _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵadvance"](2);
        _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵproperty"]("disabled", ctx.isSaving || ctx.isLoading || !ctx.canSave);
        _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵadvance"](2);
        _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵproperty"]("disabled", ctx.isSaving || ctx.isLoading || !ctx.saveSlot || ctx.saveSlot === ctx.newSaveSlot);
        _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵadvance"](2);
        _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵproperty"]("disabled", !ctx.canInteract);
        _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵadvance"](2);
        _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵconditional"](ctx.dialog === "save" ? 20 : -1);
        _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵadvance"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵconditional"](ctx.dialog === "load" ? 21 : -1);
      }
    },
    dependencies: [_angular_common__WEBPACK_IMPORTED_MODULE_4__.NgClass, _angular_common__WEBPACK_IMPORTED_MODULE_4__.NgForOf, _angular_forms__WEBPACK_IMPORTED_MODULE_5__["ɵNgNoValidate"], _angular_forms__WEBPACK_IMPORTED_MODULE_5__.NgSelectOption, _angular_forms__WEBPACK_IMPORTED_MODULE_5__["ɵNgSelectMultipleOption"], _angular_forms__WEBPACK_IMPORTED_MODULE_5__.DefaultValueAccessor, _angular_forms__WEBPACK_IMPORTED_MODULE_5__.NumberValueAccessor, _angular_forms__WEBPACK_IMPORTED_MODULE_5__.SelectControlValueAccessor, _angular_forms__WEBPACK_IMPORTED_MODULE_5__.NgControlStatus, _angular_forms__WEBPACK_IMPORTED_MODULE_5__.NgControlStatusGroup, _angular_forms__WEBPACK_IMPORTED_MODULE_5__.MaxLengthValidator, _angular_forms__WEBPACK_IMPORTED_MODULE_5__.MinValidator, _angular_forms__WEBPACK_IMPORTED_MODULE_5__.MaxValidator, _angular_forms__WEBPACK_IMPORTED_MODULE_5__.NgModel, _angular_forms__WEBPACK_IMPORTED_MODULE_5__.NgForm],
    styles: ["\n.game-header[_ngcontent-%COMP%] {\n  background-color: #2c3e50;\n  color: white;\n  padding: 1rem;\n  display: flex;\n  justify-content: space-around;\n  align-items: center;\n}\n\n.player-life[_ngcontent-%COMP%] {\n  padding: 0.5rem 1rem;\n  border-radius: 4px;\n  transition: background-color 0.3s;\n}\n\n.current-player[_ngcontent-%COMP%] {\n  background-color: #e74c3c;\n  color: white;\n  font-weight: bold;\n}\n\n.phase-button[_ngcontent-%COMP%] {\n  background-color: #3498db;\n  color: white;\n  padding: 0.5rem 1rem;\n}\n\n.current-phase[_ngcontent-%COMP%] {\n  background-color: #db6c34 !important;\n  color: white;\n  font-weight: bold;\n  padding: 0.5rem 1rem;\n  border-radius: 4px;\n}\n\n.game-footer[_ngcontent-%COMP%] {\n  background-color: #2c3e50;\n  color: white;\n  padding: 1rem;\n  display: flex;\n  justify-content: space-between;\n  align-items: center;\n  position: fixed;\n  bottom: 0;\n  width: 100%;\n  height: 60px;\n}\n\n.phase-info[_ngcontent-%COMP%] {\n  display: flex;\n  gap: 1rem;\n}\n\n.phase[_ngcontent-%COMP%] {\n  padding: 0.5rem 1rem;\n  border-radius: 4px;\n  background-color: #34495e;\n  cursor: pointer;\n  transition: background-color 0.3s;\n}\n\n.current-phase[_ngcontent-%COMP%] {\n  background-color: #3498db;\n  font-weight: bold;\n}\n\n.turn-info[_ngcontent-%COMP%] {\n  font-size: 1.2rem;\n  font-weight: bold;\n}\n\n.footer-controls[_ngcontent-%COMP%] {\n  display: flex;\n  align-items: center;\n  gap: 0.5rem;\n}\n\n.save-slot-label[_ngcontent-%COMP%] {\n  display: flex;\n  align-items: center;\n  gap: 0.35rem;\n  color: white;\n  white-space: nowrap;\n}\n\n.save-slot-label[_ngcontent-%COMP%]   select[_ngcontent-%COMP%] {\n  max-width: 120px;\n}\n\n.footer-controls[_ngcontent-%COMP%]   button[_ngcontent-%COMP%] {\n  padding: 0.5rem 1rem;\n  border-radius: 4px;\n  background-color: #3498db;\n  color: white;\n  border: none;\n  cursor: pointer;\n  transition: background-color 0.3s;\n}\n\n.footer-controls[_ngcontent-%COMP%]   button[_ngcontent-%COMP%]:hover {\n  background-color: #2980b9;\n}\n\n.footer-controls[_ngcontent-%COMP%]   button[_ngcontent-%COMP%]:disabled {\n  cursor: not-allowed;\n  opacity: 0.6;\n}\n\n.dialog-backdrop[_ngcontent-%COMP%] {\n  position: fixed;\n  inset: 0;\n  background: rgba(0, 0, 0, 0.5);\n  display: flex;\n  align-items: center;\n  justify-content: center;\n  z-index: 1000;\n}\n\n.dialog[_ngcontent-%COMP%] {\n  background: #2c3e50;\n  color: white;\n  padding: 1.25rem;\n  border-radius: 6px;\n  min-width: 300px;\n  display: flex;\n  flex-direction: column;\n  gap: 1rem;\n}\n.dialog[_ngcontent-%COMP%]   label[_ngcontent-%COMP%] {\n  display: flex;\n  flex-direction: column;\n  gap: 0.5rem;\n}\n.dialog[_ngcontent-%COMP%]   p[_ngcontent-%COMP%] {\n  margin: 0;\n}\n\n.dialog-buttons[_ngcontent-%COMP%] {\n  display: flex;\n  justify-content: flex-end;\n  gap: 0.5rem;\n}\n.dialog-buttons[_ngcontent-%COMP%]   button[_ngcontent-%COMP%] {\n  padding: 0.5rem 1rem;\n  border-radius: 4px;\n  background-color: #3498db;\n  color: white;\n  border: none;\n  cursor: pointer;\n}\n.dialog-buttons[_ngcontent-%COMP%]   button[_ngcontent-%COMP%]:disabled {\n  cursor: not-allowed;\n  opacity: 0.6;\n}\n/*# sourceMappingURL=data:application/json;base64,eyJ2ZXJzaW9uIjozLCJzb3VyY2VzIjpbImdhbWUtaGVhZGVyLWZvb3Rlci5jb21wb25lbnQuc2NzcyJdLCJuYW1lcyI6W10sIm1hcHBpbmdzIjoiQUFBQSxrQ0FBQTtBQUVBO0VBQ0UseUJBQUE7RUFDQSxZQUFBO0VBQ0EsYUFBQTtFQUNBLGFBQUE7RUFDQSw2QkFBQTtFQUNBLG1CQUFBO0FBQUY7O0FBR0E7RUFDRSxvQkFBQTtFQUNBLGtCQUFBO0VBQ0EsaUNBQUE7QUFBRjs7QUFHQTtFQUNFLHlCQUFBO0VBQ0EsWUFBQTtFQUNBLGlCQUFBO0FBQUY7O0FBR0E7RUFDRSx5QkFBQTtFQUNBLFlBQUE7RUFDQSxvQkFBQTtBQUFGOztBQUdBO0VBQ0Usb0NBQUE7RUFDQSxZQUFBO0VBQ0EsaUJBQUE7RUFDQSxvQkFBQTtFQUNBLGtCQUFBO0FBQUY7O0FBR0E7RUFDRSx5QkFBQTtFQUNBLFlBQUE7RUFDQSxhQUFBO0VBQ0EsYUFBQTtFQUNBLDhCQUFBO0VBQ0EsbUJBQUE7RUFDQSxlQUFBO0VBQ0EsU0FBQTtFQUNBLFdBQUE7RUFDQSxZQUFBO0FBQUY7O0FBR0E7RUFDRSxhQUFBO0VBQ0EsU0FBQTtBQUFGOztBQUdBO0VBQ0Usb0JBQUE7RUFDQSxrQkFBQTtFQUNBLHlCQUFBO0VBQ0EsZUFBQTtFQUNBLGlDQUFBO0FBQUY7O0FBR0E7RUFDRSx5QkFBQTtFQUNBLGlCQUFBO0FBQUY7O0FBR0E7RUFDRSxpQkFBQTtFQUNBLGlCQUFBO0FBQUY7O0FBR0E7RUFDRSxhQUFBO0VBQ0EsbUJBQUE7RUFDQSxXQUFBO0FBQUY7O0FBR0E7RUFDRSxhQUFBO0VBQ0EsbUJBQUE7RUFDQSxZQUFBO0VBQ0EsWUFBQTtFQUNBLG1CQUFBO0FBQUY7O0FBR0E7RUFDRSxnQkFBQTtBQUFGOztBQUdBO0VBQ0Usb0JBQUE7RUFDQSxrQkFBQTtFQUNBLHlCQUFBO0VBQ0EsWUFBQTtFQUNBLFlBQUE7RUFDQSxlQUFBO0VBQ0EsaUNBQUE7QUFBRjs7QUFHQTtFQUNFLHlCQUFBO0FBQUY7O0FBR0E7RUFDRSxtQkFBQTtFQUNBLFlBQUE7QUFBRjs7QUFHQTtFQUNFLGVBQUE7RUFDQSxRQUFBO0VBQ0EsOEJBQUE7RUFDQSxhQUFBO0VBQ0EsbUJBQUE7RUFDQSx1QkFBQTtFQUNBLGFBQUE7QUFBRjs7QUFHQTtFQUNFLG1CQUFBO0VBQ0EsWUFBQTtFQUNBLGdCQUFBO0VBQ0Esa0JBQUE7RUFDQSxnQkFBQTtFQUNBLGFBQUE7RUFDQSxzQkFBQTtFQUNBLFNBQUE7QUFBRjtBQUVFO0VBQ0UsYUFBQTtFQUNBLHNCQUFBO0VBQ0EsV0FBQTtBQUFKO0FBR0U7RUFDRSxTQUFBO0FBREo7O0FBS0E7RUFDRSxhQUFBO0VBQ0EseUJBQUE7RUFDQSxXQUFBO0FBRkY7QUFJRTtFQUNFLG9CQUFBO0VBQ0Esa0JBQUE7RUFDQSx5QkFBQTtFQUNBLFlBQUE7RUFDQSxZQUFBO0VBQ0EsZUFBQTtBQUZKO0FBS0U7RUFDRSxtQkFBQTtFQUNBLFlBQUE7QUFISiIsImZpbGUiOiJnYW1lLWhlYWRlci1mb290ZXIuY29tcG9uZW50LnNjc3MiLCJzb3VyY2VzQ29udGVudCI6WyIvKiBHYW1lIEhlYWRlciBhbmQgRm9vdGVyIFN0eWxlcyAqL1xyXG5cclxuLmdhbWUtaGVhZGVyIHtcclxuICBiYWNrZ3JvdW5kLWNvbG9yOiAjMmMzZTUwO1xyXG4gIGNvbG9yOiB3aGl0ZTtcclxuICBwYWRkaW5nOiAxcmVtO1xyXG4gIGRpc3BsYXk6IGZsZXg7XHJcbiAganVzdGlmeS1jb250ZW50OiBzcGFjZS1hcm91bmQ7XHJcbiAgYWxpZ24taXRlbXM6IGNlbnRlcjtcclxufVxyXG5cclxuLnBsYXllci1saWZlIHtcclxuICBwYWRkaW5nOiAwLjVyZW0gMXJlbTtcclxuICBib3JkZXItcmFkaXVzOiA0cHg7XHJcbiAgdHJhbnNpdGlvbjogYmFja2dyb3VuZC1jb2xvciAwLjNzO1xyXG59XHJcblxyXG4uY3VycmVudC1wbGF5ZXIge1xyXG4gIGJhY2tncm91bmQtY29sb3I6ICNlNzRjM2M7XHJcbiAgY29sb3I6IHdoaXRlO1xyXG4gIGZvbnQtd2VpZ2h0OiBib2xkO1xyXG59XHJcblxyXG4ucGhhc2UtYnV0dG9uIHtcclxuICBiYWNrZ3JvdW5kLWNvbG9yOiAjMzQ5OGRiO1xyXG4gIGNvbG9yOiB3aGl0ZTtcclxuICBwYWRkaW5nOiAwLjVyZW0gMXJlbTtcclxufVxyXG5cclxuLmN1cnJlbnQtcGhhc2Uge1xyXG4gIGJhY2tncm91bmQtY29sb3I6ICNkYjZjMzQgIWltcG9ydGFudDtcclxuICBjb2xvcjogd2hpdGU7XHJcbiAgZm9udC13ZWlnaHQ6IGJvbGQ7XHJcbiAgcGFkZGluZzogMC41cmVtIDFyZW07XHJcbiAgYm9yZGVyLXJhZGl1czogNHB4O1xyXG59XHJcblxyXG4uZ2FtZS1mb290ZXIge1xyXG4gIGJhY2tncm91bmQtY29sb3I6ICMyYzNlNTA7XHJcbiAgY29sb3I6IHdoaXRlO1xyXG4gIHBhZGRpbmc6IDFyZW07XHJcbiAgZGlzcGxheTogZmxleDtcclxuICBqdXN0aWZ5LWNvbnRlbnQ6IHNwYWNlLWJldHdlZW47XHJcbiAgYWxpZ24taXRlbXM6IGNlbnRlcjtcclxuICBwb3NpdGlvbjogZml4ZWQ7XHJcbiAgYm90dG9tOiAwO1xyXG4gIHdpZHRoOiAxMDAlO1xyXG4gIGhlaWdodDogNjBweDtcclxufVxyXG5cclxuLnBoYXNlLWluZm8ge1xyXG4gIGRpc3BsYXk6IGZsZXg7XHJcbiAgZ2FwOiAxcmVtO1xyXG59XHJcblxyXG4ucGhhc2Uge1xyXG4gIHBhZGRpbmc6IDAuNXJlbSAxcmVtO1xyXG4gIGJvcmRlci1yYWRpdXM6IDRweDtcclxuICBiYWNrZ3JvdW5kLWNvbG9yOiAjMzQ0OTVlO1xyXG4gIGN1cnNvcjogcG9pbnRlcjtcclxuICB0cmFuc2l0aW9uOiBiYWNrZ3JvdW5kLWNvbG9yIDAuM3M7XHJcbn1cclxuXHJcbi5jdXJyZW50LXBoYXNlIHtcclxuICBiYWNrZ3JvdW5kLWNvbG9yOiAjMzQ5OGRiO1xyXG4gIGZvbnQtd2VpZ2h0OiBib2xkO1xyXG59XHJcblxyXG4udHVybi1pbmZvIHtcclxuICBmb250LXNpemU6IDEuMnJlbTtcclxuICBmb250LXdlaWdodDogYm9sZDtcclxufVxyXG5cclxuLmZvb3Rlci1jb250cm9scyB7XHJcbiAgZGlzcGxheTogZmxleDtcclxuICBhbGlnbi1pdGVtczogY2VudGVyO1xyXG4gIGdhcDogMC41cmVtO1xyXG59XHJcblxyXG4uc2F2ZS1zbG90LWxhYmVsIHtcclxuICBkaXNwbGF5OiBmbGV4O1xyXG4gIGFsaWduLWl0ZW1zOiBjZW50ZXI7XHJcbiAgZ2FwOiAwLjM1cmVtO1xyXG4gIGNvbG9yOiB3aGl0ZTtcclxuICB3aGl0ZS1zcGFjZTogbm93cmFwO1xyXG59XHJcblxyXG4uc2F2ZS1zbG90LWxhYmVsIHNlbGVjdCB7XHJcbiAgbWF4LXdpZHRoOiAxMjBweDtcclxufVxyXG5cclxuLmZvb3Rlci1jb250cm9scyBidXR0b24ge1xyXG4gIHBhZGRpbmc6IDAuNXJlbSAxcmVtO1xyXG4gIGJvcmRlci1yYWRpdXM6IDRweDtcclxuICBiYWNrZ3JvdW5kLWNvbG9yOiAjMzQ5OGRiO1xyXG4gIGNvbG9yOiB3aGl0ZTtcclxuICBib3JkZXI6IG5vbmU7XHJcbiAgY3Vyc29yOiBwb2ludGVyO1xyXG4gIHRyYW5zaXRpb246IGJhY2tncm91bmQtY29sb3IgMC4zcztcclxufVxyXG5cclxuLmZvb3Rlci1jb250cm9scyBidXR0b246aG92ZXIge1xyXG4gIGJhY2tncm91bmQtY29sb3I6ICMyOTgwYjk7XHJcbn1cclxuXHJcbi5mb290ZXItY29udHJvbHMgYnV0dG9uOmRpc2FibGVkIHtcclxuICBjdXJzb3I6IG5vdC1hbGxvd2VkO1xyXG4gIG9wYWNpdHk6IDAuNjtcclxufVxyXG5cclxuLmRpYWxvZy1iYWNrZHJvcCB7XHJcbiAgcG9zaXRpb246IGZpeGVkO1xyXG4gIGluc2V0OiAwO1xyXG4gIGJhY2tncm91bmQ6IHJnYmEoMCwgMCwgMCwgMC41KTtcclxuICBkaXNwbGF5OiBmbGV4O1xyXG4gIGFsaWduLWl0ZW1zOiBjZW50ZXI7XHJcbiAganVzdGlmeS1jb250ZW50OiBjZW50ZXI7XHJcbiAgei1pbmRleDogMTAwMDtcclxufVxyXG5cclxuLmRpYWxvZyB7XHJcbiAgYmFja2dyb3VuZDogIzJjM2U1MDtcclxuICBjb2xvcjogd2hpdGU7XHJcbiAgcGFkZGluZzogMS4yNXJlbTtcclxuICBib3JkZXItcmFkaXVzOiA2cHg7XHJcbiAgbWluLXdpZHRoOiAzMDBweDtcclxuICBkaXNwbGF5OiBmbGV4O1xyXG4gIGZsZXgtZGlyZWN0aW9uOiBjb2x1bW47XHJcbiAgZ2FwOiAxcmVtO1xyXG5cclxuICBsYWJlbCB7XHJcbiAgICBkaXNwbGF5OiBmbGV4O1xyXG4gICAgZmxleC1kaXJlY3Rpb246IGNvbHVtbjtcclxuICAgIGdhcDogMC41cmVtO1xyXG4gIH1cclxuXHJcbiAgcCB7XHJcbiAgICBtYXJnaW46IDA7XHJcbiAgfVxyXG59XHJcblxyXG4uZGlhbG9nLWJ1dHRvbnMge1xyXG4gIGRpc3BsYXk6IGZsZXg7XHJcbiAganVzdGlmeS1jb250ZW50OiBmbGV4LWVuZDtcclxuICBnYXA6IDAuNXJlbTtcclxuXHJcbiAgYnV0dG9uIHtcclxuICAgIHBhZGRpbmc6IDAuNXJlbSAxcmVtO1xyXG4gICAgYm9yZGVyLXJhZGl1czogNHB4O1xyXG4gICAgYmFja2dyb3VuZC1jb2xvcjogIzM0OThkYjtcclxuICAgIGNvbG9yOiB3aGl0ZTtcclxuICAgIGJvcmRlcjogbm9uZTtcclxuICAgIGN1cnNvcjogcG9pbnRlcjtcclxuICB9XHJcblxyXG4gIGJ1dHRvbjpkaXNhYmxlZCB7XHJcbiAgICBjdXJzb3I6IG5vdC1hbGxvd2VkO1xyXG4gICAgb3BhY2l0eTogMC42O1xyXG4gIH1cclxufSJdfQ== */\n/*# sourceMappingURL=data:application/json;charset=utf-8;base64,eyJ2ZXJzaW9uIjozLCJzb3VyY2VzIjpbIndlYnBhY2s6Ly8uL3NyYy9hcHAvZ2FtZS1wYWdlL2dhbWUtaGVhZGVyLWZvb3Rlci9nYW1lLWhlYWRlci1mb290ZXIuY29tcG9uZW50LnNjc3MiXSwibmFtZXMiOltdLCJtYXBwaW5ncyI6IkFBQUEsa0NBQUE7QUFFQTtFQUNFLHlCQUFBO0VBQ0EsWUFBQTtFQUNBLGFBQUE7RUFDQSxhQUFBO0VBQ0EsNkJBQUE7RUFDQSxtQkFBQTtBQUFGOztBQUdBO0VBQ0Usb0JBQUE7RUFDQSxrQkFBQTtFQUNBLGlDQUFBO0FBQUY7O0FBR0E7RUFDRSx5QkFBQTtFQUNBLFlBQUE7RUFDQSxpQkFBQTtBQUFGOztBQUdBO0VBQ0UseUJBQUE7RUFDQSxZQUFBO0VBQ0Esb0JBQUE7QUFBRjs7QUFHQTtFQUNFLG9DQUFBO0VBQ0EsWUFBQTtFQUNBLGlCQUFBO0VBQ0Esb0JBQUE7RUFDQSxrQkFBQTtBQUFGOztBQUdBO0VBQ0UseUJBQUE7RUFDQSxZQUFBO0VBQ0EsYUFBQTtFQUNBLGFBQUE7RUFDQSw4QkFBQTtFQUNBLG1CQUFBO0VBQ0EsZUFBQTtFQUNBLFNBQUE7RUFDQSxXQUFBO0VBQ0EsWUFBQTtBQUFGOztBQUdBO0VBQ0UsYUFBQTtFQUNBLFNBQUE7QUFBRjs7QUFHQTtFQUNFLG9CQUFBO0VBQ0Esa0JBQUE7RUFDQSx5QkFBQTtFQUNBLGVBQUE7RUFDQSxpQ0FBQTtBQUFGOztBQUdBO0VBQ0UseUJBQUE7RUFDQSxpQkFBQTtBQUFGOztBQUdBO0VBQ0UsaUJBQUE7RUFDQSxpQkFBQTtBQUFGOztBQUdBO0VBQ0UsYUFBQTtFQUNBLG1CQUFBO0VBQ0EsV0FBQTtBQUFGOztBQUdBO0VBQ0UsYUFBQTtFQUNBLG1CQUFBO0VBQ0EsWUFBQTtFQUNBLFlBQUE7RUFDQSxtQkFBQTtBQUFGOztBQUdBO0VBQ0UsZ0JBQUE7QUFBRjs7QUFHQTtFQUNFLG9CQUFBO0VBQ0Esa0JBQUE7RUFDQSx5QkFBQTtFQUNBLFlBQUE7RUFDQSxZQUFBO0VBQ0EsZUFBQTtFQUNBLGlDQUFBO0FBQUY7O0FBR0E7RUFDRSx5QkFBQTtBQUFGOztBQUdBO0VBQ0UsbUJBQUE7RUFDQSxZQUFBO0FBQUY7O0FBR0E7RUFDRSxlQUFBO0VBQ0EsUUFBQTtFQUNBLDhCQUFBO0VBQ0EsYUFBQTtFQUNBLG1CQUFBO0VBQ0EsdUJBQUE7RUFDQSxhQUFBO0FBQUY7O0FBR0E7RUFDRSxtQkFBQTtFQUNBLFlBQUE7RUFDQSxnQkFBQTtFQUNBLGtCQUFBO0VBQ0EsZ0JBQUE7RUFDQSxhQUFBO0VBQ0Esc0JBQUE7RUFDQSxTQUFBO0FBQUY7QUFFRTtFQUNFLGFBQUE7RUFDQSxzQkFBQTtFQUNBLFdBQUE7QUFBSjtBQUdFO0VBQ0UsU0FBQTtBQURKOztBQUtBO0VBQ0UsYUFBQTtFQUNBLHlCQUFBO0VBQ0EsV0FBQTtBQUZGO0FBSUU7RUFDRSxvQkFBQTtFQUNBLGtCQUFBO0VBQ0EseUJBQUE7RUFDQSxZQUFBO0VBQ0EsWUFBQTtFQUNBLGVBQUE7QUFGSjtBQUtFO0VBQ0UsbUJBQUE7RUFDQSxZQUFBO0FBSEo7QUFDQSxncUxBQWdxTCIsInNvdXJjZXNDb250ZW50IjpbIi8qIEdhbWUgSGVhZGVyIGFuZCBGb290ZXIgU3R5bGVzICovXHJcblxyXG4uZ2FtZS1oZWFkZXIge1xyXG4gIGJhY2tncm91bmQtY29sb3I6ICMyYzNlNTA7XHJcbiAgY29sb3I6IHdoaXRlO1xyXG4gIHBhZGRpbmc6IDFyZW07XHJcbiAgZGlzcGxheTogZmxleDtcclxuICBqdXN0aWZ5LWNvbnRlbnQ6IHNwYWNlLWFyb3VuZDtcclxuICBhbGlnbi1pdGVtczogY2VudGVyO1xyXG59XHJcblxyXG4ucGxheWVyLWxpZmUge1xyXG4gIHBhZGRpbmc6IDAuNXJlbSAxcmVtO1xyXG4gIGJvcmRlci1yYWRpdXM6IDRweDtcclxuICB0cmFuc2l0aW9uOiBiYWNrZ3JvdW5kLWNvbG9yIDAuM3M7XHJcbn1cclxuXHJcbi5jdXJyZW50LXBsYXllciB7XHJcbiAgYmFja2dyb3VuZC1jb2xvcjogI2U3NGMzYztcclxuICBjb2xvcjogd2hpdGU7XHJcbiAgZm9udC13ZWlnaHQ6IGJvbGQ7XHJcbn1cclxuXHJcbi5waGFzZS1idXR0b24ge1xyXG4gIGJhY2tncm91bmQtY29sb3I6ICMzNDk4ZGI7XHJcbiAgY29sb3I6IHdoaXRlO1xyXG4gIHBhZGRpbmc6IDAuNXJlbSAxcmVtO1xyXG59XHJcblxyXG4uY3VycmVudC1waGFzZSB7XHJcbiAgYmFja2dyb3VuZC1jb2xvcjogI2RiNmMzNCAhaW1wb3J0YW50O1xyXG4gIGNvbG9yOiB3aGl0ZTtcclxuICBmb250LXdlaWdodDogYm9sZDtcclxuICBwYWRkaW5nOiAwLjVyZW0gMXJlbTtcclxuICBib3JkZXItcmFkaXVzOiA0cHg7XHJcbn1cclxuXHJcbi5nYW1lLWZvb3RlciB7XHJcbiAgYmFja2dyb3VuZC1jb2xvcjogIzJjM2U1MDtcclxuICBjb2xvcjogd2hpdGU7XHJcbiAgcGFkZGluZzogMXJlbTtcclxuICBkaXNwbGF5OiBmbGV4O1xyXG4gIGp1c3RpZnktY29udGVudDogc3BhY2UtYmV0d2VlbjtcclxuICBhbGlnbi1pdGVtczogY2VudGVyO1xyXG4gIHBvc2l0aW9uOiBmaXhlZDtcclxuICBib3R0b206IDA7XHJcbiAgd2lkdGg6IDEwMCU7XHJcbiAgaGVpZ2h0OiA2MHB4O1xyXG59XHJcblxyXG4ucGhhc2UtaW5mbyB7XHJcbiAgZGlzcGxheTogZmxleDtcclxuICBnYXA6IDFyZW07XHJcbn1cclxuXHJcbi5waGFzZSB7XHJcbiAgcGFkZGluZzogMC41cmVtIDFyZW07XHJcbiAgYm9yZGVyLXJhZGl1czogNHB4O1xyXG4gIGJhY2tncm91bmQtY29sb3I6ICMzNDQ5NWU7XHJcbiAgY3Vyc29yOiBwb2ludGVyO1xyXG4gIHRyYW5zaXRpb246IGJhY2tncm91bmQtY29sb3IgMC4zcztcclxufVxyXG5cclxuLmN1cnJlbnQtcGhhc2Uge1xyXG4gIGJhY2tncm91bmQtY29sb3I6ICMzNDk4ZGI7XHJcbiAgZm9udC13ZWlnaHQ6IGJvbGQ7XHJcbn1cclxuXHJcbi50dXJuLWluZm8ge1xyXG4gIGZvbnQtc2l6ZTogMS4ycmVtO1xyXG4gIGZvbnQtd2VpZ2h0OiBib2xkO1xyXG59XHJcblxyXG4uZm9vdGVyLWNvbnRyb2xzIHtcclxuICBkaXNwbGF5OiBmbGV4O1xyXG4gIGFsaWduLWl0ZW1zOiBjZW50ZXI7XHJcbiAgZ2FwOiAwLjVyZW07XHJcbn1cclxuXHJcbi5zYXZlLXNsb3QtbGFiZWwge1xyXG4gIGRpc3BsYXk6IGZsZXg7XHJcbiAgYWxpZ24taXRlbXM6IGNlbnRlcjtcclxuICBnYXA6IDAuMzVyZW07XHJcbiAgY29sb3I6IHdoaXRlO1xyXG4gIHdoaXRlLXNwYWNlOiBub3dyYXA7XHJcbn1cclxuXHJcbi5zYXZlLXNsb3QtbGFiZWwgc2VsZWN0IHtcclxuICBtYXgtd2lkdGg6IDEyMHB4O1xyXG59XHJcblxyXG4uZm9vdGVyLWNvbnRyb2xzIGJ1dHRvbiB7XHJcbiAgcGFkZGluZzogMC41cmVtIDFyZW07XHJcbiAgYm9yZGVyLXJhZGl1czogNHB4O1xyXG4gIGJhY2tncm91bmQtY29sb3I6ICMzNDk4ZGI7XHJcbiAgY29sb3I6IHdoaXRlO1xyXG4gIGJvcmRlcjogbm9uZTtcclxuICBjdXJzb3I6IHBvaW50ZXI7XHJcbiAgdHJhbnNpdGlvbjogYmFja2dyb3VuZC1jb2xvciAwLjNzO1xyXG59XHJcblxyXG4uZm9vdGVyLWNvbnRyb2xzIGJ1dHRvbjpob3ZlciB7XHJcbiAgYmFja2dyb3VuZC1jb2xvcjogIzI5ODBiOTtcclxufVxyXG5cclxuLmZvb3Rlci1jb250cm9scyBidXR0b246ZGlzYWJsZWQge1xyXG4gIGN1cnNvcjogbm90LWFsbG93ZWQ7XHJcbiAgb3BhY2l0eTogMC42O1xyXG59XHJcblxyXG4uZGlhbG9nLWJhY2tkcm9wIHtcclxuICBwb3NpdGlvbjogZml4ZWQ7XHJcbiAgaW5zZXQ6IDA7XHJcbiAgYmFja2dyb3VuZDogcmdiYSgwLCAwLCAwLCAwLjUpO1xyXG4gIGRpc3BsYXk6IGZsZXg7XHJcbiAgYWxpZ24taXRlbXM6IGNlbnRlcjtcclxuICBqdXN0aWZ5LWNvbnRlbnQ6IGNlbnRlcjtcclxuICB6LWluZGV4OiAxMDAwO1xyXG59XHJcblxyXG4uZGlhbG9nIHtcclxuICBiYWNrZ3JvdW5kOiAjMmMzZTUwO1xyXG4gIGNvbG9yOiB3aGl0ZTtcclxuICBwYWRkaW5nOiAxLjI1cmVtO1xyXG4gIGJvcmRlci1yYWRpdXM6IDZweDtcclxuICBtaW4td2lkdGg6IDMwMHB4O1xyXG4gIGRpc3BsYXk6IGZsZXg7XHJcbiAgZmxleC1kaXJlY3Rpb246IGNvbHVtbjtcclxuICBnYXA6IDFyZW07XHJcblxyXG4gIGxhYmVsIHtcclxuICAgIGRpc3BsYXk6IGZsZXg7XHJcbiAgICBmbGV4LWRpcmVjdGlvbjogY29sdW1uO1xyXG4gICAgZ2FwOiAwLjVyZW07XHJcbiAgfVxyXG5cclxuICBwIHtcclxuICAgIG1hcmdpbjogMDtcclxuICB9XHJcbn1cclxuXHJcbi5kaWFsb2ctYnV0dG9ucyB7XHJcbiAgZGlzcGxheTogZmxleDtcclxuICBqdXN0aWZ5LWNvbnRlbnQ6IGZsZXgtZW5kO1xyXG4gIGdhcDogMC41cmVtO1xyXG5cclxuICBidXR0b24ge1xyXG4gICAgcGFkZGluZzogMC41cmVtIDFyZW07XHJcbiAgICBib3JkZXItcmFkaXVzOiA0cHg7XHJcbiAgICBiYWNrZ3JvdW5kLWNvbG9yOiAjMzQ5OGRiO1xyXG4gICAgY29sb3I6IHdoaXRlO1xyXG4gICAgYm9yZGVyOiBub25lO1xyXG4gICAgY3Vyc29yOiBwb2ludGVyO1xyXG4gIH1cclxuXHJcbiAgYnV0dG9uOmRpc2FibGVkIHtcclxuICAgIGN1cnNvcjogbm90LWFsbG93ZWQ7XHJcbiAgICBvcGFjaXR5OiAwLjY7XHJcbiAgfVxyXG59Il0sInNvdXJjZVJvb3QiOiIifQ== */"]
  });
}

/***/ },

/***/ 1778
/*!***************************************************************************!*\
  !*** ./src/app/game-page/game-header-footer/game-header-footer.module.ts ***!
  \***************************************************************************/
(__unused_webpack_module, __webpack_exports__, __webpack_require__) {

__webpack_require__.r(__webpack_exports__);
/* harmony export */ __webpack_require__.d(__webpack_exports__, {
/* harmony export */   GameHeaderFooterModule: () => (/* binding */ GameHeaderFooterModule)
/* harmony export */ });
/* harmony import */ var _angular_common__WEBPACK_IMPORTED_MODULE_0__ = __webpack_require__(/*! @angular/common */ 9748);
/* harmony import */ var _angular_forms__WEBPACK_IMPORTED_MODULE_1__ = __webpack_require__(/*! @angular/forms */ 4456);
/* harmony import */ var _game_header_footer_component__WEBPACK_IMPORTED_MODULE_2__ = __webpack_require__(/*! ./game-header-footer.component */ 928);
/* harmony import */ var _angular_core__WEBPACK_IMPORTED_MODULE_3__ = __webpack_require__(/*! @angular/core */ 6124);
/* harmony import */ var _angular_core__WEBPACK_IMPORTED_MODULE_4__ = __webpack_require__(/*! @angular/core */ 4363);




class GameHeaderFooterModule {
  static ɵfac = function GameHeaderFooterModule_Factory(__ngFactoryType__) {
    return new (__ngFactoryType__ || GameHeaderFooterModule)();
  };
  static ɵmod = /*@__PURE__*/_angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵdefineNgModule"]({
    type: GameHeaderFooterModule
  });
  static ɵinj = /*@__PURE__*/_angular_core__WEBPACK_IMPORTED_MODULE_4__["ɵɵdefineInjector"]({
    imports: [_angular_common__WEBPACK_IMPORTED_MODULE_0__.CommonModule, _angular_forms__WEBPACK_IMPORTED_MODULE_1__.FormsModule]
  });
}
(function () {
  (typeof ngJitMode === "undefined" || ngJitMode) && _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵsetNgModuleScope"](GameHeaderFooterModule, {
    declarations: [_game_header_footer_component__WEBPACK_IMPORTED_MODULE_2__.GameHeaderFooterComponent],
    imports: [_angular_common__WEBPACK_IMPORTED_MODULE_0__.CommonModule, _angular_forms__WEBPACK_IMPORTED_MODULE_1__.FormsModule],
    exports: [_game_header_footer_component__WEBPACK_IMPORTED_MODULE_2__.GameHeaderFooterComponent]
  });
})();

/***/ },

/***/ 6227
/*!**************************************************!*\
  !*** ./src/app/game-page/game-page.component.ts ***!
  \**************************************************/
(__unused_webpack_module, __webpack_exports__, __webpack_require__) {

__webpack_require__.r(__webpack_exports__);
/* harmony export */ __webpack_require__.d(__webpack_exports__, {
/* harmony export */   GamePageComponent: () => (/* binding */ GamePageComponent)
/* harmony export */ });
/* harmony import */ var _angular_common_http__WEBPACK_IMPORTED_MODULE_0__ = __webpack_require__(/*! @angular/common/http */ 698);
/* harmony import */ var _entities_Card__WEBPACK_IMPORTED_MODULE_1__ = __webpack_require__(/*! ../../entities/Card */ 2116);
/* harmony import */ var _entities_Counter__WEBPACK_IMPORTED_MODULE_2__ = __webpack_require__(/*! ../../entities/Counter */ 4548);
/* harmony import */ var _entities_CounterType__WEBPACK_IMPORTED_MODULE_3__ = __webpack_require__(/*! ../../entities/CounterType */ 4956);
/* harmony import */ var _entities_Phase__WEBPACK_IMPORTED_MODULE_4__ = __webpack_require__(/*! ../../entities/Phase */ 9519);
/* harmony import */ var _services_DeckShuffler__WEBPACK_IMPORTED_MODULE_5__ = __webpack_require__(/*! ../../services/DeckShuffler */ 6059);
/* harmony import */ var _services_GameStateApiService__WEBPACK_IMPORTED_MODULE_6__ = __webpack_require__(/*! ../../services/GameStateApiService */ 5851);
/* harmony import */ var _entities_GameSession__WEBPACK_IMPORTED_MODULE_7__ = __webpack_require__(/*! ../../entities/GameSession */ 1842);
/* harmony import */ var _angular_core__WEBPACK_IMPORTED_MODULE_8__ = __webpack_require__(/*! @angular/core */ 6124);
/* harmony import */ var _angular_core__WEBPACK_IMPORTED_MODULE_9__ = __webpack_require__(/*! @angular/core */ 4363);
/* harmony import */ var _shared_service__WEBPACK_IMPORTED_MODULE_10__ = __webpack_require__(/*! ../shared.service */ 4284);
/* harmony import */ var _angular_common__WEBPACK_IMPORTED_MODULE_11__ = __webpack_require__(/*! @angular/common */ 9748);
/* harmony import */ var _angular_forms__WEBPACK_IMPORTED_MODULE_12__ = __webpack_require__(/*! @angular/forms */ 4456);
/* harmony import */ var primeng_inputnumber__WEBPACK_IMPORTED_MODULE_13__ = __webpack_require__(/*! primeng/inputnumber */ 1759);
/* harmony import */ var _game_header_footer_game_header_footer_component__WEBPACK_IMPORTED_MODULE_14__ = __webpack_require__(/*! ./game-header-footer/game-header-footer.component */ 928);
/* harmony import */ var _shared_card_area_card_area_component__WEBPACK_IMPORTED_MODULE_15__ = __webpack_require__(/*! ../shared/card-area/card-area.component */ 7952);
/* harmony import */ var _shared_card_detail_viewer_card_detail_viewer_component__WEBPACK_IMPORTED_MODULE_16__ = __webpack_require__(/*! ../shared/card-detail-viewer/card-detail-viewer.component */ 196);

















const _forTrack0 = ($index, $item) => $item.playerId;
function GamePageComponent_Conditional_2_Template(rf, ctx) {
  if (rf & 1) {
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementStart"](0, "p", 2);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtext"](1);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementEnd"]();
  }
  if (rf & 2) {
    const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtextInterpolate"](ctx_r0.gameStateError);
  }
}
function GamePageComponent_Conditional_3_Template(rf, ctx) {
  if (rf & 1) {
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementStart"](0, "p", 3);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtext"](1);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementEnd"]();
  }
  if (rf & 2) {
    const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtextInterpolate"](ctx_r0.gameStateStatus);
  }
}
function GamePageComponent_div_6_span_7_Template(rf, ctx) {
  if (rf & 1) {
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementStart"](0, "span", 38);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtext"](1);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementEnd"]();
  }
  if (rf & 2) {
    const player_r3 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"]().$implicit;
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtextInterpolate"](player_r3.name);
  }
}
function GamePageComponent_div_6_input_8_Template(rf, ctx) {
  if (rf & 1) {
    const _r4 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵgetCurrentView"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementStart"](0, "input", 39);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtwoWayListener"]("ngModelChange", function GamePageComponent_div_6_input_8_Template_input_ngModelChange_0_listener($event) {
      _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵrestoreView"](_r4);
      const player_r3 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"]().$implicit;
      _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtwoWayBindingSet"](player_r3.name, $event) || (player_r3.name = $event);
      return _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵresetView"]($event);
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementEnd"]();
  }
  if (rf & 2) {
    const player_r3 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"]().$implicit;
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtwoWayProperty"]("ngModel", player_r3.name);
  }
}
function GamePageComponent_div_6_Conditional_10_Template(rf, ctx) {
  if (rf & 1) {
    const _r5 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵgetCurrentView"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementStart"](0, "button", 40);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵlistener"]("click", function GamePageComponent_div_6_Conditional_10_Template_button_click_0_listener() {
      _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵrestoreView"](_r5);
      const player_r3 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"]().$implicit;
      const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"]();
      return _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵresetView"](ctx_r0.selectCommander(player_r3));
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtext"](1);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementEnd"]();
  }
  if (rf & 2) {
    const commander_r6 = ctx;
    const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵproperty"]("title", ctx_r0.getCommanderTooltip(commander_r6));
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵattribute"]("aria-label", "View " + commander_r6.getName() + " in card details");
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtextInterpolate1"](" ", commander_r6.getName(), " ");
  }
}
function GamePageComponent_div_6_Conditional_23_Template(rf, ctx) {
  if (rf & 1) {
    const _r7 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵgetCurrentView"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementStart"](0, "div", 37)(1, "button", 41);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵlistener"]("click", function GamePageComponent_div_6_Conditional_23_Template_button_click_1_listener() {
      _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵrestoreView"](_r7);
      const player_r3 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"]().$implicit;
      const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"]();
      return _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵresetView"](ctx_r0.openInteraction(player_r3, "draw"));
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtext"](2, "Draw cards");
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementStart"](3, "button", 41);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵlistener"]("click", function GamePageComponent_div_6_Conditional_23_Template_button_click_3_listener() {
      _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵrestoreView"](_r7);
      const player_r3 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"]().$implicit;
      const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"]();
      return _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵresetView"](ctx_r0.openInteraction(player_r3, "poison"));
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtext"](4, "Set poison counters");
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementStart"](5, "button", 41);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵlistener"]("click", function GamePageComponent_div_6_Conditional_23_Template_button_click_5_listener() {
      _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵrestoreView"](_r7);
      const player_r3 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"]().$implicit;
      const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"]();
      return _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵresetView"](ctx_r0.openInteraction(player_r3, "commander-damage"));
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtext"](6, "Set commander damage");
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementStart"](7, "button", 41);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵlistener"]("click", function GamePageComponent_div_6_Conditional_23_Template_button_click_7_listener() {
      _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵrestoreView"](_r7);
      const player_r3 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"]().$implicit;
      const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"]();
      return _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵresetView"](ctx_r0.openInteraction(player_r3, "life"));
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtext"](8, "Set life");
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementStart"](9, "button", 41);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵlistener"]("click", function GamePageComponent_div_6_Conditional_23_Template_button_click_9_listener() {
      _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵrestoreView"](_r7);
      const player_r3 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"]().$implicit;
      const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"]();
      return _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵresetView"](ctx_r0.openInteraction(player_r3, "hand"));
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtext"](10, "Edit hand");
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementStart"](11, "button", 41);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵlistener"]("click", function GamePageComponent_div_6_Conditional_23_Template_button_click_11_listener() {
      _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵrestoreView"](_r7);
      const player_r3 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"]().$implicit;
      const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"]();
      return _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵresetView"](ctx_r0.openInteraction(player_r3, "scry"));
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtext"](12, "Scry");
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementStart"](13, "button", 41);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵlistener"]("click", function GamePageComponent_div_6_Conditional_23_Template_button_click_13_listener() {
      _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵrestoreView"](_r7);
      const player_r3 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"]().$implicit;
      const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"]();
      return _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵresetView"](ctx_r0.openInteraction(player_r3, "surveil"));
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtext"](14, "Surveil");
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementStart"](15, "button", 41);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵlistener"]("click", function GamePageComponent_div_6_Conditional_23_Template_button_click_15_listener() {
      _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵrestoreView"](_r7);
      const player_r3 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"]().$implicit;
      const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"]();
      return _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵresetView"](ctx_r0.shuffleDeck(player_r3));
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtext"](16, "Shuffle Deck");
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementEnd"]()();
  }
  if (rf & 2) {
    const player_r3 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"]().$implicit;
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵattribute"]("aria-label", player_r3.name + " interactions");
  }
}
function GamePageComponent_div_6_Template(rf, ctx) {
  if (rf & 1) {
    const _r2 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵgetCurrentView"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementStart"](0, "div", 17)(1, "div", 18)(2, "div", 19)(3, "button", 20);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵlistener"]("click", function GamePageComponent_div_6_Template_button_click_3_listener() {
      const player_r3 = _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵrestoreView"](_r2).$implicit;
      const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"]();
      return _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵresetView"](ctx_r0.toggleExpanded(player_r3));
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelement"](4, "i", 21);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementStart"](5, "button", 22);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵlistener"]("click", function GamePageComponent_div_6_Template_button_click_5_listener() {
      const player_r3 = _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵrestoreView"](_r2).$implicit;
      const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"]();
      return _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵresetView"](ctx_r0.togglePlayerEdit(player_r3));
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelement"](6, "i", 21);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtemplate"](7, GamePageComponent_div_6_span_7_Template, 2, 1, "span", 23)(8, GamePageComponent_div_6_input_8_Template, 1, 1, "input", 24);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementStart"](9, "p-inputnumber", 25);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtwoWayListener"]("ngModelChange", function GamePageComponent_div_6_Template_p_inputnumber_ngModelChange_9_listener($event) {
      const player_r3 = _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵrestoreView"](_r2).$implicit;
      _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtwoWayBindingSet"](player_r3.lifePoints, $event) || (player_r3.lifePoints = $event);
      return _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵresetView"]($event);
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵconditionalCreate"](10, GamePageComponent_div_6_Conditional_10_Template, 2, 3, "button", 26);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementStart"](11, "span", 27)(12, "span", 28);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtext"](13);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementEnd"]()()();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementStart"](14, "div", 29)(15, "app-card-area", 30);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵlistener"]("cardSelected", function GamePageComponent_div_6_Template_app_card_area_cardSelected_15_listener($event) {
      const player_r3 = _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵrestoreView"](_r2).$implicit;
      const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"]();
      return _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵresetView"](ctx_r0.selectCard($event, player_r3.name));
    })("cardDragStarted", function GamePageComponent_div_6_Template_app_card_area_cardDragStarted_15_listener($event) {
      _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵrestoreView"](_r2);
      const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"]();
      return _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵresetView"](ctx_r0.startCardDrag($event));
    })("cardDragEnded", function GamePageComponent_div_6_Template_app_card_area_cardDragEnded_15_listener() {
      _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵrestoreView"](_r2);
      const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"]();
      return _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵresetView"](ctx_r0.endCardDrag());
    })("cardDropped", function GamePageComponent_div_6_Template_app_card_area_cardDropped_15_listener($event) {
      _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵrestoreView"](_r2);
      const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"]();
      return _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵresetView"](ctx_r0.dropCardOnArea($event));
    })("cardPlayed", function GamePageComponent_div_6_Template_app_card_area_cardPlayed_15_listener($event) {
      _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵrestoreView"](_r2);
      const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"]();
      return _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵresetView"](ctx_r0.onCardPlayed($event));
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementStart"](16, "app-card-area", 31);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵlistener"]("cardSelected", function GamePageComponent_div_6_Template_app_card_area_cardSelected_16_listener($event) {
      const player_r3 = _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵrestoreView"](_r2).$implicit;
      const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"]();
      return _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵresetView"](ctx_r0.selectCard($event, player_r3.name));
    })("cardDragStarted", function GamePageComponent_div_6_Template_app_card_area_cardDragStarted_16_listener($event) {
      _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵrestoreView"](_r2);
      const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"]();
      return _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵresetView"](ctx_r0.startCardDrag($event));
    })("cardDragEnded", function GamePageComponent_div_6_Template_app_card_area_cardDragEnded_16_listener() {
      _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵrestoreView"](_r2);
      const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"]();
      return _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵresetView"](ctx_r0.endCardDrag());
    })("cardDropped", function GamePageComponent_div_6_Template_app_card_area_cardDropped_16_listener($event) {
      _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵrestoreView"](_r2);
      const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"]();
      return _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵresetView"](ctx_r0.dropCardOnArea($event));
    })("cardPlayed", function GamePageComponent_div_6_Template_app_card_area_cardPlayed_16_listener($event) {
      _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵrestoreView"](_r2);
      const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"]();
      return _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵresetView"](ctx_r0.onCardPlayed($event));
    })("tokenCreateRequested", function GamePageComponent_div_6_Template_app_card_area_tokenCreateRequested_16_listener($event) {
      _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵrestoreView"](_r2);
      const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"]();
      return _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵresetView"](ctx_r0.onCreateToken($event));
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementStart"](17, "app-card-area", 32);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵlistener"]("cardSelected", function GamePageComponent_div_6_Template_app_card_area_cardSelected_17_listener($event) {
      const player_r3 = _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵrestoreView"](_r2).$implicit;
      const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"]();
      return _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵresetView"](ctx_r0.selectCard($event, player_r3.name));
    })("cardDragStarted", function GamePageComponent_div_6_Template_app_card_area_cardDragStarted_17_listener($event) {
      _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵrestoreView"](_r2);
      const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"]();
      return _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵresetView"](ctx_r0.startCardDrag($event));
    })("cardDragEnded", function GamePageComponent_div_6_Template_app_card_area_cardDragEnded_17_listener() {
      _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵrestoreView"](_r2);
      const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"]();
      return _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵresetView"](ctx_r0.endCardDrag());
    })("cardDropped", function GamePageComponent_div_6_Template_app_card_area_cardDropped_17_listener($event) {
      _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵrestoreView"](_r2);
      const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"]();
      return _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵresetView"](ctx_r0.dropCardOnArea($event));
    })("cardPlayed", function GamePageComponent_div_6_Template_app_card_area_cardPlayed_17_listener($event) {
      _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵrestoreView"](_r2);
      const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"]();
      return _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵresetView"](ctx_r0.onCardPlayed($event));
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementStart"](18, "app-card-area", 33);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵlistener"]("cardSelected", function GamePageComponent_div_6_Template_app_card_area_cardSelected_18_listener($event) {
      const player_r3 = _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵrestoreView"](_r2).$implicit;
      const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"]();
      return _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵresetView"](ctx_r0.selectCard($event, player_r3.name));
    })("cardDragStarted", function GamePageComponent_div_6_Template_app_card_area_cardDragStarted_18_listener($event) {
      _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵrestoreView"](_r2);
      const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"]();
      return _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵresetView"](ctx_r0.startCardDrag($event));
    })("cardDragEnded", function GamePageComponent_div_6_Template_app_card_area_cardDragEnded_18_listener() {
      _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵrestoreView"](_r2);
      const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"]();
      return _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵresetView"](ctx_r0.endCardDrag());
    })("cardDropped", function GamePageComponent_div_6_Template_app_card_area_cardDropped_18_listener($event) {
      _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵrestoreView"](_r2);
      const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"]();
      return _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵresetView"](ctx_r0.dropCardOnArea($event));
    })("cardPlayed", function GamePageComponent_div_6_Template_app_card_area_cardPlayed_18_listener($event) {
      _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵrestoreView"](_r2);
      const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"]();
      return _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵresetView"](ctx_r0.onCardPlayed($event));
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementStart"](19, "app-card-area", 34);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵlistener"]("cardSelected", function GamePageComponent_div_6_Template_app_card_area_cardSelected_19_listener($event) {
      const player_r3 = _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵrestoreView"](_r2).$implicit;
      const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"]();
      return _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵresetView"](ctx_r0.selectCard($event, player_r3.name));
    })("cardDragStarted", function GamePageComponent_div_6_Template_app_card_area_cardDragStarted_19_listener($event) {
      _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵrestoreView"](_r2);
      const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"]();
      return _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵresetView"](ctx_r0.startCardDrag($event));
    })("cardDragEnded", function GamePageComponent_div_6_Template_app_card_area_cardDragEnded_19_listener() {
      _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵrestoreView"](_r2);
      const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"]();
      return _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵresetView"](ctx_r0.endCardDrag());
    })("cardDropped", function GamePageComponent_div_6_Template_app_card_area_cardDropped_19_listener($event) {
      _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵrestoreView"](_r2);
      const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"]();
      return _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵresetView"](ctx_r0.dropCardOnArea($event));
    })("cardPlayed", function GamePageComponent_div_6_Template_app_card_area_cardPlayed_19_listener($event) {
      _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵrestoreView"](_r2);
      const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"]();
      return _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵresetView"](ctx_r0.onCardPlayed($event));
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementEnd"]()();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementStart"](20, "div", 35)(21, "button", 36);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵlistener"]("click", function GamePageComponent_div_6_Template_button_click_21_listener() {
      const player_r3 = _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵrestoreView"](_r2).$implicit;
      const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"]();
      return _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵresetView"](ctx_r0.toggleInteractionMenu(player_r3));
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtext"](22, " Interaction Menu ");
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵconditionalCreate"](23, GamePageComponent_div_6_Conditional_23_Template, 17, 1, "div", 37);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementEnd"]()();
  }
  if (rf & 2) {
    let tmp_18_0;
    const player_r3 = ctx.$implicit;
    const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵclassProp"]("hidden-area", ctx_r0.expandedPlayerId !== null && ctx_r0.expandedPlayerId !== player_r3.playerId)("current-player", player_r3.playerId === ctx_r0.currentPlayer);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵadvance"](3);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵattribute"]("title", ctx_r0.expandedPlayerId === player_r3.playerId ? "Reduce view (4 players)" : "Expanded view")("aria-label", ctx_r0.expandedPlayerId === player_r3.playerId ? "Reduce view" : "Expanded view");
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵclassProp"]("pi-search-minus", ctx_r0.expandedPlayerId === player_r3.playerId)("pi-search-plus", ctx_r0.expandedPlayerId !== player_r3.playerId);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵattribute"]("aria-label", player_r3.editmode ? "Save player name" : "Edit player name");
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵclassProp"]("pi-check", player_r3.editmode)("pi-pencil", !player_r3.editmode);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵproperty"]("ngIf", !player_r3.editmode);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵproperty"]("ngIf", player_r3.editmode);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtwoWayProperty"]("ngModel", player_r3.lifePoints);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵproperty"]("min", 0)("max", 999)("step", 1)("showButtons", true);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵconditional"]((tmp_18_0 = player_r3.commander) ? 10 : -1, tmp_18_0);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵadvance"](3);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtextInterpolate1"]("Deck: ", player_r3.deck.length);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵadvance"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵproperty"]("playerName", player_r3.name)("playerId", player_r3.playerId)("cards", player_r3.hand)("playerHand", player_r3.hand)("playerDeck", player_r3.deck)("selectedCard", ctx_r0.selectedCard)("battlefieldCards", ctx_r0.battlefieldCards);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵproperty"]("playerName", player_r3.name)("playerId", player_r3.playerId)("cards", player_r3.battlefield)("playerHand", player_r3.hand)("playerDeck", player_r3.deck)("selectedCard", ctx_r0.selectedCard)("expanded", true)("battlefieldCards", ctx_r0.battlefieldCards);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵproperty"]("playerName", player_r3.name)("playerId", player_r3.playerId)("cards", player_r3.graveyard)("playerHand", player_r3.hand)("playerDeck", player_r3.deck)("selectedCard", ctx_r0.selectedCard);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵproperty"]("playerName", player_r3.name)("playerId", player_r3.playerId)("cards", player_r3.exiled)("playerHand", player_r3.hand)("playerDeck", player_r3.deck)("selectedCard", ctx_r0.selectedCard);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵproperty"]("playerName", player_r3.name)("playerId", player_r3.playerId)("cards", player_r3.lands)("playerHand", player_r3.hand)("playerDeck", player_r3.deck)("selectedCard", ctx_r0.selectedCard);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵadvance"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵattribute"]("aria-expanded", ctx_r0.interactionMenuPlayerId === player_r3.playerId);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵadvance"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵconditional"](ctx_r0.interactionMenuPlayerId === player_r3.playerId ? 23 : -1);
  }
}
function GamePageComponent_Conditional_23_Template(rf, ctx) {
  if (rf & 1) {
    const _r8 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵgetCurrentView"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementStart"](0, "div", 15)(1, "span");
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtext"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementStart"](3, "button", 42);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵlistener"]("click", function GamePageComponent_Conditional_23_Template_button_click_3_listener() {
      _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵrestoreView"](_r8);
      const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"]();
      return _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵresetView"](ctx_r0.cardMoveError = "");
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtext"](4, "Dismiss");
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementEnd"]()();
  }
  if (rf & 2) {
    const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵadvance"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtextInterpolate"](ctx_r0.cardMoveError);
  }
}
function GamePageComponent_Conditional_24_Conditional_7_Template(rf, ctx) {
  if (rf & 1) {
    const _r10 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵgetCurrentView"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementStart"](0, "label", 48);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtext"](1, " Cards to draw ");
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementStart"](2, "input", 53);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtwoWayListener"]("ngModelChange", function GamePageComponent_Conditional_24_Conditional_7_Template_input_ngModelChange_2_listener($event) {
      _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵrestoreView"](_r10);
      const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"](2);
      _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtwoWayBindingSet"](ctx_r0.interactionAmount, $event) || (ctx_r0.interactionAmount = $event);
      return _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵresetView"]($event);
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementEnd"]()();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementStart"](3, "p");
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtext"](4);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementEnd"]();
  }
  if (rf & 2) {
    const player_r11 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"]();
    const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵadvance"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtwoWayProperty"]("ngModel", ctx_r0.interactionAmount);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵadvance"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtextInterpolate1"]("Cards in deck: ", player_r11.deck.length);
  }
}
function GamePageComponent_Conditional_24_Conditional_8_Template(rf, ctx) {
  if (rf & 1) {
    const _r12 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵgetCurrentView"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementStart"](0, "label", 48);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtext"](1, " Poison counters ");
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementStart"](2, "input", 54);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtwoWayListener"]("ngModelChange", function GamePageComponent_Conditional_24_Conditional_8_Template_input_ngModelChange_2_listener($event) {
      _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵrestoreView"](_r12);
      const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"](2);
      _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtwoWayBindingSet"](ctx_r0.interactionAmount, $event) || (ctx_r0.interactionAmount = $event);
      return _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵresetView"]($event);
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementEnd"]()();
  }
  if (rf & 2) {
    const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵadvance"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtwoWayProperty"]("ngModel", ctx_r0.interactionAmount);
  }
}
function GamePageComponent_Conditional_24_Conditional_9_For_4_Conditional_0_Template(rf, ctx) {
  if (rf & 1) {
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementStart"](0, "option", 56);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtext"](1);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementEnd"]();
  }
  if (rf & 2) {
    const opponent_r14 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"]().$implicit;
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵproperty"]("ngValue", opponent_r14.playerId);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtextInterpolate"](opponent_r14.name);
  }
}
function GamePageComponent_Conditional_24_Conditional_9_For_4_Template(rf, ctx) {
  if (rf & 1) {
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵconditionalCreate"](0, GamePageComponent_Conditional_24_Conditional_9_For_4_Conditional_0_Template, 2, 2, "option", 56);
  }
  if (rf & 2) {
    const opponent_r14 = ctx.$implicit;
    const player_r11 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵconditional"](opponent_r14.playerId !== player_r11.playerId ? 0 : -1);
  }
}
function GamePageComponent_Conditional_24_Conditional_9_Template(rf, ctx) {
  if (rf & 1) {
    const _r13 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵgetCurrentView"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementStart"](0, "label", 48);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtext"](1, " Commander source ");
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementStart"](2, "select", 55);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtwoWayListener"]("ngModelChange", function GamePageComponent_Conditional_24_Conditional_9_Template_select_ngModelChange_2_listener($event) {
      _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵrestoreView"](_r13);
      const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"](2);
      _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtwoWayBindingSet"](ctx_r0.commanderDamageSourcePlayerId, $event) || (ctx_r0.commanderDamageSourcePlayerId = $event);
      return _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵresetView"]($event);
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵrepeaterCreate"](3, GamePageComponent_Conditional_24_Conditional_9_For_4_Template, 1, 1, null, null, _forTrack0);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementEnd"]()();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementStart"](5, "label", 48);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtext"](6, " Commander damage ");
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementStart"](7, "input", 54);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtwoWayListener"]("ngModelChange", function GamePageComponent_Conditional_24_Conditional_9_Template_input_ngModelChange_7_listener($event) {
      _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵrestoreView"](_r13);
      const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"](2);
      _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtwoWayBindingSet"](ctx_r0.interactionAmount, $event) || (ctx_r0.interactionAmount = $event);
      return _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵresetView"]($event);
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementEnd"]()();
  }
  if (rf & 2) {
    const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵadvance"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtwoWayProperty"]("ngModel", ctx_r0.commanderDamageSourcePlayerId);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵrepeater"](ctx_r0.players);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵadvance"](4);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtwoWayProperty"]("ngModel", ctx_r0.interactionAmount);
  }
}
function GamePageComponent_Conditional_24_Conditional_10_Template(rf, ctx) {
  if (rf & 1) {
    const _r15 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵgetCurrentView"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementStart"](0, "label", 48);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtext"](1, " Life total ");
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementStart"](2, "input", 57);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtwoWayListener"]("ngModelChange", function GamePageComponent_Conditional_24_Conditional_10_Template_input_ngModelChange_2_listener($event) {
      _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵrestoreView"](_r15);
      const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"](2);
      _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtwoWayBindingSet"](ctx_r0.interactionAmount, $event) || (ctx_r0.interactionAmount = $event);
      return _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵresetView"]($event);
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementEnd"]()();
  }
  if (rf & 2) {
    const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵadvance"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtwoWayProperty"]("ngModel", ctx_r0.interactionAmount);
  }
}
function GamePageComponent_Conditional_24_Conditional_11_Conditional_3_Template(rf, ctx) {
  if (rf & 1) {
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementStart"](0, "p");
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtext"](1, "The hand is empty.");
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementEnd"]();
  }
}
function GamePageComponent_Conditional_24_Conditional_11_For_5_Template(rf, ctx) {
  if (rf & 1) {
    const _r17 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵgetCurrentView"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementStart"](0, "div", 58)(1, "span");
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtext"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementStart"](3, "button", 41);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵlistener"]("click", function GamePageComponent_Conditional_24_Conditional_11_For_5_Template_button_click_3_listener() {
      const card_r18 = _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵrestoreView"](_r17).$implicit;
      const player_r11 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"](2);
      const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"]();
      return _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵresetView"](ctx_r0.moveHandCardToDeck(player_r11, card_r18));
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtext"](4, "Return to deck");
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementEnd"]()();
  }
  if (rf & 2) {
    const card_r18 = ctx.$implicit;
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵadvance"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtextInterpolate"](card_r18.getName());
  }
}
function GamePageComponent_Conditional_24_Conditional_11_For_12_Template(rf, ctx) {
  if (rf & 1) {
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementStart"](0, "option", 56);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtext"](1);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementEnd"]();
  }
  if (rf & 2) {
    const card_r19 = ctx.$implicit;
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵproperty"]("ngValue", card_r19);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtextInterpolate"](card_r19.getName());
  }
}
function GamePageComponent_Conditional_24_Conditional_11_Template(rf, ctx) {
  if (rf & 1) {
    const _r16 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵgetCurrentView"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementStart"](0, "div", 49)(1, "h3");
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtext"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵconditionalCreate"](3, GamePageComponent_Conditional_24_Conditional_11_Conditional_3_Template, 2, 0, "p");
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵrepeaterCreate"](4, GamePageComponent_Conditional_24_Conditional_11_For_5_Template, 5, 1, "div", 58, _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵrepeaterTrackByIndex"]);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementStart"](6, "label", 48);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtext"](7, " Add a card from the deck ");
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementStart"](8, "select", 55);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtwoWayListener"]("ngModelChange", function GamePageComponent_Conditional_24_Conditional_11_Template_select_ngModelChange_8_listener($event) {
      _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵrestoreView"](_r16);
      const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"](2);
      _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtwoWayBindingSet"](ctx_r0.selectedDeckCard, $event) || (ctx_r0.selectedDeckCard = $event);
      return _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵresetView"]($event);
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementStart"](9, "option", 56);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtext"](10, "Select a card");
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵrepeaterCreate"](11, GamePageComponent_Conditional_24_Conditional_11_For_12_Template, 2, 2, "option", 56, _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵrepeaterTrackByIndex"]);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementEnd"]()();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementStart"](13, "button", 59);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵlistener"]("click", function GamePageComponent_Conditional_24_Conditional_11_Template_button_click_13_listener() {
      _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵrestoreView"](_r16);
      const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"](2);
      return _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵresetView"](ctx_r0.moveDeckCardToHand());
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtext"](14, " Add to hand ");
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementEnd"]()();
  }
  if (rf & 2) {
    const player_r11 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"]();
    const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵadvance"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtextInterpolate1"]("Cards in hand (", player_r11.hand.length, ")");
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵconditional"](player_r11.hand.length === 0 ? 3 : -1);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵrepeater"](player_r11.hand);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵadvance"](4);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtwoWayProperty"]("ngModel", ctx_r0.selectedDeckCard);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵproperty"]("ngValue", null);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵadvance"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵrepeater"](player_r11.deck);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵadvance"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵproperty"]("disabled", !ctx_r0.selectedDeckCard);
  }
}
function GamePageComponent_Conditional_24_Conditional_12_Conditional_3_Template(rf, ctx) {
  if (rf & 1) {
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementStart"](0, "p");
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtext"](1, "There are no cards left in this player\u2019s deck.");
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementEnd"]();
  }
}
function GamePageComponent_Conditional_24_Conditional_12_For_5_Conditional_6_Template(rf, ctx) {
  if (rf & 1) {
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementStart"](0, "option", 63);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtext"](1, "Put on bottom");
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementEnd"]();
  }
}
function GamePageComponent_Conditional_24_Conditional_12_For_5_Conditional_7_Template(rf, ctx) {
  if (rf & 1) {
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementStart"](0, "option", 64);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtext"](1, "Put in graveyard");
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementEnd"]();
  }
}
function GamePageComponent_Conditional_24_Conditional_12_For_5_Template(rf, ctx) {
  if (rf & 1) {
    const _r21 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵgetCurrentView"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementStart"](0, "label", 61)(1, "span");
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtext"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementStart"](3, "select", 55);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵlistener"]("ngModelChange", function GamePageComponent_Conditional_24_Conditional_12_For_5_Template_select_ngModelChange_3_listener($event) {
      const $index_r22 = _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵrestoreView"](_r21).$index;
      const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"](3);
      return _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵresetView"](ctx_r0.interactionCardDestinations[$index_r22] = $event);
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementStart"](4, "option", 62);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtext"](5, "Keep on top");
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵconditionalCreate"](6, GamePageComponent_Conditional_24_Conditional_12_For_5_Conditional_6_Template, 2, 0, "option", 63)(7, GamePageComponent_Conditional_24_Conditional_12_For_5_Conditional_7_Template, 2, 0, "option", 64);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementEnd"]()();
  }
  if (rf & 2) {
    const card_r23 = ctx.$implicit;
    const $index_r22 = ctx.$index;
    const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"](3);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵadvance"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtextInterpolate"](card_r23.getName());
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵproperty"]("ngModel", ctx_r0.interactionCardDestinations[$index_r22]);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵadvance"](3);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵconditional"](ctx_r0.activeInteraction === "scry" ? 6 : 7);
  }
}
function GamePageComponent_Conditional_24_Conditional_12_Template(rf, ctx) {
  if (rf & 1) {
    const _r20 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵgetCurrentView"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementStart"](0, "label", 48);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtext"](1, " Cards to inspect ");
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementStart"](2, "input", 60);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtwoWayListener"]("ngModelChange", function GamePageComponent_Conditional_24_Conditional_12_Template_input_ngModelChange_2_listener($event) {
      _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵrestoreView"](_r20);
      const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"](2);
      _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtwoWayBindingSet"](ctx_r0.interactionAmount, $event) || (ctx_r0.interactionAmount = $event);
      return _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵresetView"]($event);
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵlistener"]("ngModelChange", function GamePageComponent_Conditional_24_Conditional_12_Template_input_ngModelChange_2_listener() {
      _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵrestoreView"](_r20);
      const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"](2);
      return _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵresetView"](ctx_r0.refreshTopCardPreview());
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementEnd"]()();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵconditionalCreate"](3, GamePageComponent_Conditional_24_Conditional_12_Conditional_3_Template, 2, 0, "p");
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵrepeaterCreate"](4, GamePageComponent_Conditional_24_Conditional_12_For_5_Template, 8, 3, "label", 61, _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵrepeaterTrackByIndex"]);
  }
  if (rf & 2) {
    const player_r11 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"]();
    const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵadvance"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtwoWayProperty"]("ngModel", ctx_r0.interactionAmount);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵproperty"]("max", player_r11.deck.length);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵconditional"](ctx_r0.interactionPreviewCards.length === 0 ? 3 : -1);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵrepeater"](ctx_r0.interactionPreviewCards);
  }
}
function GamePageComponent_Conditional_24_Conditional_13_Template(rf, ctx) {
  if (rf & 1) {
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementStart"](0, "p", 50);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtext"](1);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementEnd"]();
  }
  if (rf & 2) {
    const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtextInterpolate"](ctx_r0.interactionError);
  }
}
function GamePageComponent_Conditional_24_Conditional_15_Template(rf, ctx) {
  if (rf & 1) {
    const _r24 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵgetCurrentView"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementStart"](0, "button", 65);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵlistener"]("click", function GamePageComponent_Conditional_24_Conditional_15_Template_button_click_0_listener() {
      _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵrestoreView"](_r24);
      const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"](2);
      return _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵresetView"](ctx_r0.applyInteraction());
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtext"](1, "Apply");
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementEnd"]();
  }
}
function GamePageComponent_Conditional_24_Template(rf, ctx) {
  if (rf & 1) {
    const _r9 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵgetCurrentView"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementStart"](0, "div", 43);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵlistener"]("click", function GamePageComponent_Conditional_24_Template_div_click_0_listener() {
      _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵrestoreView"](_r9);
      const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"]();
      return _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵresetView"](ctx_r0.closeInteraction());
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementStart"](1, "section", 44);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵlistener"]("click", function GamePageComponent_Conditional_24_Template_section_click_1_listener($event) {
      return $event.stopPropagation();
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementStart"](2, "header", 45)(3, "h2", 46);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtext"](4);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementStart"](5, "button", 47);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵlistener"]("click", function GamePageComponent_Conditional_24_Template_button_click_5_listener() {
      _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵrestoreView"](_r9);
      const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"]();
      return _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵresetView"](ctx_r0.closeInteraction());
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtext"](6, "\u00D7");
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementEnd"]()();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵconditionalCreate"](7, GamePageComponent_Conditional_24_Conditional_7_Template, 5, 2);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵconditionalCreate"](8, GamePageComponent_Conditional_24_Conditional_8_Template, 3, 1, "label", 48);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵconditionalCreate"](9, GamePageComponent_Conditional_24_Conditional_9_Template, 8, 2);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵconditionalCreate"](10, GamePageComponent_Conditional_24_Conditional_10_Template, 3, 1, "label", 48);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵconditionalCreate"](11, GamePageComponent_Conditional_24_Conditional_11_Template, 15, 5, "div", 49);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵconditionalCreate"](12, GamePageComponent_Conditional_24_Conditional_12_Template, 6, 3);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵconditionalCreate"](13, GamePageComponent_Conditional_24_Conditional_13_Template, 2, 1, "p", 50);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementStart"](14, "footer", 51);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵconditionalCreate"](15, GamePageComponent_Conditional_24_Conditional_15_Template, 2, 0, "button", 52);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementStart"](16, "button", 42);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵlistener"]("click", function GamePageComponent_Conditional_24_Template_button_click_16_listener() {
      _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵrestoreView"](_r9);
      const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"]();
      return _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵresetView"](ctx_r0.closeInteraction());
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtext"](17, "Close");
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementEnd"]()()()();
  }
  if (rf & 2) {
    const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵattribute"]("aria-labelledby", "interaction-dialog-title");
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵadvance"](3);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtextInterpolate2"]("", ctx_r0.getInteractionTitle(), " \u2014 ", ctx.name);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵadvance"](3);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵconditional"](ctx_r0.activeInteraction === "draw" ? 7 : -1);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵconditional"](ctx_r0.activeInteraction === "poison" ? 8 : -1);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵconditional"](ctx_r0.activeInteraction === "commander-damage" ? 9 : -1);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵconditional"](ctx_r0.activeInteraction === "life" ? 10 : -1);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵconditional"](ctx_r0.activeInteraction === "hand" ? 11 : -1);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵconditional"](ctx_r0.activeInteraction === "scry" || ctx_r0.activeInteraction === "surveil" ? 12 : -1);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵconditional"](ctx_r0.interactionError ? 13 : -1);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵadvance"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵconditional"](ctx_r0.activeInteraction !== "hand" ? 15 : -1);
  }
}
function GamePageComponent_Conditional_25_Conditional_9_Template(rf, ctx) {
  if (rf & 1) {
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementStart"](0, "p", 50);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtext"](1);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementEnd"]();
  }
  if (rf & 2) {
    const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtextInterpolate"](ctx_r0.cardMoveError);
  }
}
function GamePageComponent_Conditional_25_Template(rf, ctx) {
  if (rf & 1) {
    const _r25 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵgetCurrentView"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementStart"](0, "div", 43);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵlistener"]("click", function GamePageComponent_Conditional_25_Template_div_click_0_listener() {
      _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵrestoreView"](_r25);
      const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"]();
      return _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵresetView"](ctx_r0.cancelCardMove());
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementStart"](1, "section", 66);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵlistener"]("click", function GamePageComponent_Conditional_25_Template_section_click_1_listener($event) {
      return $event.stopPropagation();
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementStart"](2, "header", 45)(3, "h2", 67);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtext"](4, "Confirm card move");
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementStart"](5, "button", 47);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵlistener"]("click", function GamePageComponent_Conditional_25_Template_button_click_5_listener() {
      _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵrestoreView"](_r25);
      const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"]();
      return _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵresetView"](ctx_r0.cancelCardMove());
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtext"](6, "\u00D7");
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementEnd"]()();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementStart"](7, "p");
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtext"](8);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵconditionalCreate"](9, GamePageComponent_Conditional_25_Conditional_9_Template, 2, 1, "p", 50);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementStart"](10, "footer", 51)(11, "button", 65);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵlistener"]("click", function GamePageComponent_Conditional_25_Template_button_click_11_listener() {
      _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵrestoreView"](_r25);
      const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"]();
      return _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵresetView"](ctx_r0.confirmCardMove());
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtext"](12, "OK");
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementStart"](13, "button", 42);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵlistener"]("click", function GamePageComponent_Conditional_25_Template_button_click_13_listener() {
      _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵrestoreView"](_r25);
      const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"]();
      return _angular_core__WEBPACK_IMPORTED_MODULE_9__["ɵɵresetView"](ctx_r0.cancelCardMove());
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtext"](14, "Cancel");
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementEnd"]()()()();
  }
  if (rf & 2) {
    const ctx_r0 = _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵnextContext"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵadvance"](8);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtextInterpolate"](ctx_r0.cardMoveConfirmationText);
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵconditional"](ctx_r0.cardMoveError ? 9 : -1);
  }
}
class GamePageComponent {
  gameStateApi;
  sharedService;
  title = 'Commander Game';
  selectedCard = null;
  battlefieldCards = [];
  draggedCard = null;
  pendingCardMove = null;
  cardMoveError = '';
  currentPlayer = 1;
  turnNumber = 1;
  currentPhase = _entities_Phase__WEBPACK_IMPORTED_MODULE_4__.Phase.UPKEEP;
  saveSlot = '';
  saveSlots = [];
  loadedSlot = '';
  gameStateVersion = 0;
  gameStateError = '';
  gameStateStatus = '';
  isSavingGame = false;
  isLoadingGame = false;
  players = [];
  selectedPlayerName = '';
  interactionMenuPlayerId = null;
  interactionPlayer = null;
  activeInteraction = null;
  interactionAmount = 1;
  interactionError = '';
  commanderDamageSourcePlayerId = null;
  selectedDeckCard = null;
  interactionPreviewCards = [];
  interactionCardDestinations = [];
  expandedPlayerId = null;
  plannedPlayText = '';
  plannedPlayFeedback = '';
  plannedPlayStatus = 'PENDING';
  gameRules = {
    ..._services_GameStateApiService__WEBPACK_IMPORTED_MODULE_6__.DEFAULT_GAME_RULES
  };
  constructor(gameStateApi, sharedService) {
    this.gameStateApi = gameStateApi;
    this.sharedService = sharedService;
  }
  toggleExpanded(player) {
    this.expandedPlayerId = this.expandedPlayerId === player.playerId ? null : player.playerId;
  }
  onKeydown(event) {
    if (this.expandedPlayerId === null || this.players.length === 0) {
      return;
    }
    if (event.key !== 'ArrowLeft' && event.key !== 'ArrowRight') {
      return;
    }
    const target = event.target;
    if (target && (target.isContentEditable || ['INPUT', 'TEXTAREA', 'SELECT'].includes(target.tagName))) {
      return;
    }
    const index = this.players.findIndex(player => player.playerId === this.expandedPlayerId);
    const step = event.key === 'ArrowRight' ? 1 : -1;
    const next = (Math.max(index, 0) + step + this.players.length) % this.players.length;
    this.expandedPlayerId = this.players[next].playerId;
    event.preventDefault();
  }
  ngOnInit() {
    this.init();
  }
  init() {
    this.isLoadingGame = true;
    this.sharedService.getSaveSlots().subscribe({
      next: slots => {
        const template = slots.find(slot => slot.defaultTemplate);
        if (!template) {
          this.gameStateError = 'The default starting template is missing.';
          this.isLoadingGame = false;
          return;
        }
        this.saveSlots = [template, ...slots.filter(slot => !slot.defaultTemplate)];
        const activeGame = this.saveSlots.find(slot => slot.activeGame && !slot.defaultTemplate);
        this.saveSlot = activeGame?.slotKey ?? template.slotKey;
        this.isLoadingGame = false;
        this.loadGame();
      },
      error: error => {
        this.gameStateError = this.getRequestError(error, 'Could not load the save slots.');
        this.isLoadingGame = false;
      }
    });
  }
  loadGame() {
    if (!this.saveSlot || this.saveSlot === _entities_GameSession__WEBPACK_IMPORTED_MODULE_7__.NEW_SAVE_SLOT || this.isLoadingGame || this.isSavingGame) {
      return;
    }
    this.gameStateError = '';
    this.gameStateStatus = '';
    this.isLoadingGame = true;
    this.gameStateApi.load(this.saveSlot).subscribe({
      next: state => {
        this.applyGameState(this.gameStateApi.hydrate(state));
        this.loadedSlot = state.slotKey;
        const loadedSlot = this.saveSlots.find(slot => slot.slotKey === state.slotKey);
        this.markActiveSlot(loadedSlot && !loadedSlot.defaultTemplate ? state.slotKey : null);
        this.isLoadingGame = false;
      },
      error: error => {
        this.gameStateError = this.getRequestError(error, 'Could not load the game from PostgreSQL.');
        this.isLoadingGame = false;
      }
    });
  }
  get canSaveGame() {
    if (this.saveSlot === _entities_GameSession__WEBPACK_IMPORTED_MODULE_7__.NEW_SAVE_SLOT) {
      return this.players.length >= 2;
    }
    const slot = this.saveSlots.find(item => item.slotKey === this.saveSlot);
    return this.players.length === this.gameRules.playerCount && this.loadedSlot === this.saveSlot && !!slot && !slot.defaultTemplate;
  }
  saveNewGame(configuration) {
    const title = configuration.title;
    if (!this.canSaveGame || this.saveSlot !== _entities_GameSession__WEBPACK_IMPORTED_MODULE_7__.NEW_SAVE_SLOT || this.isSavingGame || this.isLoadingGame) {
      return;
    }
    this.gameRules = {
      ...configuration.rules
    };
    this.isSavingGame = true;
    this.gameStateError = '';
    this.gameStateStatus = '';
    const state = {
      slotKey: this.loadedSlot,
      turnNumber: this.turnNumber,
      currentPhase: this.currentPhase,
      currentPlayer: this.currentPlayer,
      version: this.gameStateVersion,
      players: this.players.slice(0, this.gameRules.playerCount).map(player => {
        player.lifePoints = this.gameRules.startingLife;
        if (this.gameRules.manaRule === 'HEARTSTONE') {
          player.deck = player.deck.filter(card => !card.getTypes().some(type => type.toLocaleLowerCase() === 'land'));
          player.hand = player.hand.filter(card => !card.getTypes().some(type => type.toLocaleLowerCase() === 'land'));
        }
        return player;
      }),
      rules: this.gameRules
    };
    this.gameStateApi.createSave(title, state).subscribe({
      next: saved => {
        const created = {
          id: 0,
          slotKey: saved.slotKey,
          sessionTitle: title,
          defaultTemplate: false,
          activeGame: true
        };
        this.sharedService.getSaveSlots().subscribe({
          next: slots => {
            const template = slots.find(slot => slot.defaultTemplate);
            this.saveSlots = template ? [template, ...slots.filter(slot => !slot.defaultTemplate)] : slots;
            this.finishNewSave(saved, title);
          },
          error: () => {
            this.saveSlots = [...this.saveSlots.map(slot => ({
              ...slot,
              activeGame: false
            })), created];
            this.finishNewSave(saved, title);
          }
        });
      },
      error: error => {
        this.gameStateError = this.getRequestError(error, 'Could not create the save.');
        this.isSavingGame = false;
      }
    });
  }
  finishNewSave(saved, title) {
    this.applyGameState(this.gameStateApi.hydrate(saved));
    this.loadedSlot = saved.slotKey;
    this.saveSlot = saved.slotKey;
    this.markActiveSlot(saved.slotKey);
    this.gameStateStatus = `Saved as "${title}".`;
    this.isSavingGame = false;
  }
  saveGame() {
    if (!this.canSaveGame || this.isSavingGame || this.isLoadingGame) {
      return;
    }
    this.isSavingGame = true;
    this.gameStateError = '';
    this.gameStateStatus = '';
    const state = {
      slotKey: this.saveSlot,
      turnNumber: this.turnNumber,
      currentPhase: this.currentPhase,
      currentPlayer: this.currentPlayer,
      version: this.gameStateVersion,
      players: this.players,
      rules: this.gameRules
    };
    this.gameStateApi.save(this.saveSlot, state).subscribe({
      next: saved => {
        this.applyGameState(this.gameStateApi.hydrate(saved));
        this.gameStateStatus = `Saved to ${this.saveSlot}.`;
        this.isSavingGame = false;
      },
      error: error => {
        this.gameStateError = this.getRequestError(error, 'Could not save the game.');
        this.isSavingGame = false;
      }
    });
  }
  postPlannedPlay(status = 'PENDING') {
    const play = {
      turnNumber: this.turnNumber,
      phase: this.currentPhase,
      playerSeatId: this.currentPlayer,
      gameVersion: this.gameStateVersion,
      status,
      newToBattlefield: [],
      newToLandsZone: [],
      playExplanationText: this.plannedPlayText
    };
    this.gameStateApi.updatePlannedPlay(play).subscribe({
      next: () => {
        this.plannedPlayStatus = status;
        this.gameStateStatus = status === 'INVALIDATED' ? 'Planned play marked invalid.' : status === 'CONFIRMED' ? 'Planned play confirmed.' : 'Planned play posted.';
      },
      error: error => {
        this.gameStateError = this.getRequestError(error, 'Could not update planned play.');
      }
    });
  }
  applyGameState(state) {
    this.players = state.players;
    this.gameRules = state.rules ?? {
      ..._services_GameStateApiService__WEBPACK_IMPORTED_MODULE_6__.DEFAULT_GAME_RULES
    };
    this.turnNumber = state.turnNumber;
    this.currentPhase = state.currentPhase;
    this.currentPlayer = state.currentPlayer;
    this.gameStateVersion = state.version;
    this.selectedCard = null;
    this.selectedPlayerName = '';
    this.refreshBattlefieldCards();
    this.gameStateApi.getPlannedPlay().subscribe({
      next: play => {
        if (play && typeof play === 'object') {
          const planned = play;
          this.plannedPlayStatus = planned.status ?? 'PENDING';
          this.plannedPlayText = planned.playExplanationText ?? '';
        }
      },
      error: () => {
        this.plannedPlayText = '';
        this.plannedPlayStatus = 'PENDING';
      }
    });
  }
  markActiveSlot(slotKey) {
    this.saveSlots = this.saveSlots.map(slot => ({
      ...slot,
      activeGame: slot.slotKey === slotKey
    }));
  }
  getRequestError(error, fallback) {
    if (error instanceof _angular_common_http__WEBPACK_IMPORTED_MODULE_0__.HttpErrorResponse && error.error?.message) {
      return error.error.message;
    }
    return error instanceof Error ? error.message : fallback;
  }
  startCardDrag(event) {
    this.draggedCard = event;
    this.cardMoveError = '';
  }
  endCardDrag() {
    this.draggedCard = null;
  }
  onCardPlayed(area) {
    if (area === 'battlefield') {
      this.refreshBattlefieldCards();
    }
  }
  onCreateToken(event) {
    if (!this.saveSlot || this.saveSlot === _entities_GameSession__WEBPACK_IMPORTED_MODULE_7__.NEW_SAVE_SLOT) {
      this.gameStateError = 'Load or save a game before creating tokens.';
      return;
    }
    this.gameStateApi.createTokens(this.saveSlot, event).subscribe({
      next: state => {
        this.applyGameState(this.gameStateApi.hydrate(state));
        this.gameStateStatus = `Created ${event.quantity} token${event.quantity === 1 ? '' : 's'}.`;
      },
      error: error => {
        this.gameStateError = this.getRequestError(error, 'Could not create the token.');
      }
    });
  }
  onTokenStackAction(event) {
    if (!this.saveSlot || this.saveSlot === _entities_GameSession__WEBPACK_IMPORTED_MODULE_7__.NEW_SAVE_SLOT) {
      this.gameStateError = 'Load or save a game before changing a token stack.';
      return;
    }
    this.gameStateApi.actOnStack(this.saveSlot, event).subscribe({
      next: () => {
        this.loadGame();
        this.gameStateStatus = `${event.quantity} token${event.quantity === 1 ? '' : 's'}: ${event.action.toLowerCase()}.`;
      },
      error: error => {
        this.gameStateError = this.getRequestError(error, 'Could not update the token stack.');
      }
    });
  }
  dropCardOnArea(target) {
    const draggedCard = this.draggedCard;
    this.draggedCard = null;
    if (!draggedCard || draggedCard.playerId === target.playerId && draggedCard.area === target.area) {
      return;
    }
    const move = {
      ...draggedCard,
      targetPlayerId: target.playerId,
      targetArea: target.area
    };
    if (move.playerId !== move.targetPlayerId) {
      this.pendingCardMove = move;
      this.cardMoveError = '';
      return;
    }
    this.moveCard(move);
  }
  get cardMoveConfirmationText() {
    const move = this.pendingCardMove;
    if (!move) {
      return '';
    }
    const sourcePlayer = this.players.find(player => player.playerId === move.playerId);
    const targetPlayer = this.players.find(player => player.playerId === move.targetPlayerId);
    return `Are you sure you want to move ${move.card.getName()} from ` + `${sourcePlayer?.name ?? `Player ${move.playerId}`} to ` + `${targetPlayer?.name ?? `Player ${move.targetPlayerId}`}?`;
  }
  confirmCardMove() {
    if (!this.pendingCardMove) {
      return;
    }
    if (this.moveCard(this.pendingCardMove)) {
      this.pendingCardMove = null;
      this.cardMoveError = '';
    }
  }
  cancelCardMove() {
    this.pendingCardMove = null;
    this.cardMoveError = '';
  }
  moveCard(move) {
    const sourcePlayer = this.players.find(player => player.playerId === move.playerId);
    const targetPlayer = this.players.find(player => player.playerId === move.targetPlayerId);
    if (!sourcePlayer || !targetPlayer) {
      this.cardMoveError = 'The source or destination player could not be found.';
      return false;
    }
    const sourceCards = this.getPlayerArea(sourcePlayer, move.area);
    const targetCards = this.getPlayerArea(targetPlayer, move.targetArea);
    const cardIndex = sourceCards.indexOf(move.card);
    if (cardIndex === -1) {
      this.cardMoveError = 'The card is no longer in its original area.';
      return false;
    }
    const [card] = sourceCards.splice(cardIndex, 1);
    if (!card) {
      this.cardMoveError = 'The card could not be moved.';
      return false;
    }
    if (move.area === 'exiled' && move.targetArea !== 'exiled') {
      card.foretold = false;
      card.faceDown = false;
    }
    targetCards.push(card);
    if (move.targetArea === 'battlefield' && move.area !== 'battlefield') {
      card.applySummoningSickness();
    }
    if (this.selectedCard === card) {
      this.selectedPlayerName = targetPlayer.name;
    }
    if (move.area === 'battlefield' || move.targetArea === 'battlefield') {
      this.refreshBattlefieldCards();
    }
    return true;
  }
  getPlayerArea(player, area) {
    switch (area) {
      case 'hand':
        return player.hand;
      case 'battlefield':
        return player.battlefield;
      case 'graveyard':
        return player.graveyard;
      case 'exiled':
        return player.exiled;
      case 'lands':
        return player.lands;
    }
  }
  refreshBattlefieldCards() {
    this.battlefieldCards = this.players.flatMap(player => player.battlefield);
  }
  selectCard(card, playerName) {
    this.selectedCard = card;
    this.selectedPlayerName = playerName;
  }
  togglePlayerEdit(player) {
    player.editmode = !player.editmode;
  }
  toggleInteractionMenu(player) {
    this.interactionMenuPlayerId = this.interactionMenuPlayerId === player.playerId ? null : player.playerId;
  }
  shuffleDeck(player) {
    this.interactionMenuPlayerId = null;
    player.deck = (0,_services_DeckShuffler__WEBPACK_IMPORTED_MODULE_5__.shuffleDeck)(player.deck);
  }
  openInteraction(player, interaction) {
    this.interactionMenuPlayerId = null;
    this.interactionPlayer = player;
    this.activeInteraction = interaction;
    this.interactionAmount = interaction === 'life' ? player.lifePoints : interaction === 'poison' ? player.poisonCounters : 1;
    this.interactionError = '';
    this.selectedDeckCard = player.deck[0] ?? null;
    this.interactionPreviewCards = [];
    this.interactionCardDestinations = [];
    this.commanderDamageSourcePlayerId = this.players.find(opponent => opponent.playerId !== player.playerId)?.playerId ?? null;
    if (interaction === 'commander-damage' && this.commanderDamageSourcePlayerId !== null) {
      this.interactionAmount = player.commanderDamageByPlayerId[this.commanderDamageSourcePlayerId] ?? 0;
    }
    if (interaction === 'scry' || interaction === 'surveil') {
      this.refreshTopCardPreview();
    }
  }
  getInteractionTitle() {
    switch (this.activeInteraction) {
      case 'draw':
        return 'Draw Cards';
      case 'poison':
        return 'Set Poison Counters';
      case 'commander-damage':
        return 'Set Commander Damage';
      case 'life':
        return 'Set Life';
      case 'hand':
        return 'Edit Hand';
      case 'scry':
        return 'Scry';
      case 'surveil':
        return 'Surveil';
      default:
        return 'Player Interaction';
    }
  }
  getCommanderTooltip(commander) {
    if (!commander) {
      return '';
    }
    return `${commander.getName()}\nMana cost: ${commander.getManaCost() || 'None'}\n` + `Commander mana tax: ${commander.commanderManaTax}\n${commander.getText()}`;
  }
  selectCommander(player) {
    if (!player.commander) {
      return;
    }
    this.selectCard(player.commander, player.name);
  }
  closeInteraction() {
    this.activeInteraction = null;
    this.interactionPlayer = null;
    this.interactionError = '';
  }
  applyInteraction() {
    const player = this.interactionPlayer;
    if (!player || !this.activeInteraction) {
      return;
    }
    switch (this.activeInteraction) {
      case 'draw':
        {
          const amount = this.getInteractionAmount(1, 999);
          if (amount === null) {
            return;
          }
          const drawCount = Math.min(amount, player.deck.length);
          if (drawCount === 0) {
            this.interactionError = 'There are no cards left in this player’s deck.';
            return;
          }
          for (let i = 0; i < drawCount; i++) {
            const card = player.deck.shift();
            if (card) {
              player.hand.push(card);
            }
          }
          if (drawCount < amount) {
            this.interactionError = `Only ${drawCount} card(s) were available in the deck.`;
            return;
          }
          this.closeInteraction();
          return;
        }
      case 'poison':
        {
          const amount = this.getInteractionAmount(0, 999);
          if (amount === null) {
            return;
          }
          player.poisonCounters = amount;
          this.closeInteraction();
          return;
        }
      case 'commander-damage':
        {
          const amount = this.getInteractionAmount(0, 999);
          const sourceId = this.commanderDamageSourcePlayerId;
          if (amount === null) {
            return;
          }
          if (sourceId === null || sourceId === player.playerId) {
            this.interactionError = 'Choose another player as the commander damage source.';
            return;
          }
          player.commanderDamageByPlayerId[sourceId] = amount;
          this.closeInteraction();
          return;
        }
      case 'life':
        {
          const amount = this.getInteractionAmount(-999, 999);
          if (amount === null) {
            return;
          }
          player.setLifeTo(amount);
          this.closeInteraction();
          return;
        }
      case 'scry':
      case 'surveil':
        if (this.applyTopCardAction(player, this.activeInteraction)) {
          this.closeInteraction();
        }
        return;
      case 'hand':
        return;
    }
  }
  refreshTopCardPreview() {
    const player = this.interactionPlayer;
    const count = Number.isInteger(this.interactionAmount) && this.interactionAmount > 0 ? this.interactionAmount : 0;
    this.interactionPreviewCards = player ? player.deck.slice(0, count) : [];
    this.interactionCardDestinations = this.interactionPreviewCards.map(() => 'top');
  }
  moveHandCardToDeck(player, card) {
    const cardIndex = player.hand.indexOf(card);
    if (cardIndex === -1) {
      return;
    }
    const [movedCard] = player.hand.splice(cardIndex, 1);
    if (movedCard) {
      player.deck.unshift(movedCard);
      if (!this.selectedDeckCard) {
        this.selectedDeckCard = movedCard;
      }
    }
  }
  moveDeckCardToHand() {
    const player = this.interactionPlayer;
    if (!player || !this.selectedDeckCard) {
      return;
    }
    const cardIndex = player.deck.indexOf(this.selectedDeckCard);
    if (cardIndex === -1) {
      this.selectedDeckCard = null;
      return;
    }
    const [movedCard] = player.deck.splice(cardIndex, 1);
    if (movedCard) {
      player.hand.push(movedCard);
    }
    this.selectedDeckCard = player.deck[0] ?? null;
  }
  getInteractionAmount(minimum, maximum) {
    if (!Number.isInteger(this.interactionAmount) || this.interactionAmount < minimum || this.interactionAmount > maximum) {
      this.interactionError = `Enter a whole number between ${minimum} and ${maximum}.`;
      return null;
    }
    this.interactionError = '';
    return this.interactionAmount;
  }
  applyTopCardAction(player, action) {
    const maximum = player.deck.length;
    if (maximum === 0) {
      this.interactionError = 'There are no cards left in this player’s deck.';
      return false;
    }
    const amount = this.getInteractionAmount(1, maximum);
    if (amount === null) {
      return false;
    }
    const inspectedCards = player.deck.splice(0, Math.min(amount, this.interactionPreviewCards.length));
    if (inspectedCards.length === 0) {
      this.interactionError = 'There are no cards left in this player’s deck.';
      return false;
    }
    const cardsToKeepOnTop = [];
    const cardsToPutOnBottom = [];
    const cardsToPutInGraveyard = [];
    inspectedCards.forEach((card, index) => {
      const destination = this.interactionCardDestinations[index] ?? 'top';
      if (destination === 'bottom') {
        cardsToPutOnBottom.push(card);
      } else if (destination === 'graveyard' && action === 'surveil') {
        cardsToPutInGraveyard.push(card);
      } else {
        cardsToKeepOnTop.push(card);
      }
    });
    player.deck = [...cardsToKeepOnTop, ...player.deck, ...cardsToPutOnBottom];
    player.graveyard.push(...cardsToPutInGraveyard);
    return true;
  }
  drawCard(playerId) {
    console.log(`Drawing card for player ${playerId}`);
  }
  playCard(playerId) {
    console.log(`Playing card for player ${playerId}`);
  }
  nextTurn() {
    if (this.players.length !== this.gameRules.playerCount) {
      return;
    }
    this.turnNumber++;
    this.players.find(player => player.playerId === this.currentPlayer)?.battlefield.forEach(card => {
      card.summoningSick = false;
    });
    this.currentPlayer = this.currentPlayer % this.players.length + 1;
    if (this.gameRules.manaRule === 'HEARTSTONE') {
      const crystal = new _entities_Card__WEBPACK_IMPORTED_MODULE_1__.Card('ManaCrystal', 'Tap for 1 mana of any colour.', '', ['Land']);
      crystal.isToken = false;
      crystal.tapped = false;
      this.players.find(player => player.playerId === this.currentPlayer)?.lands.push(crystal);
    }
    this.currentPhase = _entities_Phase__WEBPACK_IMPORTED_MODULE_4__.Phase.UPKEEP;
    this.saveLatest();
  }
  saveLatest() {
    this.gameStateApi.saveLatest({
      slotKey: this.loadedSlot,
      turnNumber: this.turnNumber,
      currentPhase: this.currentPhase,
      currentPlayer: this.currentPlayer,
      version: this.gameStateVersion,
      players: this.players,
      rules: this.gameRules
    }).subscribe({
      next: () => this.gameStateStatus = 'Latest game state saved.',
      error: error => this.gameStateError = this.getRequestError(error, 'Could not save the latest game state.')
    });
  }
  setPhase(phase) {
    this.currentPhase = phase;
    if (phase === _entities_Phase__WEBPACK_IMPORTED_MODULE_4__.Phase.UPKEEP) {
      this.players.find(player => player.playerId === this.currentPlayer)?.battlefield.forEach(card => {
        if (card.tapped) {
          if (card.counters.some(counter => counter.getType() === _entities_CounterType__WEBPACK_IMPORTED_MODULE_3__.CounterType.STUN)) {
            card.reduceCounterAmount(_entities_CounterType__WEBPACK_IMPORTED_MODULE_3__.CounterType.STUN, 1);
          } else {
            card.tapped = false;
          }
        }
        if (card.getTypes().includes('Saga')) {
          card.addCounter(new _entities_Counter__WEBPACK_IMPORTED_MODULE_2__.Counter(_entities_CounterType__WEBPACK_IMPORTED_MODULE_3__.CounterType.SAGA, 1, 'Saga Counter'));
        }
      });
    }
  }
  static ɵfac = function GamePageComponent_Factory(__ngFactoryType__) {
    return new (__ngFactoryType__ || GamePageComponent)(_angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵdirectiveInject"](_services_GameStateApiService__WEBPACK_IMPORTED_MODULE_6__.GameStateApiService), _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵdirectiveInject"](_shared_service__WEBPACK_IMPORTED_MODULE_10__.SharedService));
  };
  static ɵcmp = /*@__PURE__*/_angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵdefineComponent"]({
    type: GamePageComponent,
    selectors: [["app-game-page"]],
    hostBindings: function GamePageComponent_HostBindings(rf, ctx) {
      if (rf & 1) {
        _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵlistener"]("keydown", function GamePageComponent_keydown_HostBindingHandler($event) {
          return ctx.onKeydown($event);
        }, _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵresolveDocument"]);
      }
    },
    standalone: false,
    decls: 26,
    vars: 25,
    consts: [[1, "main-container"], [3, "saveSlotChange", "saveGame", "saveNewGame", "loadGame", "phaseChange", "nextTurn", "currentPhase", "turnNumber", "saveSlot", "saveSlots", "isSaving", "isLoading", "canSave", "canInteract", "gameMode", "peaceTimeTurns"], ["role", "alert", 1, "game-state-message", "game-state-error"], ["role", "status", 1, "game-state-message"], [1, "main-content"], [1, "player-grid"], ["class", "player-area", 3, "hidden-area", "current-player", 4, "ngFor", "ngForOf"], [1, "detail-view"], [3, "tokenStackAction", "card", "playerName", "battlefieldCards"], [1, "commentary-section"], [1, "commentary-title"], ["placeholder", "Enter your planned moves and commentary here...", 1, "commentary-area", 3, "ngModelChange", "ngModel"], ["placeholder", "Provide feedback to AI players...", 1, "feedback-area", 3, "ngModelChange", "ngModel"], [1, "planned-play-actions"], ["type", "button", 1, "post-button", 3, "click"], ["role", "alert", 1, "card-move-error"], [1, "game-dialog-backdrop"], [1, "player-area"], [1, "player-header"], [1, "player-name-control"], ["type", "button", 1, "edit-icon", "expand-icon", 3, "click"], ["aria-hidden", "true", 1, "pi"], ["type", "button", 1, "edit-icon", 3, "click"], ["class", "player-name", 4, "ngIf"], ["class", "player-name-input", "type", "text", "maxlength", "20", "placeholder", "Enter player name", 3, "ngModel", "ngModelChange", 4, "ngIf"], ["styleClass", "player-life-points", "inputStyleClass", "player-life-points-input", "buttonLayout", "stacked", "incrementButtonIcon", "pi pi-plus", "decrementButtonIcon", "pi pi-minus", 3, "ngModelChange", "ngModel", "min", "max", "step", "showButtons"], ["type", "button", 1, "commander-selector", 3, "title"], [1, "player-stats"], [1, "player-stat"], [1, "player-info"], ["areaTitle", "Hand", "areaKey", "hand", 3, "cardSelected", "cardDragStarted", "cardDragEnded", "cardDropped", "cardPlayed", "playerName", "playerId", "cards", "playerHand", "playerDeck", "selectedCard", "battlefieldCards"], ["areaTitle", "Battlefield", "areaKey", "battlefield", 3, "cardSelected", "cardDragStarted", "cardDragEnded", "cardDropped", "cardPlayed", "tokenCreateRequested", "playerName", "playerId", "cards", "playerHand", "playerDeck", "selectedCard", "expanded", "battlefieldCards"], ["areaTitle", "Graveyard", "areaKey", "graveyard", 3, "cardSelected", "cardDragStarted", "cardDragEnded", "cardDropped", "cardPlayed", "playerName", "playerId", "cards", "playerHand", "playerDeck", "selectedCard"], ["areaTitle", "In Exile", "areaKey", "exiled", 3, "cardSelected", "cardDragStarted", "cardDragEnded", "cardDropped", "cardPlayed", "playerName", "playerId", "cards", "playerHand", "playerDeck", "selectedCard"], ["areaTitle", "Lands", "areaKey", "lands", 3, "cardSelected", "cardDragStarted", "cardDragEnded", "cardDropped", "cardPlayed", "playerName", "playerId", "cards", "playerHand", "playerDeck", "selectedCard"], [1, "player-controls"], ["type", "button", 1, "interaction-menu-button", 3, "click"], ["role", "group", 1, "interaction-menu"], [1, "player-name"], ["type", "text", "maxlength", "20", "placeholder", "Enter player name", 1, "player-name-input", 3, "ngModelChange", "ngModel"], ["type", "button", 1, "commander-selector", 3, "click", "title"], ["type", "button", 3, "click"], ["type", "button", 1, "dialog-secondary", 3, "click"], [1, "game-dialog-backdrop", 3, "click"], ["role", "dialog", "aria-modal", "true", 1, "game-dialog", 3, "click"], [1, "game-dialog-header"], ["id", "interaction-dialog-title"], ["type", "button", "aria-label", "Close dialog", 1, "dialog-close", 3, "click"], [1, "interaction-field"], [1, "hand-editor"], ["role", "alert", 1, "interaction-error"], [1, "game-dialog-actions"], ["type", "button", 1, "dialog-action"], ["type", "number", "min", "1", "max", "999", "step", "1", 3, "ngModelChange", "ngModel"], ["type", "number", "min", "0", "max", "999", "step", "1", 3, "ngModelChange", "ngModel"], [3, "ngModelChange", "ngModel"], [3, "ngValue"], ["type", "number", "min", "-999", "max", "999", "step", "1", 3, "ngModelChange", "ngModel"], [1, "hand-card-row"], ["type", "button", 1, "dialog-action", 3, "click", "disabled"], ["type", "number", "min", "1", "step", "1", 3, "ngModelChange", "ngModel", "max"], [1, "top-card-row"], ["value", "top"], ["value", "bottom"], ["value", "graveyard"], ["type", "button", 1, "dialog-action", 3, "click"], ["role", "dialog", "aria-modal", "true", "aria-labelledby", "card-move-dialog-title", 1, "game-dialog", 3, "click"], ["id", "card-move-dialog-title"]],
    template: function GamePageComponent_Template(rf, ctx) {
      if (rf & 1) {
        _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementStart"](0, "div", 0)(1, "app-game-footer", 1);
        _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵlistener"]("saveSlotChange", function GamePageComponent_Template_app_game_footer_saveSlotChange_1_listener($event) {
          return ctx.saveSlot = $event;
        })("saveGame", function GamePageComponent_Template_app_game_footer_saveGame_1_listener() {
          return ctx.saveGame();
        })("saveNewGame", function GamePageComponent_Template_app_game_footer_saveNewGame_1_listener($event) {
          return ctx.saveNewGame($event);
        })("loadGame", function GamePageComponent_Template_app_game_footer_loadGame_1_listener() {
          return ctx.loadGame();
        })("phaseChange", function GamePageComponent_Template_app_game_footer_phaseChange_1_listener($event) {
          return ctx.setPhase($event);
        })("nextTurn", function GamePageComponent_Template_app_game_footer_nextTurn_1_listener() {
          return ctx.nextTurn();
        });
        _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementEnd"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵconditionalCreate"](2, GamePageComponent_Conditional_2_Template, 2, 1, "p", 2);
        _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵconditionalCreate"](3, GamePageComponent_Conditional_3_Template, 2, 1, "p", 3);
        _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementStart"](4, "main", 4)(5, "div", 5);
        _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtemplate"](6, GamePageComponent_div_6_Template, 24, 59, "div", 6);
        _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementEnd"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementStart"](7, "div", 7)(8, "app-card-detail-viewer", 8);
        _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵlistener"]("tokenStackAction", function GamePageComponent_Template_app_card_detail_viewer_tokenStackAction_8_listener($event) {
          return ctx.onTokenStackAction($event);
        });
        _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementEnd"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementStart"](9, "div", 9)(10, "div", 10);
        _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtext"](11, "Planned Play & Commentary:");
        _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementEnd"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementStart"](12, "textarea", 11);
        _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtwoWayListener"]("ngModelChange", function GamePageComponent_Template_textarea_ngModelChange_12_listener($event) {
          _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtwoWayBindingSet"](ctx.plannedPlayText, $event) || (ctx.plannedPlayText = $event);
          return $event;
        });
        _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementEnd"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementStart"](13, "div", 10);
        _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtext"](14, "Player Feedback:");
        _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementEnd"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementStart"](15, "textarea", 12);
        _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtwoWayListener"]("ngModelChange", function GamePageComponent_Template_textarea_ngModelChange_15_listener($event) {
          _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtwoWayBindingSet"](ctx.plannedPlayFeedback, $event) || (ctx.plannedPlayFeedback = $event);
          return $event;
        });
        _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementEnd"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementStart"](16, "div", 13)(17, "button", 14);
        _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵlistener"]("click", function GamePageComponent_Template_button_click_17_listener() {
          return ctx.postPlannedPlay("PENDING");
        });
        _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtext"](18, "Post");
        _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementEnd"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementStart"](19, "button", 14);
        _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵlistener"]("click", function GamePageComponent_Template_button_click_19_listener() {
          return ctx.postPlannedPlay("CONFIRMED");
        });
        _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtext"](20, "Confirm / Executed");
        _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementEnd"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementStart"](21, "button", 14);
        _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵlistener"]("click", function GamePageComponent_Template_button_click_21_listener() {
          return ctx.postPlannedPlay("INVALIDATED");
        });
        _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtext"](22, "Mark Invalid");
        _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementEnd"]()()()()();
        _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵconditionalCreate"](23, GamePageComponent_Conditional_23_Template, 5, 1, "div", 15);
        _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵconditionalCreate"](24, GamePageComponent_Conditional_24_Template, 18, 11, "div", 16);
        _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵconditionalCreate"](25, GamePageComponent_Conditional_25_Template, 15, 2, "div", 16);
        _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵelementEnd"]();
      }
      if (rf & 2) {
        let tmp_21_0;
        _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵadvance"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵproperty"]("currentPhase", ctx.currentPhase)("turnNumber", ctx.turnNumber)("saveSlot", ctx.saveSlot)("saveSlots", ctx.saveSlots)("isSaving", ctx.isSavingGame)("isLoading", ctx.isLoadingGame)("canSave", ctx.canSaveGame)("canInteract", ctx.players.length === ctx.gameRules.playerCount)("gameMode", ctx.gameRules.gameMode)("peaceTimeTurns", ctx.gameRules.peaceTimeTurns);
        _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵadvance"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵconditional"](ctx.gameStateError ? 2 : -1);
        _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵadvance"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵconditional"](ctx.gameStateStatus ? 3 : -1);
        _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵadvance"](2);
        _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵclassProp"]("expanded", ctx.expandedPlayerId !== null)("brawl-grid", ctx.gameRules.gameMode === "BRAWL");
        _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵadvance"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵproperty"]("ngForOf", ctx.players);
        _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵadvance"](2);
        _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵproperty"]("card", ctx.selectedCard)("playerName", ctx.selectedPlayerName)("battlefieldCards", ctx.battlefieldCards);
        _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵadvance"](4);
        _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtwoWayProperty"]("ngModel", ctx.plannedPlayText);
        _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵadvance"](3);
        _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵtwoWayProperty"]("ngModel", ctx.plannedPlayFeedback);
        _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵadvance"](8);
        _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵconditional"](ctx.cardMoveError && !ctx.pendingCardMove ? 23 : -1);
        _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵadvance"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵconditional"]((tmp_21_0 = ctx.activeInteraction && ctx.interactionPlayer) ? 24 : -1, tmp_21_0);
        _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵadvance"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵconditional"](ctx.pendingCardMove ? 25 : -1);
      }
    },
    dependencies: [_angular_common__WEBPACK_IMPORTED_MODULE_11__.NgForOf, _angular_common__WEBPACK_IMPORTED_MODULE_11__.NgIf, _angular_forms__WEBPACK_IMPORTED_MODULE_12__.NgSelectOption, _angular_forms__WEBPACK_IMPORTED_MODULE_12__["ɵNgSelectMultipleOption"], _angular_forms__WEBPACK_IMPORTED_MODULE_12__.DefaultValueAccessor, _angular_forms__WEBPACK_IMPORTED_MODULE_12__.NumberValueAccessor, _angular_forms__WEBPACK_IMPORTED_MODULE_12__.SelectControlValueAccessor, _angular_forms__WEBPACK_IMPORTED_MODULE_12__.NgControlStatus, _angular_forms__WEBPACK_IMPORTED_MODULE_12__.MaxLengthValidator, _angular_forms__WEBPACK_IMPORTED_MODULE_12__.MinValidator, _angular_forms__WEBPACK_IMPORTED_MODULE_12__.MaxValidator, _angular_forms__WEBPACK_IMPORTED_MODULE_12__.NgModel, primeng_inputnumber__WEBPACK_IMPORTED_MODULE_13__.InputNumber, _game_header_footer_game_header_footer_component__WEBPACK_IMPORTED_MODULE_14__.GameHeaderFooterComponent, _shared_card_area_card_area_component__WEBPACK_IMPORTED_MODULE_15__.CardAreaComponent, _shared_card_detail_viewer_card_detail_viewer_component__WEBPACK_IMPORTED_MODULE_16__.CardDetailViewerComponent],
    styles: ["*[_ngcontent-%COMP%] {\n  margin: 0;\n  padding: 0;\n  box-sizing: border-box;\n}\n\n[_nghost-%COMP%] {\n  font-family: \"Segoe UI\", Tahoma, Geneva, Verdana, sans-serif;\n}\n\nbody[_ngcontent-%COMP%] {\n  height: 100vh;\n  overflow: hidden;\n  background-color: var(--theme-page-background);\n}\n\n\n.main-container[_ngcontent-%COMP%] {\n  height: 100vh;\n  display: flex;\n  flex-direction: column;\n}\n\n\n.header[_ngcontent-%COMP%] {\n  height: 10%;\n  background-color: #2c3e50;\n  color: white;\n  display: flex;\n  align-items: center;\n  justify-content: space-between;\n  padding: 0 20px;\n  box-shadow: 0 2px 5px rgba(0, 0, 0, 0.2);\n}\n\n.header[_ngcontent-%COMP%]   h1[_ngcontent-%COMP%] {\n  font-size: 1.5rem;\n}\n\n\n.main-content[_ngcontent-%COMP%] {\n  height: 80%;\n  display: flex;\n  padding: 10px;\n  gap: 10px;\n}\n\n\n.player-grid[_ngcontent-%COMP%] {\n  width: 75%;\n  display: grid;\n  grid-template-columns: minmax(0, 1fr) minmax(0, 1fr);\n  grid-template-rows: 1fr 1fr;\n  gap: 10px;\n}\n\n.player-grid.expanded[_ngcontent-%COMP%] {\n  grid-template-columns: minmax(0, 1fr);\n  grid-template-rows: minmax(0, 1fr);\n}\n\n.player-grid.brawl-grid[_ngcontent-%COMP%] {\n  grid-template-columns: minmax(0, 1fr);\n  grid-template-rows: minmax(0, 1fr) minmax(0, 1fr);\n}\n\n.player-area.hidden-area[_ngcontent-%COMP%] {\n  display: none;\n}\n\n.player-area[_ngcontent-%COMP%] {\n  min-width: 0;\n  background-color: var(--theme-surface);\n  color: var(--theme-text);\n  border: 2px solid #34495e;\n  border-radius: 8px;\n  padding: 10px;\n  display: flex;\n  flex-direction: column;\n  box-shadow: 0 2px 5px rgba(0, 0, 0, 0.1);\n}\n\n.player-area.current-player[_ngcontent-%COMP%] {\n  border: 3px solid red;\n  box-shadow: 0 0 10px rgba(255, 0, 0, 0.3);\n}\n\n.player-header[_ngcontent-%COMP%] {\n  display: flex;\n  flex-wrap: wrap;\n  align-items: center;\n  justify-content: flex-start;\n  gap: 8px 12px;\n  margin-bottom: 8px;\n  padding-bottom: 4px;\n  border-bottom: 1px solid var(--theme-border);\n}\n\n.player-name-control[_ngcontent-%COMP%] {\n  display: flex;\n  flex: 0 1 auto;\n  align-items: center;\n  gap: 4px;\n  min-width: 0;\n}\n\n.player-name[_ngcontent-%COMP%] {\n  display: block;\n  width: 20ch;\n  max-width: 20ch;\n  min-width: 0;\n  overflow: hidden;\n  text-overflow: ellipsis;\n  white-space: nowrap;\n  font-weight: bold;\n  color: var(--theme-text-strong) !important;\n  font-size: 1.1rem;\n}\n\n.edit-icon[_ngcontent-%COMP%] {\n  display: inline-flex;\n  flex: 0 0 28px;\n  align-items: center;\n  justify-content: center;\n  width: 28px;\n  height: 28px;\n  border: 0;\n  border-radius: 4px;\n  background: #2c3e50;\n  color: white;\n  cursor: pointer;\n  padding: 0;\n}\n\n.player-stats[_ngcontent-%COMP%] {\n  display: flex;\n  flex-wrap: wrap;\n  gap: 10px;\n  margin-left: auto;\n  font-size: 0.9rem;\n}\n\n.player-stat[_ngcontent-%COMP%] {\n  background-color: var(--theme-stat-background);\n  color: var(--theme-stat-text);\n  padding: 4px 8px;\n  border-radius: 4px;\n}\n\n.player-info[_ngcontent-%COMP%] {\n  display: flex;\n  flex-direction: column;\n  gap: 8px;\n  flex-grow: 1;\n  min-width: 0;\n}\n\n.player-section[_ngcontent-%COMP%] {\n  margin-bottom: 6px;\n}\n\n.section-title[_ngcontent-%COMP%] {\n  font-weight: bold;\n  font-size: 0.9rem;\n  margin-bottom: 4px;\n  color: var(--theme-text-strong);\n}\n\n.player-cards[_ngcontent-%COMP%] {\n  display: flex;\n  flex-wrap: wrap;\n  gap: 4px;\n}\n\n.card-item[_ngcontent-%COMP%] {\n  background-color: var(--theme-surface-muted);\n  border: 1px solid var(--theme-border);\n  color: var(--theme-text);\n  padding: 2px 4px;\n  border-radius: 3px;\n  font-size: 0.7rem;\n}\n\n.player-controls[_ngcontent-%COMP%] {\n  margin-top: auto;\n  text-align: center;\n}\n\n.lifepoint-counter[_ngcontent-%COMP%] {\n  font-size: 1.2rem;\n  font-weight: bold;\n  color: var(--theme-text-strong);\n  margin-bottom: 6px;\n}\n\n.player-controls[_ngcontent-%COMP%]   button[_ngcontent-%COMP%] {\n  background-color: #3498db;\n  color: white;\n  border: none;\n  padding: 6px 12px;\n  border-radius: 4px;\n  cursor: pointer;\n  font-size: 0.8rem;\n}\n\n.player-controls[_ngcontent-%COMP%]   button[_ngcontent-%COMP%]:hover {\n  background-color: #191e22;\n}\n\n.player-name-input[_ngcontent-%COMP%] {\n  box-sizing: border-box;\n  width: 20ch;\n  max-width: 20ch;\n  min-width: 0;\n  padding: 4px;\n  border-radius: 4px;\n  border: 1px solid var(--theme-border);\n  font-size: 0.9rem;\n  background-color: var(--theme-surface);\n  color: var(--theme-text);\n}\n\n\n.detail-view[_ngcontent-%COMP%] {\n  width: 25%;\n  display: flex;\n  flex-direction: column;\n  gap: 10px;\n}\n\n.card-move-error[_ngcontent-%COMP%] {\n  position: fixed;\n  z-index: 2100;\n  top: 16px;\n  left: 50%;\n  display: flex;\n  align-items: center;\n  gap: 12px;\n  max-width: calc(100vw - 32px);\n  padding: 10px 12px;\n  border: 1px solid #b91c1c;\n  border-radius: 6px;\n  background: var(--theme-surface);\n  color: #b91c1c;\n  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.25);\n  transform: translateX(-50%);\n}\n\n.commentary-section[_ngcontent-%COMP%] {\n  margin-top: 15px;\n}\n\n.commentary-title[_ngcontent-%COMP%] {\n  font-weight: bold;\n  margin-bottom: 8px;\n  color: var(--theme-text-strong);\n}\n\n.commentary-area[_ngcontent-%COMP%], .feedback-area[_ngcontent-%COMP%] {\n  width: 100%;\n  padding: 8px;\n  border-radius: 4px;\n  border: 1px solid var(--theme-border);\n  background-color: var(--theme-surface);\n  color: var(--theme-text);\n  font-size: 0.9rem;\n  resize: vertical;\n}\n\n.commentary-area[_ngcontent-%COMP%] {\n  height: 120px;\n}\n\n.feedback-area[_ngcontent-%COMP%] {\n  height: 40px;\n}\n\n.post-button[_ngcontent-%COMP%] {\n  background-color: #27ae60;\n  color: white;\n  border: none;\n  padding: 8px 15px;\n  border-radius: 4px;\n  cursor: pointer;\n  font-weight: bold;\n  margin-top: 8px;\n}\n\n.post-button[_ngcontent-%COMP%]:hover {\n  background-color: #219653;\n}\n\n\n.footer[_ngcontent-%COMP%] {\n  height: 10%;\n  background-color: #2c3e50;\n  color: white;\n  display: flex;\n  align-items: center;\n  justify-content: center;\n  gap: 15px;\n  padding: 0 20px;\n  box-shadow: 0 -2px 5px rgba(0, 0, 0, 0.2);\n}\n\n.footer[_ngcontent-%COMP%]   button[_ngcontent-%COMP%] {\n  background-color: #3498db;\n  color: white;\n  border: none;\n  padding: 10px 20px;\n  border-radius: 4px;\n  cursor: pointer;\n  font-weight: bold;\n}\n\n.footer[_ngcontent-%COMP%]   button[_ngcontent-%COMP%]:hover {\n  background-color: #2980b9;\n}\n/*# sourceMappingURL=data:application/json;base64,eyJ2ZXJzaW9uIjozLCJzb3VyY2VzIjpbImdhbWUtcGFnZS5jb21wb25lbnQuc2NzcyJdLCJuYW1lcyI6W10sIm1hcHBpbmdzIjoiQUFBQTtFQUNFLFNBQUE7RUFDQSxVQUFBO0VBQ0Esc0JBQUE7QUFDRjs7QUFFQTtFQUNFLDREQUFBO0FBQ0Y7O0FBRUE7RUFDRSxhQUFBO0VBQ0EsZ0JBQUE7RUFDQSw4Q0FBQTtBQUNGOztBQUVBLG1CQUFBO0FBQ0E7RUFDRSxhQUFBO0VBQ0EsYUFBQTtFQUNBLHNCQUFBO0FBQ0Y7O0FBRUEsa0JBQUE7QUFDQTtFQUNFLFdBQUE7RUFDQSx5QkFBQTtFQUNBLFlBQUE7RUFDQSxhQUFBO0VBQ0EsbUJBQUE7RUFDQSw4QkFBQTtFQUNBLGVBQUE7RUFDQSx3Q0FBQTtBQUNGOztBQUVBO0VBQ0UsaUJBQUE7QUFDRjs7QUFFQSxzQkFBQTtBQUNBO0VBQ0UsV0FBQTtFQUNBLGFBQUE7RUFDQSxhQUFBO0VBQ0EsU0FBQTtBQUNGOztBQUVBLDRCQUFBO0FBQ0E7RUFDRSxVQUFBO0VBQ0EsYUFBQTtFQUNBLG9EQUFBO0VBQ0EsMkJBQUE7RUFDQSxTQUFBO0FBQ0Y7O0FBRUE7RUFDRSxxQ0FBQTtFQUNBLGtDQUFBO0FBQ0Y7O0FBRUE7RUFDRSxxQ0FBQTtFQUNBLGlEQUFBO0FBQ0Y7O0FBRUE7RUFDRSxhQUFBO0FBQ0Y7O0FBRUE7RUFDRSxZQUFBO0VBQ0Esc0NBQUE7RUFDQSx3QkFBQTtFQUNBLHlCQUFBO0VBQ0Esa0JBQUE7RUFDQSxhQUFBO0VBQ0EsYUFBQTtFQUNBLHNCQUFBO0VBQ0Esd0NBQUE7QUFDRjs7QUFFQTtFQUNFLHFCQUFBO0VBQ0EseUNBQUE7QUFDRjs7QUFFQTtFQUNFLGFBQUE7RUFDQSxlQUFBO0VBQ0EsbUJBQUE7RUFDQSwyQkFBQTtFQUNBLGFBQUE7RUFDQSxrQkFBQTtFQUNBLG1CQUFBO0VBQ0EsNENBQUE7QUFDRjs7QUFFQTtFQUNFLGFBQUE7RUFDQSxjQUFBO0VBQ0EsbUJBQUE7RUFDQSxRQUFBO0VBQ0EsWUFBQTtBQUNGOztBQUVBO0VBQ0UsY0FBQTtFQUNBLFdBQUE7RUFDQSxlQUFBO0VBQ0EsWUFBQTtFQUNBLGdCQUFBO0VBQ0EsdUJBQUE7RUFDQSxtQkFBQTtFQUNBLGlCQUFBO0VBQ0EsMENBQUE7RUFDQSxpQkFBQTtBQUNGOztBQUVBO0VBQ0Usb0JBQUE7RUFDQSxjQUFBO0VBQ0EsbUJBQUE7RUFDQSx1QkFBQTtFQUNBLFdBQUE7RUFDQSxZQUFBO0VBQ0EsU0FBQTtFQUNBLGtCQUFBO0VBQ0EsbUJBQUE7RUFDQSxZQUFBO0VBQ0EsZUFBQTtFQUNBLFVBQUE7QUFDRjs7QUFFQTtFQUNFLGFBQUE7RUFDQSxlQUFBO0VBQ0EsU0FBQTtFQUNBLGlCQUFBO0VBQ0EsaUJBQUE7QUFDRjs7QUFFQTtFQUNFLDhDQUFBO0VBQ0EsNkJBQUE7RUFDQSxnQkFBQTtFQUNBLGtCQUFBO0FBQ0Y7O0FBRUE7RUFDRSxhQUFBO0VBQ0Esc0JBQUE7RUFDQSxRQUFBO0VBQ0EsWUFBQTtFQUNBLFlBQUE7QUFDRjs7QUFFQTtFQUNFLGtCQUFBO0FBQ0Y7O0FBRUE7RUFDRSxpQkFBQTtFQUNBLGlCQUFBO0VBQ0Esa0JBQUE7RUFDQSwrQkFBQTtBQUNGOztBQUVBO0VBQ0UsYUFBQTtFQUNBLGVBQUE7RUFDQSxRQUFBO0FBQ0Y7O0FBRUE7RUFDRSw0Q0FBQTtFQUNBLHFDQUFBO0VBQ0Esd0JBQUE7RUFDQSxnQkFBQTtFQUNBLGtCQUFBO0VBQ0EsaUJBQUE7QUFDRjs7QUFFQTtFQUNFLGdCQUFBO0VBQ0Esa0JBQUE7QUFDRjs7QUFFQTtFQUNFLGlCQUFBO0VBQ0EsaUJBQUE7RUFDQSwrQkFBQTtFQUNBLGtCQUFBO0FBQ0Y7O0FBRUE7RUFDRSx5QkFBQTtFQUNBLFlBQUE7RUFDQSxZQUFBO0VBQ0EsaUJBQUE7RUFDQSxrQkFBQTtFQUNBLGVBQUE7RUFDQSxpQkFBQTtBQUNGOztBQUVBO0VBQ0UseUJBQUE7QUFDRjs7QUFFQTtFQUNFLHNCQUFBO0VBQ0EsV0FBQTtFQUNBLGVBQUE7RUFDQSxZQUFBO0VBQ0EsWUFBQTtFQUNBLGtCQUFBO0VBQ0EscUNBQUE7RUFDQSxpQkFBQTtFQUNBLHNDQUFBO0VBQ0Esd0JBQUE7QUFDRjs7QUFFQSxnQkFBQTtBQUNBO0VBQ0UsVUFBQTtFQUNBLGFBQUE7RUFDQSxzQkFBQTtFQUNBLFNBQUE7QUFDRjs7QUFFQTtFQUNFLGVBQUE7RUFDQSxhQUFBO0VBQ0EsU0FBQTtFQUNBLFNBQUE7RUFDQSxhQUFBO0VBQ0EsbUJBQUE7RUFDQSxTQUFBO0VBQ0EsNkJBQUE7RUFDQSxrQkFBQTtFQUNBLHlCQUFBO0VBQ0Esa0JBQUE7RUFDQSxnQ0FBQTtFQUNBLGNBQUE7RUFDQSwwQ0FBQTtFQUNBLDJCQUFBO0FBQ0Y7O0FBRUE7RUFDRSxnQkFBQTtBQUNGOztBQUVBO0VBQ0UsaUJBQUE7RUFDQSxrQkFBQTtFQUNBLCtCQUFBO0FBQ0Y7O0FBRUE7RUFDRSxXQUFBO0VBQ0EsWUFBQTtFQUNBLGtCQUFBO0VBQ0EscUNBQUE7RUFDQSxzQ0FBQTtFQUNBLHdCQUFBO0VBQ0EsaUJBQUE7RUFDQSxnQkFBQTtBQUNGOztBQUVBO0VBQ0UsYUFBQTtBQUNGOztBQUVBO0VBQ0UsWUFBQTtBQUNGOztBQUVBO0VBQ0UseUJBQUE7RUFDQSxZQUFBO0VBQ0EsWUFBQTtFQUNBLGlCQUFBO0VBQ0Esa0JBQUE7RUFDQSxlQUFBO0VBQ0EsaUJBQUE7RUFDQSxlQUFBO0FBQ0Y7O0FBRUE7RUFDRSx5QkFBQTtBQUNGOztBQUVBLGtCQUFBO0FBQ0E7RUFDRSxXQUFBO0VBQ0EseUJBQUE7RUFDQSxZQUFBO0VBQ0EsYUFBQTtFQUNBLG1CQUFBO0VBQ0EsdUJBQUE7RUFDQSxTQUFBO0VBQ0EsZUFBQTtFQUNBLHlDQUFBO0FBQ0Y7O0FBRUE7RUFDRSx5QkFBQTtFQUNBLFlBQUE7RUFDQSxZQUFBO0VBQ0Esa0JBQUE7RUFDQSxrQkFBQTtFQUNBLGVBQUE7RUFDQSxpQkFBQTtBQUNGOztBQUVBO0VBQ0UseUJBQUE7QUFDRiIsImZpbGUiOiJnYW1lLXBhZ2UuY29tcG9uZW50LnNjc3MiLCJzb3VyY2VzQ29udGVudCI6WyIqIHtcclxuICBtYXJnaW46IDA7XHJcbiAgcGFkZGluZzogMDtcclxuICBib3gtc2l6aW5nOiBib3JkZXItYm94O1xyXG59XHJcblxyXG46aG9zdCB7XHJcbiAgZm9udC1mYW1pbHk6ICdTZWdvZSBVSScsIFRhaG9tYSwgR2VuZXZhLCBWZXJkYW5hLCBzYW5zLXNlcmlmO1xyXG59XHJcblxyXG5ib2R5IHtcclxuICBoZWlnaHQ6IDEwMHZoO1xyXG4gIG92ZXJmbG93OiBoaWRkZW47XHJcbiAgYmFja2dyb3VuZC1jb2xvcjogdmFyKC0tdGhlbWUtcGFnZS1iYWNrZ3JvdW5kKTtcclxufVxyXG5cclxuLyogTWFpbiBDb250YWluZXIgKi9cclxuLm1haW4tY29udGFpbmVyIHtcclxuICBoZWlnaHQ6IDEwMHZoO1xyXG4gIGRpc3BsYXk6IGZsZXg7XHJcbiAgZmxleC1kaXJlY3Rpb246IGNvbHVtbjtcclxufVxyXG5cclxuLyogSGVhZGVyIFN0eWxlcyAqL1xyXG4uaGVhZGVyIHtcclxuICBoZWlnaHQ6IDEwJTtcclxuICBiYWNrZ3JvdW5kLWNvbG9yOiAjMmMzZTUwO1xyXG4gIGNvbG9yOiB3aGl0ZTtcclxuICBkaXNwbGF5OiBmbGV4O1xyXG4gIGFsaWduLWl0ZW1zOiBjZW50ZXI7XHJcbiAganVzdGlmeS1jb250ZW50OiBzcGFjZS1iZXR3ZWVuO1xyXG4gIHBhZGRpbmc6IDAgMjBweDtcclxuICBib3gtc2hhZG93OiAwIDJweCA1cHggcmdiYSgwLDAsMCwwLjIpO1xyXG59XHJcblxyXG4uaGVhZGVyIGgxIHtcclxuICBmb250LXNpemU6IDEuNXJlbTtcclxufVxyXG5cclxuLyogTWFpbiBDb250ZW50IEFyZWEgKi9cclxuLm1haW4tY29udGVudCB7XHJcbiAgaGVpZ2h0OiA4MCU7XHJcbiAgZGlzcGxheTogZmxleDtcclxuICBwYWRkaW5nOiAxMHB4O1xyXG4gIGdhcDogMTBweDtcclxufVxyXG5cclxuLyogUGxheWVyIEdyaWQgLSA0IHNxdWFyZXMgKi9cclxuLnBsYXllci1ncmlkIHtcclxuICB3aWR0aDogNzUlO1xyXG4gIGRpc3BsYXk6IGdyaWQ7XHJcbiAgZ3JpZC10ZW1wbGF0ZS1jb2x1bW5zOiBtaW5tYXgoMCwgMWZyKSBtaW5tYXgoMCwgMWZyKTtcclxuICBncmlkLXRlbXBsYXRlLXJvd3M6IDFmciAxZnI7XHJcbiAgZ2FwOiAxMHB4O1xyXG59XHJcblxyXG4ucGxheWVyLWdyaWQuZXhwYW5kZWQge1xyXG4gIGdyaWQtdGVtcGxhdGUtY29sdW1uczogbWlubWF4KDAsIDFmcik7XHJcbiAgZ3JpZC10ZW1wbGF0ZS1yb3dzOiBtaW5tYXgoMCwgMWZyKTtcclxufVxyXG5cclxuLnBsYXllci1ncmlkLmJyYXdsLWdyaWQge1xyXG4gIGdyaWQtdGVtcGxhdGUtY29sdW1uczogbWlubWF4KDAsIDFmcik7XHJcbiAgZ3JpZC10ZW1wbGF0ZS1yb3dzOiBtaW5tYXgoMCwgMWZyKSBtaW5tYXgoMCwgMWZyKTtcclxufVxyXG5cclxuLnBsYXllci1hcmVhLmhpZGRlbi1hcmVhIHtcclxuICBkaXNwbGF5OiBub25lO1xyXG59XHJcblxyXG4ucGxheWVyLWFyZWEge1xyXG4gIG1pbi13aWR0aDogMDtcclxuICBiYWNrZ3JvdW5kLWNvbG9yOiB2YXIoLS10aGVtZS1zdXJmYWNlKTtcclxuICBjb2xvcjogdmFyKC0tdGhlbWUtdGV4dCk7XHJcbiAgYm9yZGVyOiAycHggc29saWQgIzM0NDk1ZTtcclxuICBib3JkZXItcmFkaXVzOiA4cHg7XHJcbiAgcGFkZGluZzogMTBweDtcclxuICBkaXNwbGF5OiBmbGV4O1xyXG4gIGZsZXgtZGlyZWN0aW9uOiBjb2x1bW47XHJcbiAgYm94LXNoYWRvdzogMCAycHggNXB4IHJnYmEoMCwwLDAsMC4xKTtcclxufVxyXG5cclxuLnBsYXllci1hcmVhLmN1cnJlbnQtcGxheWVyIHtcclxuICBib3JkZXI6IDNweCBzb2xpZCByZWQ7XHJcbiAgYm94LXNoYWRvdzogMCAwIDEwcHggcmdiYSgyNTUsIDAsIDAsIDAuMyk7XHJcbn1cclxuXHJcbi5wbGF5ZXItaGVhZGVyIHtcclxuICBkaXNwbGF5OiBmbGV4O1xyXG4gIGZsZXgtd3JhcDogd3JhcDtcclxuICBhbGlnbi1pdGVtczogY2VudGVyO1xyXG4gIGp1c3RpZnktY29udGVudDogZmxleC1zdGFydDtcclxuICBnYXA6IDhweCAxMnB4O1xyXG4gIG1hcmdpbi1ib3R0b206IDhweDtcclxuICBwYWRkaW5nLWJvdHRvbTogNHB4O1xyXG4gIGJvcmRlci1ib3R0b206IDFweCBzb2xpZCB2YXIoLS10aGVtZS1ib3JkZXIpO1xyXG59XHJcblxyXG4ucGxheWVyLW5hbWUtY29udHJvbCB7XHJcbiAgZGlzcGxheTogZmxleDtcclxuICBmbGV4OiAwIDEgYXV0bztcclxuICBhbGlnbi1pdGVtczogY2VudGVyO1xyXG4gIGdhcDogNHB4O1xyXG4gIG1pbi13aWR0aDogMDtcclxufVxyXG5cclxuLnBsYXllci1uYW1lIHtcclxuICBkaXNwbGF5OiBibG9jaztcclxuICB3aWR0aDogMjBjaDtcclxuICBtYXgtd2lkdGg6IDIwY2g7XHJcbiAgbWluLXdpZHRoOiAwO1xyXG4gIG92ZXJmbG93OiBoaWRkZW47XHJcbiAgdGV4dC1vdmVyZmxvdzogZWxsaXBzaXM7XHJcbiAgd2hpdGUtc3BhY2U6IG5vd3JhcDtcclxuICBmb250LXdlaWdodDogYm9sZDtcclxuICBjb2xvcjogdmFyKC0tdGhlbWUtdGV4dC1zdHJvbmcpICFpbXBvcnRhbnQ7XHJcbiAgZm9udC1zaXplOiAxLjFyZW07XHJcbn1cclxuXHJcbi5lZGl0LWljb24ge1xyXG4gIGRpc3BsYXk6IGlubGluZS1mbGV4O1xyXG4gIGZsZXg6IDAgMCAyOHB4O1xyXG4gIGFsaWduLWl0ZW1zOiBjZW50ZXI7XHJcbiAganVzdGlmeS1jb250ZW50OiBjZW50ZXI7XHJcbiAgd2lkdGg6IDI4cHg7XHJcbiAgaGVpZ2h0OiAyOHB4O1xyXG4gIGJvcmRlcjogMDtcclxuICBib3JkZXItcmFkaXVzOiA0cHg7XHJcbiAgYmFja2dyb3VuZDogIzJjM2U1MDtcclxuICBjb2xvcjogd2hpdGU7XHJcbiAgY3Vyc29yOiBwb2ludGVyO1xyXG4gIHBhZGRpbmc6IDA7XHJcbn1cclxuXHJcbi5wbGF5ZXItc3RhdHMge1xyXG4gIGRpc3BsYXk6IGZsZXg7XHJcbiAgZmxleC13cmFwOiB3cmFwO1xyXG4gIGdhcDogMTBweDtcclxuICBtYXJnaW4tbGVmdDogYXV0bztcclxuICBmb250LXNpemU6IDAuOXJlbTtcclxufVxyXG5cclxuLnBsYXllci1zdGF0IHtcclxuICBiYWNrZ3JvdW5kLWNvbG9yOiB2YXIoLS10aGVtZS1zdGF0LWJhY2tncm91bmQpO1xyXG4gIGNvbG9yOiB2YXIoLS10aGVtZS1zdGF0LXRleHQpO1xyXG4gIHBhZGRpbmc6IDRweCA4cHg7XHJcbiAgYm9yZGVyLXJhZGl1czogNHB4O1xyXG59XHJcblxyXG4ucGxheWVyLWluZm8ge1xyXG4gIGRpc3BsYXk6IGZsZXg7XHJcbiAgZmxleC1kaXJlY3Rpb246IGNvbHVtbjtcclxuICBnYXA6IDhweDtcclxuICBmbGV4LWdyb3c6IDE7XHJcbiAgbWluLXdpZHRoOiAwO1xyXG59XHJcblxyXG4ucGxheWVyLXNlY3Rpb24ge1xyXG4gIG1hcmdpbi1ib3R0b206IDZweDtcclxufVxyXG5cclxuLnNlY3Rpb24tdGl0bGUge1xyXG4gIGZvbnQtd2VpZ2h0OiBib2xkO1xyXG4gIGZvbnQtc2l6ZTogMC45cmVtO1xyXG4gIG1hcmdpbi1ib3R0b206IDRweDtcclxuICBjb2xvcjogdmFyKC0tdGhlbWUtdGV4dC1zdHJvbmcpO1xyXG59XHJcblxyXG4ucGxheWVyLWNhcmRzIHtcclxuICBkaXNwbGF5OiBmbGV4O1xyXG4gIGZsZXgtd3JhcDogd3JhcDtcclxuICBnYXA6IDRweDtcclxufVxyXG5cclxuLmNhcmQtaXRlbSB7XHJcbiAgYmFja2dyb3VuZC1jb2xvcjogdmFyKC0tdGhlbWUtc3VyZmFjZS1tdXRlZCk7XHJcbiAgYm9yZGVyOiAxcHggc29saWQgdmFyKC0tdGhlbWUtYm9yZGVyKTtcclxuICBjb2xvcjogdmFyKC0tdGhlbWUtdGV4dCk7XHJcbiAgcGFkZGluZzogMnB4IDRweDtcclxuICBib3JkZXItcmFkaXVzOiAzcHg7XHJcbiAgZm9udC1zaXplOiAwLjdyZW07XHJcbn1cclxuXHJcbi5wbGF5ZXItY29udHJvbHMge1xyXG4gIG1hcmdpbi10b3A6IGF1dG87XHJcbiAgdGV4dC1hbGlnbjogY2VudGVyO1xyXG59XHJcblxyXG4ubGlmZXBvaW50LWNvdW50ZXIge1xyXG4gIGZvbnQtc2l6ZTogMS4ycmVtO1xyXG4gIGZvbnQtd2VpZ2h0OiBib2xkO1xyXG4gIGNvbG9yOiB2YXIoLS10aGVtZS10ZXh0LXN0cm9uZyk7XHJcbiAgbWFyZ2luLWJvdHRvbTogNnB4O1xyXG59XHJcblxyXG4ucGxheWVyLWNvbnRyb2xzIGJ1dHRvbiB7XHJcbiAgYmFja2dyb3VuZC1jb2xvcjogIzM0OThkYjtcclxuICBjb2xvcjogd2hpdGU7XHJcbiAgYm9yZGVyOiBub25lO1xyXG4gIHBhZGRpbmc6IDZweCAxMnB4O1xyXG4gIGJvcmRlci1yYWRpdXM6IDRweDtcclxuICBjdXJzb3I6IHBvaW50ZXI7XHJcbiAgZm9udC1zaXplOiAwLjhyZW07XHJcbn1cclxuXHJcbi5wbGF5ZXItY29udHJvbHMgYnV0dG9uOmhvdmVyIHtcclxuICBiYWNrZ3JvdW5kLWNvbG9yOiAjMTkxZTIyO1xyXG59XHJcblxyXG4ucGxheWVyLW5hbWUtaW5wdXQge1xyXG4gIGJveC1zaXppbmc6IGJvcmRlci1ib3g7XHJcbiAgd2lkdGg6IDIwY2g7XHJcbiAgbWF4LXdpZHRoOiAyMGNoO1xyXG4gIG1pbi13aWR0aDogMDtcclxuICBwYWRkaW5nOiA0cHg7XHJcbiAgYm9yZGVyLXJhZGl1czogNHB4O1xyXG4gIGJvcmRlcjogMXB4IHNvbGlkIHZhcigtLXRoZW1lLWJvcmRlcik7XHJcbiAgZm9udC1zaXplOiAwLjlyZW07XHJcbiAgYmFja2dyb3VuZC1jb2xvcjogdmFyKC0tdGhlbWUtc3VyZmFjZSk7XHJcbiAgY29sb3I6IHZhcigtLXRoZW1lLXRleHQpO1xyXG59XHJcblxyXG4vKiBEZXRhaWwgVmlldyAqL1xyXG4uZGV0YWlsLXZpZXcge1xyXG4gIHdpZHRoOiAyNSU7XHJcbiAgZGlzcGxheTogZmxleDtcclxuICBmbGV4LWRpcmVjdGlvbjogY29sdW1uO1xyXG4gIGdhcDogMTBweDtcclxufVxyXG5cclxuLmNhcmQtbW92ZS1lcnJvciB7XHJcbiAgcG9zaXRpb246IGZpeGVkO1xyXG4gIHotaW5kZXg6IDIxMDA7XHJcbiAgdG9wOiAxNnB4O1xyXG4gIGxlZnQ6IDUwJTtcclxuICBkaXNwbGF5OiBmbGV4O1xyXG4gIGFsaWduLWl0ZW1zOiBjZW50ZXI7XHJcbiAgZ2FwOiAxMnB4O1xyXG4gIG1heC13aWR0aDogY2FsYygxMDB2dyAtIDMycHgpO1xyXG4gIHBhZGRpbmc6IDEwcHggMTJweDtcclxuICBib3JkZXI6IDFweCBzb2xpZCAjYjkxYzFjO1xyXG4gIGJvcmRlci1yYWRpdXM6IDZweDtcclxuICBiYWNrZ3JvdW5kOiB2YXIoLS10aGVtZS1zdXJmYWNlKTtcclxuICBjb2xvcjogI2I5MWMxYztcclxuICBib3gtc2hhZG93OiAwIDRweCAxMnB4IHJnYmEoMCwgMCwgMCwgMC4yNSk7XHJcbiAgdHJhbnNmb3JtOiB0cmFuc2xhdGVYKC01MCUpO1xyXG59XHJcblxyXG4uY29tbWVudGFyeS1zZWN0aW9uIHtcclxuICBtYXJnaW4tdG9wOiAxNXB4O1xyXG59XHJcblxyXG4uY29tbWVudGFyeS10aXRsZSB7XHJcbiAgZm9udC13ZWlnaHQ6IGJvbGQ7XHJcbiAgbWFyZ2luLWJvdHRvbTogOHB4O1xyXG4gIGNvbG9yOiB2YXIoLS10aGVtZS10ZXh0LXN0cm9uZyk7XHJcbn1cclxuXHJcbi5jb21tZW50YXJ5LWFyZWEsIC5mZWVkYmFjay1hcmVhIHtcclxuICB3aWR0aDogMTAwJTtcclxuICBwYWRkaW5nOiA4cHg7XHJcbiAgYm9yZGVyLXJhZGl1czogNHB4O1xyXG4gIGJvcmRlcjogMXB4IHNvbGlkIHZhcigtLXRoZW1lLWJvcmRlcik7XHJcbiAgYmFja2dyb3VuZC1jb2xvcjogdmFyKC0tdGhlbWUtc3VyZmFjZSk7XHJcbiAgY29sb3I6IHZhcigtLXRoZW1lLXRleHQpO1xyXG4gIGZvbnQtc2l6ZTogMC45cmVtO1xyXG4gIHJlc2l6ZTogdmVydGljYWw7XHJcbn1cclxuXHJcbi5jb21tZW50YXJ5LWFyZWEge1xyXG4gIGhlaWdodDogMTIwcHg7XHJcbn1cclxuXHJcbi5mZWVkYmFjay1hcmVhIHtcclxuICBoZWlnaHQ6IDQwcHg7XHJcbn1cclxuXHJcbi5wb3N0LWJ1dHRvbiB7XHJcbiAgYmFja2dyb3VuZC1jb2xvcjogIzI3YWU2MDtcclxuICBjb2xvcjogd2hpdGU7XHJcbiAgYm9yZGVyOiBub25lO1xyXG4gIHBhZGRpbmc6IDhweCAxNXB4O1xyXG4gIGJvcmRlci1yYWRpdXM6IDRweDtcclxuICBjdXJzb3I6IHBvaW50ZXI7XHJcbiAgZm9udC13ZWlnaHQ6IGJvbGQ7XHJcbiAgbWFyZ2luLXRvcDogOHB4O1xyXG59XHJcblxyXG4ucG9zdC1idXR0b246aG92ZXIge1xyXG4gIGJhY2tncm91bmQtY29sb3I6ICMyMTk2NTM7XHJcbn1cclxuXHJcbi8qIEZvb3RlciBTdHlsZXMgKi9cclxuLmZvb3RlciB7XHJcbiAgaGVpZ2h0OiAxMCU7XHJcbiAgYmFja2dyb3VuZC1jb2xvcjogIzJjM2U1MDtcclxuICBjb2xvcjogd2hpdGU7XHJcbiAgZGlzcGxheTogZmxleDtcclxuICBhbGlnbi1pdGVtczogY2VudGVyO1xyXG4gIGp1c3RpZnktY29udGVudDogY2VudGVyO1xyXG4gIGdhcDogMTVweDtcclxuICBwYWRkaW5nOiAwIDIwcHg7XHJcbiAgYm94LXNoYWRvdzogMCAtMnB4IDVweCByZ2JhKDAsMCwwLDAuMik7XHJcbn1cclxuXHJcbi5mb290ZXIgYnV0dG9uIHtcclxuICBiYWNrZ3JvdW5kLWNvbG9yOiAjMzQ5OGRiO1xyXG4gIGNvbG9yOiB3aGl0ZTtcclxuICBib3JkZXI6IG5vbmU7XHJcbiAgcGFkZGluZzogMTBweCAyMHB4O1xyXG4gIGJvcmRlci1yYWRpdXM6IDRweDtcclxuICBjdXJzb3I6IHBvaW50ZXI7XHJcbiAgZm9udC13ZWlnaHQ6IGJvbGQ7XHJcbn1cclxuXHJcbi5mb290ZXIgYnV0dG9uOmhvdmVyIHtcclxuICBiYWNrZ3JvdW5kLWNvbG9yOiAjMjk4MGI5O1xyXG59Il19 */\n/*# sourceMappingURL=data:application/json;charset=utf-8;base64,eyJ2ZXJzaW9uIjozLCJzb3VyY2VzIjpbIndlYnBhY2s6Ly8uL3NyYy9hcHAvZ2FtZS1wYWdlL2dhbWUtcGFnZS5jb21wb25lbnQuc2NzcyJdLCJuYW1lcyI6W10sIm1hcHBpbmdzIjoiQUFBQTtFQUNFLFNBQUE7RUFDQSxVQUFBO0VBQ0Esc0JBQUE7QUFDRjs7QUFFQTtFQUNFLDREQUFBO0FBQ0Y7O0FBRUE7RUFDRSxhQUFBO0VBQ0EsZ0JBQUE7RUFDQSw4Q0FBQTtBQUNGOztBQUVBLG1CQUFBO0FBQ0E7RUFDRSxhQUFBO0VBQ0EsYUFBQTtFQUNBLHNCQUFBO0FBQ0Y7O0FBRUEsa0JBQUE7QUFDQTtFQUNFLFdBQUE7RUFDQSx5QkFBQTtFQUNBLFlBQUE7RUFDQSxhQUFBO0VBQ0EsbUJBQUE7RUFDQSw4QkFBQTtFQUNBLGVBQUE7RUFDQSx3Q0FBQTtBQUNGOztBQUVBO0VBQ0UsaUJBQUE7QUFDRjs7QUFFQSxzQkFBQTtBQUNBO0VBQ0UsV0FBQTtFQUNBLGFBQUE7RUFDQSxhQUFBO0VBQ0EsU0FBQTtBQUNGOztBQUVBLDRCQUFBO0FBQ0E7RUFDRSxVQUFBO0VBQ0EsYUFBQTtFQUNBLG9EQUFBO0VBQ0EsMkJBQUE7RUFDQSxTQUFBO0FBQ0Y7O0FBRUE7RUFDRSxxQ0FBQTtFQUNBLGtDQUFBO0FBQ0Y7O0FBRUE7RUFDRSxxQ0FBQTtFQUNBLGlEQUFBO0FBQ0Y7O0FBRUE7RUFDRSxhQUFBO0FBQ0Y7O0FBRUE7RUFDRSxZQUFBO0VBQ0Esc0NBQUE7RUFDQSx3QkFBQTtFQUNBLHlCQUFBO0VBQ0Esa0JBQUE7RUFDQSxhQUFBO0VBQ0EsYUFBQTtFQUNBLHNCQUFBO0VBQ0Esd0NBQUE7QUFDRjs7QUFFQTtFQUNFLHFCQUFBO0VBQ0EseUNBQUE7QUFDRjs7QUFFQTtFQUNFLGFBQUE7RUFDQSxlQUFBO0VBQ0EsbUJBQUE7RUFDQSwyQkFBQTtFQUNBLGFBQUE7RUFDQSxrQkFBQTtFQUNBLG1CQUFBO0VBQ0EsNENBQUE7QUFDRjs7QUFFQTtFQUNFLGFBQUE7RUFDQSxjQUFBO0VBQ0EsbUJBQUE7RUFDQSxRQUFBO0VBQ0EsWUFBQTtBQUNGOztBQUVBO0VBQ0UsY0FBQTtFQUNBLFdBQUE7RUFDQSxlQUFBO0VBQ0EsWUFBQTtFQUNBLGdCQUFBO0VBQ0EsdUJBQUE7RUFDQSxtQkFBQTtFQUNBLGlCQUFBO0VBQ0EsMENBQUE7RUFDQSxpQkFBQTtBQUNGOztBQUVBO0VBQ0Usb0JBQUE7RUFDQSxjQUFBO0VBQ0EsbUJBQUE7RUFDQSx1QkFBQTtFQUNBLFdBQUE7RUFDQSxZQUFBO0VBQ0EsU0FBQTtFQUNBLGtCQUFBO0VBQ0EsbUJBQUE7RUFDQSxZQUFBO0VBQ0EsZUFBQTtFQUNBLFVBQUE7QUFDRjs7QUFFQTtFQUNFLGFBQUE7RUFDQSxlQUFBO0VBQ0EsU0FBQTtFQUNBLGlCQUFBO0VBQ0EsaUJBQUE7QUFDRjs7QUFFQTtFQUNFLDhDQUFBO0VBQ0EsNkJBQUE7RUFDQSxnQkFBQTtFQUNBLGtCQUFBO0FBQ0Y7O0FBRUE7RUFDRSxhQUFBO0VBQ0Esc0JBQUE7RUFDQSxRQUFBO0VBQ0EsWUFBQTtFQUNBLFlBQUE7QUFDRjs7QUFFQTtFQUNFLGtCQUFBO0FBQ0Y7O0FBRUE7RUFDRSxpQkFBQTtFQUNBLGlCQUFBO0VBQ0Esa0JBQUE7RUFDQSwrQkFBQTtBQUNGOztBQUVBO0VBQ0UsYUFBQTtFQUNBLGVBQUE7RUFDQSxRQUFBO0FBQ0Y7O0FBRUE7RUFDRSw0Q0FBQTtFQUNBLHFDQUFBO0VBQ0Esd0JBQUE7RUFDQSxnQkFBQTtFQUNBLGtCQUFBO0VBQ0EsaUJBQUE7QUFDRjs7QUFFQTtFQUNFLGdCQUFBO0VBQ0Esa0JBQUE7QUFDRjs7QUFFQTtFQUNFLGlCQUFBO0VBQ0EsaUJBQUE7RUFDQSwrQkFBQTtFQUNBLGtCQUFBO0FBQ0Y7O0FBRUE7RUFDRSx5QkFBQTtFQUNBLFlBQUE7RUFDQSxZQUFBO0VBQ0EsaUJBQUE7RUFDQSxrQkFBQTtFQUNBLGVBQUE7RUFDQSxpQkFBQTtBQUNGOztBQUVBO0VBQ0UseUJBQUE7QUFDRjs7QUFFQTtFQUNFLHNCQUFBO0VBQ0EsV0FBQTtFQUNBLGVBQUE7RUFDQSxZQUFBO0VBQ0EsWUFBQTtFQUNBLGtCQUFBO0VBQ0EscUNBQUE7RUFDQSxpQkFBQTtFQUNBLHNDQUFBO0VBQ0Esd0JBQUE7QUFDRjs7QUFFQSxnQkFBQTtBQUNBO0VBQ0UsVUFBQTtFQUNBLGFBQUE7RUFDQSxzQkFBQTtFQUNBLFNBQUE7QUFDRjs7QUFFQTtFQUNFLGVBQUE7RUFDQSxhQUFBO0VBQ0EsU0FBQTtFQUNBLFNBQUE7RUFDQSxhQUFBO0VBQ0EsbUJBQUE7RUFDQSxTQUFBO0VBQ0EsNkJBQUE7RUFDQSxrQkFBQTtFQUNBLHlCQUFBO0VBQ0Esa0JBQUE7RUFDQSxnQ0FBQTtFQUNBLGNBQUE7RUFDQSwwQ0FBQTtFQUNBLDJCQUFBO0FBQ0Y7O0FBRUE7RUFDRSxnQkFBQTtBQUNGOztBQUVBO0VBQ0UsaUJBQUE7RUFDQSxrQkFBQTtFQUNBLCtCQUFBO0FBQ0Y7O0FBRUE7RUFDRSxXQUFBO0VBQ0EsWUFBQTtFQUNBLGtCQUFBO0VBQ0EscUNBQUE7RUFDQSxzQ0FBQTtFQUNBLHdCQUFBO0VBQ0EsaUJBQUE7RUFDQSxnQkFBQTtBQUNGOztBQUVBO0VBQ0UsYUFBQTtBQUNGOztBQUVBO0VBQ0UsWUFBQTtBQUNGOztBQUVBO0VBQ0UseUJBQUE7RUFDQSxZQUFBO0VBQ0EsWUFBQTtFQUNBLGlCQUFBO0VBQ0Esa0JBQUE7RUFDQSxlQUFBO0VBQ0EsaUJBQUE7RUFDQSxlQUFBO0FBQ0Y7O0FBRUE7RUFDRSx5QkFBQTtBQUNGOztBQUVBLGtCQUFBO0FBQ0E7RUFDRSxXQUFBO0VBQ0EseUJBQUE7RUFDQSxZQUFBO0VBQ0EsYUFBQTtFQUNBLG1CQUFBO0VBQ0EsdUJBQUE7RUFDQSxTQUFBO0VBQ0EsZUFBQTtFQUNBLHlDQUFBO0FBQ0Y7O0FBRUE7RUFDRSx5QkFBQTtFQUNBLFlBQUE7RUFDQSxZQUFBO0VBQ0Esa0JBQUE7RUFDQSxrQkFBQTtFQUNBLGVBQUE7RUFDQSxpQkFBQTtBQUNGOztBQUVBO0VBQ0UseUJBQUE7QUFDRjtBQUNBLDQxWEFBNDFYIiwic291cmNlc0NvbnRlbnQiOlsiKiB7XHJcbiAgbWFyZ2luOiAwO1xyXG4gIHBhZGRpbmc6IDA7XHJcbiAgYm94LXNpemluZzogYm9yZGVyLWJveDtcclxufVxyXG5cclxuOmhvc3Qge1xyXG4gIGZvbnQtZmFtaWx5OiAnU2Vnb2UgVUknLCBUYWhvbWEsIEdlbmV2YSwgVmVyZGFuYSwgc2Fucy1zZXJpZjtcclxufVxyXG5cclxuYm9keSB7XHJcbiAgaGVpZ2h0OiAxMDB2aDtcclxuICBvdmVyZmxvdzogaGlkZGVuO1xyXG4gIGJhY2tncm91bmQtY29sb3I6IHZhcigtLXRoZW1lLXBhZ2UtYmFja2dyb3VuZCk7XHJcbn1cclxuXHJcbi8qIE1haW4gQ29udGFpbmVyICovXHJcbi5tYWluLWNvbnRhaW5lciB7XHJcbiAgaGVpZ2h0OiAxMDB2aDtcclxuICBkaXNwbGF5OiBmbGV4O1xyXG4gIGZsZXgtZGlyZWN0aW9uOiBjb2x1bW47XHJcbn1cclxuXHJcbi8qIEhlYWRlciBTdHlsZXMgKi9cclxuLmhlYWRlciB7XHJcbiAgaGVpZ2h0OiAxMCU7XHJcbiAgYmFja2dyb3VuZC1jb2xvcjogIzJjM2U1MDtcclxuICBjb2xvcjogd2hpdGU7XHJcbiAgZGlzcGxheTogZmxleDtcclxuICBhbGlnbi1pdGVtczogY2VudGVyO1xyXG4gIGp1c3RpZnktY29udGVudDogc3BhY2UtYmV0d2VlbjtcclxuICBwYWRkaW5nOiAwIDIwcHg7XHJcbiAgYm94LXNoYWRvdzogMCAycHggNXB4IHJnYmEoMCwwLDAsMC4yKTtcclxufVxyXG5cclxuLmhlYWRlciBoMSB7XHJcbiAgZm9udC1zaXplOiAxLjVyZW07XHJcbn1cclxuXHJcbi8qIE1haW4gQ29udGVudCBBcmVhICovXHJcbi5tYWluLWNvbnRlbnQge1xyXG4gIGhlaWdodDogODAlO1xyXG4gIGRpc3BsYXk6IGZsZXg7XHJcbiAgcGFkZGluZzogMTBweDtcclxuICBnYXA6IDEwcHg7XHJcbn1cclxuXHJcbi8qIFBsYXllciBHcmlkIC0gNCBzcXVhcmVzICovXHJcbi5wbGF5ZXItZ3JpZCB7XHJcbiAgd2lkdGg6IDc1JTtcclxuICBkaXNwbGF5OiBncmlkO1xyXG4gIGdyaWQtdGVtcGxhdGUtY29sdW1uczogbWlubWF4KDAsIDFmcikgbWlubWF4KDAsIDFmcik7XHJcbiAgZ3JpZC10ZW1wbGF0ZS1yb3dzOiAxZnIgMWZyO1xyXG4gIGdhcDogMTBweDtcclxufVxyXG5cclxuLnBsYXllci1ncmlkLmV4cGFuZGVkIHtcclxuICBncmlkLXRlbXBsYXRlLWNvbHVtbnM6IG1pbm1heCgwLCAxZnIpO1xyXG4gIGdyaWQtdGVtcGxhdGUtcm93czogbWlubWF4KDAsIDFmcik7XHJcbn1cclxuXHJcbi5wbGF5ZXItZ3JpZC5icmF3bC1ncmlkIHtcclxuICBncmlkLXRlbXBsYXRlLWNvbHVtbnM6IG1pbm1heCgwLCAxZnIpO1xyXG4gIGdyaWQtdGVtcGxhdGUtcm93czogbWlubWF4KDAsIDFmcikgbWlubWF4KDAsIDFmcik7XHJcbn1cclxuXHJcbi5wbGF5ZXItYXJlYS5oaWRkZW4tYXJlYSB7XHJcbiAgZGlzcGxheTogbm9uZTtcclxufVxyXG5cclxuLnBsYXllci1hcmVhIHtcclxuICBtaW4td2lkdGg6IDA7XHJcbiAgYmFja2dyb3VuZC1jb2xvcjogdmFyKC0tdGhlbWUtc3VyZmFjZSk7XHJcbiAgY29sb3I6IHZhcigtLXRoZW1lLXRleHQpO1xyXG4gIGJvcmRlcjogMnB4IHNvbGlkICMzNDQ5NWU7XHJcbiAgYm9yZGVyLXJhZGl1czogOHB4O1xyXG4gIHBhZGRpbmc6IDEwcHg7XHJcbiAgZGlzcGxheTogZmxleDtcclxuICBmbGV4LWRpcmVjdGlvbjogY29sdW1uO1xyXG4gIGJveC1zaGFkb3c6IDAgMnB4IDVweCByZ2JhKDAsMCwwLDAuMSk7XHJcbn1cclxuXHJcbi5wbGF5ZXItYXJlYS5jdXJyZW50LXBsYXllciB7XHJcbiAgYm9yZGVyOiAzcHggc29saWQgcmVkO1xyXG4gIGJveC1zaGFkb3c6IDAgMCAxMHB4IHJnYmEoMjU1LCAwLCAwLCAwLjMpO1xyXG59XHJcblxyXG4ucGxheWVyLWhlYWRlciB7XHJcbiAgZGlzcGxheTogZmxleDtcclxuICBmbGV4LXdyYXA6IHdyYXA7XHJcbiAgYWxpZ24taXRlbXM6IGNlbnRlcjtcclxuICBqdXN0aWZ5LWNvbnRlbnQ6IGZsZXgtc3RhcnQ7XHJcbiAgZ2FwOiA4cHggMTJweDtcclxuICBtYXJnaW4tYm90dG9tOiA4cHg7XHJcbiAgcGFkZGluZy1ib3R0b206IDRweDtcclxuICBib3JkZXItYm90dG9tOiAxcHggc29saWQgdmFyKC0tdGhlbWUtYm9yZGVyKTtcclxufVxyXG5cclxuLnBsYXllci1uYW1lLWNvbnRyb2wge1xyXG4gIGRpc3BsYXk6IGZsZXg7XHJcbiAgZmxleDogMCAxIGF1dG87XHJcbiAgYWxpZ24taXRlbXM6IGNlbnRlcjtcclxuICBnYXA6IDRweDtcclxuICBtaW4td2lkdGg6IDA7XHJcbn1cclxuXHJcbi5wbGF5ZXItbmFtZSB7XHJcbiAgZGlzcGxheTogYmxvY2s7XHJcbiAgd2lkdGg6IDIwY2g7XHJcbiAgbWF4LXdpZHRoOiAyMGNoO1xyXG4gIG1pbi13aWR0aDogMDtcclxuICBvdmVyZmxvdzogaGlkZGVuO1xyXG4gIHRleHQtb3ZlcmZsb3c6IGVsbGlwc2lzO1xyXG4gIHdoaXRlLXNwYWNlOiBub3dyYXA7XHJcbiAgZm9udC13ZWlnaHQ6IGJvbGQ7XHJcbiAgY29sb3I6IHZhcigtLXRoZW1lLXRleHQtc3Ryb25nKSAhaW1wb3J0YW50O1xyXG4gIGZvbnQtc2l6ZTogMS4xcmVtO1xyXG59XHJcblxyXG4uZWRpdC1pY29uIHtcclxuICBkaXNwbGF5OiBpbmxpbmUtZmxleDtcclxuICBmbGV4OiAwIDAgMjhweDtcclxuICBhbGlnbi1pdGVtczogY2VudGVyO1xyXG4gIGp1c3RpZnktY29udGVudDogY2VudGVyO1xyXG4gIHdpZHRoOiAyOHB4O1xyXG4gIGhlaWdodDogMjhweDtcclxuICBib3JkZXI6IDA7XHJcbiAgYm9yZGVyLXJhZGl1czogNHB4O1xyXG4gIGJhY2tncm91bmQ6ICMyYzNlNTA7XHJcbiAgY29sb3I6IHdoaXRlO1xyXG4gIGN1cnNvcjogcG9pbnRlcjtcclxuICBwYWRkaW5nOiAwO1xyXG59XHJcblxyXG4ucGxheWVyLXN0YXRzIHtcclxuICBkaXNwbGF5OiBmbGV4O1xyXG4gIGZsZXgtd3JhcDogd3JhcDtcclxuICBnYXA6IDEwcHg7XHJcbiAgbWFyZ2luLWxlZnQ6IGF1dG87XHJcbiAgZm9udC1zaXplOiAwLjlyZW07XHJcbn1cclxuXHJcbi5wbGF5ZXItc3RhdCB7XHJcbiAgYmFja2dyb3VuZC1jb2xvcjogdmFyKC0tdGhlbWUtc3RhdC1iYWNrZ3JvdW5kKTtcclxuICBjb2xvcjogdmFyKC0tdGhlbWUtc3RhdC10ZXh0KTtcclxuICBwYWRkaW5nOiA0cHggOHB4O1xyXG4gIGJvcmRlci1yYWRpdXM6IDRweDtcclxufVxyXG5cclxuLnBsYXllci1pbmZvIHtcclxuICBkaXNwbGF5OiBmbGV4O1xyXG4gIGZsZXgtZGlyZWN0aW9uOiBjb2x1bW47XHJcbiAgZ2FwOiA4cHg7XHJcbiAgZmxleC1ncm93OiAxO1xyXG4gIG1pbi13aWR0aDogMDtcclxufVxyXG5cclxuLnBsYXllci1zZWN0aW9uIHtcclxuICBtYXJnaW4tYm90dG9tOiA2cHg7XHJcbn1cclxuXHJcbi5zZWN0aW9uLXRpdGxlIHtcclxuICBmb250LXdlaWdodDogYm9sZDtcclxuICBmb250LXNpemU6IDAuOXJlbTtcclxuICBtYXJnaW4tYm90dG9tOiA0cHg7XHJcbiAgY29sb3I6IHZhcigtLXRoZW1lLXRleHQtc3Ryb25nKTtcclxufVxyXG5cclxuLnBsYXllci1jYXJkcyB7XHJcbiAgZGlzcGxheTogZmxleDtcclxuICBmbGV4LXdyYXA6IHdyYXA7XHJcbiAgZ2FwOiA0cHg7XHJcbn1cclxuXHJcbi5jYXJkLWl0ZW0ge1xyXG4gIGJhY2tncm91bmQtY29sb3I6IHZhcigtLXRoZW1lLXN1cmZhY2UtbXV0ZWQpO1xyXG4gIGJvcmRlcjogMXB4IHNvbGlkIHZhcigtLXRoZW1lLWJvcmRlcik7XHJcbiAgY29sb3I6IHZhcigtLXRoZW1lLXRleHQpO1xyXG4gIHBhZGRpbmc6IDJweCA0cHg7XHJcbiAgYm9yZGVyLXJhZGl1czogM3B4O1xyXG4gIGZvbnQtc2l6ZTogMC43cmVtO1xyXG59XHJcblxyXG4ucGxheWVyLWNvbnRyb2xzIHtcclxuICBtYXJnaW4tdG9wOiBhdXRvO1xyXG4gIHRleHQtYWxpZ246IGNlbnRlcjtcclxufVxyXG5cclxuLmxpZmVwb2ludC1jb3VudGVyIHtcclxuICBmb250LXNpemU6IDEuMnJlbTtcclxuICBmb250LXdlaWdodDogYm9sZDtcclxuICBjb2xvcjogdmFyKC0tdGhlbWUtdGV4dC1zdHJvbmcpO1xyXG4gIG1hcmdpbi1ib3R0b206IDZweDtcclxufVxyXG5cclxuLnBsYXllci1jb250cm9scyBidXR0b24ge1xyXG4gIGJhY2tncm91bmQtY29sb3I6ICMzNDk4ZGI7XHJcbiAgY29sb3I6IHdoaXRlO1xyXG4gIGJvcmRlcjogbm9uZTtcclxuICBwYWRkaW5nOiA2cHggMTJweDtcclxuICBib3JkZXItcmFkaXVzOiA0cHg7XHJcbiAgY3Vyc29yOiBwb2ludGVyO1xyXG4gIGZvbnQtc2l6ZTogMC44cmVtO1xyXG59XHJcblxyXG4ucGxheWVyLWNvbnRyb2xzIGJ1dHRvbjpob3ZlciB7XHJcbiAgYmFja2dyb3VuZC1jb2xvcjogIzE5MWUyMjtcclxufVxyXG5cclxuLnBsYXllci1uYW1lLWlucHV0IHtcclxuICBib3gtc2l6aW5nOiBib3JkZXItYm94O1xyXG4gIHdpZHRoOiAyMGNoO1xyXG4gIG1heC13aWR0aDogMjBjaDtcclxuICBtaW4td2lkdGg6IDA7XHJcbiAgcGFkZGluZzogNHB4O1xyXG4gIGJvcmRlci1yYWRpdXM6IDRweDtcclxuICBib3JkZXI6IDFweCBzb2xpZCB2YXIoLS10aGVtZS1ib3JkZXIpO1xyXG4gIGZvbnQtc2l6ZTogMC45cmVtO1xyXG4gIGJhY2tncm91bmQtY29sb3I6IHZhcigtLXRoZW1lLXN1cmZhY2UpO1xyXG4gIGNvbG9yOiB2YXIoLS10aGVtZS10ZXh0KTtcclxufVxyXG5cclxuLyogRGV0YWlsIFZpZXcgKi9cclxuLmRldGFpbC12aWV3IHtcclxuICB3aWR0aDogMjUlO1xyXG4gIGRpc3BsYXk6IGZsZXg7XHJcbiAgZmxleC1kaXJlY3Rpb246IGNvbHVtbjtcclxuICBnYXA6IDEwcHg7XHJcbn1cclxuXHJcbi5jYXJkLW1vdmUtZXJyb3Ige1xyXG4gIHBvc2l0aW9uOiBmaXhlZDtcclxuICB6LWluZGV4OiAyMTAwO1xyXG4gIHRvcDogMTZweDtcclxuICBsZWZ0OiA1MCU7XHJcbiAgZGlzcGxheTogZmxleDtcclxuICBhbGlnbi1pdGVtczogY2VudGVyO1xyXG4gIGdhcDogMTJweDtcclxuICBtYXgtd2lkdGg6IGNhbGMoMTAwdncgLSAzMnB4KTtcclxuICBwYWRkaW5nOiAxMHB4IDEycHg7XHJcbiAgYm9yZGVyOiAxcHggc29saWQgI2I5MWMxYztcclxuICBib3JkZXItcmFkaXVzOiA2cHg7XHJcbiAgYmFja2dyb3VuZDogdmFyKC0tdGhlbWUtc3VyZmFjZSk7XHJcbiAgY29sb3I6ICNiOTFjMWM7XHJcbiAgYm94LXNoYWRvdzogMCA0cHggMTJweCByZ2JhKDAsIDAsIDAsIDAuMjUpO1xyXG4gIHRyYW5zZm9ybTogdHJhbnNsYXRlWCgtNTAlKTtcclxufVxyXG5cclxuLmNvbW1lbnRhcnktc2VjdGlvbiB7XHJcbiAgbWFyZ2luLXRvcDogMTVweDtcclxufVxyXG5cclxuLmNvbW1lbnRhcnktdGl0bGUge1xyXG4gIGZvbnQtd2VpZ2h0OiBib2xkO1xyXG4gIG1hcmdpbi1ib3R0b206IDhweDtcclxuICBjb2xvcjogdmFyKC0tdGhlbWUtdGV4dC1zdHJvbmcpO1xyXG59XHJcblxyXG4uY29tbWVudGFyeS1hcmVhLCAuZmVlZGJhY2stYXJlYSB7XHJcbiAgd2lkdGg6IDEwMCU7XHJcbiAgcGFkZGluZzogOHB4O1xyXG4gIGJvcmRlci1yYWRpdXM6IDRweDtcclxuICBib3JkZXI6IDFweCBzb2xpZCB2YXIoLS10aGVtZS1ib3JkZXIpO1xyXG4gIGJhY2tncm91bmQtY29sb3I6IHZhcigtLXRoZW1lLXN1cmZhY2UpO1xyXG4gIGNvbG9yOiB2YXIoLS10aGVtZS10ZXh0KTtcclxuICBmb250LXNpemU6IDAuOXJlbTtcclxuICByZXNpemU6IHZlcnRpY2FsO1xyXG59XHJcblxyXG4uY29tbWVudGFyeS1hcmVhIHtcclxuICBoZWlnaHQ6IDEyMHB4O1xyXG59XHJcblxyXG4uZmVlZGJhY2stYXJlYSB7XHJcbiAgaGVpZ2h0OiA0MHB4O1xyXG59XHJcblxyXG4ucG9zdC1idXR0b24ge1xyXG4gIGJhY2tncm91bmQtY29sb3I6ICMyN2FlNjA7XHJcbiAgY29sb3I6IHdoaXRlO1xyXG4gIGJvcmRlcjogbm9uZTtcclxuICBwYWRkaW5nOiA4cHggMTVweDtcclxuICBib3JkZXItcmFkaXVzOiA0cHg7XHJcbiAgY3Vyc29yOiBwb2ludGVyO1xyXG4gIGZvbnQtd2VpZ2h0OiBib2xkO1xyXG4gIG1hcmdpbi10b3A6IDhweDtcclxufVxyXG5cclxuLnBvc3QtYnV0dG9uOmhvdmVyIHtcclxuICBiYWNrZ3JvdW5kLWNvbG9yOiAjMjE5NjUzO1xyXG59XHJcblxyXG4vKiBGb290ZXIgU3R5bGVzICovXHJcbi5mb290ZXIge1xyXG4gIGhlaWdodDogMTAlO1xyXG4gIGJhY2tncm91bmQtY29sb3I6ICMyYzNlNTA7XHJcbiAgY29sb3I6IHdoaXRlO1xyXG4gIGRpc3BsYXk6IGZsZXg7XHJcbiAgYWxpZ24taXRlbXM6IGNlbnRlcjtcclxuICBqdXN0aWZ5LWNvbnRlbnQ6IGNlbnRlcjtcclxuICBnYXA6IDE1cHg7XHJcbiAgcGFkZGluZzogMCAyMHB4O1xyXG4gIGJveC1zaGFkb3c6IDAgLTJweCA1cHggcmdiYSgwLDAsMCwwLjIpO1xyXG59XHJcblxyXG4uZm9vdGVyIGJ1dHRvbiB7XHJcbiAgYmFja2dyb3VuZC1jb2xvcjogIzM0OThkYjtcclxuICBjb2xvcjogd2hpdGU7XHJcbiAgYm9yZGVyOiBub25lO1xyXG4gIHBhZGRpbmc6IDEwcHggMjBweDtcclxuICBib3JkZXItcmFkaXVzOiA0cHg7XHJcbiAgY3Vyc29yOiBwb2ludGVyO1xyXG4gIGZvbnQtd2VpZ2h0OiBib2xkO1xyXG59XHJcblxyXG4uZm9vdGVyIGJ1dHRvbjpob3ZlciB7XHJcbiAgYmFja2dyb3VuZC1jb2xvcjogIzI5ODBiOTtcclxufSJdLCJzb3VyY2VSb290IjoiIn0= */"]
  });
}

/***/ },

/***/ 7439
/*!***********************************************!*\
  !*** ./src/app/game-page/game-page.module.ts ***!
  \***********************************************/
(__unused_webpack_module, __webpack_exports__, __webpack_require__) {

__webpack_require__.r(__webpack_exports__);
/* harmony export */ __webpack_require__.d(__webpack_exports__, {
/* harmony export */   GamePageModule: () => (/* binding */ GamePageModule)
/* harmony export */ });
/* harmony import */ var _angular_common__WEBPACK_IMPORTED_MODULE_0__ = __webpack_require__(/*! @angular/common */ 9748);
/* harmony import */ var _angular_forms__WEBPACK_IMPORTED_MODULE_1__ = __webpack_require__(/*! @angular/forms */ 4456);
/* harmony import */ var primeng_inputnumber__WEBPACK_IMPORTED_MODULE_2__ = __webpack_require__(/*! primeng/inputnumber */ 1759);
/* harmony import */ var _game_page_component__WEBPACK_IMPORTED_MODULE_3__ = __webpack_require__(/*! ./game-page.component */ 6227);
/* harmony import */ var _game_header_footer_game_header_footer_module__WEBPACK_IMPORTED_MODULE_4__ = __webpack_require__(/*! ./game-header-footer/game-header-footer.module */ 1778);
/* harmony import */ var _shared_card_area_card_area_module__WEBPACK_IMPORTED_MODULE_5__ = __webpack_require__(/*! ../shared/card-area/card-area.module */ 7487);
/* harmony import */ var _shared_card_detail_viewer_card_detail_viewer_module__WEBPACK_IMPORTED_MODULE_6__ = __webpack_require__(/*! ../shared/card-detail-viewer/card-detail-viewer.module */ 5571);
/* harmony import */ var _angular_core__WEBPACK_IMPORTED_MODULE_7__ = __webpack_require__(/*! @angular/core */ 6124);
/* harmony import */ var _angular_core__WEBPACK_IMPORTED_MODULE_8__ = __webpack_require__(/*! @angular/core */ 4363);








class GamePageModule {
  static ɵfac = function GamePageModule_Factory(__ngFactoryType__) {
    return new (__ngFactoryType__ || GamePageModule)();
  };
  static ɵmod = /*@__PURE__*/_angular_core__WEBPACK_IMPORTED_MODULE_7__["ɵɵdefineNgModule"]({
    type: GamePageModule
  });
  static ɵinj = /*@__PURE__*/_angular_core__WEBPACK_IMPORTED_MODULE_8__["ɵɵdefineInjector"]({
    imports: [_angular_common__WEBPACK_IMPORTED_MODULE_0__.CommonModule, _angular_forms__WEBPACK_IMPORTED_MODULE_1__.FormsModule, primeng_inputnumber__WEBPACK_IMPORTED_MODULE_2__.InputNumberModule, _game_header_footer_game_header_footer_module__WEBPACK_IMPORTED_MODULE_4__.GameHeaderFooterModule, _shared_card_area_card_area_module__WEBPACK_IMPORTED_MODULE_5__.CardAreaModule, _shared_card_detail_viewer_card_detail_viewer_module__WEBPACK_IMPORTED_MODULE_6__.CardDetailViewerModule]
  });
}
(function () {
  (typeof ngJitMode === "undefined" || ngJitMode) && _angular_core__WEBPACK_IMPORTED_MODULE_7__["ɵɵsetNgModuleScope"](GamePageModule, {
    declarations: [_game_page_component__WEBPACK_IMPORTED_MODULE_3__.GamePageComponent],
    imports: [_angular_common__WEBPACK_IMPORTED_MODULE_0__.CommonModule, _angular_forms__WEBPACK_IMPORTED_MODULE_1__.FormsModule, primeng_inputnumber__WEBPACK_IMPORTED_MODULE_2__.InputNumberModule, _game_header_footer_game_header_footer_module__WEBPACK_IMPORTED_MODULE_4__.GameHeaderFooterModule, _shared_card_area_card_area_module__WEBPACK_IMPORTED_MODULE_5__.CardAreaModule, _shared_card_detail_viewer_card_detail_viewer_module__WEBPACK_IMPORTED_MODULE_6__.CardDetailViewerModule],
    exports: [_game_page_component__WEBPACK_IMPORTED_MODULE_3__.GamePageComponent]
  });
})();

/***/ },

/***/ 9974
/*!***********************************!*\
  !*** ./src/app/home.component.ts ***!
  \***********************************/
(__unused_webpack_module, __webpack_exports__, __webpack_require__) {

__webpack_require__.r(__webpack_exports__);
/* harmony export */ __webpack_require__.d(__webpack_exports__, {
/* harmony export */   HomeComponent: () => (/* binding */ HomeComponent)
/* harmony export */ });
/* harmony import */ var _angular_core__WEBPACK_IMPORTED_MODULE_0__ = __webpack_require__(/*! @angular/core */ 6124);
/* harmony import */ var _shared_header_footer_header_footer_component__WEBPACK_IMPORTED_MODULE_1__ = __webpack_require__(/*! ./shared/header-footer/header-footer.component */ 2012);
/* harmony import */ var _angular_router__WEBPACK_IMPORTED_MODULE_2__ = __webpack_require__(/*! @angular/router */ 6264);



class HomeComponent {
  static ɵfac = function HomeComponent_Factory(__ngFactoryType__) {
    return new (__ngFactoryType__ || HomeComponent)();
  };
  static ɵcmp = /*@__PURE__*/_angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵdefineComponent"]({
    type: HomeComponent,
    selectors: [["app-home"]],
    standalone: false,
    decls: 40,
    vars: 0,
    consts: [[1, "main-content"], [1, "features"], ["type", "button", "routerLink", "/cmdgame", "title", "Starts a new match with the decks currently assigned to the four players", 1, "start-game-button"], ["routerLink", "/cmdgame"], ["routerLink", "/deckassignment"], ["href", "https://scryfall.com/", "target", "_blank"], ["href", "https://moxfield.com/", "target", "_blank"], ["routerLink", "/database-overview"]],
    template: function HomeComponent_Template(rf, ctx) {
      if (rf & 1) {
        _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵelement"](0, "app-header-footer");
        _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵelementStart"](1, "main", 0)(2, "h2");
        _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵtext"](3, "Welcome to Commander Simulator");
        _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵelementEnd"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵelementStart"](4, "p");
        _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵtext"](5, "This application simulates Magic: The Gathering Commander games with 4 players.");
        _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵelementEnd"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵelementStart"](6, "div", 1)(7, "h3");
        _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵtext"](8, "Features:");
        _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵelementEnd"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵelementStart"](9, "ul")(10, "li");
        _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵtext"](11, "Track 4 players' life points, hands, graveyards, and battlefields");
        _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵelementEnd"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵelementStart"](12, "li");
        _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵtext"](13, "Manage lands and mana resources");
        _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵelementEnd"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵelementStart"](14, "li");
        _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵtext"](15, "Display battlefield cards in a scrollable list with search functionality");
        _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵelementEnd"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵelementStart"](16, "li");
        _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵtext"](17, "API access control for human vs AI player interactions");
        _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵelementEnd"]()()();
        _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵelementStart"](18, "p");
        _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵtext"](19, "Click on \"Game\" in the navigation to access the main game interface.");
        _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵelementEnd"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵelementStart"](20, "button", 2);
        _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵtext"](21, " Start fresh Game ");
        _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵelementEnd"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵelementStart"](22, "h3");
        _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵtext"](23, "Useful Links:");
        _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵelementEnd"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵelementStart"](24, "ul")(25, "li")(26, "a", 3);
        _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵtext"](27, "Play Game");
        _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵelementEnd"]()();
        _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵelementStart"](28, "li")(29, "a", 4);
        _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵtext"](30, "Assign player decks");
        _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵelementEnd"]()();
        _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵelementStart"](31, "li")(32, "a", 5);
        _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵtext"](33, "Scryfall - Magic Card Database");
        _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵelementEnd"]()();
        _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵelementStart"](34, "li")(35, "a", 6);
        _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵtext"](36, "Moxfield - Deck Building Tool");
        _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵelementEnd"]()();
        _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵelementStart"](37, "li")(38, "a", 7);
        _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵtext"](39, "Database Overview");
        _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵelementEnd"]()()()();
      }
    },
    dependencies: [_shared_header_footer_header_footer_component__WEBPACK_IMPORTED_MODULE_1__.HeaderFooterComponent, _angular_router__WEBPACK_IMPORTED_MODULE_2__.RouterLink],
    styles: ["\n.app-navigation[_ngcontent-%COMP%] {\n  background-color: #2c3e50;\n  padding: 0.5rem 1rem;\n  display: flex;\n  align-items: center;\n}\n\n.app-title[_ngcontent-%COMP%] {\n  color: white;\n  font-size: 1.25rem;\n  font-weight: bold;\n  white-space: nowrap;\n}\n\n.nav-spacer[_ngcontent-%COMP%] {\n  flex: 1 1 auto;\n}\n\n.app-navigation[_ngcontent-%COMP%]   a[_ngcontent-%COMP%] {\n  color: white;\n  text-decoration: none;\n  margin-left: 1rem;\n  padding: 0.5rem 1rem;\n  border-radius: 4px;\n  transition: background-color 0.3s;\n}\n\n.app-navigation[_ngcontent-%COMP%]   a[_ngcontent-%COMP%]:hover {\n  background-color: #34495e;\n}\n\n.nav-menu[_ngcontent-%COMP%] {\n  position: relative;\n  margin-left: 1rem;\n}\n\n.nav-menu-button[_ngcontent-%COMP%] {\n  padding: 0.5rem 1rem;\n  border: 0;\n  border-radius: 4px;\n  background: transparent;\n  color: white;\n  cursor: pointer;\n  font: inherit;\n}\n\n.nav-menu-button[_ngcontent-%COMP%]:hover {\n  background-color: #34495e;\n}\n\n.nav-menu-items[_ngcontent-%COMP%] {\n  position: absolute;\n  top: 100%;\n  left: 0;\n  z-index: 20;\n  display: flex;\n  flex-direction: column;\n  min-width: 12rem;\n  padding: 0.25rem;\n  border-radius: 4px;\n  background-color: #2c3e50;\n  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.35);\n}\n\n.nav-menu-items[_ngcontent-%COMP%]   a[_ngcontent-%COMP%] {\n  margin-left: 0;\n  white-space: nowrap;\n}\n\n.theme-toggle[_ngcontent-%COMP%] {\n  margin-left: 1rem;\n  padding: 0.5rem 0.75rem;\n  border: 0;\n  border-radius: 4px;\n  background-color: #3498db;\n  color: white;\n  cursor: pointer;\n  font-size: 1rem;\n}\n\n.theme-toggle[_ngcontent-%COMP%]:hover {\n  background-color: #2980b9;\n}\n\n.app-header[_ngcontent-%COMP%] {\n  background-color: #2c3e50;\n  color: white;\n  padding: 1rem;\n  display: flex;\n  justify-content: space-between;\n  align-items: center;\n}\n\n.app-header[_ngcontent-%COMP%]   h1[_ngcontent-%COMP%] {\n  margin: 0;\n}\n\n.app-header[_ngcontent-%COMP%]   nav[_ngcontent-%COMP%]   a[_ngcontent-%COMP%] {\n  color: white;\n  text-decoration: none;\n  margin-left: 1rem;\n  padding: 0.5rem 1rem;\n  border-radius: 4px;\n  transition: background-color 0.3s;\n}\n\n.app-header[_ngcontent-%COMP%]   nav[_ngcontent-%COMP%]   a[_ngcontent-%COMP%]:hover {\n  background-color: #34495e;\n}\n\n.main-content[_ngcontent-%COMP%] {\n  padding: 2rem;\n  max-width: 1200px;\n  margin: 0 auto;\n}\n\n.start-game-button[_ngcontent-%COMP%] {\n  margin: 0.5rem 0 1.5rem;\n  padding: 0.8rem 1.6rem;\n  border: 0;\n  border-radius: 6px;\n  background-color: #2563a6;\n  color: #fff;\n  font-size: 1.1rem;\n  font-weight: 600;\n  cursor: pointer;\n}\n\n.start-game-button[_ngcontent-%COMP%]:hover {\n  background-color: #1d4f85;\n}\n\n.features[_ngcontent-%COMP%]   ul[_ngcontent-%COMP%] {\n  margin: 1rem 0;\n  padding-left: 2rem;\n}\n\n.features[_ngcontent-%COMP%]   li[_ngcontent-%COMP%] {\n  margin-bottom: 0.5rem;\n}\n\n.app-footer[_ngcontent-%COMP%] {\n  background-color: #2c3e50;\n  color: white;\n  text-align: center;\n  padding: 1rem;\n  position: fixed;\n  bottom: 0;\n  width: 100%;\n  height: 40px;\n}\n/*# sourceMappingURL=data:application/json;base64,eyJ2ZXJzaW9uIjozLCJzb3VyY2VzIjpbImFwcC5jb21wb25lbnQuc2NzcyJdLCJuYW1lcyI6W10sIm1hcHBpbmdzIjoiQUFBQSw0QkFBQTtBQUVBO0VBQ0UseUJBQUE7RUFDQSxvQkFBQTtFQUNBLGFBQUE7RUFDQSxtQkFBQTtBQUFGOztBQUdBO0VBQ0UsWUFBQTtFQUNBLGtCQUFBO0VBQ0EsaUJBQUE7RUFDQSxtQkFBQTtBQUFGOztBQUdBO0VBQ0UsY0FBQTtBQUFGOztBQUdBO0VBQ0UsWUFBQTtFQUNBLHFCQUFBO0VBQ0EsaUJBQUE7RUFDQSxvQkFBQTtFQUNBLGtCQUFBO0VBQ0EsaUNBQUE7QUFBRjs7QUFHQTtFQUNFLHlCQUFBO0FBQUY7O0FBR0E7RUFDRSxrQkFBQTtFQUNBLGlCQUFBO0FBQUY7O0FBR0E7RUFDRSxvQkFBQTtFQUNBLFNBQUE7RUFDQSxrQkFBQTtFQUNBLHVCQUFBO0VBQ0EsWUFBQTtFQUNBLGVBQUE7RUFDQSxhQUFBO0FBQUY7O0FBR0E7RUFDRSx5QkFBQTtBQUFGOztBQUdBO0VBQ0Usa0JBQUE7RUFDQSxTQUFBO0VBQ0EsT0FBQTtFQUNBLFdBQUE7RUFDQSxhQUFBO0VBQ0Esc0JBQUE7RUFDQSxnQkFBQTtFQUNBLGdCQUFBO0VBQ0Esa0JBQUE7RUFDQSx5QkFBQTtFQUNBLDBDQUFBO0FBQUY7O0FBR0E7RUFDRSxjQUFBO0VBQ0EsbUJBQUE7QUFBRjs7QUFHQTtFQUNFLGlCQUFBO0VBQ0EsdUJBQUE7RUFDQSxTQUFBO0VBQ0Esa0JBQUE7RUFDQSx5QkFBQTtFQUNBLFlBQUE7RUFDQSxlQUFBO0VBQ0EsZUFBQTtBQUFGOztBQUdBO0VBQ0UseUJBQUE7QUFBRjs7QUFHQTtFQUNFLHlCQUFBO0VBQ0EsWUFBQTtFQUNBLGFBQUE7RUFDQSxhQUFBO0VBQ0EsOEJBQUE7RUFDQSxtQkFBQTtBQUFGOztBQUdBO0VBQ0UsU0FBQTtBQUFGOztBQUdBO0VBQ0UsWUFBQTtFQUNBLHFCQUFBO0VBQ0EsaUJBQUE7RUFDQSxvQkFBQTtFQUNBLGtCQUFBO0VBQ0EsaUNBQUE7QUFBRjs7QUFHQTtFQUNFLHlCQUFBO0FBQUY7O0FBR0E7RUFDRSxhQUFBO0VBQ0EsaUJBQUE7RUFDQSxjQUFBO0FBQUY7O0FBR0E7RUFDRSx1QkFBQTtFQUNBLHNCQUFBO0VBQ0EsU0FBQTtFQUNBLGtCQUFBO0VBQ0EseUJBQUE7RUFDQSxXQUFBO0VBQ0EsaUJBQUE7RUFDQSxnQkFBQTtFQUNBLGVBQUE7QUFBRjs7QUFHQTtFQUNFLHlCQUFBO0FBQUY7O0FBR0E7RUFDRSxjQUFBO0VBQ0Esa0JBQUE7QUFBRjs7QUFHQTtFQUNFLHFCQUFBO0FBQUY7O0FBR0E7RUFDRSx5QkFBQTtFQUNBLFlBQUE7RUFDQSxrQkFBQTtFQUNBLGFBQUE7RUFDQSxlQUFBO0VBQ0EsU0FBQTtFQUNBLFdBQUE7RUFDQSxZQUFBO0FBQUYiLCJmaWxlIjoiYXBwLmNvbXBvbmVudC5zY3NzIiwic291cmNlc0NvbnRlbnQiOlsiLyogTWFpbiBBcHBsaWNhdGlvbiBTdHlsZXMgKi9cclxuXHJcbi5hcHAtbmF2aWdhdGlvbiB7XHJcbiAgYmFja2dyb3VuZC1jb2xvcjogIzJjM2U1MDtcclxuICBwYWRkaW5nOiAwLjVyZW0gMXJlbTtcclxuICBkaXNwbGF5OiBmbGV4O1xyXG4gIGFsaWduLWl0ZW1zOiBjZW50ZXI7XHJcbn1cclxuXHJcbi5hcHAtdGl0bGUge1xyXG4gIGNvbG9yOiB3aGl0ZTtcclxuICBmb250LXNpemU6IDEuMjVyZW07XHJcbiAgZm9udC13ZWlnaHQ6IGJvbGQ7XHJcbiAgd2hpdGUtc3BhY2U6IG5vd3JhcDtcclxufVxyXG5cclxuLm5hdi1zcGFjZXIge1xyXG4gIGZsZXg6IDEgMSBhdXRvO1xyXG59XHJcblxyXG4uYXBwLW5hdmlnYXRpb24gYSB7XHJcbiAgY29sb3I6IHdoaXRlO1xyXG4gIHRleHQtZGVjb3JhdGlvbjogbm9uZTtcclxuICBtYXJnaW4tbGVmdDogMXJlbTtcclxuICBwYWRkaW5nOiAwLjVyZW0gMXJlbTtcclxuICBib3JkZXItcmFkaXVzOiA0cHg7XHJcbiAgdHJhbnNpdGlvbjogYmFja2dyb3VuZC1jb2xvciAwLjNzO1xyXG59XHJcblxyXG4uYXBwLW5hdmlnYXRpb24gYTpob3ZlciB7XHJcbiAgYmFja2dyb3VuZC1jb2xvcjogIzM0NDk1ZTtcclxufVxyXG5cclxuLm5hdi1tZW51IHtcclxuICBwb3NpdGlvbjogcmVsYXRpdmU7XHJcbiAgbWFyZ2luLWxlZnQ6IDFyZW07XHJcbn1cclxuXHJcbi5uYXYtbWVudS1idXR0b24ge1xyXG4gIHBhZGRpbmc6IDAuNXJlbSAxcmVtO1xyXG4gIGJvcmRlcjogMDtcclxuICBib3JkZXItcmFkaXVzOiA0cHg7XHJcbiAgYmFja2dyb3VuZDogdHJhbnNwYXJlbnQ7XHJcbiAgY29sb3I6IHdoaXRlO1xyXG4gIGN1cnNvcjogcG9pbnRlcjtcclxuICBmb250OiBpbmhlcml0O1xyXG59XHJcblxyXG4ubmF2LW1lbnUtYnV0dG9uOmhvdmVyIHtcclxuICBiYWNrZ3JvdW5kLWNvbG9yOiAjMzQ0OTVlO1xyXG59XHJcblxyXG4ubmF2LW1lbnUtaXRlbXMge1xyXG4gIHBvc2l0aW9uOiBhYnNvbHV0ZTtcclxuICB0b3A6IDEwMCU7XHJcbiAgbGVmdDogMDtcclxuICB6LWluZGV4OiAyMDtcclxuICBkaXNwbGF5OiBmbGV4O1xyXG4gIGZsZXgtZGlyZWN0aW9uOiBjb2x1bW47XHJcbiAgbWluLXdpZHRoOiAxMnJlbTtcclxuICBwYWRkaW5nOiAwLjI1cmVtO1xyXG4gIGJvcmRlci1yYWRpdXM6IDRweDtcclxuICBiYWNrZ3JvdW5kLWNvbG9yOiAjMmMzZTUwO1xyXG4gIGJveC1zaGFkb3c6IDAgNHB4IDEycHggcmdiYSgwLCAwLCAwLCAwLjM1KTtcclxufVxyXG5cclxuLm5hdi1tZW51LWl0ZW1zIGEge1xyXG4gIG1hcmdpbi1sZWZ0OiAwO1xyXG4gIHdoaXRlLXNwYWNlOiBub3dyYXA7XHJcbn1cclxuXHJcbi50aGVtZS10b2dnbGUge1xyXG4gIG1hcmdpbi1sZWZ0OiAxcmVtO1xyXG4gIHBhZGRpbmc6IDAuNXJlbSAwLjc1cmVtO1xyXG4gIGJvcmRlcjogMDtcclxuICBib3JkZXItcmFkaXVzOiA0cHg7XHJcbiAgYmFja2dyb3VuZC1jb2xvcjogIzM0OThkYjtcclxuICBjb2xvcjogd2hpdGU7XHJcbiAgY3Vyc29yOiBwb2ludGVyO1xyXG4gIGZvbnQtc2l6ZTogMXJlbTtcclxufVxyXG5cclxuLnRoZW1lLXRvZ2dsZTpob3ZlciB7XHJcbiAgYmFja2dyb3VuZC1jb2xvcjogIzI5ODBiOTtcclxufVxyXG5cclxuLmFwcC1oZWFkZXIge1xyXG4gIGJhY2tncm91bmQtY29sb3I6ICMyYzNlNTA7XHJcbiAgY29sb3I6IHdoaXRlO1xyXG4gIHBhZGRpbmc6IDFyZW07XHJcbiAgZGlzcGxheTogZmxleDtcclxuICBqdXN0aWZ5LWNvbnRlbnQ6IHNwYWNlLWJldHdlZW47XHJcbiAgYWxpZ24taXRlbXM6IGNlbnRlcjtcclxufVxyXG5cclxuLmFwcC1oZWFkZXIgaDEge1xyXG4gIG1hcmdpbjogMDtcclxufVxyXG5cclxuLmFwcC1oZWFkZXIgbmF2IGEge1xyXG4gIGNvbG9yOiB3aGl0ZTtcclxuICB0ZXh0LWRlY29yYXRpb246IG5vbmU7XHJcbiAgbWFyZ2luLWxlZnQ6IDFyZW07XHJcbiAgcGFkZGluZzogMC41cmVtIDFyZW07XHJcbiAgYm9yZGVyLXJhZGl1czogNHB4O1xyXG4gIHRyYW5zaXRpb246IGJhY2tncm91bmQtY29sb3IgMC4zcztcclxufVxyXG5cclxuLmFwcC1oZWFkZXIgbmF2IGE6aG92ZXIge1xyXG4gIGJhY2tncm91bmQtY29sb3I6ICMzNDQ5NWU7XHJcbn1cclxuXHJcbi5tYWluLWNvbnRlbnQge1xyXG4gIHBhZGRpbmc6IDJyZW07XHJcbiAgbWF4LXdpZHRoOiAxMjAwcHg7XHJcbiAgbWFyZ2luOiAwIGF1dG87XHJcbn1cclxuXHJcbi5zdGFydC1nYW1lLWJ1dHRvbiB7XHJcbiAgbWFyZ2luOiAwLjVyZW0gMCAxLjVyZW07XHJcbiAgcGFkZGluZzogMC44cmVtIDEuNnJlbTtcclxuICBib3JkZXI6IDA7XHJcbiAgYm9yZGVyLXJhZGl1czogNnB4O1xyXG4gIGJhY2tncm91bmQtY29sb3I6ICMyNTYzYTY7XHJcbiAgY29sb3I6ICNmZmY7XHJcbiAgZm9udC1zaXplOiAxLjFyZW07XHJcbiAgZm9udC13ZWlnaHQ6IDYwMDtcclxuICBjdXJzb3I6IHBvaW50ZXI7XHJcbn1cclxuXHJcbi5zdGFydC1nYW1lLWJ1dHRvbjpob3ZlciB7XHJcbiAgYmFja2dyb3VuZC1jb2xvcjogIzFkNGY4NTtcclxufVxyXG5cclxuLmZlYXR1cmVzIHVsIHtcclxuICBtYXJnaW46IDFyZW0gMDtcclxuICBwYWRkaW5nLWxlZnQ6IDJyZW07XHJcbn1cclxuXHJcbi5mZWF0dXJlcyBsaSB7XHJcbiAgbWFyZ2luLWJvdHRvbTogMC41cmVtO1xyXG59XHJcblxyXG4uYXBwLWZvb3RlciB7XHJcbiAgYmFja2dyb3VuZC1jb2xvcjogIzJjM2U1MDtcclxuICBjb2xvcjogd2hpdGU7XHJcbiAgdGV4dC1hbGlnbjogY2VudGVyO1xyXG4gIHBhZGRpbmc6IDFyZW07XHJcbiAgcG9zaXRpb246IGZpeGVkO1xyXG4gIGJvdHRvbTogMDtcclxuICB3aWR0aDogMTAwJTtcclxuICBoZWlnaHQ6IDQwcHg7XHJcbn0iXX0= */\n/*# sourceMappingURL=data:application/json;charset=utf-8;base64,eyJ2ZXJzaW9uIjozLCJzb3VyY2VzIjpbIndlYnBhY2s6Ly8uL3NyYy9hcHAvYXBwLmNvbXBvbmVudC5zY3NzIl0sIm5hbWVzIjpbXSwibWFwcGluZ3MiOiJBQUFBLDRCQUFBO0FBRUE7RUFDRSx5QkFBQTtFQUNBLG9CQUFBO0VBQ0EsYUFBQTtFQUNBLG1CQUFBO0FBQUY7O0FBR0E7RUFDRSxZQUFBO0VBQ0Esa0JBQUE7RUFDQSxpQkFBQTtFQUNBLG1CQUFBO0FBQUY7O0FBR0E7RUFDRSxjQUFBO0FBQUY7O0FBR0E7RUFDRSxZQUFBO0VBQ0EscUJBQUE7RUFDQSxpQkFBQTtFQUNBLG9CQUFBO0VBQ0Esa0JBQUE7RUFDQSxpQ0FBQTtBQUFGOztBQUdBO0VBQ0UseUJBQUE7QUFBRjs7QUFHQTtFQUNFLGtCQUFBO0VBQ0EsaUJBQUE7QUFBRjs7QUFHQTtFQUNFLG9CQUFBO0VBQ0EsU0FBQTtFQUNBLGtCQUFBO0VBQ0EsdUJBQUE7RUFDQSxZQUFBO0VBQ0EsZUFBQTtFQUNBLGFBQUE7QUFBRjs7QUFHQTtFQUNFLHlCQUFBO0FBQUY7O0FBR0E7RUFDRSxrQkFBQTtFQUNBLFNBQUE7RUFDQSxPQUFBO0VBQ0EsV0FBQTtFQUNBLGFBQUE7RUFDQSxzQkFBQTtFQUNBLGdCQUFBO0VBQ0EsZ0JBQUE7RUFDQSxrQkFBQTtFQUNBLHlCQUFBO0VBQ0EsMENBQUE7QUFBRjs7QUFHQTtFQUNFLGNBQUE7RUFDQSxtQkFBQTtBQUFGOztBQUdBO0VBQ0UsaUJBQUE7RUFDQSx1QkFBQTtFQUNBLFNBQUE7RUFDQSxrQkFBQTtFQUNBLHlCQUFBO0VBQ0EsWUFBQTtFQUNBLGVBQUE7RUFDQSxlQUFBO0FBQUY7O0FBR0E7RUFDRSx5QkFBQTtBQUFGOztBQUdBO0VBQ0UseUJBQUE7RUFDQSxZQUFBO0VBQ0EsYUFBQTtFQUNBLGFBQUE7RUFDQSw4QkFBQTtFQUNBLG1CQUFBO0FBQUY7O0FBR0E7RUFDRSxTQUFBO0FBQUY7O0FBR0E7RUFDRSxZQUFBO0VBQ0EscUJBQUE7RUFDQSxpQkFBQTtFQUNBLG9CQUFBO0VBQ0Esa0JBQUE7RUFDQSxpQ0FBQTtBQUFGOztBQUdBO0VBQ0UseUJBQUE7QUFBRjs7QUFHQTtFQUNFLGFBQUE7RUFDQSxpQkFBQTtFQUNBLGNBQUE7QUFBRjs7QUFHQTtFQUNFLHVCQUFBO0VBQ0Esc0JBQUE7RUFDQSxTQUFBO0VBQ0Esa0JBQUE7RUFDQSx5QkFBQTtFQUNBLFdBQUE7RUFDQSxpQkFBQTtFQUNBLGdCQUFBO0VBQ0EsZUFBQTtBQUFGOztBQUdBO0VBQ0UseUJBQUE7QUFBRjs7QUFHQTtFQUNFLGNBQUE7RUFDQSxrQkFBQTtBQUFGOztBQUdBO0VBQ0UscUJBQUE7QUFBRjs7QUFHQTtFQUNFLHlCQUFBO0VBQ0EsWUFBQTtFQUNBLGtCQUFBO0VBQ0EsYUFBQTtFQUNBLGVBQUE7RUFDQSxTQUFBO0VBQ0EsV0FBQTtFQUNBLFlBQUE7QUFBRjtBQUNBLDQ1S0FBNDVLIiwic291cmNlc0NvbnRlbnQiOlsiLyogTWFpbiBBcHBsaWNhdGlvbiBTdHlsZXMgKi9cclxuXHJcbi5hcHAtbmF2aWdhdGlvbiB7XHJcbiAgYmFja2dyb3VuZC1jb2xvcjogIzJjM2U1MDtcclxuICBwYWRkaW5nOiAwLjVyZW0gMXJlbTtcclxuICBkaXNwbGF5OiBmbGV4O1xyXG4gIGFsaWduLWl0ZW1zOiBjZW50ZXI7XHJcbn1cclxuXHJcbi5hcHAtdGl0bGUge1xyXG4gIGNvbG9yOiB3aGl0ZTtcclxuICBmb250LXNpemU6IDEuMjVyZW07XHJcbiAgZm9udC13ZWlnaHQ6IGJvbGQ7XHJcbiAgd2hpdGUtc3BhY2U6IG5vd3JhcDtcclxufVxyXG5cclxuLm5hdi1zcGFjZXIge1xyXG4gIGZsZXg6IDEgMSBhdXRvO1xyXG59XHJcblxyXG4uYXBwLW5hdmlnYXRpb24gYSB7XHJcbiAgY29sb3I6IHdoaXRlO1xyXG4gIHRleHQtZGVjb3JhdGlvbjogbm9uZTtcclxuICBtYXJnaW4tbGVmdDogMXJlbTtcclxuICBwYWRkaW5nOiAwLjVyZW0gMXJlbTtcclxuICBib3JkZXItcmFkaXVzOiA0cHg7XHJcbiAgdHJhbnNpdGlvbjogYmFja2dyb3VuZC1jb2xvciAwLjNzO1xyXG59XHJcblxyXG4uYXBwLW5hdmlnYXRpb24gYTpob3ZlciB7XHJcbiAgYmFja2dyb3VuZC1jb2xvcjogIzM0NDk1ZTtcclxufVxyXG5cclxuLm5hdi1tZW51IHtcclxuICBwb3NpdGlvbjogcmVsYXRpdmU7XHJcbiAgbWFyZ2luLWxlZnQ6IDFyZW07XHJcbn1cclxuXHJcbi5uYXYtbWVudS1idXR0b24ge1xyXG4gIHBhZGRpbmc6IDAuNXJlbSAxcmVtO1xyXG4gIGJvcmRlcjogMDtcclxuICBib3JkZXItcmFkaXVzOiA0cHg7XHJcbiAgYmFja2dyb3VuZDogdHJhbnNwYXJlbnQ7XHJcbiAgY29sb3I6IHdoaXRlO1xyXG4gIGN1cnNvcjogcG9pbnRlcjtcclxuICBmb250OiBpbmhlcml0O1xyXG59XHJcblxyXG4ubmF2LW1lbnUtYnV0dG9uOmhvdmVyIHtcclxuICBiYWNrZ3JvdW5kLWNvbG9yOiAjMzQ0OTVlO1xyXG59XHJcblxyXG4ubmF2LW1lbnUtaXRlbXMge1xyXG4gIHBvc2l0aW9uOiBhYnNvbHV0ZTtcclxuICB0b3A6IDEwMCU7XHJcbiAgbGVmdDogMDtcclxuICB6LWluZGV4OiAyMDtcclxuICBkaXNwbGF5OiBmbGV4O1xyXG4gIGZsZXgtZGlyZWN0aW9uOiBjb2x1bW47XHJcbiAgbWluLXdpZHRoOiAxMnJlbTtcclxuICBwYWRkaW5nOiAwLjI1cmVtO1xyXG4gIGJvcmRlci1yYWRpdXM6IDRweDtcclxuICBiYWNrZ3JvdW5kLWNvbG9yOiAjMmMzZTUwO1xyXG4gIGJveC1zaGFkb3c6IDAgNHB4IDEycHggcmdiYSgwLCAwLCAwLCAwLjM1KTtcclxufVxyXG5cclxuLm5hdi1tZW51LWl0ZW1zIGEge1xyXG4gIG1hcmdpbi1sZWZ0OiAwO1xyXG4gIHdoaXRlLXNwYWNlOiBub3dyYXA7XHJcbn1cclxuXHJcbi50aGVtZS10b2dnbGUge1xyXG4gIG1hcmdpbi1sZWZ0OiAxcmVtO1xyXG4gIHBhZGRpbmc6IDAuNXJlbSAwLjc1cmVtO1xyXG4gIGJvcmRlcjogMDtcclxuICBib3JkZXItcmFkaXVzOiA0cHg7XHJcbiAgYmFja2dyb3VuZC1jb2xvcjogIzM0OThkYjtcclxuICBjb2xvcjogd2hpdGU7XHJcbiAgY3Vyc29yOiBwb2ludGVyO1xyXG4gIGZvbnQtc2l6ZTogMXJlbTtcclxufVxyXG5cclxuLnRoZW1lLXRvZ2dsZTpob3ZlciB7XHJcbiAgYmFja2dyb3VuZC1jb2xvcjogIzI5ODBiOTtcclxufVxyXG5cclxuLmFwcC1oZWFkZXIge1xyXG4gIGJhY2tncm91bmQtY29sb3I6ICMyYzNlNTA7XHJcbiAgY29sb3I6IHdoaXRlO1xyXG4gIHBhZGRpbmc6IDFyZW07XHJcbiAgZGlzcGxheTogZmxleDtcclxuICBqdXN0aWZ5LWNvbnRlbnQ6IHNwYWNlLWJldHdlZW47XHJcbiAgYWxpZ24taXRlbXM6IGNlbnRlcjtcclxufVxyXG5cclxuLmFwcC1oZWFkZXIgaDEge1xyXG4gIG1hcmdpbjogMDtcclxufVxyXG5cclxuLmFwcC1oZWFkZXIgbmF2IGEge1xyXG4gIGNvbG9yOiB3aGl0ZTtcclxuICB0ZXh0LWRlY29yYXRpb246IG5vbmU7XHJcbiAgbWFyZ2luLWxlZnQ6IDFyZW07XHJcbiAgcGFkZGluZzogMC41cmVtIDFyZW07XHJcbiAgYm9yZGVyLXJhZGl1czogNHB4O1xyXG4gIHRyYW5zaXRpb246IGJhY2tncm91bmQtY29sb3IgMC4zcztcclxufVxyXG5cclxuLmFwcC1oZWFkZXIgbmF2IGE6aG92ZXIge1xyXG4gIGJhY2tncm91bmQtY29sb3I6ICMzNDQ5NWU7XHJcbn1cclxuXHJcbi5tYWluLWNvbnRlbnQge1xyXG4gIHBhZGRpbmc6IDJyZW07XHJcbiAgbWF4LXdpZHRoOiAxMjAwcHg7XHJcbiAgbWFyZ2luOiAwIGF1dG87XHJcbn1cclxuXHJcbi5zdGFydC1nYW1lLWJ1dHRvbiB7XHJcbiAgbWFyZ2luOiAwLjVyZW0gMCAxLjVyZW07XHJcbiAgcGFkZGluZzogMC44cmVtIDEuNnJlbTtcclxuICBib3JkZXI6IDA7XHJcbiAgYm9yZGVyLXJhZGl1czogNnB4O1xyXG4gIGJhY2tncm91bmQtY29sb3I6ICMyNTYzYTY7XHJcbiAgY29sb3I6ICNmZmY7XHJcbiAgZm9udC1zaXplOiAxLjFyZW07XHJcbiAgZm9udC13ZWlnaHQ6IDYwMDtcclxuICBjdXJzb3I6IHBvaW50ZXI7XHJcbn1cclxuXHJcbi5zdGFydC1nYW1lLWJ1dHRvbjpob3ZlciB7XHJcbiAgYmFja2dyb3VuZC1jb2xvcjogIzFkNGY4NTtcclxufVxyXG5cclxuLmZlYXR1cmVzIHVsIHtcclxuICBtYXJnaW46IDFyZW0gMDtcclxuICBwYWRkaW5nLWxlZnQ6IDJyZW07XHJcbn1cclxuXHJcbi5mZWF0dXJlcyBsaSB7XHJcbiAgbWFyZ2luLWJvdHRvbTogMC41cmVtO1xyXG59XHJcblxyXG4uYXBwLWZvb3RlciB7XHJcbiAgYmFja2dyb3VuZC1jb2xvcjogIzJjM2U1MDtcclxuICBjb2xvcjogd2hpdGU7XHJcbiAgdGV4dC1hbGlnbjogY2VudGVyO1xyXG4gIHBhZGRpbmc6IDFyZW07XHJcbiAgcG9zaXRpb246IGZpeGVkO1xyXG4gIGJvdHRvbTogMDtcclxuICB3aWR0aDogMTAwJTtcclxuICBoZWlnaHQ6IDQwcHg7XHJcbn0iXSwic291cmNlUm9vdCI6IiJ9 */"]
  });
}

/***/ },

/***/ 8460
/*!***********************************!*\
  !*** ./src/app/import.service.ts ***!
  \***********************************/
(__unused_webpack_module, __webpack_exports__, __webpack_require__) {

__webpack_require__.r(__webpack_exports__);
/* harmony export */ __webpack_require__.d(__webpack_exports__, {
/* harmony export */   ImportService: () => (/* binding */ ImportService)
/* harmony export */ });
/* harmony import */ var _angular_common_http__WEBPACK_IMPORTED_MODULE_0__ = __webpack_require__(/*! @angular/common/http */ 698);
/* harmony import */ var _angular_core__WEBPACK_IMPORTED_MODULE_1__ = __webpack_require__(/*! @angular/core */ 4363);



class ImportService {
  http;
  baseUrl = 'http://localhost:8080/api/import';
  constructor(http) {
    this.http = http;
  }
  importCards(lines) {
    const params = new _angular_common_http__WEBPACK_IMPORTED_MODULE_0__.HttpParams().set('lines', lines);
    return this.http.post(`${this.baseUrl}/cards`, null, {
      params,
      responseType: 'text'
    });
  }
  importDeck(file) {
    const formData = new FormData();
    formData.append('file', file);
    return this.http.post(`${this.baseUrl}/deck`, formData, {
      responseType: 'text'
    });
  }
  getImportStats(deckImport) {
    return this.http.get(`${this.baseUrl}/statistics`, {
      params: new _angular_common_http__WEBPACK_IMPORTED_MODULE_0__.HttpParams().set('deckImport', deckImport.toString())
    });
  }
  getDatabaseOverview() {
    return this.http.get('http://localhost:8080/api/database/overview');
  }
  static ɵfac = function ImportService_Factory(__ngFactoryType__) {
    return new (__ngFactoryType__ || ImportService)(_angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵinject"](_angular_common_http__WEBPACK_IMPORTED_MODULE_0__.HttpClient));
  };
  static ɵprov = /*@__PURE__*/_angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵdefineInjectable"]({
    token: ImportService,
    factory: ImportService.ɵfac,
    providedIn: 'root'
  });
}

/***/ },

/***/ 4284
/*!***********************************!*\
  !*** ./src/app/shared.service.ts ***!
  \***********************************/
(__unused_webpack_module, __webpack_exports__, __webpack_require__) {

__webpack_require__.r(__webpack_exports__);
/* harmony export */ __webpack_require__.d(__webpack_exports__, {
/* harmony export */   SharedService: () => (/* binding */ SharedService)
/* harmony export */ });
/* harmony import */ var _angular_core__WEBPACK_IMPORTED_MODULE_0__ = __webpack_require__(/*! @angular/core */ 4363);
/* harmony import */ var _angular_common_http__WEBPACK_IMPORTED_MODULE_1__ = __webpack_require__(/*! @angular/common/http */ 698);


class SharedService {
  http;
  baseUrl = 'http://localhost:8080/api/game';
  constructor(http) {
    this.http = http;
  }
  getSaveSlots() {
    return this.http.get(this.baseUrl + '/slots');
  }
  static ɵfac = function SharedService_Factory(__ngFactoryType__) {
    return new (__ngFactoryType__ || SharedService)(_angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵinject"](_angular_common_http__WEBPACK_IMPORTED_MODULE_1__.HttpClient));
  };
  static ɵprov = /*@__PURE__*/_angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵdefineInjectable"]({
    token: SharedService,
    factory: SharedService.ɵfac,
    providedIn: 'root'
  });
}

/***/ },

/***/ 7952
/*!*********************************************************!*\
  !*** ./src/app/shared/card-area/card-area.component.ts ***!
  \*********************************************************/
(__unused_webpack_module, __webpack_exports__, __webpack_require__) {

__webpack_require__.r(__webpack_exports__);
/* harmony export */ __webpack_require__.d(__webpack_exports__, {
/* harmony export */   CardAreaComponent: () => (/* binding */ CardAreaComponent)
/* harmony export */ });
/* harmony import */ var _angular_core__WEBPACK_IMPORTED_MODULE_0__ = __webpack_require__(/*! @angular/core */ 4363);
/* harmony import */ var _entities_Card__WEBPACK_IMPORTED_MODULE_1__ = __webpack_require__(/*! ../../../entities/Card */ 2116);
/* harmony import */ var _angular_core__WEBPACK_IMPORTED_MODULE_2__ = __webpack_require__(/*! @angular/core */ 6124);
/* harmony import */ var _angular_common__WEBPACK_IMPORTED_MODULE_3__ = __webpack_require__(/*! @angular/common */ 9748);
/* harmony import */ var _angular_forms__WEBPACK_IMPORTED_MODULE_4__ = __webpack_require__(/*! @angular/forms */ 4456);
/* harmony import */ var _card_play_dialog_card_play_dialog_component__WEBPACK_IMPORTED_MODULE_5__ = __webpack_require__(/*! ../card-play-dialog/card-play-dialog.component */ 1958);






const _forTrack0 = ($index, $item) => $item.getName();
function CardAreaComponent_Conditional_6_For_9_Conditional_2_Template(rf, ctx) {
  if (rf & 1) {
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](0, "span", 14);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtext"](1);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]();
  }
  if (rf & 2) {
    const card_r4 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵnextContext"]().$implicit;
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵattribute"]("aria-label", card_r4.stackCount + " tokens stacked");
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtextInterpolate1"](" \u00D7", card_r4.stackCount, " ");
  }
}
function CardAreaComponent_Conditional_6_For_9_Conditional_3_Template(rf, ctx) {
  if (rf & 1) {
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](0, "span", 15);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtext"](1, "Foretold");
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]();
  }
}
function CardAreaComponent_Conditional_6_For_9_Conditional_4_Template(rf, ctx) {
  if (rf & 1) {
    const _r5 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵgetCurrentView"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](0, "div", 27);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵlistener"]("click", function CardAreaComponent_Conditional_6_For_9_Conditional_4_Template_div_click_0_listener($event) {
      return $event.stopPropagation();
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](1, "label")(2, "input", 28);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵlistener"]("change", function CardAreaComponent_Conditional_6_For_9_Conditional_4_Template_input_change_2_listener($event) {
      _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵrestoreView"](_r5);
      const card_r4 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵnextContext"]().$implicit;
      const ctx_r1 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵnextContext"](2);
      return _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵresetView"](ctx_r1.setFaceDown(card_r4, $event));
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtext"](3, " Face down ");
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](4, "label")(5, "input", 28);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵlistener"]("change", function CardAreaComponent_Conditional_6_For_9_Conditional_4_Template_input_change_5_listener($event) {
      _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵrestoreView"](_r5);
      const card_r4 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵnextContext"]().$implicit;
      const ctx_r1 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵnextContext"](2);
      return _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵresetView"](ctx_r1.setForetold(card_r4, $event));
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtext"](6, " Foretold ");
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]()();
  }
  if (rf & 2) {
    const card_r4 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵnextContext"]().$implicit;
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵproperty"]("checked", card_r4.faceDown);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"](3);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵproperty"]("checked", card_r4.foretold);
  }
}
function CardAreaComponent_Conditional_6_For_9_For_13_Template(rf, ctx) {
  if (rf & 1) {
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](0, "option");
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtext"](1);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]();
  }
  if (rf & 2) {
    const counter_r6 = ctx.$implicit;
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtextInterpolate2"]("", counter_r6.getName(), " (", counter_r6.getAmount(), ")");
  }
}
function CardAreaComponent_Conditional_6_For_9_For_20_Template(rf, ctx) {
  if (rf & 1) {
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](0, "option");
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtext"](1);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]();
  }
  if (rf & 2) {
    const attachedCard_r7 = ctx.$implicit;
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtextInterpolate"](attachedCard_r7.getName());
  }
}
function CardAreaComponent_Conditional_6_For_9_Conditional_22_Template(rf, ctx) {
  if (rf & 1) {
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelement"](0, "i", 26);
  }
}
function CardAreaComponent_Conditional_6_For_9_Conditional_23_span_0_Template(rf, ctx) {
  if (rf & 1) {
    const _r8 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵgetCurrentView"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](0, "span", 31);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵlistener"]("click", function CardAreaComponent_Conditional_6_For_9_Conditional_23_span_0_Template_span_click_0_listener() {
      _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵrestoreView"](_r8);
      const card_r4 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵnextContext"](2).$implicit;
      const ctx_r1 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵnextContext"](2);
      return _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵresetView"](ctx_r1.toggleRawStats(card_r4));
    })("keydown.enter", function CardAreaComponent_Conditional_6_For_9_Conditional_23_span_0_Template_span_keydown_enter_0_listener() {
      _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵrestoreView"](_r8);
      const card_r4 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵnextContext"](2).$implicit;
      const ctx_r1 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵnextContext"](2);
      return _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵresetView"](ctx_r1.toggleRawStats(card_r4));
    })("keydown.space", function CardAreaComponent_Conditional_6_For_9_Conditional_23_span_0_Template_span_keydown_space_0_listener($event) {
      _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵrestoreView"](_r8);
      const card_r4 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵnextContext"](2).$implicit;
      const ctx_r1 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵnextContext"](2);
      ctx_r1.toggleRawStats(card_r4);
      return _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵresetView"]($event.preventDefault());
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtext"](1);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]();
  }
  if (rf & 2) {
    const card_r4 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵnextContext"](2).$implicit;
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtextInterpolate2"](" ", card_r4.getPower(), " / ", card_r4.getToughness(), " ");
  }
}
function CardAreaComponent_Conditional_6_For_9_Conditional_23_span_1_Template(rf, ctx) {
  if (rf & 1) {
    const _r9 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵgetCurrentView"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](0, "span", 32);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵlistener"]("click", function CardAreaComponent_Conditional_6_For_9_Conditional_23_span_1_Template_span_click_0_listener() {
      _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵrestoreView"](_r9);
      const card_r4 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵnextContext"](2).$implicit;
      const ctx_r1 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵnextContext"](2);
      return _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵresetView"](ctx_r1.toggleRawStats(card_r4));
    })("keydown.enter", function CardAreaComponent_Conditional_6_For_9_Conditional_23_span_1_Template_span_keydown_enter_0_listener() {
      _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵrestoreView"](_r9);
      const card_r4 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵnextContext"](2).$implicit;
      const ctx_r1 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵnextContext"](2);
      return _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵresetView"](ctx_r1.toggleRawStats(card_r4));
    })("keydown.space", function CardAreaComponent_Conditional_6_For_9_Conditional_23_span_1_Template_span_keydown_space_0_listener($event) {
      _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵrestoreView"](_r9);
      const card_r4 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵnextContext"](2).$implicit;
      const ctx_r1 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵnextContext"](2);
      ctx_r1.toggleRawStats(card_r4);
      return _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵresetView"]($event.preventDefault());
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtext"](1);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]();
  }
  if (rf & 2) {
    const card_r4 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵnextContext"](2).$implicit;
    const ctx_r1 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵnextContext"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtextInterpolate2"](" ", ctx_r1.calculateFullPower(card_r4), " / ", ctx_r1.calculateFullToughness(card_r4), " ");
  }
}
function CardAreaComponent_Conditional_6_For_9_Conditional_23_Template(rf, ctx) {
  if (rf & 1) {
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtemplate"](0, CardAreaComponent_Conditional_6_For_9_Conditional_23_span_0_Template, 2, 2, "span", 29)(1, CardAreaComponent_Conditional_6_For_9_Conditional_23_span_1_Template, 2, 2, "span", 30);
  }
  if (rf & 2) {
    const card_r4 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵnextContext"]().$implicit;
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵproperty"]("ngIf", card_r4.rawStats);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵproperty"]("ngIf", !card_r4.rawStats);
  }
}
function CardAreaComponent_Conditional_6_For_9_Template(rf, ctx) {
  if (rf & 1) {
    const _r3 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵgetCurrentView"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](0, "div", 12);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵlistener"]("dragstart", function CardAreaComponent_Conditional_6_For_9_Template_div_dragstart_0_listener($event) {
      const card_r4 = _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵrestoreView"](_r3).$implicit;
      const ctx_r1 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵnextContext"](2);
      return _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵresetView"](ctx_r1.startCardDrag($event, card_r4));
    })("dragend", function CardAreaComponent_Conditional_6_For_9_Template_div_dragend_0_listener() {
      _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵrestoreView"](_r3);
      const ctx_r1 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵnextContext"](2);
      return _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵresetView"](ctx_r1.endCardDrag());
    })("click", function CardAreaComponent_Conditional_6_For_9_Template_div_click_0_listener() {
      const card_r4 = _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵrestoreView"](_r3).$implicit;
      const ctx_r1 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵnextContext"](2);
      return _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵresetView"](ctx_r1.selectCard(card_r4));
    })("keydown.enter", function CardAreaComponent_Conditional_6_For_9_Template_div_keydown_enter_0_listener() {
      const card_r4 = _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵrestoreView"](_r3).$implicit;
      const ctx_r1 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵnextContext"](2);
      return _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵresetView"](ctx_r1.selectCard(card_r4));
    })("keydown.space", function CardAreaComponent_Conditional_6_For_9_Template_div_keydown_space_0_listener($event) {
      const card_r4 = _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵrestoreView"](_r3).$implicit;
      const ctx_r1 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵnextContext"](2);
      ctx_r1.selectCard(card_r4);
      return _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵresetView"]($event.preventDefault());
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelement"](1, "input", 13);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵconditionalCreate"](2, CardAreaComponent_Conditional_6_For_9_Conditional_2_Template, 2, 2, "span", 14);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵconditionalCreate"](3, CardAreaComponent_Conditional_6_For_9_Conditional_3_Template, 2, 0, "span", 15);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵconditionalCreate"](4, CardAreaComponent_Conditional_6_For_9_Conditional_4_Template, 7, 2, "div", 16);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](5, "span", 17);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtext"](6);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](7, "div", 18);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelement"](8, "i", 19);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](9, "select", 20);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵlistener"]("click", function CardAreaComponent_Conditional_6_For_9_Template_select_click_9_listener($event) {
      return $event.stopPropagation();
    })("keydown.enter", function CardAreaComponent_Conditional_6_For_9_Template_select_keydown_enter_9_listener($event) {
      return $event.stopPropagation();
    })("keydown.space", function CardAreaComponent_Conditional_6_For_9_Template_select_keydown_space_9_listener($event) {
      return $event.stopPropagation();
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](10, "option", 21);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtext"](11);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵrepeaterCreate"](12, CardAreaComponent_Conditional_6_For_9_For_13_Template, 2, 2, "option", null, _forTrack0);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]()();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](14, "div", 22);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelement"](15, "i", 23);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](16, "select", 24);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵlistener"]("click", function CardAreaComponent_Conditional_6_For_9_Template_select_click_16_listener($event) {
      return $event.stopPropagation();
    })("keydown.enter", function CardAreaComponent_Conditional_6_For_9_Template_select_keydown_enter_16_listener($event) {
      return $event.stopPropagation();
    })("keydown.space", function CardAreaComponent_Conditional_6_For_9_Template_select_keydown_space_16_listener($event) {
      return $event.stopPropagation();
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](17, "option", 21);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtext"](18);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵrepeaterCreate"](19, CardAreaComponent_Conditional_6_For_9_For_20_Template, 2, 1, "option", null, _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵrepeaterTrackByIdentity"]);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]()();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](21, "i", 25);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵlistener"]("click", function CardAreaComponent_Conditional_6_For_9_Template_i_click_21_listener($event) {
      const card_r4 = _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵrestoreView"](_r3).$implicit;
      card_r4.tapped = !card_r4.tapped;
      return _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵresetView"]($event.stopPropagation());
    })("keydown.enter", function CardAreaComponent_Conditional_6_For_9_Template_i_keydown_enter_21_listener($event) {
      const card_r4 = _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵrestoreView"](_r3).$implicit;
      card_r4.tapped = !card_r4.tapped;
      $event.preventDefault();
      return _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵresetView"]($event.stopPropagation());
    })("keydown.space", function CardAreaComponent_Conditional_6_For_9_Template_i_keydown_space_21_listener($event) {
      const card_r4 = _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵrestoreView"](_r3).$implicit;
      card_r4.tapped = !card_r4.tapped;
      $event.preventDefault();
      return _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵresetView"]($event.stopPropagation());
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵconditionalCreate"](22, CardAreaComponent_Conditional_6_For_9_Conditional_22_Template, 1, 0, "i", 26);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵconditionalCreate"](23, CardAreaComponent_Conditional_6_For_9_Conditional_23_Template, 2, 2);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]();
  }
  if (rf & 2) {
    const card_r4 = ctx.$implicit;
    const ctx_r1 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵnextContext"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵclassProp"]("selected-card", ctx_r1.isSelected(card_r4))("attached-to-selected", ctx_r1.isAttachedToSelected(card_r4));
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵproperty"]("draggable", ctx_r1.playerId > 0);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵattribute"]("aria-label", ctx_r1.playerName ? card_r4.getName() + " owned by " + ctx_r1.playerName : card_r4.getName());
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵproperty"]("value", card_r4.getName())("title", card_r4.getName());
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵattribute"]("aria-label", "Card name: " + card_r4.getName());
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵconditional"](card_r4.isToken && card_r4.stackCount > 1 ? 2 : -1);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵconditional"](card_r4.foretold ? 3 : -1);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵconditional"](ctx_r1.areaKey === "exiled" ? 4 : -1);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵproperty"]("title", card_r4.getManaCost());
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtextInterpolate1"](" ", card_r4.getManaCost(), " ");
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"](5);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtextInterpolate1"](" ", card_r4.counters.length ? "Counters" : "No counters", " ");
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵrepeater"](card_r4.counters);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"](6);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtextInterpolate1"](" ", card_r4.attached.length ? "Attached cards" : "No attached cards", " ");
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵrepeater"](card_r4.attached);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵclassProp"]("tapped", card_r4.tapped);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵproperty"]("title", card_r4.tapped ? "tapped" : "untapped");
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵattribute"]("aria-label", card_r4.tapped ? "tapped" : "untapped");
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵconditional"](card_r4.summoningSick ? 22 : -1);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵconditional"](ctx_r1.isCreature(card_r4) ? 23 : -1);
  }
}
function CardAreaComponent_Conditional_6_Conditional_10_Template(rf, ctx) {
  if (rf & 1) {
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](0, "p", 11);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtext"](1, " No cards found. ");
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]();
  }
}
function CardAreaComponent_Conditional_6_Template(rf, ctx) {
  if (rf & 1) {
    const _r1 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵgetCurrentView"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](0, "div", 3)(1, "input", 5);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵlistener"]("input", function CardAreaComponent_Conditional_6_Template_input_input_1_listener($event) {
      _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵrestoreView"](_r1);
      const ctx_r1 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵnextContext"]();
      return _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵresetView"](ctx_r1.updateSearch($event));
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](2, "div", 6);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵlistener"]("dragover", function CardAreaComponent_Conditional_6_Template_div_dragover_2_listener($event) {
      _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵrestoreView"](_r1);
      const ctx_r1 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵnextContext"]();
      return _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵresetView"](ctx_r1.allowCardDrop($event));
    })("dragenter", function CardAreaComponent_Conditional_6_Template_div_dragenter_2_listener($event) {
      _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵrestoreView"](_r1);
      const ctx_r1 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵnextContext"]();
      return _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵresetView"](ctx_r1.enterCardDropArea($event));
    })("dragleave", function CardAreaComponent_Conditional_6_Template_div_dragleave_2_listener() {
      _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵrestoreView"](_r1);
      const ctx_r1 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵnextContext"]();
      return _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵresetView"](ctx_r1.leaveCardDropArea());
    })("drop", function CardAreaComponent_Conditional_6_Template_div_drop_2_listener($event) {
      _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵrestoreView"](_r1);
      const ctx_r1 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵnextContext"]();
      return _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵresetView"](ctx_r1.dropCard($event));
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](3, "button", 7);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵlistener"]("click", function CardAreaComponent_Conditional_6_Template_button_click_3_listener() {
      _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵrestoreView"](_r1);
      const ctx_r1 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵnextContext"]();
      return _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵresetView"](ctx_r1.openPlayDialog());
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](4, "span", 8);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtext"](5, "+");
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](6, "span", 9);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtext"](7, "Play...");
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]()();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵrepeaterCreate"](8, CardAreaComponent_Conditional_6_For_9_Template, 24, 22, "div", 10, _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵrepeaterTrackByIdentity"]);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵconditionalCreate"](10, CardAreaComponent_Conditional_6_Conditional_10_Template, 2, 0, "p", 11);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]()();
  }
  if (rf & 2) {
    const ctx_r1 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵnextContext"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵattribute"]("aria-label", "Search " + ctx_r1.areaTitle + " cards by name");
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵclassProp"]("drag-over", ctx_r1.isDragOver);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵattribute"]("aria-label", "Play a card into " + ctx_r1.areaTitle);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"](5);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵrepeater"](ctx_r1.filteredCards);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵconditional"](ctx_r1.filteredCards.length === 0 ? 10 : -1);
  }
}
function CardAreaComponent_Conditional_7_Template(rf, ctx) {
  if (rf & 1) {
    const _r10 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵgetCurrentView"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](0, "app-card-play-dialog", 33);
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵlistener"]("sourceChanged", function CardAreaComponent_Conditional_7_Template_app_card_play_dialog_sourceChanged_0_listener($event) {
      _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵrestoreView"](_r10);
      const ctx_r1 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵnextContext"]();
      return _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵresetView"](ctx_r1.onDialogSourceChanged($event));
    })("closed", function CardAreaComponent_Conditional_7_Template_app_card_play_dialog_closed_0_listener() {
      _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵrestoreView"](_r10);
      const ctx_r1 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵnextContext"]();
      return _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵresetView"](ctx_r1.closePlayDialog());
    })("submitted", function CardAreaComponent_Conditional_7_Template_app_card_play_dialog_submitted_0_listener($event) {
      _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵrestoreView"](_r10);
      const ctx_r1 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵnextContext"]();
      return _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵresetView"](ctx_r1.onDialogSubmitted($event));
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]();
  }
  if (rf & 2) {
    const ctx_r1 = _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵnextContext"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵproperty"]("areaTitle", ctx_r1.areaTitle)("areaKey", ctx_r1.areaKey)("playerId", ctx_r1.playerId)("sourceCards", ctx_r1.playFromDeck ? ctx_r1.playerDeck : ctx_r1.playerHand)("battlefieldCards", ctx_r1.battlefieldCards)("playOptionsId", ctx_r1.playOptionsId);
  }
}
class CardAreaComponent {
  static nextPlayOptionsId = 0;
  areaTitle = 'Cards';
  areaKey = 'hand';
  playerId = 0;
  playerName = '';
  cards = [];
  playerHand = [];
  playerDeck = [];
  expanded = false;
  selectedCard = null;
  battlefieldCards = [];
  cardSelected = new _angular_core__WEBPACK_IMPORTED_MODULE_0__.EventEmitter();
  cardDragStarted = new _angular_core__WEBPACK_IMPORTED_MODULE_0__.EventEmitter();
  cardDragEnded = new _angular_core__WEBPACK_IMPORTED_MODULE_0__.EventEmitter();
  cardDropped = new _angular_core__WEBPACK_IMPORTED_MODULE_0__.EventEmitter();
  cardPlayed = new _angular_core__WEBPACK_IMPORTED_MODULE_0__.EventEmitter();
  tokenCreateRequested = new _angular_core__WEBPACK_IMPORTED_MODULE_0__.EventEmitter();
  playOptionsId = `card-area-play-options-${CardAreaComponent.nextPlayOptionsId++}`;
  searchTerm = '';
  isDragOver = false;
  showPlayDialog = false;
  playCardName = '';
  playFromDeck = false;
  playAsToken = false;
  playTapped = false;
  playError = '';
  tokenMode = 'custom';
  tokenCopySource = null;
  tokenLegendary = false;
  tokenName = '';
  tokenPower = '1';
  tokenToughness = '1';
  tokenColours = [];
  tokenKeywords = [];
  tokenTypes = ['Creature'];
  tokenTemporary = false;
  tokenQuantity = 1;
  showTokenSection = false;
  tokenTypeSearch = '';
  tokenColourOptions = ['White', 'Blue', 'Black', 'Red', 'Green', 'Colourless'];
  tokenKeywordOptions = ['Flying', 'Deathtouch', 'Trample', 'Lifelink', 'Vigilance', 'Haste', 'Indestructible'];
  tokenTypeOptions = ['Creature', 'Soldier', 'Knight', 'Squirrel', 'Spirit', 'Hero', 'Bird', 'Angel'];
  get filteredTokenTypes() {
    const search = this.tokenTypeSearch.trim().toLocaleLowerCase();
    if (!search) {
      return this.tokenTypeOptions;
    }
    return this.tokenTypeOptions.filter(type => type.toLocaleLowerCase().includes(search));
  }
  get playSourceCards() {
    return this.playFromDeck ? this.playerDeck : this.playerHand;
  }
  get playCardNames() {
    return [...new Set(this.playSourceCards.map(card => card.getName()))];
  }
  get canAddSelectedCard() {
    return this.findSelectedPlayCard() !== null;
  }
  get filteredCards() {
    const searchTerm = this.searchTerm.trim().toLocaleLowerCase();
    const matches = this.cards.filter(card => card.getName().toLocaleLowerCase().includes(searchTerm));
    if (this.areaKey !== 'battlefield') {
      return matches;
    }
    const stacks = new Map();
    for (const card of matches) {
      if (!card.isToken || card.attached.length > 0) {
        stacks.set(`single:${card.gameInstanceId ?? card.getName()}`, card);
        continue;
      }
      const key = [card.getName(), card.getPower(), card.getToughness(), card.getTypes().join('|'), card.colour.join('|'), card.tapped ? 'tapped' : 'untapped', card.counters.map(c => `${c.getType()}:${c.getName()}:${c.getAmount()}`).sort().join('|')].join('§');
      const existing = stacks.get(key);
      if (existing) {
        existing.stackCount += 1;
        if (existing.gameInstanceId != null) {
          existing.stackInstanceIds.push(existing.gameInstanceId);
        }
        if (card.gameInstanceId != null) {
          existing.stackInstanceIds.push(card.gameInstanceId);
        }
      } else {
        card.stackCount = 1;
        card.stackInstanceIds = card.gameInstanceId == null ? [] : [card.gameInstanceId];
        stacks.set(key, card);
      }
    }
    return [...stacks.values()];
  }
  updateSearch(event) {
    const target = event.target;
    if (target instanceof HTMLInputElement) {
      this.searchTerm = target.value;
    }
  }
  isCreature(card) {
    return card.getTypes().some(type => type.toLocaleLowerCase() === 'creature');
  }
  selectCard(card) {
    this.cardSelected.emit(card);
  }
  toggleRawStats(card) {
    card.rawStats = !card.rawStats;
  }
  setFaceDown(card, event) {
    const input = event.target;
    card.faceDown = input.checked;
    if (!card.faceDown) {
      card.foretold = false;
    }
  }
  setForetold(card, event) {
    const input = event.target;
    card.foretold = input.checked;
    if (card.foretold) {
      card.faceDown = true;
    }
  }
  isSelected(card) {
    return this.selectedCard === card;
  }
  isAttachedToSelected(card) {
    return this.selectedCard?.attached.includes(card) ?? false;
  }
  openPlayDialog() {
    this.showPlayDialog = true;
  }
  onDialogSubmitted(submission) {
    if (submission.token) {
      this.createTokenCards(submission.token);
      this.tokenCreateRequested.emit(submission.token);
      this.cardPlayed.emit(this.areaKey);
      this.closePlayDialog();
      return;
    }
    const card = submission.card;
    if (!card) {
      return;
    }
    const sourceCards = this.playFromDeck ? this.playerDeck : this.playerHand;
    const cardIndex = sourceCards.indexOf(card);
    if (cardIndex === -1) {
      return;
    }
    sourceCards.splice(cardIndex, 1);
    this.cards.push(card);
    this.cardPlayed.emit(this.areaKey);
    this.closePlayDialog();
  }
  onDialogSourceChanged(fromDeck) {
    this.playFromDeck = fromDeck;
  }
  createTokenCards(token) {
    const source = token.copySourceInstanceId == null ? null : this.battlefieldCards.find(card => card.gameInstanceId === token.copySourceInstanceId);
    for (let i = 0; i < token.quantity; i++) {
      let tokenCard;
      if (source) {
        tokenCard = new _entities_Card__WEBPACK_IMPORTED_MODULE_1__.Card(source.getName(), source.getText(), source.getManaCost(), source.getTypes(), source.getPower(), source.getToughness());
        tokenCard.colour = [...source.colour];
        tokenCard.legendary = token.legendary;
      } else {
        tokenCard = new _entities_Card__WEBPACK_IMPORTED_MODULE_1__.Card(token.name, token.keywords.join(', '), '', token.types.length > 0 ? token.types : ['Creature'], Number(token.power), Number(token.toughness));
        tokenCard.colour = [...token.colours];
        tokenCard.legendary = token.legendary;
      }
      tokenCard.isToken = true;
      tokenCard.temporaryToken = token.temporary;
      tokenCard.tapped = false;
      if (this.areaKey === 'battlefield') {
        tokenCard.applySummoningSickness();
      }
      this.cards.push(tokenCard);
    }
  }
  toggleTokenSection() {
    this.showTokenSection = !this.showTokenSection;
  }
  onPlaySourceChanged() {
    this.playCardName = '';
    this.playError = '';
  }
  addSelectedPlayCard() {
    const card = this.findSelectedPlayCard();
    if (!card) {
      this.playError = 'Select a card name from the suggestions.';
      return;
    }
    const sourceCards = this.playSourceCards;
    const cardIndex = sourceCards.indexOf(card);
    if (cardIndex === -1) {
      this.playError = 'The selected card is no longer in the source area.';
      return;
    }
    sourceCards.splice(cardIndex, 1);
    card.isToken = this.playAsToken;
    card.tapped = this.playTapped;
    if (this.areaKey === 'battlefield') {
      card.applySummoningSickness();
    }
    this.cards.push(card);
    this.cardPlayed.emit(this.areaKey);
    this.closePlayDialog();
  }
  closePlayDialog() {
    this.showPlayDialog = false;
    this.playCardName = '';
    this.playError = '';
  }
  createToken() {
    if (this.tokenMode === 'copy' && !this.tokenCopySource) {
      this.playError = 'Select an existing battlefield card to copy.';
      return;
    }
    if (this.tokenMode === 'custom' && !this.tokenName.trim()) {
      this.playError = 'Enter a token name.';
      return;
    }
    if (!Number.isInteger(this.tokenQuantity) || this.tokenQuantity < 1 || this.tokenQuantity > 99) {
      this.playError = 'Quantity must be from 1 to 99.';
      return;
    }
    if (this.tokenMode === 'custom' && (!/^[0-9]$/.test(this.tokenPower) || !/^[0-9]$/.test(this.tokenToughness))) {
      this.playError = 'Power and toughness must be one digit.';
      return;
    }
    this.tokenCreateRequested.emit({
      playerId: this.playerId,
      copySourceInstanceId: this.tokenMode === 'copy' ? this.tokenCopySource?.gameInstanceId ?? null : null,
      legendary: this.tokenLegendary,
      name: this.tokenMode === 'custom' ? this.tokenName.trim() : '',
      power: this.tokenPower,
      toughness: this.tokenToughness,
      colours: this.tokenColours,
      keywords: this.tokenKeywords,
      types: this.tokenTypes,
      temporary: this.tokenTemporary,
      quantity: this.tokenQuantity
    });
    this.showTokenSection = false;
  }
  findSelectedPlayCard() {
    const selectedName = this.playCardName.trim();
    return selectedName ? this.playSourceCards.find(card => card.getName() === selectedName) ?? null : null;
  }
  startCardDrag(event, card) {
    if (this.playerId <= 0) {
      event.preventDefault();
      return;
    }
    if (event.dataTransfer) {
      event.dataTransfer.effectAllowed = 'move';
      event.dataTransfer.setData('text/plain', `${this.playerId}:${this.areaKey}`);
    }
    this.cardDragStarted.emit({
      card,
      playerId: this.playerId,
      area: this.areaKey
    });
  }
  endCardDrag() {
    this.cardDragEnded.emit();
  }
  allowCardDrop(event) {
    if (this.playerId <= 0) {
      return;
    }
    event.preventDefault();
    if (event.dataTransfer) {
      event.dataTransfer.dropEffect = 'move';
    }
  }
  enterCardDropArea(event) {
    if (this.playerId > 0) {
      event.preventDefault();
      this.isDragOver = true;
    }
  }
  leaveCardDropArea() {
    this.isDragOver = false;
  }
  dropCard(event) {
    event.preventDefault();
    this.isDragOver = false;
    if (this.playerId > 0) {
      this.cardDropped.emit({
        playerId: this.playerId,
        area: this.areaKey
      });
    }
  }
  calculateFullPower(card) {
    return card.getModifiedPower();
  }
  calculateFullToughness(card) {
    return card.getModifiedToughness();
  }
  static ɵfac = function CardAreaComponent_Factory(__ngFactoryType__) {
    return new (__ngFactoryType__ || CardAreaComponent)();
  };
  static ɵcmp = /*@__PURE__*/_angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵdefineComponent"]({
    type: CardAreaComponent,
    selectors: [["app-card-area"]],
    inputs: {
      areaTitle: "areaTitle",
      areaKey: "areaKey",
      playerId: "playerId",
      playerName: "playerName",
      cards: "cards",
      playerHand: "playerHand",
      playerDeck: "playerDeck",
      expanded: "expanded",
      selectedCard: "selectedCard",
      battlefieldCards: "battlefieldCards"
    },
    outputs: {
      cardSelected: "cardSelected",
      cardDragStarted: "cardDragStarted",
      cardDragEnded: "cardDragEnded",
      cardDropped: "cardDropped",
      cardPlayed: "cardPlayed",
      tokenCreateRequested: "tokenCreateRequested"
    },
    standalone: false,
    decls: 8,
    vars: 6,
    consts: [[1, "card-area"], ["type", "button", 1, "area-toggle", 3, "click"], ["aria-hidden", "true"], [1, "area-content"], [3, "areaTitle", "areaKey", "playerId", "sourceCards", "battlefieldCards", "playOptionsId"], ["type", "search", "placeholder", "Search cards by name", 1, "card-search", 3, "input"], [1, "card-strip", 3, "dragover", "dragenter", "dragleave", "drop"], ["type", "button", "title", "Play...", 1, "play-card-box", 3, "click"], ["aria-hidden", "true", 1, "play-plus-symbol"], [1, "play-card-label"], ["role", "button", "tabindex", "0", 1, "card-box", 3, "selected-card", "attached-to-selected", "draggable"], [1, "empty-message"], ["role", "button", "tabindex", "0", 1, "card-box", 3, "dragstart", "dragend", "click", "keydown.enter", "keydown.space", "draggable"], ["type", "text", "readonly", "", 1, "card-name", 3, "value", "title"], [1, "token-stack-count"], [1, "foretold-badge"], [1, "exile-flags"], [1, "mana-cost", 3, "title"], ["title", "counters", 1, "card-dropdown"], ["aria-hidden", "true", 1, "pi", "pi-database"], ["aria-label", "Counters", 3, "click", "keydown.enter", "keydown.space"], ["value", "", "selected", "", "disabled", ""], ["title", "Attached equipment and auras", 1, "card-dropdown"], ["aria-hidden", "true", 1, "pi", "pi-link"], ["aria-label", "Attached equipment and auras", 3, "click", "keydown.enter", "keydown.space"], ["role", "button", "tabindex", "0", 1, "tapped-status", "pi", "pi-arrow-up", 3, "click", "keydown.enter", "keydown.space", "title"], ["title", "summoning sick", "aria-label", "summoning sick", "role", "img", 1, "summoning-sick-status", "pi", "pi-clock"], [1, "exile-flags", 3, "click"], ["type", "checkbox", 3, "change", "checked"], ["class", "creature-stats stats-toggle", "role", "button", "tabindex", "0", "title", "Click to show stats with counters and attachments", "aria-label", "Show modified power and toughness", 3, "click", "keydown.enter", "keydown.space", 4, "ngIf"], ["class", "creature-stats-additional stats-toggle", "role", "button", "tabindex", "0", "title", "Click to show base power and toughness", "aria-label", "Show base power and toughness", 3, "click", "keydown.enter", "keydown.space", 4, "ngIf"], ["role", "button", "tabindex", "0", "title", "Click to show stats with counters and attachments", "aria-label", "Show modified power and toughness", 1, "creature-stats", "stats-toggle", 3, "click", "keydown.enter", "keydown.space"], ["role", "button", "tabindex", "0", "title", "Click to show base power and toughness", "aria-label", "Show base power and toughness", 1, "creature-stats-additional", "stats-toggle", 3, "click", "keydown.enter", "keydown.space"], [3, "sourceChanged", "closed", "submitted", "areaTitle", "areaKey", "playerId", "sourceCards", "battlefieldCards", "playOptionsId"]],
    template: function CardAreaComponent_Template(rf, ctx) {
      if (rf & 1) {
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](0, "section", 0)(1, "button", 1);
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵlistener"]("click", function CardAreaComponent_Template_button_click_1_listener() {
          return ctx.expanded = !ctx.expanded;
        });
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](2, "span");
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtext"](3);
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementStart"](4, "span", 2);
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtext"](5);
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]()();
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵconditionalCreate"](6, CardAreaComponent_Conditional_6_Template, 11, 5, "div", 3);
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵelementEnd"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵconditionalCreate"](7, CardAreaComponent_Conditional_7_Template, 1, 6, "app-card-play-dialog", 4);
      }
      if (rf & 2) {
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵattribute"]("aria-expanded", ctx.expanded);
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"](2);
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtextInterpolate2"]("", ctx.areaTitle, " (", ctx.cards.length, ")");
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"](2);
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵtextInterpolate"](ctx.expanded ? "-" : "+");
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵconditional"](ctx.expanded ? 6 : -1);
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵadvance"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵconditional"](ctx.showPlayDialog ? 7 : -1);
      }
    },
    dependencies: [_angular_common__WEBPACK_IMPORTED_MODULE_3__.NgIf, _angular_forms__WEBPACK_IMPORTED_MODULE_4__.NgSelectOption, _angular_forms__WEBPACK_IMPORTED_MODULE_4__["ɵNgSelectMultipleOption"], _card_play_dialog_card_play_dialog_component__WEBPACK_IMPORTED_MODULE_5__.CardPlayDialogComponent],
    styles: ["[_nghost-%COMP%] {\n  display: block;\n  min-width: 0;\n}\n\n.card-area[_ngcontent-%COMP%] {\n  min-width: 0;\n  margin-bottom: 6px;\n}\n\n.area-toggle[_ngcontent-%COMP%] {\n  width: 100%;\n  display: flex;\n  justify-content: space-between;\n  padding: 6px 8px;\n  border: 1px solid #bdc3c7;\n  border-radius: 4px;\n  background: #2c3e50;\n  color: white;\n  font-weight: 600;\n  text-align: left;\n  cursor: pointer;\n}\n\n.area-toggle[_ngcontent-%COMP%]:hover {\n  background: #34495e;\n}\n\n.area-content[_ngcontent-%COMP%] {\n  min-width: 0;\n  padding-top: 6px;\n}\n\n.card-search[_ngcontent-%COMP%] {\n  width: 100%;\n  margin-bottom: 6px;\n  padding: 5px 7px;\n  border: 1px solid var(--theme-border);\n  border-radius: 4px;\n  background: var(--theme-surface);\n  color: var(--theme-text);\n}\n\n.exile-flags[_ngcontent-%COMP%] {\n  display: grid;\n  gap: 2px;\n  font-size: 0.75rem;\n}\n\n.exile-flags[_ngcontent-%COMP%]   label[_ngcontent-%COMP%] {\n  display: flex;\n  align-items: center;\n  gap: 4px;\n}\n\n.card-strip[_ngcontent-%COMP%] {\n  display: flex;\n  flex-wrap: nowrap;\n  gap: 8px;\n  min-width: 0;\n  overflow-x: auto;\n  overflow-y: hidden;\n  padding: 6px 6px 10px;\n  scrollbar-width: thin;\n  scrollbar-color: #7fb3d5 #e8f1f7;\n  border: 2px solid #add8e6;\n  border-radius: 6px;\n  background: var(--theme-surface);\n}\n\n.card-strip[_ngcontent-%COMP%]::-webkit-scrollbar {\n  height: 12px;\n}\n\n.card-strip[_ngcontent-%COMP%]::-webkit-scrollbar-track {\n  background: #e8f1f7;\n  border-radius: 6px;\n}\n\n.card-strip[_ngcontent-%COMP%]::-webkit-scrollbar-thumb {\n  background: #7fb3d5;\n  border-radius: 6px;\n}\n\n.card-strip[_ngcontent-%COMP%]::-webkit-scrollbar-thumb:hover {\n  background: #3498db;\n}\n\n.dark-mode[_nghost-%COMP%]   .card-strip[_ngcontent-%COMP%], .dark-mode   [_nghost-%COMP%]   .card-strip[_ngcontent-%COMP%] {\n  scrollbar-color: #8a6a3d #23282c;\n}\n\n.dark-mode[_nghost-%COMP%]   .card-strip[_ngcontent-%COMP%]::-webkit-scrollbar-track, .dark-mode   [_nghost-%COMP%]   .card-strip[_ngcontent-%COMP%]::-webkit-scrollbar-track {\n  background: #23282c;\n}\n\n.dark-mode[_nghost-%COMP%]   .card-strip[_ngcontent-%COMP%]::-webkit-scrollbar-thumb, .dark-mode   [_nghost-%COMP%]   .card-strip[_ngcontent-%COMP%]::-webkit-scrollbar-thumb {\n  background: #8a6a3d;\n}\n\n.dark-mode[_nghost-%COMP%]   .card-strip[_ngcontent-%COMP%]::-webkit-scrollbar-thumb:hover, .dark-mode   [_nghost-%COMP%]   .card-strip[_ngcontent-%COMP%]::-webkit-scrollbar-thumb:hover {\n  background: #f0a050;\n}\n\n.card-strip.drag-over[_ngcontent-%COMP%] {\n  border-color: #27ae60;\n  box-shadow: 0 0 0 2px rgba(39, 174, 96, 0.25);\n}\n\n.play-card-box[_ngcontent-%COMP%] {\n  box-sizing: border-box;\n  display: flex;\n  flex: 0 0 64px;\n  flex-direction: column;\n  align-items: center;\n  justify-content: center;\n  align-self: flex-end;\n  gap: 2px;\n  width: 64px;\n  height: 64px;\n  padding: 8px;\n  border: 2px solid #27ae60;\n  border-radius: 50%;\n  background: #27ae60;\n  color: white;\n  cursor: pointer;\n}\n\n.play-card-box[_ngcontent-%COMP%]:hover, \n.play-card-box[_ngcontent-%COMP%]:focus-visible {\n  border-color: #3498db;\n  outline: none;\n}\n\n.play-plus-symbol[_ngcontent-%COMP%] {\n  font-size: 2.2rem;\n  font-weight: 300;\n  line-height: 1;\n}\n\n.play-card-label[_ngcontent-%COMP%] {\n  display: none;\n}\n\n.card-box[_ngcontent-%COMP%] {\n  box-sizing: border-box;\n  display: flex;\n  flex: 0 0 150px;\n  flex-direction: column;\n  gap: 6px;\n  width: 150px;\n  height: 210px;\n  overflow: hidden;\n  padding: 8px;\n  border: 1px solid #34495e;\n  border-radius: 6px;\n  background: var(--theme-surface);\n  color: var(--theme-text);\n  cursor: pointer;\n}\n\n.card-box[draggable=true][_ngcontent-%COMP%] {\n  cursor: grab;\n}\n\n.card-box[draggable=true][_ngcontent-%COMP%]:active {\n  cursor: grabbing;\n}\n\n.card-box[_ngcontent-%COMP%]:hover, \n.card-box[_ngcontent-%COMP%]:focus-visible {\n  border-color: #3498db;\n  box-shadow: 0 0 0 2px rgba(52, 152, 219, 0.25);\n  outline: none;\n}\n\n.card-box.attached-to-selected[_ngcontent-%COMP%] {\n  border: 2px solid #27ae60;\n  box-shadow: 0 0 0 2px rgba(39, 174, 96, 0.28);\n}\n\n.card-box.selected-card[_ngcontent-%COMP%] {\n  border: 3px solid #4fc3f7;\n  box-shadow: 0 0 0 2px rgba(79, 195, 247, 0.4);\n}\n\n.dark-mode[_nghost-%COMP%]   .card-box.selected-card[_ngcontent-%COMP%], .dark-mode   [_nghost-%COMP%]   .card-box.selected-card[_ngcontent-%COMP%] {\n  border-color: #f0a050;\n  box-shadow: 0 0 0 2px rgba(240, 160, 80, 0.4);\n}\n\n.card-name[_ngcontent-%COMP%] {\n  box-sizing: border-box;\n  width: 100%;\n  min-width: 0;\n  padding: 4px;\n  border: 1px solid var(--theme-border);\n  border-radius: 3px;\n  background: var(--theme-surface-muted);\n  color: var(--theme-text);\n  font-weight: 600;\n  text-overflow: ellipsis;\n}\n\n.mana-cost[_ngcontent-%COMP%], \n.creature-stats[_ngcontent-%COMP%] {\n  overflow: hidden;\n  align-self: right;\n  text-overflow: ellipsis;\n  white-space: nowrap;\n}\n\n.creature-stats-additional[_ngcontent-%COMP%] {\n  overflow: hidden;\n  align-self: right;\n  text-overflow: ellipsis;\n  white-space: nowrap;\n  color: green;\n}\n\n.stats-toggle[_ngcontent-%COMP%] {\n  cursor: pointer;\n}\n\n.stats-toggle[_ngcontent-%COMP%]:focus-visible {\n  border-radius: 3px;\n  outline: 2px solid #3498db;\n  outline-offset: 2px;\n}\n\n.mana-cost[_ngcontent-%COMP%] {\n  color: var(--theme-text-strong);\n}\n\n.card-dropdown[_ngcontent-%COMP%] {\n  display: flex;\n  align-items: center;\n  gap: 5px;\n  min-width: 0;\n  color: var(--theme-text-strong);\n  font-size: 0.8rem;\n}\n\n.card-dropdown[_ngcontent-%COMP%]   i[_ngcontent-%COMP%] {\n  flex: 0 0 14px;\n  text-align: center;\n}\n\n.card-dropdown[_ngcontent-%COMP%]   select[_ngcontent-%COMP%] {\n  flex: 1 1 0;\n  width: 0;\n  min-width: 0;\n  padding: 2px;\n  border: 1px solid var(--theme-border);\n  border-radius: 3px;\n  background: var(--theme-surface);\n  color: var(--theme-text);\n  font-size: 0.7rem;\n}\n\n.tapped-status[_ngcontent-%COMP%] {\n  align-self: center;\n  color: var(--theme-text-strong);\n  line-height: 1;\n  font-size: 1.3125rem;\n  cursor: pointer;\n  transform: rotate(0deg);\n}\n\n.tapped-status.tapped[_ngcontent-%COMP%] {\n  transform: rotate(90deg);\n}\n\n.foretold-badge[_ngcontent-%COMP%] {\n  align-self: flex-start;\n  padding: 0 0.4rem;\n  border-radius: 0.5rem;\n  background: #6b4fa3;\n  color: #fff;\n  font-size: 0.7rem;\n  font-weight: 700;\n  text-transform: uppercase;\n}\n\n.summoning-sick-status[_ngcontent-%COMP%] {\n  align-self: center;\n  color: var(--theme-text-strong);\n  line-height: 1;\n}\n\n.creature-stats[_ngcontent-%COMP%] {\n  margin-top: auto;\n  font-weight: 600;\n}\n\n.empty-message[_ngcontent-%COMP%] {\n  margin: 4px 0;\n  color: var(--theme-text-muted);\n  font-size: 0.85rem;\n}\n/*# sourceMappingURL=data:application/json;base64,eyJ2ZXJzaW9uIjozLCJzb3VyY2VzIjpbImNhcmQtYXJlYS5jb21wb25lbnQuc2NzcyJdLCJuYW1lcyI6W10sIm1hcHBpbmdzIjoiQUFBQTtFQUNFLGNBQUE7RUFDQSxZQUFBO0FBQ0Y7O0FBRUE7RUFDRSxZQUFBO0VBQ0Esa0JBQUE7QUFDRjs7QUFFQTtFQUNFLFdBQUE7RUFDQSxhQUFBO0VBQ0EsOEJBQUE7RUFDQSxnQkFBQTtFQUNBLHlCQUFBO0VBQ0Esa0JBQUE7RUFDQSxtQkFBQTtFQUNBLFlBQUE7RUFDQSxnQkFBQTtFQUNBLGdCQUFBO0VBQ0EsZUFBQTtBQUNGOztBQUVBO0VBQ0UsbUJBQUE7QUFDRjs7QUFFQTtFQUNFLFlBQUE7RUFDQSxnQkFBQTtBQUNGOztBQUVBO0VBQ0UsV0FBQTtFQUNBLGtCQUFBO0VBQ0EsZ0JBQUE7RUFDQSxxQ0FBQTtFQUNBLGtCQUFBO0VBQ0EsZ0NBQUE7RUFDQSx3QkFBQTtBQUNGOztBQUVBO0VBQ0UsYUFBQTtFQUNBLFFBQUE7RUFDQSxrQkFBQTtBQUNGOztBQUVBO0VBQ0UsYUFBQTtFQUNBLG1CQUFBO0VBQ0EsUUFBQTtBQUNGOztBQUVBO0VBQ0UsYUFBQTtFQUNBLGlCQUFBO0VBQ0EsUUFBQTtFQUNBLFlBQUE7RUFDQSxnQkFBQTtFQUNBLGtCQUFBO0VBQ0EscUJBQUE7RUFDQSxxQkFBQTtFQUNBLGdDQUFBO0VBQ0EseUJBQUE7RUFDQSxrQkFBQTtFQUNBLGdDQUFBO0FBQ0Y7O0FBRUE7RUFDRSxZQUFBO0FBQ0Y7O0FBRUE7RUFDRSxtQkFBQTtFQUNBLGtCQUFBO0FBQ0Y7O0FBRUE7RUFDRSxtQkFBQTtFQUNBLGtCQUFBO0FBQ0Y7O0FBRUE7RUFDRSxtQkFBQTtBQUNGOztBQUVBO0VBQ0UsZ0NBQUE7QUFDRjs7QUFFQTtFQUNFLG1CQUFBO0FBQ0Y7O0FBRUE7RUFDRSxtQkFBQTtBQUNGOztBQUVBO0VBQ0UsbUJBQUE7QUFDRjs7QUFFQTtFQUNFLHFCQUFBO0VBQ0EsNkNBQUE7QUFDRjs7QUFFQTtFQUNFLHNCQUFBO0VBQ0EsYUFBQTtFQUNBLGNBQUE7RUFDQSxzQkFBQTtFQUNBLG1CQUFBO0VBQ0EsdUJBQUE7RUFDQSxvQkFBQTtFQUNBLFFBQUE7RUFDQSxXQUFBO0VBQ0EsWUFBQTtFQUNBLFlBQUE7RUFDQSx5QkFBQTtFQUNBLGtCQUFBO0VBQ0EsbUJBQUE7RUFDQSxZQUFBO0VBQ0EsZUFBQTtBQUNGOztBQUVBOztFQUVFLHFCQUFBO0VBQ0EsYUFBQTtBQUNGOztBQUVBO0VBQ0UsaUJBQUE7RUFDQSxnQkFBQTtFQUNBLGNBQUE7QUFDRjs7QUFFQTtFQUNFLGFBQUE7QUFDRjs7QUFFQTtFQUNFLHNCQUFBO0VBQ0EsYUFBQTtFQUNBLGVBQUE7RUFDQSxzQkFBQTtFQUNBLFFBQUE7RUFDQSxZQUFBO0VBQ0EsYUFBQTtFQUNBLGdCQUFBO0VBQ0EsWUFBQTtFQUNBLHlCQUFBO0VBQ0Esa0JBQUE7RUFDQSxnQ0FBQTtFQUNBLHdCQUFBO0VBQ0EsZUFBQTtBQUNGOztBQUVBO0VBQ0UsWUFBQTtBQUNGOztBQUVBO0VBQ0UsZ0JBQUE7QUFDRjs7QUFFQTs7RUFFRSxxQkFBQTtFQUNBLDhDQUFBO0VBQ0EsYUFBQTtBQUNGOztBQUVBO0VBQ0UseUJBQUE7RUFDQSw2Q0FBQTtBQUNGOztBQUVBO0VBQ0UseUJBQUE7RUFDQSw2Q0FBQTtBQUNGOztBQUVBO0VBQ0UscUJBQUE7RUFDQSw2Q0FBQTtBQUNGOztBQUVBO0VBQ0Usc0JBQUE7RUFDQSxXQUFBO0VBQ0EsWUFBQTtFQUNBLFlBQUE7RUFDQSxxQ0FBQTtFQUNBLGtCQUFBO0VBQ0Esc0NBQUE7RUFDQSx3QkFBQTtFQUNBLGdCQUFBO0VBQ0EsdUJBQUE7QUFDRjs7QUFFQTs7RUFFRSxnQkFBQTtFQUNBLGlCQUFBO0VBQ0EsdUJBQUE7RUFDQSxtQkFBQTtBQUNGOztBQUVBO0VBQ0UsZ0JBQUE7RUFDQSxpQkFBQTtFQUNBLHVCQUFBO0VBQ0EsbUJBQUE7RUFDQSxZQUFBO0FBQ0Y7O0FBRUE7RUFDRSxlQUFBO0FBQ0Y7O0FBRUE7RUFDRSxrQkFBQTtFQUNBLDBCQUFBO0VBQ0EsbUJBQUE7QUFDRjs7QUFFQTtFQUNFLCtCQUFBO0FBQ0Y7O0FBRUE7RUFDRSxhQUFBO0VBQ0EsbUJBQUE7RUFDQSxRQUFBO0VBQ0EsWUFBQTtFQUNBLCtCQUFBO0VBQ0EsaUJBQUE7QUFDRjs7QUFFQTtFQUNFLGNBQUE7RUFDQSxrQkFBQTtBQUNGOztBQUVBO0VBQ0UsV0FBQTtFQUNBLFFBQUE7RUFDQSxZQUFBO0VBQ0EsWUFBQTtFQUNBLHFDQUFBO0VBQ0Esa0JBQUE7RUFDQSxnQ0FBQTtFQUNBLHdCQUFBO0VBQ0EsaUJBQUE7QUFDRjs7QUFFQTtFQUNFLGtCQUFBO0VBQ0EsK0JBQUE7RUFDQSxjQUFBO0VBQ0Esb0JBQUE7RUFDQSxlQUFBO0VBQ0EsdUJBQUE7QUFDRjs7QUFFQTtFQUNFLHdCQUFBO0FBQ0Y7O0FBRUE7RUFDRSxzQkFBQTtFQUNBLGlCQUFBO0VBQ0EscUJBQUE7RUFDQSxtQkFBQTtFQUNBLFdBQUE7RUFDQSxpQkFBQTtFQUNBLGdCQUFBO0VBQ0EseUJBQUE7QUFDRjs7QUFFQTtFQUNFLGtCQUFBO0VBQ0EsK0JBQUE7RUFDQSxjQUFBO0FBQ0Y7O0FBRUE7RUFDRSxnQkFBQTtFQUNBLGdCQUFBO0FBQ0Y7O0FBRUE7RUFDRSxhQUFBO0VBQ0EsOEJBQUE7RUFDQSxrQkFBQTtBQUNGIiwiZmlsZSI6ImNhcmQtYXJlYS5jb21wb25lbnQuc2NzcyIsInNvdXJjZXNDb250ZW50IjpbIjpob3N0IHtcclxuICBkaXNwbGF5OiBibG9jaztcclxuICBtaW4td2lkdGg6IDA7XHJcbn1cclxuXHJcbi5jYXJkLWFyZWEge1xyXG4gIG1pbi13aWR0aDogMDtcclxuICBtYXJnaW4tYm90dG9tOiA2cHg7XHJcbn1cclxuXHJcbi5hcmVhLXRvZ2dsZSB7XHJcbiAgd2lkdGg6IDEwMCU7XHJcbiAgZGlzcGxheTogZmxleDtcclxuICBqdXN0aWZ5LWNvbnRlbnQ6IHNwYWNlLWJldHdlZW47XHJcbiAgcGFkZGluZzogNnB4IDhweDtcclxuICBib3JkZXI6IDFweCBzb2xpZCAjYmRjM2M3O1xyXG4gIGJvcmRlci1yYWRpdXM6IDRweDtcclxuICBiYWNrZ3JvdW5kOiAjMmMzZTUwO1xyXG4gIGNvbG9yOiB3aGl0ZTtcclxuICBmb250LXdlaWdodDogNjAwO1xyXG4gIHRleHQtYWxpZ246IGxlZnQ7XHJcbiAgY3Vyc29yOiBwb2ludGVyO1xyXG59XHJcblxyXG4uYXJlYS10b2dnbGU6aG92ZXIge1xyXG4gIGJhY2tncm91bmQ6ICMzNDQ5NWU7XHJcbn1cclxuXHJcbi5hcmVhLWNvbnRlbnQge1xyXG4gIG1pbi13aWR0aDogMDtcclxuICBwYWRkaW5nLXRvcDogNnB4O1xyXG59XHJcblxyXG4uY2FyZC1zZWFyY2gge1xyXG4gIHdpZHRoOiAxMDAlO1xyXG4gIG1hcmdpbi1ib3R0b206IDZweDtcclxuICBwYWRkaW5nOiA1cHggN3B4O1xyXG4gIGJvcmRlcjogMXB4IHNvbGlkIHZhcigtLXRoZW1lLWJvcmRlcik7XHJcbiAgYm9yZGVyLXJhZGl1czogNHB4O1xyXG4gIGJhY2tncm91bmQ6IHZhcigtLXRoZW1lLXN1cmZhY2UpO1xyXG4gIGNvbG9yOiB2YXIoLS10aGVtZS10ZXh0KTtcclxufVxyXG5cclxuLmV4aWxlLWZsYWdzIHtcclxuICBkaXNwbGF5OiBncmlkO1xyXG4gIGdhcDogMnB4O1xyXG4gIGZvbnQtc2l6ZTogMC43NXJlbTtcclxufVxyXG5cclxuLmV4aWxlLWZsYWdzIGxhYmVsIHtcclxuICBkaXNwbGF5OiBmbGV4O1xyXG4gIGFsaWduLWl0ZW1zOiBjZW50ZXI7XHJcbiAgZ2FwOiA0cHg7XHJcbn1cclxuXHJcbi5jYXJkLXN0cmlwIHtcclxuICBkaXNwbGF5OiBmbGV4O1xyXG4gIGZsZXgtd3JhcDogbm93cmFwO1xyXG4gIGdhcDogOHB4O1xyXG4gIG1pbi13aWR0aDogMDtcclxuICBvdmVyZmxvdy14OiBhdXRvO1xyXG4gIG92ZXJmbG93LXk6IGhpZGRlbjtcclxuICBwYWRkaW5nOiA2cHggNnB4IDEwcHg7XHJcbiAgc2Nyb2xsYmFyLXdpZHRoOiB0aGluO1xyXG4gIHNjcm9sbGJhci1jb2xvcjogIzdmYjNkNSAjZThmMWY3O1xyXG4gIGJvcmRlcjogMnB4IHNvbGlkICNhZGQ4ZTY7XHJcbiAgYm9yZGVyLXJhZGl1czogNnB4O1xyXG4gIGJhY2tncm91bmQ6IHZhcigtLXRoZW1lLXN1cmZhY2UpO1xyXG59XHJcblxyXG4uY2FyZC1zdHJpcDo6LXdlYmtpdC1zY3JvbGxiYXIge1xyXG4gIGhlaWdodDogMTJweDtcclxufVxyXG5cclxuLmNhcmQtc3RyaXA6Oi13ZWJraXQtc2Nyb2xsYmFyLXRyYWNrIHtcclxuICBiYWNrZ3JvdW5kOiAjZThmMWY3O1xyXG4gIGJvcmRlci1yYWRpdXM6IDZweDtcclxufVxyXG5cclxuLmNhcmQtc3RyaXA6Oi13ZWJraXQtc2Nyb2xsYmFyLXRodW1iIHtcclxuICBiYWNrZ3JvdW5kOiAjN2ZiM2Q1O1xyXG4gIGJvcmRlci1yYWRpdXM6IDZweDtcclxufVxyXG5cclxuLmNhcmQtc3RyaXA6Oi13ZWJraXQtc2Nyb2xsYmFyLXRodW1iOmhvdmVyIHtcclxuICBiYWNrZ3JvdW5kOiAjMzQ5OGRiO1xyXG59XHJcblxyXG46aG9zdC1jb250ZXh0KC5kYXJrLW1vZGUpIC5jYXJkLXN0cmlwIHtcclxuICBzY3JvbGxiYXItY29sb3I6ICM4YTZhM2QgIzIzMjgyYztcclxufVxyXG5cclxuOmhvc3QtY29udGV4dCguZGFyay1tb2RlKSAuY2FyZC1zdHJpcDo6LXdlYmtpdC1zY3JvbGxiYXItdHJhY2sge1xyXG4gIGJhY2tncm91bmQ6ICMyMzI4MmM7XHJcbn1cclxuXHJcbjpob3N0LWNvbnRleHQoLmRhcmstbW9kZSkgLmNhcmQtc3RyaXA6Oi13ZWJraXQtc2Nyb2xsYmFyLXRodW1iIHtcclxuICBiYWNrZ3JvdW5kOiAjOGE2YTNkO1xyXG59XHJcblxyXG46aG9zdC1jb250ZXh0KC5kYXJrLW1vZGUpIC5jYXJkLXN0cmlwOjotd2Via2l0LXNjcm9sbGJhci10aHVtYjpob3ZlciB7XHJcbiAgYmFja2dyb3VuZDogI2YwYTA1MDtcclxufVxyXG5cclxuLmNhcmQtc3RyaXAuZHJhZy1vdmVyIHtcclxuICBib3JkZXItY29sb3I6ICMyN2FlNjA7XHJcbiAgYm94LXNoYWRvdzogMCAwIDAgMnB4IHJnYmEoMzksIDE3NCwgOTYsIDAuMjUpO1xyXG59XHJcblxyXG4ucGxheS1jYXJkLWJveCB7XHJcbiAgYm94LXNpemluZzogYm9yZGVyLWJveDtcclxuICBkaXNwbGF5OiBmbGV4O1xyXG4gIGZsZXg6IDAgMCA2NHB4O1xyXG4gIGZsZXgtZGlyZWN0aW9uOiBjb2x1bW47XHJcbiAgYWxpZ24taXRlbXM6IGNlbnRlcjtcclxuICBqdXN0aWZ5LWNvbnRlbnQ6IGNlbnRlcjtcclxuICBhbGlnbi1zZWxmOiBmbGV4LWVuZDtcclxuICBnYXA6IDJweDtcclxuICB3aWR0aDogNjRweDtcclxuICBoZWlnaHQ6IDY0cHg7XHJcbiAgcGFkZGluZzogOHB4O1xyXG4gIGJvcmRlcjogMnB4IHNvbGlkICMyN2FlNjA7XHJcbiAgYm9yZGVyLXJhZGl1czogNTAlO1xyXG4gIGJhY2tncm91bmQ6ICMyN2FlNjA7XHJcbiAgY29sb3I6IHdoaXRlO1xyXG4gIGN1cnNvcjogcG9pbnRlcjtcclxufVxyXG5cclxuLnBsYXktY2FyZC1ib3g6aG92ZXIsXHJcbi5wbGF5LWNhcmQtYm94OmZvY3VzLXZpc2libGUge1xyXG4gIGJvcmRlci1jb2xvcjogIzM0OThkYjtcclxuICBvdXRsaW5lOiBub25lO1xyXG59XHJcblxyXG4ucGxheS1wbHVzLXN5bWJvbCB7XHJcbiAgZm9udC1zaXplOiAyLjJyZW07XHJcbiAgZm9udC13ZWlnaHQ6IDMwMDtcclxuICBsaW5lLWhlaWdodDogMTtcclxufVxyXG5cclxuLnBsYXktY2FyZC1sYWJlbCB7XHJcbiAgZGlzcGxheTogbm9uZTtcclxufVxyXG5cclxuLmNhcmQtYm94IHtcclxuICBib3gtc2l6aW5nOiBib3JkZXItYm94O1xyXG4gIGRpc3BsYXk6IGZsZXg7XHJcbiAgZmxleDogMCAwIDE1MHB4O1xyXG4gIGZsZXgtZGlyZWN0aW9uOiBjb2x1bW47XHJcbiAgZ2FwOiA2cHg7XHJcbiAgd2lkdGg6IDE1MHB4O1xyXG4gIGhlaWdodDogMjEwcHg7XHJcbiAgb3ZlcmZsb3c6IGhpZGRlbjtcclxuICBwYWRkaW5nOiA4cHg7XHJcbiAgYm9yZGVyOiAxcHggc29saWQgIzM0NDk1ZTtcclxuICBib3JkZXItcmFkaXVzOiA2cHg7XHJcbiAgYmFja2dyb3VuZDogdmFyKC0tdGhlbWUtc3VyZmFjZSk7XHJcbiAgY29sb3I6IHZhcigtLXRoZW1lLXRleHQpO1xyXG4gIGN1cnNvcjogcG9pbnRlcjtcclxufVxyXG5cclxuLmNhcmQtYm94W2RyYWdnYWJsZT1cInRydWVcIl0ge1xyXG4gIGN1cnNvcjogZ3JhYjtcclxufVxyXG5cclxuLmNhcmQtYm94W2RyYWdnYWJsZT1cInRydWVcIl06YWN0aXZlIHtcclxuICBjdXJzb3I6IGdyYWJiaW5nO1xyXG59XHJcblxyXG4uY2FyZC1ib3g6aG92ZXIsXHJcbi5jYXJkLWJveDpmb2N1cy12aXNpYmxlIHtcclxuICBib3JkZXItY29sb3I6ICMzNDk4ZGI7XHJcbiAgYm94LXNoYWRvdzogMCAwIDAgMnB4IHJnYmEoNTIsIDE1MiwgMjE5LCAwLjI1KTtcclxuICBvdXRsaW5lOiBub25lO1xyXG59XHJcblxyXG4uY2FyZC1ib3guYXR0YWNoZWQtdG8tc2VsZWN0ZWQge1xyXG4gIGJvcmRlcjogMnB4IHNvbGlkICMyN2FlNjA7XHJcbiAgYm94LXNoYWRvdzogMCAwIDAgMnB4IHJnYmEoMzksIDE3NCwgOTYsIDAuMjgpO1xyXG59XHJcblxyXG4uY2FyZC1ib3guc2VsZWN0ZWQtY2FyZCB7XHJcbiAgYm9yZGVyOiAzcHggc29saWQgIzRmYzNmNztcclxuICBib3gtc2hhZG93OiAwIDAgMCAycHggcmdiYSg3OSwgMTk1LCAyNDcsIDAuNCk7XHJcbn1cclxuXHJcbjpob3N0LWNvbnRleHQoLmRhcmstbW9kZSkgLmNhcmQtYm94LnNlbGVjdGVkLWNhcmQge1xyXG4gIGJvcmRlci1jb2xvcjogI2YwYTA1MDtcclxuICBib3gtc2hhZG93OiAwIDAgMCAycHggcmdiYSgyNDAsIDE2MCwgODAsIDAuNCk7XHJcbn1cclxuXHJcbi5jYXJkLW5hbWUge1xyXG4gIGJveC1zaXppbmc6IGJvcmRlci1ib3g7XHJcbiAgd2lkdGg6IDEwMCU7XHJcbiAgbWluLXdpZHRoOiAwO1xyXG4gIHBhZGRpbmc6IDRweDtcclxuICBib3JkZXI6IDFweCBzb2xpZCB2YXIoLS10aGVtZS1ib3JkZXIpO1xyXG4gIGJvcmRlci1yYWRpdXM6IDNweDtcclxuICBiYWNrZ3JvdW5kOiB2YXIoLS10aGVtZS1zdXJmYWNlLW11dGVkKTtcclxuICBjb2xvcjogdmFyKC0tdGhlbWUtdGV4dCk7XHJcbiAgZm9udC13ZWlnaHQ6IDYwMDtcclxuICB0ZXh0LW92ZXJmbG93OiBlbGxpcHNpcztcclxufVxyXG5cclxuLm1hbmEtY29zdCxcclxuLmNyZWF0dXJlLXN0YXRzIHtcclxuICBvdmVyZmxvdzogaGlkZGVuO1xyXG4gIGFsaWduLXNlbGY6IHJpZ2h0O1xyXG4gIHRleHQtb3ZlcmZsb3c6IGVsbGlwc2lzO1xyXG4gIHdoaXRlLXNwYWNlOiBub3dyYXA7XHJcbn1cclxuXHJcbi5jcmVhdHVyZS1zdGF0cy1hZGRpdGlvbmFsIHtcclxuICBvdmVyZmxvdzogaGlkZGVuO1xyXG4gIGFsaWduLXNlbGY6IHJpZ2h0O1xyXG4gIHRleHQtb3ZlcmZsb3c6IGVsbGlwc2lzO1xyXG4gIHdoaXRlLXNwYWNlOiBub3dyYXA7XHJcbiAgY29sb3I6IGdyZWVuXHJcbn1cclxuXHJcbi5zdGF0cy10b2dnbGUge1xyXG4gIGN1cnNvcjogcG9pbnRlcjtcclxufVxyXG5cclxuLnN0YXRzLXRvZ2dsZTpmb2N1cy12aXNpYmxlIHtcclxuICBib3JkZXItcmFkaXVzOiAzcHg7XHJcbiAgb3V0bGluZTogMnB4IHNvbGlkICMzNDk4ZGI7XHJcbiAgb3V0bGluZS1vZmZzZXQ6IDJweDtcclxufVxyXG5cclxuLm1hbmEtY29zdCB7XHJcbiAgY29sb3I6IHZhcigtLXRoZW1lLXRleHQtc3Ryb25nKTtcclxufVxyXG5cclxuLmNhcmQtZHJvcGRvd24ge1xyXG4gIGRpc3BsYXk6IGZsZXg7XHJcbiAgYWxpZ24taXRlbXM6IGNlbnRlcjtcclxuICBnYXA6IDVweDtcclxuICBtaW4td2lkdGg6IDA7XHJcbiAgY29sb3I6IHZhcigtLXRoZW1lLXRleHQtc3Ryb25nKTtcclxuICBmb250LXNpemU6IDAuOHJlbTtcclxufVxyXG5cclxuLmNhcmQtZHJvcGRvd24gaSB7XHJcbiAgZmxleDogMCAwIDE0cHg7XHJcbiAgdGV4dC1hbGlnbjogY2VudGVyO1xyXG59XHJcblxyXG4uY2FyZC1kcm9wZG93biBzZWxlY3Qge1xyXG4gIGZsZXg6IDEgMSAwO1xyXG4gIHdpZHRoOiAwO1xyXG4gIG1pbi13aWR0aDogMDtcclxuICBwYWRkaW5nOiAycHg7XHJcbiAgYm9yZGVyOiAxcHggc29saWQgdmFyKC0tdGhlbWUtYm9yZGVyKTtcclxuICBib3JkZXItcmFkaXVzOiAzcHg7XHJcbiAgYmFja2dyb3VuZDogdmFyKC0tdGhlbWUtc3VyZmFjZSk7XHJcbiAgY29sb3I6IHZhcigtLXRoZW1lLXRleHQpO1xyXG4gIGZvbnQtc2l6ZTogMC43cmVtO1xyXG59XHJcblxyXG4udGFwcGVkLXN0YXR1cyB7XHJcbiAgYWxpZ24tc2VsZjogY2VudGVyO1xyXG4gIGNvbG9yOiB2YXIoLS10aGVtZS10ZXh0LXN0cm9uZyk7XHJcbiAgbGluZS1oZWlnaHQ6IDE7XHJcbiAgZm9udC1zaXplOiAxLjMxMjVyZW07XHJcbiAgY3Vyc29yOiBwb2ludGVyO1xyXG4gIHRyYW5zZm9ybTogcm90YXRlKDBkZWcpO1xyXG59XHJcblxyXG4udGFwcGVkLXN0YXR1cy50YXBwZWQge1xyXG4gIHRyYW5zZm9ybTogcm90YXRlKDkwZGVnKTtcclxufVxyXG5cclxuLmZvcmV0b2xkLWJhZGdlIHtcclxuICBhbGlnbi1zZWxmOiBmbGV4LXN0YXJ0O1xyXG4gIHBhZGRpbmc6IDAgMC40cmVtO1xyXG4gIGJvcmRlci1yYWRpdXM6IDAuNXJlbTtcclxuICBiYWNrZ3JvdW5kOiAjNmI0ZmEzO1xyXG4gIGNvbG9yOiAjZmZmO1xyXG4gIGZvbnQtc2l6ZTogMC43cmVtO1xyXG4gIGZvbnQtd2VpZ2h0OiA3MDA7XHJcbiAgdGV4dC10cmFuc2Zvcm06IHVwcGVyY2FzZTtcclxufVxyXG5cclxuLnN1bW1vbmluZy1zaWNrLXN0YXR1cyB7XHJcbiAgYWxpZ24tc2VsZjogY2VudGVyO1xyXG4gIGNvbG9yOiB2YXIoLS10aGVtZS10ZXh0LXN0cm9uZyk7XHJcbiAgbGluZS1oZWlnaHQ6IDE7XHJcbn1cclxuXHJcbi5jcmVhdHVyZS1zdGF0cyB7XHJcbiAgbWFyZ2luLXRvcDogYXV0bztcclxuICBmb250LXdlaWdodDogNjAwO1xyXG59XHJcblxyXG4uZW1wdHktbWVzc2FnZSB7XHJcbiAgbWFyZ2luOiA0cHggMDtcclxuICBjb2xvcjogdmFyKC0tdGhlbWUtdGV4dC1tdXRlZCk7XHJcbiAgZm9udC1zaXplOiAwLjg1cmVtO1xyXG59XHJcblxyXG4iXX0= */\n/*# sourceMappingURL=data:application/json;charset=utf-8;base64,eyJ2ZXJzaW9uIjozLCJzb3VyY2VzIjpbIndlYnBhY2s6Ly8uL3NyYy9hcHAvc2hhcmVkL2NhcmQtYXJlYS9jYXJkLWFyZWEuY29tcG9uZW50LnNjc3MiXSwibmFtZXMiOltdLCJtYXBwaW5ncyI6IkFBQUE7RUFDRSxjQUFBO0VBQ0EsWUFBQTtBQUNGOztBQUVBO0VBQ0UsWUFBQTtFQUNBLGtCQUFBO0FBQ0Y7O0FBRUE7RUFDRSxXQUFBO0VBQ0EsYUFBQTtFQUNBLDhCQUFBO0VBQ0EsZ0JBQUE7RUFDQSx5QkFBQTtFQUNBLGtCQUFBO0VBQ0EsbUJBQUE7RUFDQSxZQUFBO0VBQ0EsZ0JBQUE7RUFDQSxnQkFBQTtFQUNBLGVBQUE7QUFDRjs7QUFFQTtFQUNFLG1CQUFBO0FBQ0Y7O0FBRUE7RUFDRSxZQUFBO0VBQ0EsZ0JBQUE7QUFDRjs7QUFFQTtFQUNFLFdBQUE7RUFDQSxrQkFBQTtFQUNBLGdCQUFBO0VBQ0EscUNBQUE7RUFDQSxrQkFBQTtFQUNBLGdDQUFBO0VBQ0Esd0JBQUE7QUFDRjs7QUFFQTtFQUNFLGFBQUE7RUFDQSxRQUFBO0VBQ0Esa0JBQUE7QUFDRjs7QUFFQTtFQUNFLGFBQUE7RUFDQSxtQkFBQTtFQUNBLFFBQUE7QUFDRjs7QUFFQTtFQUNFLGFBQUE7RUFDQSxpQkFBQTtFQUNBLFFBQUE7RUFDQSxZQUFBO0VBQ0EsZ0JBQUE7RUFDQSxrQkFBQTtFQUNBLHFCQUFBO0VBQ0EscUJBQUE7RUFDQSxnQ0FBQTtFQUNBLHlCQUFBO0VBQ0Esa0JBQUE7RUFDQSxnQ0FBQTtBQUNGOztBQUVBO0VBQ0UsWUFBQTtBQUNGOztBQUVBO0VBQ0UsbUJBQUE7RUFDQSxrQkFBQTtBQUNGOztBQUVBO0VBQ0UsbUJBQUE7RUFDQSxrQkFBQTtBQUNGOztBQUVBO0VBQ0UsbUJBQUE7QUFDRjs7QUFFQTtFQUNFLGdDQUFBO0FBQ0Y7O0FBRUE7RUFDRSxtQkFBQTtBQUNGOztBQUVBO0VBQ0UsbUJBQUE7QUFDRjs7QUFFQTtFQUNFLG1CQUFBO0FBQ0Y7O0FBRUE7RUFDRSxxQkFBQTtFQUNBLDZDQUFBO0FBQ0Y7O0FBRUE7RUFDRSxzQkFBQTtFQUNBLGFBQUE7RUFDQSxjQUFBO0VBQ0Esc0JBQUE7RUFDQSxtQkFBQTtFQUNBLHVCQUFBO0VBQ0Esb0JBQUE7RUFDQSxRQUFBO0VBQ0EsV0FBQTtFQUNBLFlBQUE7RUFDQSxZQUFBO0VBQ0EseUJBQUE7RUFDQSxrQkFBQTtFQUNBLG1CQUFBO0VBQ0EsWUFBQTtFQUNBLGVBQUE7QUFDRjs7QUFFQTs7RUFFRSxxQkFBQTtFQUNBLGFBQUE7QUFDRjs7QUFFQTtFQUNFLGlCQUFBO0VBQ0EsZ0JBQUE7RUFDQSxjQUFBO0FBQ0Y7O0FBRUE7RUFDRSxhQUFBO0FBQ0Y7O0FBRUE7RUFDRSxzQkFBQTtFQUNBLGFBQUE7RUFDQSxlQUFBO0VBQ0Esc0JBQUE7RUFDQSxRQUFBO0VBQ0EsWUFBQTtFQUNBLGFBQUE7RUFDQSxnQkFBQTtFQUNBLFlBQUE7RUFDQSx5QkFBQTtFQUNBLGtCQUFBO0VBQ0EsZ0NBQUE7RUFDQSx3QkFBQTtFQUNBLGVBQUE7QUFDRjs7QUFFQTtFQUNFLFlBQUE7QUFDRjs7QUFFQTtFQUNFLGdCQUFBO0FBQ0Y7O0FBRUE7O0VBRUUscUJBQUE7RUFDQSw4Q0FBQTtFQUNBLGFBQUE7QUFDRjs7QUFFQTtFQUNFLHlCQUFBO0VBQ0EsNkNBQUE7QUFDRjs7QUFFQTtFQUNFLHlCQUFBO0VBQ0EsNkNBQUE7QUFDRjs7QUFFQTtFQUNFLHFCQUFBO0VBQ0EsNkNBQUE7QUFDRjs7QUFFQTtFQUNFLHNCQUFBO0VBQ0EsV0FBQTtFQUNBLFlBQUE7RUFDQSxZQUFBO0VBQ0EscUNBQUE7RUFDQSxrQkFBQTtFQUNBLHNDQUFBO0VBQ0Esd0JBQUE7RUFDQSxnQkFBQTtFQUNBLHVCQUFBO0FBQ0Y7O0FBRUE7O0VBRUUsZ0JBQUE7RUFDQSxpQkFBQTtFQUNBLHVCQUFBO0VBQ0EsbUJBQUE7QUFDRjs7QUFFQTtFQUNFLGdCQUFBO0VBQ0EsaUJBQUE7RUFDQSx1QkFBQTtFQUNBLG1CQUFBO0VBQ0EsWUFBQTtBQUNGOztBQUVBO0VBQ0UsZUFBQTtBQUNGOztBQUVBO0VBQ0Usa0JBQUE7RUFDQSwwQkFBQTtFQUNBLG1CQUFBO0FBQ0Y7O0FBRUE7RUFDRSwrQkFBQTtBQUNGOztBQUVBO0VBQ0UsYUFBQTtFQUNBLG1CQUFBO0VBQ0EsUUFBQTtFQUNBLFlBQUE7RUFDQSwrQkFBQTtFQUNBLGlCQUFBO0FBQ0Y7O0FBRUE7RUFDRSxjQUFBO0VBQ0Esa0JBQUE7QUFDRjs7QUFFQTtFQUNFLFdBQUE7RUFDQSxRQUFBO0VBQ0EsWUFBQTtFQUNBLFlBQUE7RUFDQSxxQ0FBQTtFQUNBLGtCQUFBO0VBQ0EsZ0NBQUE7RUFDQSx3QkFBQTtFQUNBLGlCQUFBO0FBQ0Y7O0FBRUE7RUFDRSxrQkFBQTtFQUNBLCtCQUFBO0VBQ0EsY0FBQTtFQUNBLG9CQUFBO0VBQ0EsZUFBQTtFQUNBLHVCQUFBO0FBQ0Y7O0FBRUE7RUFDRSx3QkFBQTtBQUNGOztBQUVBO0VBQ0Usc0JBQUE7RUFDQSxpQkFBQTtFQUNBLHFCQUFBO0VBQ0EsbUJBQUE7RUFDQSxXQUFBO0VBQ0EsaUJBQUE7RUFDQSxnQkFBQTtFQUNBLHlCQUFBO0FBQ0Y7O0FBRUE7RUFDRSxrQkFBQTtFQUNBLCtCQUFBO0VBQ0EsY0FBQTtBQUNGOztBQUVBO0VBQ0UsZ0JBQUE7RUFDQSxnQkFBQTtBQUNGOztBQUVBO0VBQ0UsYUFBQTtFQUNBLDhCQUFBO0VBQ0Esa0JBQUE7QUFDRjtBQUNBLGdtV0FBZ21XIiwic291cmNlc0NvbnRlbnQiOlsiOmhvc3Qge1xyXG4gIGRpc3BsYXk6IGJsb2NrO1xyXG4gIG1pbi13aWR0aDogMDtcclxufVxyXG5cclxuLmNhcmQtYXJlYSB7XHJcbiAgbWluLXdpZHRoOiAwO1xyXG4gIG1hcmdpbi1ib3R0b206IDZweDtcclxufVxyXG5cclxuLmFyZWEtdG9nZ2xlIHtcclxuICB3aWR0aDogMTAwJTtcclxuICBkaXNwbGF5OiBmbGV4O1xyXG4gIGp1c3RpZnktY29udGVudDogc3BhY2UtYmV0d2VlbjtcclxuICBwYWRkaW5nOiA2cHggOHB4O1xyXG4gIGJvcmRlcjogMXB4IHNvbGlkICNiZGMzYzc7XHJcbiAgYm9yZGVyLXJhZGl1czogNHB4O1xyXG4gIGJhY2tncm91bmQ6ICMyYzNlNTA7XHJcbiAgY29sb3I6IHdoaXRlO1xyXG4gIGZvbnQtd2VpZ2h0OiA2MDA7XHJcbiAgdGV4dC1hbGlnbjogbGVmdDtcclxuICBjdXJzb3I6IHBvaW50ZXI7XHJcbn1cclxuXHJcbi5hcmVhLXRvZ2dsZTpob3ZlciB7XHJcbiAgYmFja2dyb3VuZDogIzM0NDk1ZTtcclxufVxyXG5cclxuLmFyZWEtY29udGVudCB7XHJcbiAgbWluLXdpZHRoOiAwO1xyXG4gIHBhZGRpbmctdG9wOiA2cHg7XHJcbn1cclxuXHJcbi5jYXJkLXNlYXJjaCB7XHJcbiAgd2lkdGg6IDEwMCU7XHJcbiAgbWFyZ2luLWJvdHRvbTogNnB4O1xyXG4gIHBhZGRpbmc6IDVweCA3cHg7XHJcbiAgYm9yZGVyOiAxcHggc29saWQgdmFyKC0tdGhlbWUtYm9yZGVyKTtcclxuICBib3JkZXItcmFkaXVzOiA0cHg7XHJcbiAgYmFja2dyb3VuZDogdmFyKC0tdGhlbWUtc3VyZmFjZSk7XHJcbiAgY29sb3I6IHZhcigtLXRoZW1lLXRleHQpO1xyXG59XHJcblxyXG4uZXhpbGUtZmxhZ3Mge1xyXG4gIGRpc3BsYXk6IGdyaWQ7XHJcbiAgZ2FwOiAycHg7XHJcbiAgZm9udC1zaXplOiAwLjc1cmVtO1xyXG59XHJcblxyXG4uZXhpbGUtZmxhZ3MgbGFiZWwge1xyXG4gIGRpc3BsYXk6IGZsZXg7XHJcbiAgYWxpZ24taXRlbXM6IGNlbnRlcjtcclxuICBnYXA6IDRweDtcclxufVxyXG5cclxuLmNhcmQtc3RyaXAge1xyXG4gIGRpc3BsYXk6IGZsZXg7XHJcbiAgZmxleC13cmFwOiBub3dyYXA7XHJcbiAgZ2FwOiA4cHg7XHJcbiAgbWluLXdpZHRoOiAwO1xyXG4gIG92ZXJmbG93LXg6IGF1dG87XHJcbiAgb3ZlcmZsb3cteTogaGlkZGVuO1xyXG4gIHBhZGRpbmc6IDZweCA2cHggMTBweDtcclxuICBzY3JvbGxiYXItd2lkdGg6IHRoaW47XHJcbiAgc2Nyb2xsYmFyLWNvbG9yOiAjN2ZiM2Q1ICNlOGYxZjc7XHJcbiAgYm9yZGVyOiAycHggc29saWQgI2FkZDhlNjtcclxuICBib3JkZXItcmFkaXVzOiA2cHg7XHJcbiAgYmFja2dyb3VuZDogdmFyKC0tdGhlbWUtc3VyZmFjZSk7XHJcbn1cclxuXHJcbi5jYXJkLXN0cmlwOjotd2Via2l0LXNjcm9sbGJhciB7XHJcbiAgaGVpZ2h0OiAxMnB4O1xyXG59XHJcblxyXG4uY2FyZC1zdHJpcDo6LXdlYmtpdC1zY3JvbGxiYXItdHJhY2sge1xyXG4gIGJhY2tncm91bmQ6ICNlOGYxZjc7XHJcbiAgYm9yZGVyLXJhZGl1czogNnB4O1xyXG59XHJcblxyXG4uY2FyZC1zdHJpcDo6LXdlYmtpdC1zY3JvbGxiYXItdGh1bWIge1xyXG4gIGJhY2tncm91bmQ6ICM3ZmIzZDU7XHJcbiAgYm9yZGVyLXJhZGl1czogNnB4O1xyXG59XHJcblxyXG4uY2FyZC1zdHJpcDo6LXdlYmtpdC1zY3JvbGxiYXItdGh1bWI6aG92ZXIge1xyXG4gIGJhY2tncm91bmQ6ICMzNDk4ZGI7XHJcbn1cclxuXHJcbjpob3N0LWNvbnRleHQoLmRhcmstbW9kZSkgLmNhcmQtc3RyaXAge1xyXG4gIHNjcm9sbGJhci1jb2xvcjogIzhhNmEzZCAjMjMyODJjO1xyXG59XHJcblxyXG46aG9zdC1jb250ZXh0KC5kYXJrLW1vZGUpIC5jYXJkLXN0cmlwOjotd2Via2l0LXNjcm9sbGJhci10cmFjayB7XHJcbiAgYmFja2dyb3VuZDogIzIzMjgyYztcclxufVxyXG5cclxuOmhvc3QtY29udGV4dCguZGFyay1tb2RlKSAuY2FyZC1zdHJpcDo6LXdlYmtpdC1zY3JvbGxiYXItdGh1bWIge1xyXG4gIGJhY2tncm91bmQ6ICM4YTZhM2Q7XHJcbn1cclxuXHJcbjpob3N0LWNvbnRleHQoLmRhcmstbW9kZSkgLmNhcmQtc3RyaXA6Oi13ZWJraXQtc2Nyb2xsYmFyLXRodW1iOmhvdmVyIHtcclxuICBiYWNrZ3JvdW5kOiAjZjBhMDUwO1xyXG59XHJcblxyXG4uY2FyZC1zdHJpcC5kcmFnLW92ZXIge1xyXG4gIGJvcmRlci1jb2xvcjogIzI3YWU2MDtcclxuICBib3gtc2hhZG93OiAwIDAgMCAycHggcmdiYSgzOSwgMTc0LCA5NiwgMC4yNSk7XHJcbn1cclxuXHJcbi5wbGF5LWNhcmQtYm94IHtcclxuICBib3gtc2l6aW5nOiBib3JkZXItYm94O1xyXG4gIGRpc3BsYXk6IGZsZXg7XHJcbiAgZmxleDogMCAwIDY0cHg7XHJcbiAgZmxleC1kaXJlY3Rpb246IGNvbHVtbjtcclxuICBhbGlnbi1pdGVtczogY2VudGVyO1xyXG4gIGp1c3RpZnktY29udGVudDogY2VudGVyO1xyXG4gIGFsaWduLXNlbGY6IGZsZXgtZW5kO1xyXG4gIGdhcDogMnB4O1xyXG4gIHdpZHRoOiA2NHB4O1xyXG4gIGhlaWdodDogNjRweDtcclxuICBwYWRkaW5nOiA4cHg7XHJcbiAgYm9yZGVyOiAycHggc29saWQgIzI3YWU2MDtcclxuICBib3JkZXItcmFkaXVzOiA1MCU7XHJcbiAgYmFja2dyb3VuZDogIzI3YWU2MDtcclxuICBjb2xvcjogd2hpdGU7XHJcbiAgY3Vyc29yOiBwb2ludGVyO1xyXG59XHJcblxyXG4ucGxheS1jYXJkLWJveDpob3ZlcixcclxuLnBsYXktY2FyZC1ib3g6Zm9jdXMtdmlzaWJsZSB7XHJcbiAgYm9yZGVyLWNvbG9yOiAjMzQ5OGRiO1xyXG4gIG91dGxpbmU6IG5vbmU7XHJcbn1cclxuXHJcbi5wbGF5LXBsdXMtc3ltYm9sIHtcclxuICBmb250LXNpemU6IDIuMnJlbTtcclxuICBmb250LXdlaWdodDogMzAwO1xyXG4gIGxpbmUtaGVpZ2h0OiAxO1xyXG59XHJcblxyXG4ucGxheS1jYXJkLWxhYmVsIHtcclxuICBkaXNwbGF5OiBub25lO1xyXG59XHJcblxyXG4uY2FyZC1ib3gge1xyXG4gIGJveC1zaXppbmc6IGJvcmRlci1ib3g7XHJcbiAgZGlzcGxheTogZmxleDtcclxuICBmbGV4OiAwIDAgMTUwcHg7XHJcbiAgZmxleC1kaXJlY3Rpb246IGNvbHVtbjtcclxuICBnYXA6IDZweDtcclxuICB3aWR0aDogMTUwcHg7XHJcbiAgaGVpZ2h0OiAyMTBweDtcclxuICBvdmVyZmxvdzogaGlkZGVuO1xyXG4gIHBhZGRpbmc6IDhweDtcclxuICBib3JkZXI6IDFweCBzb2xpZCAjMzQ0OTVlO1xyXG4gIGJvcmRlci1yYWRpdXM6IDZweDtcclxuICBiYWNrZ3JvdW5kOiB2YXIoLS10aGVtZS1zdXJmYWNlKTtcclxuICBjb2xvcjogdmFyKC0tdGhlbWUtdGV4dCk7XHJcbiAgY3Vyc29yOiBwb2ludGVyO1xyXG59XHJcblxyXG4uY2FyZC1ib3hbZHJhZ2dhYmxlPVwidHJ1ZVwiXSB7XHJcbiAgY3Vyc29yOiBncmFiO1xyXG59XHJcblxyXG4uY2FyZC1ib3hbZHJhZ2dhYmxlPVwidHJ1ZVwiXTphY3RpdmUge1xyXG4gIGN1cnNvcjogZ3JhYmJpbmc7XHJcbn1cclxuXHJcbi5jYXJkLWJveDpob3ZlcixcclxuLmNhcmQtYm94OmZvY3VzLXZpc2libGUge1xyXG4gIGJvcmRlci1jb2xvcjogIzM0OThkYjtcclxuICBib3gtc2hhZG93OiAwIDAgMCAycHggcmdiYSg1MiwgMTUyLCAyMTksIDAuMjUpO1xyXG4gIG91dGxpbmU6IG5vbmU7XHJcbn1cclxuXHJcbi5jYXJkLWJveC5hdHRhY2hlZC10by1zZWxlY3RlZCB7XHJcbiAgYm9yZGVyOiAycHggc29saWQgIzI3YWU2MDtcclxuICBib3gtc2hhZG93OiAwIDAgMCAycHggcmdiYSgzOSwgMTc0LCA5NiwgMC4yOCk7XHJcbn1cclxuXHJcbi5jYXJkLWJveC5zZWxlY3RlZC1jYXJkIHtcclxuICBib3JkZXI6IDNweCBzb2xpZCAjNGZjM2Y3O1xyXG4gIGJveC1zaGFkb3c6IDAgMCAwIDJweCByZ2JhKDc5LCAxOTUsIDI0NywgMC40KTtcclxufVxyXG5cclxuOmhvc3QtY29udGV4dCguZGFyay1tb2RlKSAuY2FyZC1ib3guc2VsZWN0ZWQtY2FyZCB7XHJcbiAgYm9yZGVyLWNvbG9yOiAjZjBhMDUwO1xyXG4gIGJveC1zaGFkb3c6IDAgMCAwIDJweCByZ2JhKDI0MCwgMTYwLCA4MCwgMC40KTtcclxufVxyXG5cclxuLmNhcmQtbmFtZSB7XHJcbiAgYm94LXNpemluZzogYm9yZGVyLWJveDtcclxuICB3aWR0aDogMTAwJTtcclxuICBtaW4td2lkdGg6IDA7XHJcbiAgcGFkZGluZzogNHB4O1xyXG4gIGJvcmRlcjogMXB4IHNvbGlkIHZhcigtLXRoZW1lLWJvcmRlcik7XHJcbiAgYm9yZGVyLXJhZGl1czogM3B4O1xyXG4gIGJhY2tncm91bmQ6IHZhcigtLXRoZW1lLXN1cmZhY2UtbXV0ZWQpO1xyXG4gIGNvbG9yOiB2YXIoLS10aGVtZS10ZXh0KTtcclxuICBmb250LXdlaWdodDogNjAwO1xyXG4gIHRleHQtb3ZlcmZsb3c6IGVsbGlwc2lzO1xyXG59XHJcblxyXG4ubWFuYS1jb3N0LFxyXG4uY3JlYXR1cmUtc3RhdHMge1xyXG4gIG92ZXJmbG93OiBoaWRkZW47XHJcbiAgYWxpZ24tc2VsZjogcmlnaHQ7XHJcbiAgdGV4dC1vdmVyZmxvdzogZWxsaXBzaXM7XHJcbiAgd2hpdGUtc3BhY2U6IG5vd3JhcDtcclxufVxyXG5cclxuLmNyZWF0dXJlLXN0YXRzLWFkZGl0aW9uYWwge1xyXG4gIG92ZXJmbG93OiBoaWRkZW47XHJcbiAgYWxpZ24tc2VsZjogcmlnaHQ7XHJcbiAgdGV4dC1vdmVyZmxvdzogZWxsaXBzaXM7XHJcbiAgd2hpdGUtc3BhY2U6IG5vd3JhcDtcclxuICBjb2xvcjogZ3JlZW5cclxufVxyXG5cclxuLnN0YXRzLXRvZ2dsZSB7XHJcbiAgY3Vyc29yOiBwb2ludGVyO1xyXG59XHJcblxyXG4uc3RhdHMtdG9nZ2xlOmZvY3VzLXZpc2libGUge1xyXG4gIGJvcmRlci1yYWRpdXM6IDNweDtcclxuICBvdXRsaW5lOiAycHggc29saWQgIzM0OThkYjtcclxuICBvdXRsaW5lLW9mZnNldDogMnB4O1xyXG59XHJcblxyXG4ubWFuYS1jb3N0IHtcclxuICBjb2xvcjogdmFyKC0tdGhlbWUtdGV4dC1zdHJvbmcpO1xyXG59XHJcblxyXG4uY2FyZC1kcm9wZG93biB7XHJcbiAgZGlzcGxheTogZmxleDtcclxuICBhbGlnbi1pdGVtczogY2VudGVyO1xyXG4gIGdhcDogNXB4O1xyXG4gIG1pbi13aWR0aDogMDtcclxuICBjb2xvcjogdmFyKC0tdGhlbWUtdGV4dC1zdHJvbmcpO1xyXG4gIGZvbnQtc2l6ZTogMC44cmVtO1xyXG59XHJcblxyXG4uY2FyZC1kcm9wZG93biBpIHtcclxuICBmbGV4OiAwIDAgMTRweDtcclxuICB0ZXh0LWFsaWduOiBjZW50ZXI7XHJcbn1cclxuXHJcbi5jYXJkLWRyb3Bkb3duIHNlbGVjdCB7XHJcbiAgZmxleDogMSAxIDA7XHJcbiAgd2lkdGg6IDA7XHJcbiAgbWluLXdpZHRoOiAwO1xyXG4gIHBhZGRpbmc6IDJweDtcclxuICBib3JkZXI6IDFweCBzb2xpZCB2YXIoLS10aGVtZS1ib3JkZXIpO1xyXG4gIGJvcmRlci1yYWRpdXM6IDNweDtcclxuICBiYWNrZ3JvdW5kOiB2YXIoLS10aGVtZS1zdXJmYWNlKTtcclxuICBjb2xvcjogdmFyKC0tdGhlbWUtdGV4dCk7XHJcbiAgZm9udC1zaXplOiAwLjdyZW07XHJcbn1cclxuXHJcbi50YXBwZWQtc3RhdHVzIHtcclxuICBhbGlnbi1zZWxmOiBjZW50ZXI7XHJcbiAgY29sb3I6IHZhcigtLXRoZW1lLXRleHQtc3Ryb25nKTtcclxuICBsaW5lLWhlaWdodDogMTtcclxuICBmb250LXNpemU6IDEuMzEyNXJlbTtcclxuICBjdXJzb3I6IHBvaW50ZXI7XHJcbiAgdHJhbnNmb3JtOiByb3RhdGUoMGRlZyk7XHJcbn1cclxuXHJcbi50YXBwZWQtc3RhdHVzLnRhcHBlZCB7XHJcbiAgdHJhbnNmb3JtOiByb3RhdGUoOTBkZWcpO1xyXG59XHJcblxyXG4uZm9yZXRvbGQtYmFkZ2Uge1xyXG4gIGFsaWduLXNlbGY6IGZsZXgtc3RhcnQ7XHJcbiAgcGFkZGluZzogMCAwLjRyZW07XHJcbiAgYm9yZGVyLXJhZGl1czogMC41cmVtO1xyXG4gIGJhY2tncm91bmQ6ICM2YjRmYTM7XHJcbiAgY29sb3I6ICNmZmY7XHJcbiAgZm9udC1zaXplOiAwLjdyZW07XHJcbiAgZm9udC13ZWlnaHQ6IDcwMDtcclxuICB0ZXh0LXRyYW5zZm9ybTogdXBwZXJjYXNlO1xyXG59XHJcblxyXG4uc3VtbW9uaW5nLXNpY2stc3RhdHVzIHtcclxuICBhbGlnbi1zZWxmOiBjZW50ZXI7XHJcbiAgY29sb3I6IHZhcigtLXRoZW1lLXRleHQtc3Ryb25nKTtcclxuICBsaW5lLWhlaWdodDogMTtcclxufVxyXG5cclxuLmNyZWF0dXJlLXN0YXRzIHtcclxuICBtYXJnaW4tdG9wOiBhdXRvO1xyXG4gIGZvbnQtd2VpZ2h0OiA2MDA7XHJcbn1cclxuXHJcbi5lbXB0eS1tZXNzYWdlIHtcclxuICBtYXJnaW46IDRweCAwO1xyXG4gIGNvbG9yOiB2YXIoLS10aGVtZS10ZXh0LW11dGVkKTtcclxuICBmb250LXNpemU6IDAuODVyZW07XHJcbn1cclxuXHJcbiJdLCJzb3VyY2VSb290IjoiIn0= */"]
  });
}

/***/ },

/***/ 7487
/*!******************************************************!*\
  !*** ./src/app/shared/card-area/card-area.module.ts ***!
  \******************************************************/
(__unused_webpack_module, __webpack_exports__, __webpack_require__) {

__webpack_require__.r(__webpack_exports__);
/* harmony export */ __webpack_require__.d(__webpack_exports__, {
/* harmony export */   CardAreaModule: () => (/* binding */ CardAreaModule)
/* harmony export */ });
/* harmony import */ var _angular_common__WEBPACK_IMPORTED_MODULE_0__ = __webpack_require__(/*! @angular/common */ 9748);
/* harmony import */ var _angular_forms__WEBPACK_IMPORTED_MODULE_1__ = __webpack_require__(/*! @angular/forms */ 4456);
/* harmony import */ var _card_area_component__WEBPACK_IMPORTED_MODULE_2__ = __webpack_require__(/*! ./card-area.component */ 7952);
/* harmony import */ var _card_play_dialog_card_play_dialog_module__WEBPACK_IMPORTED_MODULE_3__ = __webpack_require__(/*! ../card-play-dialog/card-play-dialog.module */ 4761);
/* harmony import */ var _angular_core__WEBPACK_IMPORTED_MODULE_4__ = __webpack_require__(/*! @angular/core */ 6124);
/* harmony import */ var _angular_core__WEBPACK_IMPORTED_MODULE_5__ = __webpack_require__(/*! @angular/core */ 4363);





class CardAreaModule {
  static ɵfac = function CardAreaModule_Factory(__ngFactoryType__) {
    return new (__ngFactoryType__ || CardAreaModule)();
  };
  static ɵmod = /*@__PURE__*/_angular_core__WEBPACK_IMPORTED_MODULE_4__["ɵɵdefineNgModule"]({
    type: CardAreaModule
  });
  static ɵinj = /*@__PURE__*/_angular_core__WEBPACK_IMPORTED_MODULE_5__["ɵɵdefineInjector"]({
    imports: [_angular_common__WEBPACK_IMPORTED_MODULE_0__.CommonModule, _angular_forms__WEBPACK_IMPORTED_MODULE_1__.FormsModule, _card_play_dialog_card_play_dialog_module__WEBPACK_IMPORTED_MODULE_3__.CardPlayDialogModule]
  });
}
(function () {
  (typeof ngJitMode === "undefined" || ngJitMode) && _angular_core__WEBPACK_IMPORTED_MODULE_4__["ɵɵsetNgModuleScope"](CardAreaModule, {
    declarations: [_card_area_component__WEBPACK_IMPORTED_MODULE_2__.CardAreaComponent],
    imports: [_angular_common__WEBPACK_IMPORTED_MODULE_0__.CommonModule, _angular_forms__WEBPACK_IMPORTED_MODULE_1__.FormsModule, _card_play_dialog_card_play_dialog_module__WEBPACK_IMPORTED_MODULE_3__.CardPlayDialogModule],
    exports: [_card_area_component__WEBPACK_IMPORTED_MODULE_2__.CardAreaComponent]
  });
})();

/***/ },

/***/ 196
/*!***************************************************************************!*\
  !*** ./src/app/shared/card-detail-viewer/card-detail-viewer.component.ts ***!
  \***************************************************************************/
(__unused_webpack_module, __webpack_exports__, __webpack_require__) {

__webpack_require__.r(__webpack_exports__);
/* harmony export */ __webpack_require__.d(__webpack_exports__, {
/* harmony export */   CardDetailViewerComponent: () => (/* binding */ CardDetailViewerComponent)
/* harmony export */ });
/* harmony import */ var _angular_core__WEBPACK_IMPORTED_MODULE_0__ = __webpack_require__(/*! @angular/core */ 4363);
/* harmony import */ var _entities_Counter__WEBPACK_IMPORTED_MODULE_1__ = __webpack_require__(/*! ../../../entities/Counter */ 4548);
/* harmony import */ var _entities_CounterType__WEBPACK_IMPORTED_MODULE_2__ = __webpack_require__(/*! ../../../entities/CounterType */ 4956);
/* harmony import */ var _angular_core__WEBPACK_IMPORTED_MODULE_3__ = __webpack_require__(/*! @angular/core */ 6124);
/* harmony import */ var _angular_forms__WEBPACK_IMPORTED_MODULE_4__ = __webpack_require__(/*! @angular/forms */ 4456);





function CardDetailViewerComponent_Conditional_0_Conditional_6_Template(rf, ctx) {
  if (rf & 1) {
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](0, "span", 6);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtext"](1);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementEnd"]();
  }
  if (rf & 2) {
    const ctx_r1 = _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵnextContext"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtextInterpolate"](ctx_r1.playerName);
  }
}
function CardDetailViewerComponent_Conditional_0_For_17_Template(rf, ctx) {
  if (rf & 1) {
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](0, "option", 13);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtext"](1);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementEnd"]();
  }
  if (rf & 2) {
    const counter_r3 = ctx.$implicit;
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵproperty"]("value", counter_r3.getName());
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtextInterpolate2"]("", counter_r3.getName(), " (", counter_r3.getAmount(), ")");
  }
}
function CardDetailViewerComponent_Conditional_0_Conditional_28_Template(rf, ctx) {
  if (rf & 1) {
    const _r5 = _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵgetCurrentView"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](0, "label", 16)(1, "span");
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtext"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](3, "input", 27);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtwoWayListener"]("ngModelChange", function CardDetailViewerComponent_Conditional_0_Conditional_28_Template_input_ngModelChange_3_listener($event) {
      _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵrestoreView"](_r5);
      const ctx_r1 = _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵnextContext"](2);
      _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtwoWayBindingSet"](ctx_r1.stackQuantity, $event) || (ctx_r1.stackQuantity = $event);
      return _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵresetView"]($event);
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementEnd"]()();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](4, "div", 25)(5, "button", 28);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵlistener"]("click", function CardDetailViewerComponent_Conditional_0_Conditional_28_Template_button_click_5_listener() {
      _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵrestoreView"](_r5);
      const ctx_r1 = _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵnextContext"](2);
      return _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵresetView"](ctx_r1.actOnTokenStack("TAP"));
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtext"](6, "Tap");
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](7, "button", 28);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵlistener"]("click", function CardDetailViewerComponent_Conditional_0_Conditional_28_Template_button_click_7_listener() {
      _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵrestoreView"](_r5);
      const ctx_r1 = _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵnextContext"](2);
      return _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵresetView"](ctx_r1.actOnTokenStack("UNTAP"));
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtext"](8, "Untap");
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](9, "button", 28);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵlistener"]("click", function CardDetailViewerComponent_Conditional_0_Conditional_28_Template_button_click_9_listener() {
      _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵrestoreView"](_r5);
      const ctx_r1 = _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵnextContext"](2);
      return _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵresetView"](ctx_r1.actOnTokenStack("ADD_COUNTER"));
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtext"](10, "Add counter");
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](11, "button", 28);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵlistener"]("click", function CardDetailViewerComponent_Conditional_0_Conditional_28_Template_button_click_11_listener() {
      _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵrestoreView"](_r5);
      const ctx_r1 = _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵnextContext"](2);
      return _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵresetView"](ctx_r1.actOnTokenStack("DESTROY"));
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtext"](12, "Destroy");
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](13, "button", 28);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵlistener"]("click", function CardDetailViewerComponent_Conditional_0_Conditional_28_Template_button_click_13_listener() {
      _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵrestoreView"](_r5);
      const ctx_r1 = _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵnextContext"](2);
      return _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵresetView"](ctx_r1.actOnTokenStack("EXILE"));
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtext"](14, "Exile");
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](15, "button", 28);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵlistener"]("click", function CardDetailViewerComponent_Conditional_0_Conditional_28_Template_button_click_15_listener() {
      _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵrestoreView"](_r5);
      const ctx_r1 = _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵnextContext"](2);
      return _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵresetView"](ctx_r1.actOnTokenStack("REMOVE"));
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtext"](16, "Remove");
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementEnd"]()();
  }
  if (rf & 2) {
    const selectedCard_r4 = _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵnextContext"]();
    const ctx_r1 = _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵnextContext"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵadvance"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtextInterpolate1"]("Stack quantity (1-", selectedCard_r4.stackCount, ")");
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵproperty"]("max", selectedCard_r4.stackCount);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtwoWayProperty"]("ngModel", ctx_r1.stackQuantity);
  }
}
function CardDetailViewerComponent_Conditional_0_Conditional_31_Template(rf, ctx) {
  if (rf & 1) {
    const _r6 = _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵgetCurrentView"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](0, "div", 19)(1, "div", 29)(2, "span", 30);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵlistener"]("click", function CardDetailViewerComponent_Conditional_0_Conditional_31_Template_span_click_2_listener() {
      _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵrestoreView"](_r6);
      const selectedCard_r4 = _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵnextContext"]();
      const ctx_r1 = _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵnextContext"]();
      return _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵresetView"](ctx_r1.toggleRawStats(selectedCard_r4));
    })("keydown.enter", function CardDetailViewerComponent_Conditional_0_Conditional_31_Template_span_keydown_enter_2_listener() {
      _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵrestoreView"](_r6);
      const selectedCard_r4 = _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵnextContext"]();
      const ctx_r1 = _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵnextContext"]();
      return _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵresetView"](ctx_r1.toggleRawStats(selectedCard_r4));
    })("keydown.space", function CardDetailViewerComponent_Conditional_0_Conditional_31_Template_span_keydown_space_2_listener($event) {
      _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵrestoreView"](_r6);
      const selectedCard_r4 = _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵnextContext"]();
      const ctx_r1 = _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵnextContext"]();
      ctx_r1.toggleRawStats(selectedCard_r4);
      return _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵresetView"]($event.preventDefault());
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtext"](3);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](4, "div", 31);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtext"](5, "Power");
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementEnd"]()();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](6, "div", 29)(7, "span", 30);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵlistener"]("click", function CardDetailViewerComponent_Conditional_0_Conditional_31_Template_span_click_7_listener() {
      _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵrestoreView"](_r6);
      const selectedCard_r4 = _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵnextContext"]();
      const ctx_r1 = _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵnextContext"]();
      return _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵresetView"](ctx_r1.toggleRawStats(selectedCard_r4));
    })("keydown.enter", function CardDetailViewerComponent_Conditional_0_Conditional_31_Template_span_keydown_enter_7_listener() {
      _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵrestoreView"](_r6);
      const selectedCard_r4 = _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵnextContext"]();
      const ctx_r1 = _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵnextContext"]();
      return _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵresetView"](ctx_r1.toggleRawStats(selectedCard_r4));
    })("keydown.space", function CardDetailViewerComponent_Conditional_0_Conditional_31_Template_span_keydown_space_7_listener($event) {
      _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵrestoreView"](_r6);
      const selectedCard_r4 = _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵnextContext"]();
      const ctx_r1 = _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵnextContext"]();
      ctx_r1.toggleRawStats(selectedCard_r4);
      return _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵresetView"]($event.preventDefault());
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtext"](8);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](9, "div", 31);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtext"](10, "Toughness");
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementEnd"]()()();
  }
  if (rf & 2) {
    const selectedCard_r4 = _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵnextContext"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵadvance"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵproperty"]("title", selectedCard_r4.rawStats ? "Click to show stats with counters and attachments" : "Click to show base power and toughness");
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtextInterpolate1"](" ", selectedCard_r4.rawStats ? selectedCard_r4.getPower() : selectedCard_r4.getModifiedPower(), " ");
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵadvance"](4);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵproperty"]("title", selectedCard_r4.rawStats ? "Click to show stats with counters and attachments" : "Click to show base power and toughness");
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtextInterpolate1"](" ", selectedCard_r4.rawStats ? selectedCard_r4.getToughness() : selectedCard_r4.getModifiedToughness(), " ");
  }
}
function CardDetailViewerComponent_Conditional_0_For_40_Template(rf, ctx) {
  if (rf & 1) {
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](0, "option", 13);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtext"](1);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementEnd"]();
  }
  if (rf & 2) {
    const attachedCard_r7 = ctx.$implicit;
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵproperty"]("value", attachedCard_r7.getName());
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtextInterpolate"](attachedCard_r7.getName());
  }
}
function CardDetailViewerComponent_Conditional_0_Template(rf, ctx) {
  if (rf & 1) {
    const _r1 = _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵgetCurrentView"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](0, "div", 0)(1, "div", 3);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtext"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](3, "div", 4)(4, "span", 5);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtext"](5);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵconditionalCreate"](6, CardDetailViewerComponent_Conditional_0_Conditional_6_Template, 2, 1, "span", 6);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](7, "div", 7);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtext"](8);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](9, "section", 8)(10, "div", 9);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtext"](11, "Counters:");
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](12, "div", 10)(13, "select", 11)(14, "option", 12);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtext"](15);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵrepeaterCreate"](16, CardDetailViewerComponent_Conditional_0_For_17_Template, 2, 3, "option", 13, _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵrepeaterTrackByIndex"]);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](18, "button", 14);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵlistener"]("click", function CardDetailViewerComponent_Conditional_0_Template_button_click_18_listener() {
      _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵrestoreView"](_r1);
      const ctx_r1 = _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵnextContext"]();
      return _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵresetView"](ctx_r1.openCounterDialog());
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelement"](19, "i", 15);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementEnd"]()()();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](20, "label", 16)(21, "input", 17);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtwoWayListener"]("ngModelChange", function CardDetailViewerComponent_Conditional_0_Template_input_ngModelChange_21_listener($event) {
      const selectedCard_r4 = _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵrestoreView"](_r1);
      _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtwoWayBindingSet"](selectedCard_r4.tapped, $event) || (selectedCard_r4.tapped = $event);
      return _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵresetView"]($event);
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](22, "span");
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtext"](23, "Tapped");
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementEnd"]()();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](24, "label", 16)(25, "input", 17);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtwoWayListener"]("ngModelChange", function CardDetailViewerComponent_Conditional_0_Template_input_ngModelChange_25_listener($event) {
      const selectedCard_r4 = _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵrestoreView"](_r1);
      _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtwoWayBindingSet"](selectedCard_r4.summoningSick, $event) || (selectedCard_r4.summoningSick = $event);
      return _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵresetView"]($event);
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](26, "span");
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtext"](27, "Summoning sick");
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementEnd"]()();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵconditionalCreate"](28, CardDetailViewerComponent_Conditional_0_Conditional_28_Template, 17, 3);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](29, "a", 18);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtext"](30, " Search on Scryfall ");
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵconditionalCreate"](31, CardDetailViewerComponent_Conditional_0_Conditional_31_Template, 11, 4, "div", 19);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](32, "div", 20)(33, "div", 9);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtext"](34, "Attached Equipment and Auras:");
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](35, "div", 10)(36, "select", 21)(37, "option", 12);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtext"](38);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵrepeaterCreate"](39, CardDetailViewerComponent_Conditional_0_For_40_Template, 2, 2, "option", 13, _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵrepeaterTrackByIndex"]);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](41, "button", 22);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵlistener"]("click", function CardDetailViewerComponent_Conditional_0_Template_button_click_41_listener() {
      _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵrestoreView"](_r1);
      const ctx_r1 = _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵnextContext"]();
      return _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵresetView"](ctx_r1.openAttachmentDialog());
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelement"](42, "i", 15);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementEnd"]()()();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](43, "div", 23)(44, "div", 24);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtext"](45, "Actions:");
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](46, "div", 25)(47, "button", 26);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtext"](48, "Destroy");
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](49, "button", 26);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtext"](50, "Bounce to Hand");
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](51, "button", 26);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtext"](52, "Exile");
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](53, "button", 26);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtext"](54, "Move Control To");
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](55, "button", 26);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtext"](56, "Create Token");
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementEnd"]()()()();
  }
  if (rf & 2) {
    const selectedCard_r4 = ctx;
    const ctx_r1 = _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵnextContext"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵadvance"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtextInterpolate"](selectedCard_r4.getName());
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵadvance"](3);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtextInterpolate"](selectedCard_r4.getManaCost());
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵconditional"](ctx_r1.playerName ? 6 : -1);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵadvance"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtextInterpolate"](selectedCard_r4.getText());
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵadvance"](5);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵproperty"]("value", (selectedCard_r4.counters[0] == null ? null : selectedCard_r4.counters[0].getName()) ?? "");
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵadvance"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtextInterpolate1"](" ", selectedCard_r4.counters.length ? "Select a counter" : "No counters", " ");
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵrepeater"](selectedCard_r4.counters);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵadvance"](5);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtwoWayProperty"]("ngModel", selectedCard_r4.tapped);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵadvance"](4);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtwoWayProperty"]("ngModel", selectedCard_r4.summoningSick);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵadvance"](3);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵconditional"](selectedCard_r4.isToken ? 28 : -1);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵproperty"]("href", ctx_r1.getScryfallUrl(selectedCard_r4), _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵsanitizeUrl"]);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵadvance"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵconditional"](ctx_r1.isCreature(selectedCard_r4) ? 31 : -1);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵadvance"](5);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵproperty"]("value", (selectedCard_r4.attached[0] == null ? null : selectedCard_r4.attached[0].getName()) ?? "");
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵadvance"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtextInterpolate1"](" ", selectedCard_r4.attached.length ? "Select an attached card" : "No attached cards", " ");
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵrepeater"](selectedCard_r4.attached);
  }
}
function CardDetailViewerComponent_Conditional_1_Template(rf, ctx) {
  if (rf & 1) {
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](0, "div", 1);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtext"](1, " Select a card to view its details. ");
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementEnd"]();
  }
}
function CardDetailViewerComponent_Conditional_2_Conditional_7_For_2_Template(rf, ctx) {
  if (rf & 1) {
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](0, "li");
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtext"](1);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementEnd"]();
  }
  if (rf & 2) {
    const counter_r10 = ctx.$implicit;
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtextInterpolate2"]("", counter_r10.getName(), ": ", counter_r10.getAmount());
  }
}
function CardDetailViewerComponent_Conditional_2_Conditional_7_ForEmpty_3_Template(rf, ctx) {
  if (rf & 1) {
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](0, "li");
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtext"](1, "No counters on this card.");
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementEnd"]();
  }
}
function CardDetailViewerComponent_Conditional_2_Conditional_7_For_9_Template(rf, ctx) {
  if (rf & 1) {
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](0, "option", 42);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtext"](1);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementEnd"]();
  }
  if (rf & 2) {
    const counterType_r11 = ctx.$implicit;
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵproperty"]("ngValue", counterType_r11);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtextInterpolate"](counterType_r11);
  }
}
function CardDetailViewerComponent_Conditional_2_Conditional_7_Conditional_10_Template(rf, ctx) {
  if (rf & 1) {
    const _r12 = _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵgetCurrentView"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](0, "label");
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtext"](1, " Name ");
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](2, "input", 46);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtwoWayListener"]("ngModelChange", function CardDetailViewerComponent_Conditional_2_Conditional_7_Conditional_10_Template_input_ngModelChange_2_listener($event) {
      _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵrestoreView"](_r12);
      const ctx_r1 = _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵnextContext"](3);
      _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtwoWayBindingSet"](ctx_r1.otherCounterName, $event) || (ctx_r1.otherCounterName = $event);
      return _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵresetView"]($event);
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementEnd"]()();
  }
  if (rf & 2) {
    const ctx_r1 = _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵnextContext"](3);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵadvance"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtwoWayProperty"]("ngModel", ctx_r1.otherCounterName);
  }
}
function CardDetailViewerComponent_Conditional_2_Conditional_7_Conditional_19_Template(rf, ctx) {
  if (rf & 1) {
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](0, "p", 45);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtext"](1);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementEnd"]();
  }
  if (rf & 2) {
    const ctx_r1 = _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵnextContext"](3);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtextInterpolate"](ctx_r1.counterMessage);
  }
}
function CardDetailViewerComponent_Conditional_2_Conditional_7_Template(rf, ctx) {
  if (rf & 1) {
    const _r9 = _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵgetCurrentView"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](0, "ul", 39);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵrepeaterCreate"](1, CardDetailViewerComponent_Conditional_2_Conditional_7_For_2_Template, 2, 2, "li", null, _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵrepeaterTrackByIndex"], false, CardDetailViewerComponent_Conditional_2_Conditional_7_ForEmpty_3_Template, 2, 0, "li");
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](4, "div", 40)(5, "label");
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtext"](6, " Type ");
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](7, "select", 41);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtwoWayListener"]("ngModelChange", function CardDetailViewerComponent_Conditional_2_Conditional_7_Template_select_ngModelChange_7_listener($event) {
      _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵrestoreView"](_r9);
      const ctx_r1 = _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵnextContext"](2);
      _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtwoWayBindingSet"](ctx_r1.selectedCounterType, $event) || (ctx_r1.selectedCounterType = $event);
      return _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵresetView"]($event);
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵrepeaterCreate"](8, CardDetailViewerComponent_Conditional_2_Conditional_7_For_9_Template, 2, 2, "option", 42, _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵrepeaterTrackByIdentity"]);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementEnd"]()();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵconditionalCreate"](10, CardDetailViewerComponent_Conditional_2_Conditional_7_Conditional_10_Template, 3, 1, "label");
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](11, "label");
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtext"](12, " Amount ");
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](13, "input", 43);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtwoWayListener"]("ngModelChange", function CardDetailViewerComponent_Conditional_2_Conditional_7_Template_input_ngModelChange_13_listener($event) {
      _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵrestoreView"](_r9);
      const ctx_r1 = _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵnextContext"](2);
      _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtwoWayBindingSet"](ctx_r1.counterAmount, $event) || (ctx_r1.counterAmount = $event);
      return _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵresetView"]($event);
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementEnd"]()();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](14, "div", 44)(15, "button", 38);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵlistener"]("click", function CardDetailViewerComponent_Conditional_2_Conditional_7_Template_button_click_15_listener() {
      _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵrestoreView"](_r9);
      const ctx_r1 = _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵnextContext"](2);
      return _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵresetView"](ctx_r1.addCounter());
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtext"](16, "Add");
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](17, "button", 38);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵlistener"]("click", function CardDetailViewerComponent_Conditional_2_Conditional_7_Template_button_click_17_listener() {
      _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵrestoreView"](_r9);
      const ctx_r1 = _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵnextContext"](2);
      return _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵresetView"](ctx_r1.removeCounter());
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtext"](18, "Remove");
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementEnd"]()()();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵconditionalCreate"](19, CardDetailViewerComponent_Conditional_2_Conditional_7_Conditional_19_Template, 2, 1, "p", 45);
  }
  if (rf & 2) {
    const ctx_r1 = _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵnextContext"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵrepeater"](ctx.counters);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵadvance"](6);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtwoWayProperty"]("ngModel", ctx_r1.selectedCounterType);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵrepeater"](ctx_r1.counterTypes);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵadvance"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵconditional"](ctx_r1.selectedCounterType === ctx_r1.CounterType.OTHER ? 10 : -1);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵadvance"](3);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtwoWayProperty"]("ngModel", ctx_r1.counterAmount);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵadvance"](6);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵconditional"](ctx_r1.counterMessage ? 19 : -1);
  }
}
function CardDetailViewerComponent_Conditional_2_Conditional_8_For_7_Template(rf, ctx) {
  if (rf & 1) {
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](0, "option", 42);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtext"](1);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementEnd"]();
  }
  if (rf & 2) {
    const battlefieldCard_r14 = ctx.$implicit;
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵproperty"]("ngValue", battlefieldCard_r14);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtextInterpolate"](battlefieldCard_r14.getName());
  }
}
function CardDetailViewerComponent_Conditional_2_Conditional_8_Conditional_8_Template(rf, ctx) {
  if (rf & 1) {
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](0, "p");
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtext"](1, "No other battlefield cards are available to attach.");
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementEnd"]();
  }
}
function CardDetailViewerComponent_Conditional_2_Conditional_8_For_17_Template(rf, ctx) {
  if (rf & 1) {
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](0, "option", 42);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtext"](1);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementEnd"]();
  }
  if (rf & 2) {
    const attachedCard_r15 = ctx.$implicit;
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵproperty"]("ngValue", attachedCard_r15);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtextInterpolate"](attachedCard_r15.getName());
  }
}
function CardDetailViewerComponent_Conditional_2_Conditional_8_Conditional_18_Template(rf, ctx) {
  if (rf & 1) {
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](0, "p");
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtext"](1, "No cards are attached.");
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementEnd"]();
  }
}
function CardDetailViewerComponent_Conditional_2_Conditional_8_Conditional_21_Template(rf, ctx) {
  if (rf & 1) {
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](0, "p", 45);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtext"](1);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementEnd"]();
  }
  if (rf & 2) {
    const ctx_r1 = _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵnextContext"](3);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtextInterpolate"](ctx_r1.attachmentMessage);
  }
}
function CardDetailViewerComponent_Conditional_2_Conditional_8_Template(rf, ctx) {
  if (rf & 1) {
    const _r13 = _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵgetCurrentView"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](0, "div", 47)(1, "label");
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtext"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](3, "select", 48);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtwoWayListener"]("ngModelChange", function CardDetailViewerComponent_Conditional_2_Conditional_8_Template_select_ngModelChange_3_listener($event) {
      _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵrestoreView"](_r13);
      const ctx_r1 = _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵnextContext"](2);
      _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtwoWayBindingSet"](ctx_r1.attachmentToAdd, $event) || (ctx_r1.attachmentToAdd = $event);
      return _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵresetView"]($event);
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](4, "option", 42);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtext"](5, "Select a battlefield card");
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵrepeaterCreate"](6, CardDetailViewerComponent_Conditional_2_Conditional_8_For_7_Template, 2, 2, "option", 42, _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵrepeaterTrackByIdentity"]);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementEnd"]()();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵconditionalCreate"](8, CardDetailViewerComponent_Conditional_2_Conditional_8_Conditional_8_Template, 2, 0, "p");
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](9, "button", 49);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵlistener"]("click", function CardDetailViewerComponent_Conditional_2_Conditional_8_Template_button_click_9_listener() {
      _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵrestoreView"](_r13);
      const ctx_r1 = _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵnextContext"](2);
      return _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵresetView"](ctx_r1.addAttachment());
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtext"](10, " Attach ");
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](11, "label");
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtext"](12, " Remove an attached card ");
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](13, "select", 50);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtwoWayListener"]("ngModelChange", function CardDetailViewerComponent_Conditional_2_Conditional_8_Template_select_ngModelChange_13_listener($event) {
      _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵrestoreView"](_r13);
      const ctx_r1 = _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵnextContext"](2);
      _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtwoWayBindingSet"](ctx_r1.attachmentToRemove, $event) || (ctx_r1.attachmentToRemove = $event);
      return _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵresetView"]($event);
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](14, "option", 42);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtext"](15, "Select an attached card");
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵrepeaterCreate"](16, CardDetailViewerComponent_Conditional_2_Conditional_8_For_17_Template, 2, 2, "option", 42, _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵrepeaterTrackByIdentity"]);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementEnd"]()();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵconditionalCreate"](18, CardDetailViewerComponent_Conditional_2_Conditional_8_Conditional_18_Template, 2, 0, "p");
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](19, "button", 49);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵlistener"]("click", function CardDetailViewerComponent_Conditional_2_Conditional_8_Template_button_click_19_listener() {
      _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵrestoreView"](_r13);
      const ctx_r1 = _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵnextContext"](2);
      return _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵresetView"](ctx_r1.removeAttachment());
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtext"](20, " Remove ");
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementEnd"]()();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵconditionalCreate"](21, CardDetailViewerComponent_Conditional_2_Conditional_8_Conditional_21_Template, 2, 1, "p", 45);
  }
  if (rf & 2) {
    const selectedCard_r16 = ctx;
    const ctx_r1 = _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵnextContext"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵadvance"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtextInterpolate1"](" Attach a battlefield card to ", selectedCard_r16.getName(), " ");
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtwoWayProperty"]("ngModel", ctx_r1.attachmentToAdd);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵproperty"]("ngValue", null);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵadvance"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵrepeater"](ctx_r1.attachableBattlefieldCards);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵadvance"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵconditional"](ctx_r1.attachableBattlefieldCards.length === 0 ? 8 : -1);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵproperty"]("disabled", !ctx_r1.attachmentToAdd);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵadvance"](4);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtwoWayProperty"]("ngModel", ctx_r1.attachmentToRemove);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵproperty"]("ngValue", null);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵadvance"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵrepeater"](selectedCard_r16.attached);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵadvance"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵconditional"](selectedCard_r16.attached.length === 0 ? 18 : -1);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵproperty"]("disabled", !ctx_r1.attachmentToRemove);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵadvance"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵconditional"](ctx_r1.attachmentMessage ? 21 : -1);
  }
}
function CardDetailViewerComponent_Conditional_2_Template(rf, ctx) {
  if (rf & 1) {
    const _r8 = _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵgetCurrentView"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](0, "div", 32);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵlistener"]("click", function CardDetailViewerComponent_Conditional_2_Template_div_click_0_listener() {
      _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵrestoreView"](_r8);
      const ctx_r1 = _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵnextContext"]();
      return _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵresetView"](ctx_r1.closeDialog());
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](1, "section", 33);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵlistener"]("click", function CardDetailViewerComponent_Conditional_2_Template_section_click_1_listener($event) {
      return $event.stopPropagation();
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](2, "header", 34)(3, "h2", 35);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtext"](4);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](5, "button", 36);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵlistener"]("click", function CardDetailViewerComponent_Conditional_2_Template_button_click_5_listener() {
      _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵrestoreView"](_r8);
      const ctx_r1 = _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵnextContext"]();
      return _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵresetView"](ctx_r1.closeDialog());
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtext"](6, "\u00D7");
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementEnd"]()();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵconditionalCreate"](7, CardDetailViewerComponent_Conditional_2_Conditional_7_Template, 20, 5);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵconditionalCreate"](8, CardDetailViewerComponent_Conditional_2_Conditional_8_Template, 22, 10);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](9, "footer", 37)(10, "button", 38);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵlistener"]("click", function CardDetailViewerComponent_Conditional_2_Template_button_click_10_listener() {
      _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵrestoreView"](_r8);
      const ctx_r1 = _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵnextContext"]();
      return _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵresetView"](ctx_r1.closeDialog());
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtext"](11, "Close");
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementEnd"]()()()();
  }
  if (rf & 2) {
    let tmp_3_0;
    let tmp_4_0;
    const dialog_r17 = ctx;
    const ctx_r1 = _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵnextContext"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵadvance"](4);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtextInterpolate1"](" ", dialog_r17 === "counters" ? "Edit counters" : "Edit attached cards", " ");
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵadvance"](3);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵconditional"]((tmp_3_0 = dialog_r17 === "counters" && ctx_r1.card) ? 7 : -1, tmp_3_0);
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵconditional"]((tmp_4_0 = dialog_r17 === "attachments" && ctx_r1.card) ? 8 : -1, tmp_4_0);
  }
}
class CardDetailViewerComponent {
  card = null;
  playerName = '';
  battlefieldCards = [];
  tokenStackAction = new _angular_core__WEBPACK_IMPORTED_MODULE_0__.EventEmitter();
  stackQuantity = 1;
  CounterType = _entities_CounterType__WEBPACK_IMPORTED_MODULE_2__.CounterType;
  counterTypes = [_entities_CounterType__WEBPACK_IMPORTED_MODULE_2__.CounterType.PLUS_ONE_PLUS_ONE, _entities_CounterType__WEBPACK_IMPORTED_MODULE_2__.CounterType.MINUS_ONE_MINUS_ONE, _entities_CounterType__WEBPACK_IMPORTED_MODULE_2__.CounterType.CHARGE, _entities_CounterType__WEBPACK_IMPORTED_MODULE_2__.CounterType.LOYALTY, _entities_CounterType__WEBPACK_IMPORTED_MODULE_2__.CounterType.POISON, _entities_CounterType__WEBPACK_IMPORTED_MODULE_2__.CounterType.ENERGY, _entities_CounterType__WEBPACK_IMPORTED_MODULE_2__.CounterType.SAGA, _entities_CounterType__WEBPACK_IMPORTED_MODULE_2__.CounterType.QUEST, _entities_CounterType__WEBPACK_IMPORTED_MODULE_2__.CounterType.PERSIST, _entities_CounterType__WEBPACK_IMPORTED_MODULE_2__.CounterType.PROGRESS, _entities_CounterType__WEBPACK_IMPORTED_MODULE_2__.CounterType.OTHER];
  selectedCounterType = _entities_CounterType__WEBPACK_IMPORTED_MODULE_2__.CounterType.PLUS_ONE_PLUS_ONE;
  counterAmount = 1;
  otherCounterName = '';
  counterMessage = '';
  activeDialog = null;
  attachmentToAdd = null;
  attachmentToRemove = null;
  attachmentMessage = '';
  get attachableBattlefieldCards() {
    return this.battlefieldCards.filter(candidate => candidate !== this.card && !this.card?.attached.includes(candidate));
  }
  isCreature(card) {
    return card.getTypes().some(type => type.toLocaleLowerCase() === 'creature');
  }
  toggleRawStats(card) {
    card.rawStats = !card.rawStats;
  }
  addCounter() {
    if (!this.card) {
      return;
    }
    const amount = this.getValidCounterAmount();
    const name = this.getCounterName();
    if (amount === null || !name) {
      if (!name) {
        this.counterMessage = 'Enter a name for the other counter type.';
      }
      return;
    }
    this.card.addCounter(new _entities_Counter__WEBPACK_IMPORTED_MODULE_1__.Counter(this.selectedCounterType, amount, name));
    this.counterMessage = '';
  }
  openCounterDialog() {
    this.counterMessage = '';
    this.activeDialog = 'counters';
  }
  removeCounter() {
    if (!this.card) {
      return;
    }
    const amount = this.getValidCounterAmount();
    const name = this.getCounterName();
    if (amount === null || !name) {
      if (!name) {
        this.counterMessage = 'Enter a name for the other counter type.';
      }
      return;
    }
    const counterIndex = this.card.counters.findIndex(counter => counter.getType() === this.selectedCounterType && counter.getName() === name);
    if (counterIndex === -1) {
      this.counterMessage = `No ${name} counters are on this card.`;
      return;
    }
    const counter = this.card.counters[counterIndex];
    if (amount >= counter.getAmount()) {
      this.card.counters.splice(counterIndex, 1);
    } else {
      counter.setAmount(counter.getAmount() - amount);
    }
    this.counterMessage = '';
  }
  openAttachmentDialog() {
    this.attachmentMessage = '';
    this.attachmentToAdd = null;
    this.attachmentToRemove = this.card?.attached[0] ?? null;
    this.activeDialog = 'attachments';
  }
  addAttachment() {
    const selectedCard = this.card;
    const attachedCard = this.attachmentToAdd;
    if (!selectedCard || !attachedCard || attachedCard === selectedCard) {
      this.attachmentMessage = 'Choose a different card from the battlefield.';
      return;
    }
    for (const battlefieldCard of this.battlefieldCards) {
      battlefieldCard.attached = battlefieldCard.attached.filter(card => card !== attachedCard);
    }
    selectedCard.attached.push(attachedCard);
    this.attachmentToAdd = null;
    this.attachmentMessage = '';
  }
  removeAttachment() {
    const selectedCard = this.card;
    const attachedCard = this.attachmentToRemove;
    if (!selectedCard || !attachedCard) {
      this.attachmentMessage = 'Choose an attached card to remove.';
      return;
    }
    const attachedIndex = selectedCard.attached.indexOf(attachedCard);
    if (attachedIndex === -1) {
      this.attachmentMessage = 'That card is no longer attached.';
      return;
    }
    selectedCard.attached.splice(attachedIndex, 1);
    this.attachmentToRemove = selectedCard.attached[0] ?? null;
    this.attachmentMessage = '';
  }
  actOnTokenStack(action) {
    if (!this.card?.gameInstanceId || !this.card.isToken) {
      return;
    }
    const maximum = this.card.stackCount || 1;
    if (!Number.isInteger(this.stackQuantity) || this.stackQuantity < 1 || this.stackQuantity > maximum) {
      this.attachmentMessage = `Choose a quantity from 1 to ${maximum}.`;
      return;
    }
    this.tokenStackAction.emit({
      sourceInstanceId: this.card.gameInstanceId,
      quantity: this.stackQuantity,
      action,
      counterType: this.selectedCounterType,
      counterName: this.getCounterName(),
      counterAmount: this.getValidCounterAmount() ?? 1
    });
  }
  closeDialog() {
    this.activeDialog = null;
    this.counterMessage = '';
    this.attachmentMessage = '';
  }
  getValidCounterAmount() {
    if (!Number.isInteger(this.counterAmount) || this.counterAmount < 1) {
      this.counterMessage = 'Enter a positive whole number of counters.';
      return null;
    }
    return this.counterAmount;
  }
  getCounterName() {
    return this.selectedCounterType === _entities_CounterType__WEBPACK_IMPORTED_MODULE_2__.CounterType.OTHER ? this.otherCounterName.trim() : this.selectedCounterType;
  }
  getScryfallUrl(card) {
    return `https://scryfall.com/search?q=${encodeURIComponent(card.getName())}`;
  }
  static ɵfac = function CardDetailViewerComponent_Factory(__ngFactoryType__) {
    return new (__ngFactoryType__ || CardDetailViewerComponent)();
  };
  static ɵcmp = /*@__PURE__*/_angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵdefineComponent"]({
    type: CardDetailViewerComponent,
    selectors: [["app-card-detail-viewer"]],
    inputs: {
      card: "card",
      playerName: "playerName",
      battlefieldCards: "battlefieldCards"
    },
    outputs: {
      tokenStackAction: "tokenStackAction"
    },
    standalone: false,
    decls: 3,
    vars: 2,
    consts: [[1, "card-detail"], [1, "card-detail", "empty-detail"], [1, "detail-dialog-backdrop"], [1, "detail-card-name"], [1, "card-cost-line"], [1, "detail-mana-cost"], [1, "owner-name"], [1, "card-text"], [1, "counter-section"], [1, "section-title"], [1, "management-control-row"], ["aria-label", "Counters on selected card", 3, "value"], ["value", "", "disabled", ""], [3, "value"], ["type", "button", "aria-label", "Edit counters", "title", "Edit counters", 1, "management-edit-button", 3, "click"], ["aria-hidden", "true", 1, "pi", "pi-pencil"], [1, "tapped-control"], ["type", "checkbox", 3, "ngModelChange", "ngModel"], ["target", "_blank", "rel", "noopener noreferrer", 1, "scryfall-link", 3, "href"], [1, "creature-stats"], [1, "attached-cards"], ["aria-label", "Attached equipment and auras", 3, "value"], ["type", "button", "aria-label", "Edit attached cards", "title", "Edit attached cards", 1, "management-edit-button", 3, "click"], [1, "actions-section"], [1, "actions-title"], [1, "action-buttons"], [1, "action-button"], ["type", "number", "min", "1", 3, "ngModelChange", "max", "ngModel"], ["type", "button", 1, "action-button", 3, "click"], [1, "creature-stat"], ["role", "button", "tabindex", "0", "aria-label", "Toggle displayed power and toughness", 1, "stat-value", "stats-toggle", 3, "click", "keydown.enter", "keydown.space", "title"], [1, "stat-label"], [1, "detail-dialog-backdrop", 3, "click"], ["role", "dialog", "aria-modal", "true", "aria-labelledby", "card-management-dialog-title", 1, "detail-dialog", 3, "click"], [1, "detail-dialog-header"], ["id", "card-management-dialog-title"], ["type", "button", "aria-label", "Close dialog", 1, "dialog-close", 3, "click"], [1, "detail-dialog-actions"], ["type", "button", 1, "counter-action", 3, "click"], [1, "counter-list"], [1, "counter-editor"], ["aria-label", "Counter type", 3, "ngModelChange", "ngModel"], [3, "ngValue"], ["type", "number", "min", "1", "step", "1", "aria-label", "Counter amount", 3, "ngModelChange", "ngModel"], [1, "counter-actions"], ["role", "status", 1, "counter-message"], ["type", "text", "aria-label", "Other counter name", 3, "ngModelChange", "ngModel"], [1, "attachment-editor"], ["aria-label", "Choose a battlefield card to attach", 3, "ngModelChange", "ngModel"], ["type", "button", 1, "counter-action", 3, "click", "disabled"], ["aria-label", "Choose an attached card to remove", 3, "ngModelChange", "ngModel"]],
    template: function CardDetailViewerComponent_Template(rf, ctx) {
      if (rf & 1) {
        _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵconditionalCreate"](0, CardDetailViewerComponent_Conditional_0_Template, 57, 13, "div", 0)(1, CardDetailViewerComponent_Conditional_1_Template, 2, 0, "div", 1);
        _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵconditionalCreate"](2, CardDetailViewerComponent_Conditional_2_Template, 12, 3, "div", 2);
      }
      if (rf & 2) {
        let tmp_0_0;
        let tmp_1_0;
        _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵconditional"]((tmp_0_0 = ctx.card) ? 0 : 1, tmp_0_0);
        _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵadvance"](2);
        _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵconditional"]((tmp_1_0 = ctx.activeDialog) ? 2 : -1, tmp_1_0);
      }
    },
    dependencies: [_angular_forms__WEBPACK_IMPORTED_MODULE_4__.NgSelectOption, _angular_forms__WEBPACK_IMPORTED_MODULE_4__["ɵNgSelectMultipleOption"], _angular_forms__WEBPACK_IMPORTED_MODULE_4__.DefaultValueAccessor, _angular_forms__WEBPACK_IMPORTED_MODULE_4__.NumberValueAccessor, _angular_forms__WEBPACK_IMPORTED_MODULE_4__.CheckboxControlValueAccessor, _angular_forms__WEBPACK_IMPORTED_MODULE_4__.SelectControlValueAccessor, _angular_forms__WEBPACK_IMPORTED_MODULE_4__.NgControlStatus, _angular_forms__WEBPACK_IMPORTED_MODULE_4__.MinValidator, _angular_forms__WEBPACK_IMPORTED_MODULE_4__.MaxValidator, _angular_forms__WEBPACK_IMPORTED_MODULE_4__.NgModel],
    styles: ["[_nghost-%COMP%] {\n  display: block;\n  min-width: 0;\n}\n\n.card-detail[_ngcontent-%COMP%], \n.card-detail[_ngcontent-%COMP%]   *[_ngcontent-%COMP%] {\n  box-sizing: border-box;\n}\n\n.card-detail[_ngcontent-%COMP%] {\n  min-width: 0;\n  padding: 15px;\n  border: 1px solid var(--theme-border);\n  border-radius: 8px;\n  background: var(--theme-surface);\n  color: var(--theme-text);\n  box-shadow: 0 2px 5px rgba(0, 0, 0, 0.1);\n}\n\n.detail-card-name[_ngcontent-%COMP%] {\n  margin-bottom: 10px;\n  color: var(--theme-text-strong);\n  font-size: 1.2rem;\n  font-weight: bold;\n}\n\n.card-cost-line[_ngcontent-%COMP%] {\n  display: flex;\n  align-items: center;\n  justify-content: space-between;\n  gap: 8px;\n  margin-bottom: 10px;\n}\n\n.detail-mana-cost[_ngcontent-%COMP%], \n.owner-name[_ngcontent-%COMP%] {\n  overflow: hidden;\n  text-overflow: ellipsis;\n  white-space: nowrap;\n}\n\n.detail-mana-cost[_ngcontent-%COMP%] {\n  color: var(--theme-text-muted);\n  font-size: 1.1rem;\n}\n\n.owner-name[_ngcontent-%COMP%] {\n  color: var(--theme-text-strong);\n  font-size: 0.9rem;\n  font-weight: 600;\n  text-align: right;\n}\n\n.card-text[_ngcontent-%COMP%] {\n  min-height: 100px;\n  padding: 10px;\n  border: 1px solid var(--theme-border);\n  border-radius: 4px;\n  background: var(--theme-surface-muted);\n  color: var(--theme-text);\n  font-size: 0.9rem;\n  line-height: 1.4;\n  overflow-wrap: anywhere;\n}\n\n.counter-section[_ngcontent-%COMP%] {\n  margin-top: 15px;\n}\n\n.management-control-row[_ngcontent-%COMP%] {\n  display: flex;\n  align-items: center;\n  gap: 6px;\n  min-width: 0;\n}\n\n.management-control-row[_ngcontent-%COMP%]   select[_ngcontent-%COMP%] {\n  flex: 1 1 auto;\n  width: 100%;\n  min-width: 0;\n  padding: 5px;\n  border: 1px solid var(--theme-border);\n  border-radius: 4px;\n  background: var(--theme-surface);\n  color: var(--theme-text);\n}\n\n.management-edit-button[_ngcontent-%COMP%] {\n  display: inline-flex;\n  flex: 0 0 32px;\n  align-items: center;\n  justify-content: center;\n  width: 32px;\n  height: 32px;\n  border: 0;\n  border-radius: 4px;\n  background: #3498db;\n  color: white;\n  cursor: pointer;\n}\n\n.counter-list[_ngcontent-%COMP%] {\n  margin: 0 0 10px;\n  padding-left: 20px;\n}\n\n.counter-editor[_ngcontent-%COMP%] {\n  display: grid;\n  grid-template-columns: repeat(2, minmax(0, 1fr));\n  gap: 8px;\n}\n\n.counter-editor[_ngcontent-%COMP%]   label[_ngcontent-%COMP%] {\n  display: flex;\n  flex-direction: column;\n  gap: 4px;\n  min-width: 0;\n  color: var(--theme-text-strong);\n  font-size: 0.85rem;\n}\n\n.counter-editor[_ngcontent-%COMP%]   input[_ngcontent-%COMP%], \n.counter-editor[_ngcontent-%COMP%]   select[_ngcontent-%COMP%] {\n  box-sizing: border-box;\n  width: 100%;\n  min-width: 0;\n  padding: 5px;\n  border: 1px solid var(--theme-border);\n  border-radius: 4px;\n  background: var(--theme-surface);\n  color: var(--theme-text);\n}\n\n.attachment-editor[_ngcontent-%COMP%] {\n  display: grid;\n  gap: 8px;\n}\n\n.attachment-editor[_ngcontent-%COMP%]   label[_ngcontent-%COMP%] {\n  display: flex;\n  flex-direction: column;\n  gap: 4px;\n  min-width: 0;\n  color: var(--theme-text-strong);\n  font-size: 0.85rem;\n}\n\n.attachment-editor[_ngcontent-%COMP%]   select[_ngcontent-%COMP%] {\n  box-sizing: border-box;\n  width: 100%;\n  min-width: 0;\n  padding: 5px;\n  border: 1px solid var(--theme-border);\n  border-radius: 4px;\n  background: var(--theme-surface);\n  color: var(--theme-text);\n}\n\n.counter-actions[_ngcontent-%COMP%] {\n  display: flex;\n  align-items: end;\n  gap: 5px;\n}\n\n.counter-action[_ngcontent-%COMP%] {\n  padding: 6px 10px;\n  border: 0;\n  border-radius: 4px;\n  background: #3498db;\n  color: white;\n  cursor: pointer;\n}\n\n.counter-message[_ngcontent-%COMP%] {\n  margin-top: 6px;\n  color: var(--theme-text-strong);\n  font-size: 0.85rem;\n}\n\n.tapped-control[_ngcontent-%COMP%] {\n  display: flex;\n  align-items: center;\n  gap: 6px;\n  margin-top: 10px;\n  color: var(--theme-text-strong);\n}\n\n.scryfall-link[_ngcontent-%COMP%] {\n  display: block;\n  margin-top: 10px;\n  color: var(--theme-link);\n  font-weight: bold;\n  text-align: center;\n  text-decoration: none;\n}\n\n.scryfall-link[_ngcontent-%COMP%]:hover {\n  text-decoration: underline;\n}\n\n.creature-stats[_ngcontent-%COMP%] {\n  display: flex;\n  gap: 15px;\n  margin-top: 10px;\n}\n\n.stat-value[_ngcontent-%COMP%] {\n  font-size: 1.2rem;\n  font-weight: bold;\n}\n\n.stats-toggle[_ngcontent-%COMP%] {\n  cursor: pointer;\n}\n\n.stats-toggle[_ngcontent-%COMP%]:focus-visible {\n  border-radius: 3px;\n  outline: 2px solid #3498db;\n  outline-offset: 2px;\n}\n\n.stat-label[_ngcontent-%COMP%] {\n  color: var(--theme-text-muted);\n  font-size: 0.8rem;\n}\n\n.attached-cards[_ngcontent-%COMP%], \n.actions-section[_ngcontent-%COMP%] {\n  margin-top: 15px;\n}\n\n.detail-dialog-backdrop[_ngcontent-%COMP%] {\n  position: fixed;\n  inset: 0;\n  z-index: 1000;\n  display: flex;\n  align-items: center;\n  justify-content: center;\n  padding: 16px;\n  background: rgba(0, 0, 0, 0.6);\n}\n\n.detail-dialog[_ngcontent-%COMP%] {\n  width: min(460px, 100%);\n  max-height: 90vh;\n  overflow-y: auto;\n  padding: 16px;\n  border: 1px solid var(--theme-border);\n  border-radius: 8px;\n  background: var(--theme-surface);\n  color: var(--theme-text);\n  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.3);\n}\n\n.detail-dialog-header[_ngcontent-%COMP%] {\n  display: flex;\n  align-items: center;\n  justify-content: space-between;\n  gap: 12px;\n  margin-bottom: 12px;\n}\n\n.detail-dialog-header[_ngcontent-%COMP%]   h2[_ngcontent-%COMP%] {\n  margin: 0;\n  color: var(--theme-text-strong);\n  font-size: 1.1rem;\n}\n\n.dialog-close[_ngcontent-%COMP%] {\n  border: 0;\n  background: transparent;\n  color: var(--theme-text);\n  cursor: pointer;\n  font-size: 1.5rem;\n}\n\n.detail-dialog-actions[_ngcontent-%COMP%] {\n  display: flex;\n  justify-content: flex-end;\n  margin-top: 12px;\n}\n\n.counter-action[_ngcontent-%COMP%]:disabled {\n  opacity: 0.55;\n  cursor: not-allowed;\n}\n\n.section-title[_ngcontent-%COMP%], \n.actions-title[_ngcontent-%COMP%] {\n  margin-bottom: 8px;\n  color: var(--theme-text-strong);\n  font-weight: bold;\n}\n\n.action-buttons[_ngcontent-%COMP%] {\n  display: flex;\n  flex-wrap: wrap;\n  gap: 5px;\n  margin-bottom: 10px;\n}\n\n.action-button[_ngcontent-%COMP%] {\n  padding: 6px 10px;\n  border: 0;\n  border-radius: 4px;\n  background: #95a5a6;\n  color: white;\n  cursor: pointer;\n  font-size: 0.8rem;\n}\n\n.action-button[_ngcontent-%COMP%]:hover {\n  background: #7f8c8d;\n}\n\n.empty-detail[_ngcontent-%COMP%] {\n  color: var(--theme-text-muted);\n}\n/*# sourceMappingURL=data:application/json;base64,eyJ2ZXJzaW9uIjozLCJzb3VyY2VzIjpbImNhcmQtZGV0YWlsLXZpZXdlci5jb21wb25lbnQuc2NzcyJdLCJuYW1lcyI6W10sIm1hcHBpbmdzIjoiQUFBQTtFQUNFLGNBQUE7RUFDQSxZQUFBO0FBQ0Y7O0FBRUE7O0VBRUUsc0JBQUE7QUFDRjs7QUFFQTtFQUNFLFlBQUE7RUFDQSxhQUFBO0VBQ0EscUNBQUE7RUFDQSxrQkFBQTtFQUNBLGdDQUFBO0VBQ0Esd0JBQUE7RUFDQSx3Q0FBQTtBQUNGOztBQUVBO0VBQ0UsbUJBQUE7RUFDQSwrQkFBQTtFQUNBLGlCQUFBO0VBQ0EsaUJBQUE7QUFDRjs7QUFFQTtFQUNFLGFBQUE7RUFDQSxtQkFBQTtFQUNBLDhCQUFBO0VBQ0EsUUFBQTtFQUNBLG1CQUFBO0FBQ0Y7O0FBRUE7O0VBRUUsZ0JBQUE7RUFDQSx1QkFBQTtFQUNBLG1CQUFBO0FBQ0Y7O0FBRUE7RUFDRSw4QkFBQTtFQUNBLGlCQUFBO0FBQ0Y7O0FBRUE7RUFDRSwrQkFBQTtFQUNBLGlCQUFBO0VBQ0EsZ0JBQUE7RUFDQSxpQkFBQTtBQUNGOztBQUVBO0VBQ0UsaUJBQUE7RUFDQSxhQUFBO0VBQ0EscUNBQUE7RUFDQSxrQkFBQTtFQUNBLHNDQUFBO0VBQ0Esd0JBQUE7RUFDQSxpQkFBQTtFQUNBLGdCQUFBO0VBQ0EsdUJBQUE7QUFDRjs7QUFFQTtFQUNFLGdCQUFBO0FBQ0Y7O0FBRUE7RUFDRSxhQUFBO0VBQ0EsbUJBQUE7RUFDQSxRQUFBO0VBQ0EsWUFBQTtBQUNGOztBQUVBO0VBQ0UsY0FBQTtFQUNBLFdBQUE7RUFDQSxZQUFBO0VBQ0EsWUFBQTtFQUNBLHFDQUFBO0VBQ0Esa0JBQUE7RUFDQSxnQ0FBQTtFQUNBLHdCQUFBO0FBQ0Y7O0FBRUE7RUFDRSxvQkFBQTtFQUNBLGNBQUE7RUFDQSxtQkFBQTtFQUNBLHVCQUFBO0VBQ0EsV0FBQTtFQUNBLFlBQUE7RUFDQSxTQUFBO0VBQ0Esa0JBQUE7RUFDQSxtQkFBQTtFQUNBLFlBQUE7RUFDQSxlQUFBO0FBQ0Y7O0FBRUE7RUFDRSxnQkFBQTtFQUNBLGtCQUFBO0FBQ0Y7O0FBRUE7RUFDRSxhQUFBO0VBQ0EsZ0RBQUE7RUFDQSxRQUFBO0FBQ0Y7O0FBRUE7RUFDRSxhQUFBO0VBQ0Esc0JBQUE7RUFDQSxRQUFBO0VBQ0EsWUFBQTtFQUNBLCtCQUFBO0VBQ0Esa0JBQUE7QUFDRjs7QUFFQTs7RUFFRSxzQkFBQTtFQUNBLFdBQUE7RUFDQSxZQUFBO0VBQ0EsWUFBQTtFQUNBLHFDQUFBO0VBQ0Esa0JBQUE7RUFDQSxnQ0FBQTtFQUNBLHdCQUFBO0FBQ0Y7O0FBRUE7RUFDRSxhQUFBO0VBQ0EsUUFBQTtBQUNGOztBQUVBO0VBQ0UsYUFBQTtFQUNBLHNCQUFBO0VBQ0EsUUFBQTtFQUNBLFlBQUE7RUFDQSwrQkFBQTtFQUNBLGtCQUFBO0FBQ0Y7O0FBRUE7RUFDRSxzQkFBQTtFQUNBLFdBQUE7RUFDQSxZQUFBO0VBQ0EsWUFBQTtFQUNBLHFDQUFBO0VBQ0Esa0JBQUE7RUFDQSxnQ0FBQTtFQUNBLHdCQUFBO0FBQ0Y7O0FBRUE7RUFDRSxhQUFBO0VBQ0EsZ0JBQUE7RUFDQSxRQUFBO0FBQ0Y7O0FBRUE7RUFDRSxpQkFBQTtFQUNBLFNBQUE7RUFDQSxrQkFBQTtFQUNBLG1CQUFBO0VBQ0EsWUFBQTtFQUNBLGVBQUE7QUFDRjs7QUFFQTtFQUNFLGVBQUE7RUFDQSwrQkFBQTtFQUNBLGtCQUFBO0FBQ0Y7O0FBRUE7RUFDRSxhQUFBO0VBQ0EsbUJBQUE7RUFDQSxRQUFBO0VBQ0EsZ0JBQUE7RUFDQSwrQkFBQTtBQUNGOztBQUVBO0VBQ0UsY0FBQTtFQUNBLGdCQUFBO0VBQ0Esd0JBQUE7RUFDQSxpQkFBQTtFQUNBLGtCQUFBO0VBQ0EscUJBQUE7QUFDRjs7QUFFQTtFQUNFLDBCQUFBO0FBQ0Y7O0FBRUE7RUFDRSxhQUFBO0VBQ0EsU0FBQTtFQUNBLGdCQUFBO0FBQ0Y7O0FBRUE7RUFDRSxpQkFBQTtFQUNBLGlCQUFBO0FBQ0Y7O0FBRUE7RUFDRSxlQUFBO0FBQ0Y7O0FBRUE7RUFDRSxrQkFBQTtFQUNBLDBCQUFBO0VBQ0EsbUJBQUE7QUFDRjs7QUFFQTtFQUNFLDhCQUFBO0VBQ0EsaUJBQUE7QUFDRjs7QUFFQTs7RUFFRSxnQkFBQTtBQUNGOztBQUVBO0VBQ0UsZUFBQTtFQUNBLFFBQUE7RUFDQSxhQUFBO0VBQ0EsYUFBQTtFQUNBLG1CQUFBO0VBQ0EsdUJBQUE7RUFDQSxhQUFBO0VBQ0EsOEJBQUE7QUFDRjs7QUFFQTtFQUNFLHVCQUFBO0VBQ0EsZ0JBQUE7RUFDQSxnQkFBQTtFQUNBLGFBQUE7RUFDQSxxQ0FBQTtFQUNBLGtCQUFBO0VBQ0EsZ0NBQUE7RUFDQSx3QkFBQTtFQUNBLHlDQUFBO0FBQ0Y7O0FBRUE7RUFDRSxhQUFBO0VBQ0EsbUJBQUE7RUFDQSw4QkFBQTtFQUNBLFNBQUE7RUFDQSxtQkFBQTtBQUNGOztBQUVBO0VBQ0UsU0FBQTtFQUNBLCtCQUFBO0VBQ0EsaUJBQUE7QUFDRjs7QUFFQTtFQUNFLFNBQUE7RUFDQSx1QkFBQTtFQUNBLHdCQUFBO0VBQ0EsZUFBQTtFQUNBLGlCQUFBO0FBQ0Y7O0FBRUE7RUFDRSxhQUFBO0VBQ0EseUJBQUE7RUFDQSxnQkFBQTtBQUNGOztBQUVBO0VBQ0UsYUFBQTtFQUNBLG1CQUFBO0FBQ0Y7O0FBRUE7O0VBRUUsa0JBQUE7RUFDQSwrQkFBQTtFQUNBLGlCQUFBO0FBQ0Y7O0FBRUE7RUFDRSxhQUFBO0VBQ0EsZUFBQTtFQUNBLFFBQUE7RUFDQSxtQkFBQTtBQUNGOztBQUVBO0VBQ0UsaUJBQUE7RUFDQSxTQUFBO0VBQ0Esa0JBQUE7RUFDQSxtQkFBQTtFQUNBLFlBQUE7RUFDQSxlQUFBO0VBQ0EsaUJBQUE7QUFDRjs7QUFFQTtFQUNFLG1CQUFBO0FBQ0Y7O0FBRUE7RUFDRSw4QkFBQTtBQUNGIiwiZmlsZSI6ImNhcmQtZGV0YWlsLXZpZXdlci5jb21wb25lbnQuc2NzcyIsInNvdXJjZXNDb250ZW50IjpbIjpob3N0IHtcclxuICBkaXNwbGF5OiBibG9jaztcclxuICBtaW4td2lkdGg6IDA7XHJcbn1cclxuXHJcbi5jYXJkLWRldGFpbCxcclxuLmNhcmQtZGV0YWlsICoge1xyXG4gIGJveC1zaXppbmc6IGJvcmRlci1ib3g7XHJcbn1cclxuXHJcbi5jYXJkLWRldGFpbCB7XHJcbiAgbWluLXdpZHRoOiAwO1xyXG4gIHBhZGRpbmc6IDE1cHg7XHJcbiAgYm9yZGVyOiAxcHggc29saWQgdmFyKC0tdGhlbWUtYm9yZGVyKTtcclxuICBib3JkZXItcmFkaXVzOiA4cHg7XHJcbiAgYmFja2dyb3VuZDogdmFyKC0tdGhlbWUtc3VyZmFjZSk7XHJcbiAgY29sb3I6IHZhcigtLXRoZW1lLXRleHQpO1xyXG4gIGJveC1zaGFkb3c6IDAgMnB4IDVweCByZ2JhKDAsIDAsIDAsIDAuMSk7XHJcbn1cclxuXHJcbi5kZXRhaWwtY2FyZC1uYW1lIHtcclxuICBtYXJnaW4tYm90dG9tOiAxMHB4O1xyXG4gIGNvbG9yOiB2YXIoLS10aGVtZS10ZXh0LXN0cm9uZyk7XHJcbiAgZm9udC1zaXplOiAxLjJyZW07XHJcbiAgZm9udC13ZWlnaHQ6IGJvbGQ7XHJcbn1cclxuXHJcbi5jYXJkLWNvc3QtbGluZSB7XHJcbiAgZGlzcGxheTogZmxleDtcclxuICBhbGlnbi1pdGVtczogY2VudGVyO1xyXG4gIGp1c3RpZnktY29udGVudDogc3BhY2UtYmV0d2VlbjtcclxuICBnYXA6IDhweDtcclxuICBtYXJnaW4tYm90dG9tOiAxMHB4O1xyXG59XHJcblxyXG4uZGV0YWlsLW1hbmEtY29zdCxcclxuLm93bmVyLW5hbWUge1xyXG4gIG92ZXJmbG93OiBoaWRkZW47XHJcbiAgdGV4dC1vdmVyZmxvdzogZWxsaXBzaXM7XHJcbiAgd2hpdGUtc3BhY2U6IG5vd3JhcDtcclxufVxyXG5cclxuLmRldGFpbC1tYW5hLWNvc3Qge1xyXG4gIGNvbG9yOiB2YXIoLS10aGVtZS10ZXh0LW11dGVkKTtcclxuICBmb250LXNpemU6IDEuMXJlbTtcclxufVxyXG5cclxuLm93bmVyLW5hbWUge1xyXG4gIGNvbG9yOiB2YXIoLS10aGVtZS10ZXh0LXN0cm9uZyk7XHJcbiAgZm9udC1zaXplOiAwLjlyZW07XHJcbiAgZm9udC13ZWlnaHQ6IDYwMDtcclxuICB0ZXh0LWFsaWduOiByaWdodDtcclxufVxyXG5cclxuLmNhcmQtdGV4dCB7XHJcbiAgbWluLWhlaWdodDogMTAwcHg7XHJcbiAgcGFkZGluZzogMTBweDtcclxuICBib3JkZXI6IDFweCBzb2xpZCB2YXIoLS10aGVtZS1ib3JkZXIpO1xyXG4gIGJvcmRlci1yYWRpdXM6IDRweDtcclxuICBiYWNrZ3JvdW5kOiB2YXIoLS10aGVtZS1zdXJmYWNlLW11dGVkKTtcclxuICBjb2xvcjogdmFyKC0tdGhlbWUtdGV4dCk7XHJcbiAgZm9udC1zaXplOiAwLjlyZW07XHJcbiAgbGluZS1oZWlnaHQ6IDEuNDtcclxuICBvdmVyZmxvdy13cmFwOiBhbnl3aGVyZTtcclxufVxyXG5cclxuLmNvdW50ZXItc2VjdGlvbiB7XHJcbiAgbWFyZ2luLXRvcDogMTVweDtcclxufVxyXG5cclxuLm1hbmFnZW1lbnQtY29udHJvbC1yb3cge1xyXG4gIGRpc3BsYXk6IGZsZXg7XHJcbiAgYWxpZ24taXRlbXM6IGNlbnRlcjtcclxuICBnYXA6IDZweDtcclxuICBtaW4td2lkdGg6IDA7XHJcbn1cclxuXHJcbi5tYW5hZ2VtZW50LWNvbnRyb2wtcm93IHNlbGVjdCB7XHJcbiAgZmxleDogMSAxIGF1dG87XHJcbiAgd2lkdGg6IDEwMCU7XHJcbiAgbWluLXdpZHRoOiAwO1xyXG4gIHBhZGRpbmc6IDVweDtcclxuICBib3JkZXI6IDFweCBzb2xpZCB2YXIoLS10aGVtZS1ib3JkZXIpO1xyXG4gIGJvcmRlci1yYWRpdXM6IDRweDtcclxuICBiYWNrZ3JvdW5kOiB2YXIoLS10aGVtZS1zdXJmYWNlKTtcclxuICBjb2xvcjogdmFyKC0tdGhlbWUtdGV4dCk7XHJcbn1cclxuXHJcbi5tYW5hZ2VtZW50LWVkaXQtYnV0dG9uIHtcclxuICBkaXNwbGF5OiBpbmxpbmUtZmxleDtcclxuICBmbGV4OiAwIDAgMzJweDtcclxuICBhbGlnbi1pdGVtczogY2VudGVyO1xyXG4gIGp1c3RpZnktY29udGVudDogY2VudGVyO1xyXG4gIHdpZHRoOiAzMnB4O1xyXG4gIGhlaWdodDogMzJweDtcclxuICBib3JkZXI6IDA7XHJcbiAgYm9yZGVyLXJhZGl1czogNHB4O1xyXG4gIGJhY2tncm91bmQ6ICMzNDk4ZGI7XHJcbiAgY29sb3I6IHdoaXRlO1xyXG4gIGN1cnNvcjogcG9pbnRlcjtcclxufVxyXG5cclxuLmNvdW50ZXItbGlzdCB7XHJcbiAgbWFyZ2luOiAwIDAgMTBweDtcclxuICBwYWRkaW5nLWxlZnQ6IDIwcHg7XHJcbn1cclxuXHJcbi5jb3VudGVyLWVkaXRvciB7XHJcbiAgZGlzcGxheTogZ3JpZDtcclxuICBncmlkLXRlbXBsYXRlLWNvbHVtbnM6IHJlcGVhdCgyLCBtaW5tYXgoMCwgMWZyKSk7XHJcbiAgZ2FwOiA4cHg7XHJcbn1cclxuXHJcbi5jb3VudGVyLWVkaXRvciBsYWJlbCB7XHJcbiAgZGlzcGxheTogZmxleDtcclxuICBmbGV4LWRpcmVjdGlvbjogY29sdW1uO1xyXG4gIGdhcDogNHB4O1xyXG4gIG1pbi13aWR0aDogMDtcclxuICBjb2xvcjogdmFyKC0tdGhlbWUtdGV4dC1zdHJvbmcpO1xyXG4gIGZvbnQtc2l6ZTogMC44NXJlbTtcclxufVxyXG5cclxuLmNvdW50ZXItZWRpdG9yIGlucHV0LFxyXG4uY291bnRlci1lZGl0b3Igc2VsZWN0IHtcclxuICBib3gtc2l6aW5nOiBib3JkZXItYm94O1xyXG4gIHdpZHRoOiAxMDAlO1xyXG4gIG1pbi13aWR0aDogMDtcclxuICBwYWRkaW5nOiA1cHg7XHJcbiAgYm9yZGVyOiAxcHggc29saWQgdmFyKC0tdGhlbWUtYm9yZGVyKTtcclxuICBib3JkZXItcmFkaXVzOiA0cHg7XHJcbiAgYmFja2dyb3VuZDogdmFyKC0tdGhlbWUtc3VyZmFjZSk7XHJcbiAgY29sb3I6IHZhcigtLXRoZW1lLXRleHQpO1xyXG59XHJcblxyXG4uYXR0YWNobWVudC1lZGl0b3Ige1xyXG4gIGRpc3BsYXk6IGdyaWQ7XHJcbiAgZ2FwOiA4cHg7XHJcbn1cclxuXHJcbi5hdHRhY2htZW50LWVkaXRvciBsYWJlbCB7XHJcbiAgZGlzcGxheTogZmxleDtcclxuICBmbGV4LWRpcmVjdGlvbjogY29sdW1uO1xyXG4gIGdhcDogNHB4O1xyXG4gIG1pbi13aWR0aDogMDtcclxuICBjb2xvcjogdmFyKC0tdGhlbWUtdGV4dC1zdHJvbmcpO1xyXG4gIGZvbnQtc2l6ZTogMC44NXJlbTtcclxufVxyXG5cclxuLmF0dGFjaG1lbnQtZWRpdG9yIHNlbGVjdCB7XHJcbiAgYm94LXNpemluZzogYm9yZGVyLWJveDtcclxuICB3aWR0aDogMTAwJTtcclxuICBtaW4td2lkdGg6IDA7XHJcbiAgcGFkZGluZzogNXB4O1xyXG4gIGJvcmRlcjogMXB4IHNvbGlkIHZhcigtLXRoZW1lLWJvcmRlcik7XHJcbiAgYm9yZGVyLXJhZGl1czogNHB4O1xyXG4gIGJhY2tncm91bmQ6IHZhcigtLXRoZW1lLXN1cmZhY2UpO1xyXG4gIGNvbG9yOiB2YXIoLS10aGVtZS10ZXh0KTtcclxufVxyXG5cclxuLmNvdW50ZXItYWN0aW9ucyB7XHJcbiAgZGlzcGxheTogZmxleDtcclxuICBhbGlnbi1pdGVtczogZW5kO1xyXG4gIGdhcDogNXB4O1xyXG59XHJcblxyXG4uY291bnRlci1hY3Rpb24ge1xyXG4gIHBhZGRpbmc6IDZweCAxMHB4O1xyXG4gIGJvcmRlcjogMDtcclxuICBib3JkZXItcmFkaXVzOiA0cHg7XHJcbiAgYmFja2dyb3VuZDogIzM0OThkYjtcclxuICBjb2xvcjogd2hpdGU7XHJcbiAgY3Vyc29yOiBwb2ludGVyO1xyXG59XHJcblxyXG4uY291bnRlci1tZXNzYWdlIHtcclxuICBtYXJnaW4tdG9wOiA2cHg7XHJcbiAgY29sb3I6IHZhcigtLXRoZW1lLXRleHQtc3Ryb25nKTtcclxuICBmb250LXNpemU6IDAuODVyZW07XHJcbn1cclxuXHJcbi50YXBwZWQtY29udHJvbCB7XHJcbiAgZGlzcGxheTogZmxleDtcclxuICBhbGlnbi1pdGVtczogY2VudGVyO1xyXG4gIGdhcDogNnB4O1xyXG4gIG1hcmdpbi10b3A6IDEwcHg7XHJcbiAgY29sb3I6IHZhcigtLXRoZW1lLXRleHQtc3Ryb25nKTtcclxufVxyXG5cclxuLnNjcnlmYWxsLWxpbmsge1xyXG4gIGRpc3BsYXk6IGJsb2NrO1xyXG4gIG1hcmdpbi10b3A6IDEwcHg7XHJcbiAgY29sb3I6IHZhcigtLXRoZW1lLWxpbmspO1xyXG4gIGZvbnQtd2VpZ2h0OiBib2xkO1xyXG4gIHRleHQtYWxpZ246IGNlbnRlcjtcclxuICB0ZXh0LWRlY29yYXRpb246IG5vbmU7XHJcbn1cclxuXHJcbi5zY3J5ZmFsbC1saW5rOmhvdmVyIHtcclxuICB0ZXh0LWRlY29yYXRpb246IHVuZGVybGluZTtcclxufVxyXG5cclxuLmNyZWF0dXJlLXN0YXRzIHtcclxuICBkaXNwbGF5OiBmbGV4O1xyXG4gIGdhcDogMTVweDtcclxuICBtYXJnaW4tdG9wOiAxMHB4O1xyXG59XHJcblxyXG4uc3RhdC12YWx1ZSB7XHJcbiAgZm9udC1zaXplOiAxLjJyZW07XHJcbiAgZm9udC13ZWlnaHQ6IGJvbGQ7XHJcbn1cclxuXHJcbi5zdGF0cy10b2dnbGUge1xyXG4gIGN1cnNvcjogcG9pbnRlcjtcclxufVxyXG5cclxuLnN0YXRzLXRvZ2dsZTpmb2N1cy12aXNpYmxlIHtcclxuICBib3JkZXItcmFkaXVzOiAzcHg7XHJcbiAgb3V0bGluZTogMnB4IHNvbGlkICMzNDk4ZGI7XHJcbiAgb3V0bGluZS1vZmZzZXQ6IDJweDtcclxufVxyXG5cclxuLnN0YXQtbGFiZWwge1xyXG4gIGNvbG9yOiB2YXIoLS10aGVtZS10ZXh0LW11dGVkKTtcclxuICBmb250LXNpemU6IDAuOHJlbTtcclxufVxyXG5cclxuLmF0dGFjaGVkLWNhcmRzLFxyXG4uYWN0aW9ucy1zZWN0aW9uIHtcclxuICBtYXJnaW4tdG9wOiAxNXB4O1xyXG59XHJcblxyXG4uZGV0YWlsLWRpYWxvZy1iYWNrZHJvcCB7XHJcbiAgcG9zaXRpb246IGZpeGVkO1xyXG4gIGluc2V0OiAwO1xyXG4gIHotaW5kZXg6IDEwMDA7XHJcbiAgZGlzcGxheTogZmxleDtcclxuICBhbGlnbi1pdGVtczogY2VudGVyO1xyXG4gIGp1c3RpZnktY29udGVudDogY2VudGVyO1xyXG4gIHBhZGRpbmc6IDE2cHg7XHJcbiAgYmFja2dyb3VuZDogcmdiYSgwLCAwLCAwLCAwLjYpO1xyXG59XHJcblxyXG4uZGV0YWlsLWRpYWxvZyB7XHJcbiAgd2lkdGg6IG1pbig0NjBweCwgMTAwJSk7XHJcbiAgbWF4LWhlaWdodDogOTB2aDtcclxuICBvdmVyZmxvdy15OiBhdXRvO1xyXG4gIHBhZGRpbmc6IDE2cHg7XHJcbiAgYm9yZGVyOiAxcHggc29saWQgdmFyKC0tdGhlbWUtYm9yZGVyKTtcclxuICBib3JkZXItcmFkaXVzOiA4cHg7XHJcbiAgYmFja2dyb3VuZDogdmFyKC0tdGhlbWUtc3VyZmFjZSk7XHJcbiAgY29sb3I6IHZhcigtLXRoZW1lLXRleHQpO1xyXG4gIGJveC1zaGFkb3c6IDAgOHB4IDI0cHggcmdiYSgwLCAwLCAwLCAwLjMpO1xyXG59XHJcblxyXG4uZGV0YWlsLWRpYWxvZy1oZWFkZXIge1xyXG4gIGRpc3BsYXk6IGZsZXg7XHJcbiAgYWxpZ24taXRlbXM6IGNlbnRlcjtcclxuICBqdXN0aWZ5LWNvbnRlbnQ6IHNwYWNlLWJldHdlZW47XHJcbiAgZ2FwOiAxMnB4O1xyXG4gIG1hcmdpbi1ib3R0b206IDEycHg7XHJcbn1cclxuXHJcbi5kZXRhaWwtZGlhbG9nLWhlYWRlciBoMiB7XHJcbiAgbWFyZ2luOiAwO1xyXG4gIGNvbG9yOiB2YXIoLS10aGVtZS10ZXh0LXN0cm9uZyk7XHJcbiAgZm9udC1zaXplOiAxLjFyZW07XHJcbn1cclxuXHJcbi5kaWFsb2ctY2xvc2Uge1xyXG4gIGJvcmRlcjogMDtcclxuICBiYWNrZ3JvdW5kOiB0cmFuc3BhcmVudDtcclxuICBjb2xvcjogdmFyKC0tdGhlbWUtdGV4dCk7XHJcbiAgY3Vyc29yOiBwb2ludGVyO1xyXG4gIGZvbnQtc2l6ZTogMS41cmVtO1xyXG59XHJcblxyXG4uZGV0YWlsLWRpYWxvZy1hY3Rpb25zIHtcclxuICBkaXNwbGF5OiBmbGV4O1xyXG4gIGp1c3RpZnktY29udGVudDogZmxleC1lbmQ7XHJcbiAgbWFyZ2luLXRvcDogMTJweDtcclxufVxyXG5cclxuLmNvdW50ZXItYWN0aW9uOmRpc2FibGVkIHtcclxuICBvcGFjaXR5OiAwLjU1O1xyXG4gIGN1cnNvcjogbm90LWFsbG93ZWQ7XHJcbn1cclxuXHJcbi5zZWN0aW9uLXRpdGxlLFxyXG4uYWN0aW9ucy10aXRsZSB7XHJcbiAgbWFyZ2luLWJvdHRvbTogOHB4O1xyXG4gIGNvbG9yOiB2YXIoLS10aGVtZS10ZXh0LXN0cm9uZyk7XHJcbiAgZm9udC13ZWlnaHQ6IGJvbGQ7XHJcbn1cclxuXHJcbi5hY3Rpb24tYnV0dG9ucyB7XHJcbiAgZGlzcGxheTogZmxleDtcclxuICBmbGV4LXdyYXA6IHdyYXA7XHJcbiAgZ2FwOiA1cHg7XHJcbiAgbWFyZ2luLWJvdHRvbTogMTBweDtcclxufVxyXG5cclxuLmFjdGlvbi1idXR0b24ge1xyXG4gIHBhZGRpbmc6IDZweCAxMHB4O1xyXG4gIGJvcmRlcjogMDtcclxuICBib3JkZXItcmFkaXVzOiA0cHg7XHJcbiAgYmFja2dyb3VuZDogIzk1YTVhNjtcclxuICBjb2xvcjogd2hpdGU7XHJcbiAgY3Vyc29yOiBwb2ludGVyO1xyXG4gIGZvbnQtc2l6ZTogMC44cmVtO1xyXG59XHJcblxyXG4uYWN0aW9uLWJ1dHRvbjpob3ZlciB7XHJcbiAgYmFja2dyb3VuZDogIzdmOGM4ZDtcclxufVxyXG5cclxuLmVtcHR5LWRldGFpbCB7XHJcbiAgY29sb3I6IHZhcigtLXRoZW1lLXRleHQtbXV0ZWQpO1xyXG59XHJcbiJdfQ== */\n/*# sourceMappingURL=data:application/json;charset=utf-8;base64,eyJ2ZXJzaW9uIjozLCJzb3VyY2VzIjpbIndlYnBhY2s6Ly8uL3NyYy9hcHAvc2hhcmVkL2NhcmQtZGV0YWlsLXZpZXdlci9jYXJkLWRldGFpbC12aWV3ZXIuY29tcG9uZW50LnNjc3MiXSwibmFtZXMiOltdLCJtYXBwaW5ncyI6IkFBQUE7RUFDRSxjQUFBO0VBQ0EsWUFBQTtBQUNGOztBQUVBOztFQUVFLHNCQUFBO0FBQ0Y7O0FBRUE7RUFDRSxZQUFBO0VBQ0EsYUFBQTtFQUNBLHFDQUFBO0VBQ0Esa0JBQUE7RUFDQSxnQ0FBQTtFQUNBLHdCQUFBO0VBQ0Esd0NBQUE7QUFDRjs7QUFFQTtFQUNFLG1CQUFBO0VBQ0EsK0JBQUE7RUFDQSxpQkFBQTtFQUNBLGlCQUFBO0FBQ0Y7O0FBRUE7RUFDRSxhQUFBO0VBQ0EsbUJBQUE7RUFDQSw4QkFBQTtFQUNBLFFBQUE7RUFDQSxtQkFBQTtBQUNGOztBQUVBOztFQUVFLGdCQUFBO0VBQ0EsdUJBQUE7RUFDQSxtQkFBQTtBQUNGOztBQUVBO0VBQ0UsOEJBQUE7RUFDQSxpQkFBQTtBQUNGOztBQUVBO0VBQ0UsK0JBQUE7RUFDQSxpQkFBQTtFQUNBLGdCQUFBO0VBQ0EsaUJBQUE7QUFDRjs7QUFFQTtFQUNFLGlCQUFBO0VBQ0EsYUFBQTtFQUNBLHFDQUFBO0VBQ0Esa0JBQUE7RUFDQSxzQ0FBQTtFQUNBLHdCQUFBO0VBQ0EsaUJBQUE7RUFDQSxnQkFBQTtFQUNBLHVCQUFBO0FBQ0Y7O0FBRUE7RUFDRSxnQkFBQTtBQUNGOztBQUVBO0VBQ0UsYUFBQTtFQUNBLG1CQUFBO0VBQ0EsUUFBQTtFQUNBLFlBQUE7QUFDRjs7QUFFQTtFQUNFLGNBQUE7RUFDQSxXQUFBO0VBQ0EsWUFBQTtFQUNBLFlBQUE7RUFDQSxxQ0FBQTtFQUNBLGtCQUFBO0VBQ0EsZ0NBQUE7RUFDQSx3QkFBQTtBQUNGOztBQUVBO0VBQ0Usb0JBQUE7RUFDQSxjQUFBO0VBQ0EsbUJBQUE7RUFDQSx1QkFBQTtFQUNBLFdBQUE7RUFDQSxZQUFBO0VBQ0EsU0FBQTtFQUNBLGtCQUFBO0VBQ0EsbUJBQUE7RUFDQSxZQUFBO0VBQ0EsZUFBQTtBQUNGOztBQUVBO0VBQ0UsZ0JBQUE7RUFDQSxrQkFBQTtBQUNGOztBQUVBO0VBQ0UsYUFBQTtFQUNBLGdEQUFBO0VBQ0EsUUFBQTtBQUNGOztBQUVBO0VBQ0UsYUFBQTtFQUNBLHNCQUFBO0VBQ0EsUUFBQTtFQUNBLFlBQUE7RUFDQSwrQkFBQTtFQUNBLGtCQUFBO0FBQ0Y7O0FBRUE7O0VBRUUsc0JBQUE7RUFDQSxXQUFBO0VBQ0EsWUFBQTtFQUNBLFlBQUE7RUFDQSxxQ0FBQTtFQUNBLGtCQUFBO0VBQ0EsZ0NBQUE7RUFDQSx3QkFBQTtBQUNGOztBQUVBO0VBQ0UsYUFBQTtFQUNBLFFBQUE7QUFDRjs7QUFFQTtFQUNFLGFBQUE7RUFDQSxzQkFBQTtFQUNBLFFBQUE7RUFDQSxZQUFBO0VBQ0EsK0JBQUE7RUFDQSxrQkFBQTtBQUNGOztBQUVBO0VBQ0Usc0JBQUE7RUFDQSxXQUFBO0VBQ0EsWUFBQTtFQUNBLFlBQUE7RUFDQSxxQ0FBQTtFQUNBLGtCQUFBO0VBQ0EsZ0NBQUE7RUFDQSx3QkFBQTtBQUNGOztBQUVBO0VBQ0UsYUFBQTtFQUNBLGdCQUFBO0VBQ0EsUUFBQTtBQUNGOztBQUVBO0VBQ0UsaUJBQUE7RUFDQSxTQUFBO0VBQ0Esa0JBQUE7RUFDQSxtQkFBQTtFQUNBLFlBQUE7RUFDQSxlQUFBO0FBQ0Y7O0FBRUE7RUFDRSxlQUFBO0VBQ0EsK0JBQUE7RUFDQSxrQkFBQTtBQUNGOztBQUVBO0VBQ0UsYUFBQTtFQUNBLG1CQUFBO0VBQ0EsUUFBQTtFQUNBLGdCQUFBO0VBQ0EsK0JBQUE7QUFDRjs7QUFFQTtFQUNFLGNBQUE7RUFDQSxnQkFBQTtFQUNBLHdCQUFBO0VBQ0EsaUJBQUE7RUFDQSxrQkFBQTtFQUNBLHFCQUFBO0FBQ0Y7O0FBRUE7RUFDRSwwQkFBQTtBQUNGOztBQUVBO0VBQ0UsYUFBQTtFQUNBLFNBQUE7RUFDQSxnQkFBQTtBQUNGOztBQUVBO0VBQ0UsaUJBQUE7RUFDQSxpQkFBQTtBQUNGOztBQUVBO0VBQ0UsZUFBQTtBQUNGOztBQUVBO0VBQ0Usa0JBQUE7RUFDQSwwQkFBQTtFQUNBLG1CQUFBO0FBQ0Y7O0FBRUE7RUFDRSw4QkFBQTtFQUNBLGlCQUFBO0FBQ0Y7O0FBRUE7O0VBRUUsZ0JBQUE7QUFDRjs7QUFFQTtFQUNFLGVBQUE7RUFDQSxRQUFBO0VBQ0EsYUFBQTtFQUNBLGFBQUE7RUFDQSxtQkFBQTtFQUNBLHVCQUFBO0VBQ0EsYUFBQTtFQUNBLDhCQUFBO0FBQ0Y7O0FBRUE7RUFDRSx1QkFBQTtFQUNBLGdCQUFBO0VBQ0EsZ0JBQUE7RUFDQSxhQUFBO0VBQ0EscUNBQUE7RUFDQSxrQkFBQTtFQUNBLGdDQUFBO0VBQ0Esd0JBQUE7RUFDQSx5Q0FBQTtBQUNGOztBQUVBO0VBQ0UsYUFBQTtFQUNBLG1CQUFBO0VBQ0EsOEJBQUE7RUFDQSxTQUFBO0VBQ0EsbUJBQUE7QUFDRjs7QUFFQTtFQUNFLFNBQUE7RUFDQSwrQkFBQTtFQUNBLGlCQUFBO0FBQ0Y7O0FBRUE7RUFDRSxTQUFBO0VBQ0EsdUJBQUE7RUFDQSx3QkFBQTtFQUNBLGVBQUE7RUFDQSxpQkFBQTtBQUNGOztBQUVBO0VBQ0UsYUFBQTtFQUNBLHlCQUFBO0VBQ0EsZ0JBQUE7QUFDRjs7QUFFQTtFQUNFLGFBQUE7RUFDQSxtQkFBQTtBQUNGOztBQUVBOztFQUVFLGtCQUFBO0VBQ0EsK0JBQUE7RUFDQSxpQkFBQTtBQUNGOztBQUVBO0VBQ0UsYUFBQTtFQUNBLGVBQUE7RUFDQSxRQUFBO0VBQ0EsbUJBQUE7QUFDRjs7QUFFQTtFQUNFLGlCQUFBO0VBQ0EsU0FBQTtFQUNBLGtCQUFBO0VBQ0EsbUJBQUE7RUFDQSxZQUFBO0VBQ0EsZUFBQTtFQUNBLGlCQUFBO0FBQ0Y7O0FBRUE7RUFDRSxtQkFBQTtBQUNGOztBQUVBO0VBQ0UsOEJBQUE7QUFDRjtBQUNBLG9oWEFBb2hYIiwic291cmNlc0NvbnRlbnQiOlsiOmhvc3Qge1xyXG4gIGRpc3BsYXk6IGJsb2NrO1xyXG4gIG1pbi13aWR0aDogMDtcclxufVxyXG5cclxuLmNhcmQtZGV0YWlsLFxyXG4uY2FyZC1kZXRhaWwgKiB7XHJcbiAgYm94LXNpemluZzogYm9yZGVyLWJveDtcclxufVxyXG5cclxuLmNhcmQtZGV0YWlsIHtcclxuICBtaW4td2lkdGg6IDA7XHJcbiAgcGFkZGluZzogMTVweDtcclxuICBib3JkZXI6IDFweCBzb2xpZCB2YXIoLS10aGVtZS1ib3JkZXIpO1xyXG4gIGJvcmRlci1yYWRpdXM6IDhweDtcclxuICBiYWNrZ3JvdW5kOiB2YXIoLS10aGVtZS1zdXJmYWNlKTtcclxuICBjb2xvcjogdmFyKC0tdGhlbWUtdGV4dCk7XHJcbiAgYm94LXNoYWRvdzogMCAycHggNXB4IHJnYmEoMCwgMCwgMCwgMC4xKTtcclxufVxyXG5cclxuLmRldGFpbC1jYXJkLW5hbWUge1xyXG4gIG1hcmdpbi1ib3R0b206IDEwcHg7XHJcbiAgY29sb3I6IHZhcigtLXRoZW1lLXRleHQtc3Ryb25nKTtcclxuICBmb250LXNpemU6IDEuMnJlbTtcclxuICBmb250LXdlaWdodDogYm9sZDtcclxufVxyXG5cclxuLmNhcmQtY29zdC1saW5lIHtcclxuICBkaXNwbGF5OiBmbGV4O1xyXG4gIGFsaWduLWl0ZW1zOiBjZW50ZXI7XHJcbiAganVzdGlmeS1jb250ZW50OiBzcGFjZS1iZXR3ZWVuO1xyXG4gIGdhcDogOHB4O1xyXG4gIG1hcmdpbi1ib3R0b206IDEwcHg7XHJcbn1cclxuXHJcbi5kZXRhaWwtbWFuYS1jb3N0LFxyXG4ub3duZXItbmFtZSB7XHJcbiAgb3ZlcmZsb3c6IGhpZGRlbjtcclxuICB0ZXh0LW92ZXJmbG93OiBlbGxpcHNpcztcclxuICB3aGl0ZS1zcGFjZTogbm93cmFwO1xyXG59XHJcblxyXG4uZGV0YWlsLW1hbmEtY29zdCB7XHJcbiAgY29sb3I6IHZhcigtLXRoZW1lLXRleHQtbXV0ZWQpO1xyXG4gIGZvbnQtc2l6ZTogMS4xcmVtO1xyXG59XHJcblxyXG4ub3duZXItbmFtZSB7XHJcbiAgY29sb3I6IHZhcigtLXRoZW1lLXRleHQtc3Ryb25nKTtcclxuICBmb250LXNpemU6IDAuOXJlbTtcclxuICBmb250LXdlaWdodDogNjAwO1xyXG4gIHRleHQtYWxpZ246IHJpZ2h0O1xyXG59XHJcblxyXG4uY2FyZC10ZXh0IHtcclxuICBtaW4taGVpZ2h0OiAxMDBweDtcclxuICBwYWRkaW5nOiAxMHB4O1xyXG4gIGJvcmRlcjogMXB4IHNvbGlkIHZhcigtLXRoZW1lLWJvcmRlcik7XHJcbiAgYm9yZGVyLXJhZGl1czogNHB4O1xyXG4gIGJhY2tncm91bmQ6IHZhcigtLXRoZW1lLXN1cmZhY2UtbXV0ZWQpO1xyXG4gIGNvbG9yOiB2YXIoLS10aGVtZS10ZXh0KTtcclxuICBmb250LXNpemU6IDAuOXJlbTtcclxuICBsaW5lLWhlaWdodDogMS40O1xyXG4gIG92ZXJmbG93LXdyYXA6IGFueXdoZXJlO1xyXG59XHJcblxyXG4uY291bnRlci1zZWN0aW9uIHtcclxuICBtYXJnaW4tdG9wOiAxNXB4O1xyXG59XHJcblxyXG4ubWFuYWdlbWVudC1jb250cm9sLXJvdyB7XHJcbiAgZGlzcGxheTogZmxleDtcclxuICBhbGlnbi1pdGVtczogY2VudGVyO1xyXG4gIGdhcDogNnB4O1xyXG4gIG1pbi13aWR0aDogMDtcclxufVxyXG5cclxuLm1hbmFnZW1lbnQtY29udHJvbC1yb3cgc2VsZWN0IHtcclxuICBmbGV4OiAxIDEgYXV0bztcclxuICB3aWR0aDogMTAwJTtcclxuICBtaW4td2lkdGg6IDA7XHJcbiAgcGFkZGluZzogNXB4O1xyXG4gIGJvcmRlcjogMXB4IHNvbGlkIHZhcigtLXRoZW1lLWJvcmRlcik7XHJcbiAgYm9yZGVyLXJhZGl1czogNHB4O1xyXG4gIGJhY2tncm91bmQ6IHZhcigtLXRoZW1lLXN1cmZhY2UpO1xyXG4gIGNvbG9yOiB2YXIoLS10aGVtZS10ZXh0KTtcclxufVxyXG5cclxuLm1hbmFnZW1lbnQtZWRpdC1idXR0b24ge1xyXG4gIGRpc3BsYXk6IGlubGluZS1mbGV4O1xyXG4gIGZsZXg6IDAgMCAzMnB4O1xyXG4gIGFsaWduLWl0ZW1zOiBjZW50ZXI7XHJcbiAganVzdGlmeS1jb250ZW50OiBjZW50ZXI7XHJcbiAgd2lkdGg6IDMycHg7XHJcbiAgaGVpZ2h0OiAzMnB4O1xyXG4gIGJvcmRlcjogMDtcclxuICBib3JkZXItcmFkaXVzOiA0cHg7XHJcbiAgYmFja2dyb3VuZDogIzM0OThkYjtcclxuICBjb2xvcjogd2hpdGU7XHJcbiAgY3Vyc29yOiBwb2ludGVyO1xyXG59XHJcblxyXG4uY291bnRlci1saXN0IHtcclxuICBtYXJnaW46IDAgMCAxMHB4O1xyXG4gIHBhZGRpbmctbGVmdDogMjBweDtcclxufVxyXG5cclxuLmNvdW50ZXItZWRpdG9yIHtcclxuICBkaXNwbGF5OiBncmlkO1xyXG4gIGdyaWQtdGVtcGxhdGUtY29sdW1uczogcmVwZWF0KDIsIG1pbm1heCgwLCAxZnIpKTtcclxuICBnYXA6IDhweDtcclxufVxyXG5cclxuLmNvdW50ZXItZWRpdG9yIGxhYmVsIHtcclxuICBkaXNwbGF5OiBmbGV4O1xyXG4gIGZsZXgtZGlyZWN0aW9uOiBjb2x1bW47XHJcbiAgZ2FwOiA0cHg7XHJcbiAgbWluLXdpZHRoOiAwO1xyXG4gIGNvbG9yOiB2YXIoLS10aGVtZS10ZXh0LXN0cm9uZyk7XHJcbiAgZm9udC1zaXplOiAwLjg1cmVtO1xyXG59XHJcblxyXG4uY291bnRlci1lZGl0b3IgaW5wdXQsXHJcbi5jb3VudGVyLWVkaXRvciBzZWxlY3Qge1xyXG4gIGJveC1zaXppbmc6IGJvcmRlci1ib3g7XHJcbiAgd2lkdGg6IDEwMCU7XHJcbiAgbWluLXdpZHRoOiAwO1xyXG4gIHBhZGRpbmc6IDVweDtcclxuICBib3JkZXI6IDFweCBzb2xpZCB2YXIoLS10aGVtZS1ib3JkZXIpO1xyXG4gIGJvcmRlci1yYWRpdXM6IDRweDtcclxuICBiYWNrZ3JvdW5kOiB2YXIoLS10aGVtZS1zdXJmYWNlKTtcclxuICBjb2xvcjogdmFyKC0tdGhlbWUtdGV4dCk7XHJcbn1cclxuXHJcbi5hdHRhY2htZW50LWVkaXRvciB7XHJcbiAgZGlzcGxheTogZ3JpZDtcclxuICBnYXA6IDhweDtcclxufVxyXG5cclxuLmF0dGFjaG1lbnQtZWRpdG9yIGxhYmVsIHtcclxuICBkaXNwbGF5OiBmbGV4O1xyXG4gIGZsZXgtZGlyZWN0aW9uOiBjb2x1bW47XHJcbiAgZ2FwOiA0cHg7XHJcbiAgbWluLXdpZHRoOiAwO1xyXG4gIGNvbG9yOiB2YXIoLS10aGVtZS10ZXh0LXN0cm9uZyk7XHJcbiAgZm9udC1zaXplOiAwLjg1cmVtO1xyXG59XHJcblxyXG4uYXR0YWNobWVudC1lZGl0b3Igc2VsZWN0IHtcclxuICBib3gtc2l6aW5nOiBib3JkZXItYm94O1xyXG4gIHdpZHRoOiAxMDAlO1xyXG4gIG1pbi13aWR0aDogMDtcclxuICBwYWRkaW5nOiA1cHg7XHJcbiAgYm9yZGVyOiAxcHggc29saWQgdmFyKC0tdGhlbWUtYm9yZGVyKTtcclxuICBib3JkZXItcmFkaXVzOiA0cHg7XHJcbiAgYmFja2dyb3VuZDogdmFyKC0tdGhlbWUtc3VyZmFjZSk7XHJcbiAgY29sb3I6IHZhcigtLXRoZW1lLXRleHQpO1xyXG59XHJcblxyXG4uY291bnRlci1hY3Rpb25zIHtcclxuICBkaXNwbGF5OiBmbGV4O1xyXG4gIGFsaWduLWl0ZW1zOiBlbmQ7XHJcbiAgZ2FwOiA1cHg7XHJcbn1cclxuXHJcbi5jb3VudGVyLWFjdGlvbiB7XHJcbiAgcGFkZGluZzogNnB4IDEwcHg7XHJcbiAgYm9yZGVyOiAwO1xyXG4gIGJvcmRlci1yYWRpdXM6IDRweDtcclxuICBiYWNrZ3JvdW5kOiAjMzQ5OGRiO1xyXG4gIGNvbG9yOiB3aGl0ZTtcclxuICBjdXJzb3I6IHBvaW50ZXI7XHJcbn1cclxuXHJcbi5jb3VudGVyLW1lc3NhZ2Uge1xyXG4gIG1hcmdpbi10b3A6IDZweDtcclxuICBjb2xvcjogdmFyKC0tdGhlbWUtdGV4dC1zdHJvbmcpO1xyXG4gIGZvbnQtc2l6ZTogMC44NXJlbTtcclxufVxyXG5cclxuLnRhcHBlZC1jb250cm9sIHtcclxuICBkaXNwbGF5OiBmbGV4O1xyXG4gIGFsaWduLWl0ZW1zOiBjZW50ZXI7XHJcbiAgZ2FwOiA2cHg7XHJcbiAgbWFyZ2luLXRvcDogMTBweDtcclxuICBjb2xvcjogdmFyKC0tdGhlbWUtdGV4dC1zdHJvbmcpO1xyXG59XHJcblxyXG4uc2NyeWZhbGwtbGluayB7XHJcbiAgZGlzcGxheTogYmxvY2s7XHJcbiAgbWFyZ2luLXRvcDogMTBweDtcclxuICBjb2xvcjogdmFyKC0tdGhlbWUtbGluayk7XHJcbiAgZm9udC13ZWlnaHQ6IGJvbGQ7XHJcbiAgdGV4dC1hbGlnbjogY2VudGVyO1xyXG4gIHRleHQtZGVjb3JhdGlvbjogbm9uZTtcclxufVxyXG5cclxuLnNjcnlmYWxsLWxpbms6aG92ZXIge1xyXG4gIHRleHQtZGVjb3JhdGlvbjogdW5kZXJsaW5lO1xyXG59XHJcblxyXG4uY3JlYXR1cmUtc3RhdHMge1xyXG4gIGRpc3BsYXk6IGZsZXg7XHJcbiAgZ2FwOiAxNXB4O1xyXG4gIG1hcmdpbi10b3A6IDEwcHg7XHJcbn1cclxuXHJcbi5zdGF0LXZhbHVlIHtcclxuICBmb250LXNpemU6IDEuMnJlbTtcclxuICBmb250LXdlaWdodDogYm9sZDtcclxufVxyXG5cclxuLnN0YXRzLXRvZ2dsZSB7XHJcbiAgY3Vyc29yOiBwb2ludGVyO1xyXG59XHJcblxyXG4uc3RhdHMtdG9nZ2xlOmZvY3VzLXZpc2libGUge1xyXG4gIGJvcmRlci1yYWRpdXM6IDNweDtcclxuICBvdXRsaW5lOiAycHggc29saWQgIzM0OThkYjtcclxuICBvdXRsaW5lLW9mZnNldDogMnB4O1xyXG59XHJcblxyXG4uc3RhdC1sYWJlbCB7XHJcbiAgY29sb3I6IHZhcigtLXRoZW1lLXRleHQtbXV0ZWQpO1xyXG4gIGZvbnQtc2l6ZTogMC44cmVtO1xyXG59XHJcblxyXG4uYXR0YWNoZWQtY2FyZHMsXHJcbi5hY3Rpb25zLXNlY3Rpb24ge1xyXG4gIG1hcmdpbi10b3A6IDE1cHg7XHJcbn1cclxuXHJcbi5kZXRhaWwtZGlhbG9nLWJhY2tkcm9wIHtcclxuICBwb3NpdGlvbjogZml4ZWQ7XHJcbiAgaW5zZXQ6IDA7XHJcbiAgei1pbmRleDogMTAwMDtcclxuICBkaXNwbGF5OiBmbGV4O1xyXG4gIGFsaWduLWl0ZW1zOiBjZW50ZXI7XHJcbiAganVzdGlmeS1jb250ZW50OiBjZW50ZXI7XHJcbiAgcGFkZGluZzogMTZweDtcclxuICBiYWNrZ3JvdW5kOiByZ2JhKDAsIDAsIDAsIDAuNik7XHJcbn1cclxuXHJcbi5kZXRhaWwtZGlhbG9nIHtcclxuICB3aWR0aDogbWluKDQ2MHB4LCAxMDAlKTtcclxuICBtYXgtaGVpZ2h0OiA5MHZoO1xyXG4gIG92ZXJmbG93LXk6IGF1dG87XHJcbiAgcGFkZGluZzogMTZweDtcclxuICBib3JkZXI6IDFweCBzb2xpZCB2YXIoLS10aGVtZS1ib3JkZXIpO1xyXG4gIGJvcmRlci1yYWRpdXM6IDhweDtcclxuICBiYWNrZ3JvdW5kOiB2YXIoLS10aGVtZS1zdXJmYWNlKTtcclxuICBjb2xvcjogdmFyKC0tdGhlbWUtdGV4dCk7XHJcbiAgYm94LXNoYWRvdzogMCA4cHggMjRweCByZ2JhKDAsIDAsIDAsIDAuMyk7XHJcbn1cclxuXHJcbi5kZXRhaWwtZGlhbG9nLWhlYWRlciB7XHJcbiAgZGlzcGxheTogZmxleDtcclxuICBhbGlnbi1pdGVtczogY2VudGVyO1xyXG4gIGp1c3RpZnktY29udGVudDogc3BhY2UtYmV0d2VlbjtcclxuICBnYXA6IDEycHg7XHJcbiAgbWFyZ2luLWJvdHRvbTogMTJweDtcclxufVxyXG5cclxuLmRldGFpbC1kaWFsb2ctaGVhZGVyIGgyIHtcclxuICBtYXJnaW46IDA7XHJcbiAgY29sb3I6IHZhcigtLXRoZW1lLXRleHQtc3Ryb25nKTtcclxuICBmb250LXNpemU6IDEuMXJlbTtcclxufVxyXG5cclxuLmRpYWxvZy1jbG9zZSB7XHJcbiAgYm9yZGVyOiAwO1xyXG4gIGJhY2tncm91bmQ6IHRyYW5zcGFyZW50O1xyXG4gIGNvbG9yOiB2YXIoLS10aGVtZS10ZXh0KTtcclxuICBjdXJzb3I6IHBvaW50ZXI7XHJcbiAgZm9udC1zaXplOiAxLjVyZW07XHJcbn1cclxuXHJcbi5kZXRhaWwtZGlhbG9nLWFjdGlvbnMge1xyXG4gIGRpc3BsYXk6IGZsZXg7XHJcbiAganVzdGlmeS1jb250ZW50OiBmbGV4LWVuZDtcclxuICBtYXJnaW4tdG9wOiAxMnB4O1xyXG59XHJcblxyXG4uY291bnRlci1hY3Rpb246ZGlzYWJsZWQge1xyXG4gIG9wYWNpdHk6IDAuNTU7XHJcbiAgY3Vyc29yOiBub3QtYWxsb3dlZDtcclxufVxyXG5cclxuLnNlY3Rpb24tdGl0bGUsXHJcbi5hY3Rpb25zLXRpdGxlIHtcclxuICBtYXJnaW4tYm90dG9tOiA4cHg7XHJcbiAgY29sb3I6IHZhcigtLXRoZW1lLXRleHQtc3Ryb25nKTtcclxuICBmb250LXdlaWdodDogYm9sZDtcclxufVxyXG5cclxuLmFjdGlvbi1idXR0b25zIHtcclxuICBkaXNwbGF5OiBmbGV4O1xyXG4gIGZsZXgtd3JhcDogd3JhcDtcclxuICBnYXA6IDVweDtcclxuICBtYXJnaW4tYm90dG9tOiAxMHB4O1xyXG59XHJcblxyXG4uYWN0aW9uLWJ1dHRvbiB7XHJcbiAgcGFkZGluZzogNnB4IDEwcHg7XHJcbiAgYm9yZGVyOiAwO1xyXG4gIGJvcmRlci1yYWRpdXM6IDRweDtcclxuICBiYWNrZ3JvdW5kOiAjOTVhNWE2O1xyXG4gIGNvbG9yOiB3aGl0ZTtcclxuICBjdXJzb3I6IHBvaW50ZXI7XHJcbiAgZm9udC1zaXplOiAwLjhyZW07XHJcbn1cclxuXHJcbi5hY3Rpb24tYnV0dG9uOmhvdmVyIHtcclxuICBiYWNrZ3JvdW5kOiAjN2Y4YzhkO1xyXG59XHJcblxyXG4uZW1wdHktZGV0YWlsIHtcclxuICBjb2xvcjogdmFyKC0tdGhlbWUtdGV4dC1tdXRlZCk7XHJcbn1cclxuIl0sInNvdXJjZVJvb3QiOiIifQ== */"]
  });
}

/***/ },

/***/ 5571
/*!************************************************************************!*\
  !*** ./src/app/shared/card-detail-viewer/card-detail-viewer.module.ts ***!
  \************************************************************************/
(__unused_webpack_module, __webpack_exports__, __webpack_require__) {

__webpack_require__.r(__webpack_exports__);
/* harmony export */ __webpack_require__.d(__webpack_exports__, {
/* harmony export */   CardDetailViewerModule: () => (/* binding */ CardDetailViewerModule)
/* harmony export */ });
/* harmony import */ var _angular_common__WEBPACK_IMPORTED_MODULE_0__ = __webpack_require__(/*! @angular/common */ 9748);
/* harmony import */ var _angular_forms__WEBPACK_IMPORTED_MODULE_1__ = __webpack_require__(/*! @angular/forms */ 4456);
/* harmony import */ var _card_detail_viewer_component__WEBPACK_IMPORTED_MODULE_2__ = __webpack_require__(/*! ./card-detail-viewer.component */ 196);
/* harmony import */ var _angular_core__WEBPACK_IMPORTED_MODULE_3__ = __webpack_require__(/*! @angular/core */ 6124);
/* harmony import */ var _angular_core__WEBPACK_IMPORTED_MODULE_4__ = __webpack_require__(/*! @angular/core */ 4363);




class CardDetailViewerModule {
  static ɵfac = function CardDetailViewerModule_Factory(__ngFactoryType__) {
    return new (__ngFactoryType__ || CardDetailViewerModule)();
  };
  static ɵmod = /*@__PURE__*/_angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵdefineNgModule"]({
    type: CardDetailViewerModule
  });
  static ɵinj = /*@__PURE__*/_angular_core__WEBPACK_IMPORTED_MODULE_4__["ɵɵdefineInjector"]({
    imports: [_angular_common__WEBPACK_IMPORTED_MODULE_0__.CommonModule, _angular_forms__WEBPACK_IMPORTED_MODULE_1__.FormsModule]
  });
}
(function () {
  (typeof ngJitMode === "undefined" || ngJitMode) && _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵsetNgModuleScope"](CardDetailViewerModule, {
    declarations: [_card_detail_viewer_component__WEBPACK_IMPORTED_MODULE_2__.CardDetailViewerComponent],
    imports: [_angular_common__WEBPACK_IMPORTED_MODULE_0__.CommonModule, _angular_forms__WEBPACK_IMPORTED_MODULE_1__.FormsModule],
    exports: [_card_detail_viewer_component__WEBPACK_IMPORTED_MODULE_2__.CardDetailViewerComponent]
  });
})();

/***/ },

/***/ 1958
/*!***********************************************************************!*\
  !*** ./src/app/shared/card-play-dialog/card-play-dialog.component.ts ***!
  \***********************************************************************/
(__unused_webpack_module, __webpack_exports__, __webpack_require__) {

__webpack_require__.r(__webpack_exports__);
/* harmony export */ __webpack_require__.d(__webpack_exports__, {
/* harmony export */   CardPlayDialogComponent: () => (/* binding */ CardPlayDialogComponent)
/* harmony export */ });
/* harmony import */ var _angular_core__WEBPACK_IMPORTED_MODULE_0__ = __webpack_require__(/*! @angular/core */ 4363);
/* harmony import */ var _angular_core__WEBPACK_IMPORTED_MODULE_1__ = __webpack_require__(/*! @angular/core */ 6124);
/* harmony import */ var _angular_forms__WEBPACK_IMPORTED_MODULE_2__ = __webpack_require__(/*! @angular/forms */ 4456);



const _forTrack0 = ($index, $item) => $item.gameInstanceId ?? $item;
function CardPlayDialogComponent_For_16_Template(rf, ctx) {
  if (rf & 1) {
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelement"](0, "option", 7);
  }
  if (rf & 2) {
    const cardName_r1 = ctx.$implicit;
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵproperty"]("value", cardName_r1);
  }
}
function CardPlayDialogComponent_Conditional_17_Template(rf, ctx) {
  if (rf & 1) {
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementStart"](0, "p", 8);
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtext"](1);
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementEnd"]();
  }
  if (rf & 2) {
    const ctx_r1 = _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵnextContext"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtextInterpolate1"](" ", ctx_r1.playFromDeck ? "This player has no cards in their deck." : "This player has no cards in their hand.", " ");
  }
}
function CardPlayDialogComponent_Conditional_36_Conditional_12_For_7_Template(rf, ctx) {
  if (rf & 1) {
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementStart"](0, "option", 28);
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtext"](1);
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementEnd"]();
  }
  if (rf & 2) {
    const card_r5 = ctx.$implicit;
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵproperty"]("ngValue", card_r5);
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtextInterpolate"](card_r5.getName());
  }
}
function CardPlayDialogComponent_Conditional_36_Conditional_12_Template(rf, ctx) {
  if (rf & 1) {
    const _r4 = _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵgetCurrentView"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementStart"](0, "label", 21)(1, "span");
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtext"](2, "Battlefield card");
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementStart"](3, "select", 27);
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtwoWayListener"]("ngModelChange", function CardPlayDialogComponent_Conditional_36_Conditional_12_Template_select_ngModelChange_3_listener($event) {
      _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵrestoreView"](_r4);
      const ctx_r1 = _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵnextContext"](2);
      _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtwoWayBindingSet"](ctx_r1.tokenCopySource, $event) || (ctx_r1.tokenCopySource = $event);
      return _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵresetView"]($event);
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementStart"](4, "option", 28);
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtext"](5, "Select a card");
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵrepeaterCreate"](6, CardPlayDialogComponent_Conditional_36_Conditional_12_For_7_Template, 2, 2, "option", 28, _forTrack0);
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementEnd"]()();
  }
  if (rf & 2) {
    const ctx_r1 = _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵnextContext"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵadvance"](3);
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtwoWayProperty"]("ngModel", ctx_r1.tokenCopySource);
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵproperty"]("ngValue", null);
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵadvance"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵrepeater"](ctx_r1.battlefieldCards);
  }
}
function CardPlayDialogComponent_Conditional_36_Conditional_13_Template(rf, ctx) {
  if (rf & 1) {
    const _r6 = _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵgetCurrentView"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementStart"](0, "label", 21)(1, "span");
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtext"](2, "Name");
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementStart"](3, "input", 29);
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtwoWayListener"]("ngModelChange", function CardPlayDialogComponent_Conditional_36_Conditional_13_Template_input_ngModelChange_3_listener($event) {
      _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵrestoreView"](_r6);
      const ctx_r1 = _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵnextContext"](2);
      _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtwoWayBindingSet"](ctx_r1.tokenName, $event) || (ctx_r1.tokenName = $event);
      return _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵresetView"]($event);
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementEnd"]()();
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementStart"](4, "label", 22)(5, "span");
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtext"](6, "Quantity");
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementStart"](7, "input", 30);
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtwoWayListener"]("ngModelChange", function CardPlayDialogComponent_Conditional_36_Conditional_13_Template_input_ngModelChange_7_listener($event) {
      _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵrestoreView"](_r6);
      const ctx_r1 = _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵnextContext"](2);
      _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtwoWayBindingSet"](ctx_r1.tokenQuantity, $event) || (ctx_r1.tokenQuantity = $event);
      return _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵresetView"]($event);
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementEnd"]()();
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementStart"](8, "div", 31)(9, "label", 32)(10, "span");
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtext"](11, "Power");
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementStart"](12, "input", 33);
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtwoWayListener"]("ngModelChange", function CardPlayDialogComponent_Conditional_36_Conditional_13_Template_input_ngModelChange_12_listener($event) {
      _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵrestoreView"](_r6);
      const ctx_r1 = _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵnextContext"](2);
      _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtwoWayBindingSet"](ctx_r1.tokenPower, $event) || (ctx_r1.tokenPower = $event);
      return _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵresetView"]($event);
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementEnd"]()();
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementStart"](13, "label", 32)(14, "span");
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtext"](15, "Toughness");
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementStart"](16, "input", 33);
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtwoWayListener"]("ngModelChange", function CardPlayDialogComponent_Conditional_36_Conditional_13_Template_input_ngModelChange_16_listener($event) {
      _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵrestoreView"](_r6);
      const ctx_r1 = _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵnextContext"](2);
      _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtwoWayBindingSet"](ctx_r1.tokenToughness, $event) || (ctx_r1.tokenToughness = $event);
      return _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵresetView"]($event);
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementEnd"]()()();
  }
  if (rf & 2) {
    const ctx_r1 = _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵnextContext"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵadvance"](3);
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtwoWayProperty"]("ngModel", ctx_r1.tokenName);
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵadvance"](4);
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtwoWayProperty"]("ngModel", ctx_r1.tokenQuantity);
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵadvance"](5);
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtwoWayProperty"]("ngModel", ctx_r1.tokenPower);
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵadvance"](4);
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtwoWayProperty"]("ngModel", ctx_r1.tokenToughness);
  }
}
function CardPlayDialogComponent_Conditional_36_Conditional_14_Template(rf, ctx) {
  if (rf & 1) {
    const _r7 = _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵgetCurrentView"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementStart"](0, "label", 22)(1, "span");
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtext"](2, "Quantity");
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementStart"](3, "input", 30);
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtwoWayListener"]("ngModelChange", function CardPlayDialogComponent_Conditional_36_Conditional_14_Template_input_ngModelChange_3_listener($event) {
      _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵrestoreView"](_r7);
      const ctx_r1 = _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵnextContext"](2);
      _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtwoWayBindingSet"](ctx_r1.tokenQuantity, $event) || (ctx_r1.tokenQuantity = $event);
      return _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵresetView"]($event);
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementEnd"]()();
  }
  if (rf & 2) {
    const ctx_r1 = _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵnextContext"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵadvance"](3);
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtwoWayProperty"]("ngModel", ctx_r1.tokenQuantity);
  }
}
function CardPlayDialogComponent_Conditional_36_Conditional_24_For_6_Template(rf, ctx) {
  if (rf & 1) {
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementStart"](0, "option", 7);
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtext"](1);
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementEnd"]();
  }
  if (rf & 2) {
    const colour_r9 = ctx.$implicit;
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵproperty"]("value", colour_r9);
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtextInterpolate"](colour_r9);
  }
}
function CardPlayDialogComponent_Conditional_36_Conditional_24_For_12_Template(rf, ctx) {
  if (rf & 1) {
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementStart"](0, "option", 7);
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtext"](1);
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementEnd"]();
  }
  if (rf & 2) {
    const keyword_r10 = ctx.$implicit;
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵproperty"]("value", keyword_r10);
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtextInterpolate"](keyword_r10);
  }
}
function CardPlayDialogComponent_Conditional_36_Conditional_24_For_19_Template(rf, ctx) {
  if (rf & 1) {
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementStart"](0, "option", 7);
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtext"](1);
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementEnd"]();
  }
  if (rf & 2) {
    const type_r11 = ctx.$implicit;
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵproperty"]("value", type_r11);
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtextInterpolate"](type_r11);
  }
}
function CardPlayDialogComponent_Conditional_36_Conditional_24_Template(rf, ctx) {
  if (rf & 1) {
    const _r8 = _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵgetCurrentView"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementStart"](0, "div", 26)(1, "label", 32)(2, "span");
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtext"](3, "Colors");
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementStart"](4, "select", 34);
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtwoWayListener"]("ngModelChange", function CardPlayDialogComponent_Conditional_36_Conditional_24_Template_select_ngModelChange_4_listener($event) {
      _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵrestoreView"](_r8);
      const ctx_r1 = _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵnextContext"](2);
      _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtwoWayBindingSet"](ctx_r1.tokenColours, $event) || (ctx_r1.tokenColours = $event);
      return _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵresetView"]($event);
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵrepeaterCreate"](5, CardPlayDialogComponent_Conditional_36_Conditional_24_For_6_Template, 2, 2, "option", 7, _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵrepeaterTrackByIdentity"]);
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementEnd"]()();
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementStart"](7, "label", 32)(8, "span");
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtext"](9, "Keywords");
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementStart"](10, "select", 34);
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtwoWayListener"]("ngModelChange", function CardPlayDialogComponent_Conditional_36_Conditional_24_Template_select_ngModelChange_10_listener($event) {
      _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵrestoreView"](_r8);
      const ctx_r1 = _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵnextContext"](2);
      _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtwoWayBindingSet"](ctx_r1.tokenKeywords, $event) || (ctx_r1.tokenKeywords = $event);
      return _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵresetView"]($event);
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵrepeaterCreate"](11, CardPlayDialogComponent_Conditional_36_Conditional_24_For_12_Template, 2, 2, "option", 7, _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵrepeaterTrackByIdentity"]);
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementEnd"]()();
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementStart"](13, "label", 32)(14, "span");
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtext"](15, "Types");
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementStart"](16, "input", 35);
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtwoWayListener"]("ngModelChange", function CardPlayDialogComponent_Conditional_36_Conditional_24_Template_input_ngModelChange_16_listener($event) {
      _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵrestoreView"](_r8);
      const ctx_r1 = _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵnextContext"](2);
      _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtwoWayBindingSet"](ctx_r1.tokenTypeSearch, $event) || (ctx_r1.tokenTypeSearch = $event);
      return _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵresetView"]($event);
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementStart"](17, "select", 34);
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtwoWayListener"]("ngModelChange", function CardPlayDialogComponent_Conditional_36_Conditional_24_Template_select_ngModelChange_17_listener($event) {
      _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵrestoreView"](_r8);
      const ctx_r1 = _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵnextContext"](2);
      _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtwoWayBindingSet"](ctx_r1.tokenTypes, $event) || (ctx_r1.tokenTypes = $event);
      return _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵresetView"]($event);
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵrepeaterCreate"](18, CardPlayDialogComponent_Conditional_36_Conditional_24_For_19_Template, 2, 2, "option", 7, _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵrepeaterTrackByIdentity"]);
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementEnd"]()()();
  }
  if (rf & 2) {
    const ctx_r1 = _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵnextContext"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵadvance"](4);
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtwoWayProperty"]("ngModel", ctx_r1.tokenColours);
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵrepeater"](ctx_r1.tokenColourOptions);
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵadvance"](5);
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtwoWayProperty"]("ngModel", ctx_r1.tokenKeywords);
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵrepeater"](ctx_r1.tokenKeywordOptions);
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵadvance"](5);
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtwoWayProperty"]("ngModel", ctx_r1.tokenTypeSearch);
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtwoWayProperty"]("ngModel", ctx_r1.tokenTypes);
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵrepeater"](ctx_r1.filteredTokenTypes);
  }
}
function CardPlayDialogComponent_Conditional_36_Template(rf, ctx) {
  if (rf & 1) {
    const _r3 = _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵgetCurrentView"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementStart"](0, "fieldset", 13)(1, "legend");
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtext"](2, "Token details");
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementStart"](3, "div", 18)(4, "label")(5, "input", 19);
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtwoWayListener"]("ngModelChange", function CardPlayDialogComponent_Conditional_36_Template_input_ngModelChange_5_listener($event) {
      _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵrestoreView"](_r3);
      const ctx_r1 = _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵnextContext"]();
      _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtwoWayBindingSet"](ctx_r1.tokenMode, $event) || (ctx_r1.tokenMode = $event);
      return _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵresetView"]($event);
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementStart"](6, "span");
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtext"](7, "Custom token");
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementEnd"]()();
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementStart"](8, "label")(9, "input", 20);
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtwoWayListener"]("ngModelChange", function CardPlayDialogComponent_Conditional_36_Template_input_ngModelChange_9_listener($event) {
      _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵrestoreView"](_r3);
      const ctx_r1 = _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵnextContext"]();
      _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtwoWayBindingSet"](ctx_r1.tokenMode, $event) || (ctx_r1.tokenMode = $event);
      return _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵresetView"]($event);
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementStart"](10, "span");
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtext"](11, "Copy battlefield card");
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementEnd"]()()();
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵconditionalCreate"](12, CardPlayDialogComponent_Conditional_36_Conditional_12_Template, 8, 2, "label", 21)(13, CardPlayDialogComponent_Conditional_36_Conditional_13_Template, 17, 4);
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵconditionalCreate"](14, CardPlayDialogComponent_Conditional_36_Conditional_14_Template, 4, 1, "label", 22);
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementStart"](15, "div", 23)(16, "label", 24)(17, "input", 10);
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtwoWayListener"]("ngModelChange", function CardPlayDialogComponent_Conditional_36_Template_input_ngModelChange_17_listener($event) {
      _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵrestoreView"](_r3);
      const ctx_r1 = _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵnextContext"]();
      _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtwoWayBindingSet"](ctx_r1.tokenLegendary, $event) || (ctx_r1.tokenLegendary = $event);
      return _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵresetView"]($event);
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementStart"](18, "span");
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtext"](19, "Legendary");
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementEnd"]()();
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementStart"](20, "label", 25)(21, "input", 10);
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtwoWayListener"]("ngModelChange", function CardPlayDialogComponent_Conditional_36_Template_input_ngModelChange_21_listener($event) {
      _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵrestoreView"](_r3);
      const ctx_r1 = _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵnextContext"]();
      _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtwoWayBindingSet"](ctx_r1.tokenTemporary, $event) || (ctx_r1.tokenTemporary = $event);
      return _angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵresetView"]($event);
    });
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementEnd"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementStart"](22, "span");
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtext"](23, "Temporary");
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementEnd"]()()();
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵconditionalCreate"](24, CardPlayDialogComponent_Conditional_36_Conditional_24_Template, 20, 4, "div", 26);
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementEnd"]();
  }
  if (rf & 2) {
    const ctx_r1 = _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵnextContext"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵadvance"](5);
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtwoWayProperty"]("ngModel", ctx_r1.tokenMode);
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵadvance"](4);
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtwoWayProperty"]("ngModel", ctx_r1.tokenMode);
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵadvance"](3);
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵconditional"](ctx_r1.tokenMode === "copy" ? 12 : 13);
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵadvance"](2);
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵconditional"](ctx_r1.tokenMode === "copy" ? 14 : -1);
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵadvance"](3);
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtwoWayProperty"]("ngModel", ctx_r1.tokenLegendary);
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵadvance"](4);
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtwoWayProperty"]("ngModel", ctx_r1.tokenTemporary);
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵadvance"](3);
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵconditional"](ctx_r1.tokenMode === "custom" ? 24 : -1);
  }
}
function CardPlayDialogComponent_Conditional_37_Template(rf, ctx) {
  if (rf & 1) {
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementStart"](0, "p", 14);
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtext"](1);
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementEnd"]();
  }
  if (rf & 2) {
    const ctx_r1 = _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵnextContext"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵadvance"]();
    _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtextInterpolate"](ctx_r1.playError);
  }
}
class CardPlayDialogComponent {
  areaTitle = 'Cards';
  areaKey = 'hand';
  playerId = 0;
  sourceCards = [];
  battlefieldCards = [];
  playOptionsId = '';
  closed = new _angular_core__WEBPACK_IMPORTED_MODULE_0__.EventEmitter();
  submitted = new _angular_core__WEBPACK_IMPORTED_MODULE_0__.EventEmitter();
  sourceChanged = new _angular_core__WEBPACK_IMPORTED_MODULE_0__.EventEmitter();
  playCardName = '';
  playFromDeck = false;
  playAsToken = false;
  playTapped = false;
  playError = '';
  showTokenSection = false;
  tokenMode = 'custom';
  tokenCopySource = null;
  tokenLegendary = false;
  tokenName = '';
  tokenPower = '1';
  tokenToughness = '1';
  tokenColours = [];
  tokenKeywords = [];
  tokenTypes = ['Creature'];
  tokenTemporary = false;
  tokenQuantity = 1;
  tokenTypeSearch = '';
  tokenColourOptions = ['White', 'Blue', 'Black', 'Red', 'Green', 'Colourless'];
  tokenKeywordOptions = ['Flying', 'Deathtouch', 'Trample', 'Lifelink', 'Vigilance', 'Haste', 'Indestructible'];
  tokenTypeOptions = ['Creature', 'Soldier', 'Knight', 'Squirrel', 'Spirit', 'Hero', 'Bird', 'Angel'];
  ngOnInit() {
    this.reset();
  }
  get filteredTokenTypes() {
    const search = this.tokenTypeSearch.trim().toLocaleLowerCase();
    return search ? this.tokenTypeOptions.filter(type => type.toLocaleLowerCase().includes(search)) : this.tokenTypeOptions;
  }
  get playCardNames() {
    return [...new Set(this.sourceCards.map(card => card.getName()))];
  }
  get canAddSelectedCard() {
    return this.findSelectedPlayCard() !== null;
  }
  reset() {
    this.playCardName = '';
    this.playFromDeck = false;
    this.playAsToken = false;
    this.playTapped = false;
    this.playError = '';
    this.showTokenSection = false;
    this.tokenMode = 'custom';
    this.tokenCopySource = null;
    this.tokenLegendary = false;
    this.tokenName = '';
    this.tokenPower = '1';
    this.tokenToughness = '1';
    this.tokenColours = [];
    this.tokenKeywords = [];
    this.tokenTypes = ['Creature'];
    this.tokenTemporary = false;
    this.tokenQuantity = 1;
    this.tokenTypeSearch = '';
  }
  toggleTokenSection() {
    this.showTokenSection = !this.showTokenSection;
  }
  onPlaySourceChanged() {
    this.playCardName = '';
    this.playError = '';
    this.sourceChanged.emit(this.playFromDeck);
  }
  submit() {
    if (this.showTokenSection) {
      if (this.tokenMode === 'copy' && !this.tokenCopySource) {
        this.playError = 'Select an existing battlefield card to copy.';
        return;
      }
      if (this.tokenMode === 'custom' && !this.tokenName.trim()) {
        this.playError = 'Enter a token name.';
        return;
      }
      if (!Number.isInteger(this.tokenQuantity) || this.tokenQuantity < 1 || this.tokenQuantity > 99) {
        this.playError = 'Quantity must be from 1 to 99.';
        return;
      }
      if (this.tokenMode === 'custom' && (!/^[0-9]$/.test(this.tokenPower) || !/^[0-9]$/.test(this.tokenToughness))) {
        this.playError = 'Power and toughness must be one digit.';
        return;
      }
      this.submitted.emit({
        card: null,
        token: {
          playerId: this.playerId,
          copySourceInstanceId: this.tokenMode === 'copy' ? this.tokenCopySource?.gameInstanceId ?? null : null,
          legendary: this.tokenLegendary,
          name: this.tokenMode === 'custom' ? this.tokenName.trim() : '',
          power: this.tokenPower,
          toughness: this.tokenToughness,
          colours: this.tokenColours,
          keywords: this.tokenKeywords,
          types: this.tokenTypes,
          temporary: this.tokenTemporary,
          quantity: this.tokenQuantity
        }
      });
      return;
    }
    const card = this.findSelectedPlayCard();
    if (!card) {
      this.playError = 'Select a card name from the suggestions.';
      return;
    }
    card.isToken = this.playAsToken;
    card.tapped = this.playTapped;
    if (this.areaKey === 'battlefield') {
      card.applySummoningSickness();
    }
    this.submitted.emit({
      card,
      token: null
    });
  }
  findSelectedPlayCard() {
    const selectedName = this.playCardName.trim();
    return selectedName ? this.sourceCards.find(card => card.getName() === selectedName) ?? null : null;
  }
  static ɵfac = function CardPlayDialogComponent_Factory(__ngFactoryType__) {
    return new (__ngFactoryType__ || CardPlayDialogComponent)();
  };
  static ɵcmp = /*@__PURE__*/_angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵdefineComponent"]({
    type: CardPlayDialogComponent,
    selectors: [["app-card-play-dialog"]],
    inputs: {
      areaTitle: "areaTitle",
      areaKey: "areaKey",
      playerId: "playerId",
      sourceCards: "sourceCards",
      battlefieldCards: "battlefieldCards",
      playOptionsId: "playOptionsId"
    },
    outputs: {
      closed: "closed",
      submitted: "submitted",
      sourceChanged: "sourceChanged"
    },
    standalone: false,
    decls: 43,
    vars: 15,
    consts: [[1, "play-dialog-backdrop", 3, "click"], ["role", "dialog", "aria-modal", "true", 1, "play-dialog", 3, "click"], [1, "play-dialog-header"], [3, "id"], ["type", "button", "aria-label", "Close dialog", 1, "play-dialog-close", 3, "click"], [1, "play-field"], ["type", "text", "autocomplete", "off", "placeholder", "Start typing a card name", "aria-label", "Card name", 3, "ngModelChange", "ngModel"], [3, "value"], [1, "play-dialog-help"], [1, "play-options"], ["type", "checkbox", 3, "ngModelChange", "ngModel"], ["type", "button", 1, "token-section-toggle", 3, "click"], ["aria-hidden", "true"], [1, "token-options"], ["role", "alert", 1, "play-dialog-error"], [1, "play-dialog-actions"], ["type", "button", 1, "play-add-button", 3, "click", "disabled"], ["type", "button", 1, "play-cancel-button", 3, "click"], [1, "token-mode-options"], ["type", "radio", "name", "token-mode", "value", "custom", 3, "ngModelChange", "ngModel"], ["type", "radio", "name", "token-mode", "value", "copy", 3, "ngModelChange", "ngModel"], [1, "token-field", "token-name-field"], [1, "token-field", "token-quantity-field"], [1, "token-checkbox-options"], ["title", "A legendary token follows normal legend rules."], ["title", "Temporary: this token is destroyed at the end of the controller's turn."], [1, "token-multi-select-grid"], [3, "ngModelChange", "ngModel"], [3, "ngValue"], ["type", "text", "maxlength", "255", "placeholder", "Token name", 3, "ngModelChange", "ngModel"], ["type", "number", "min", "1", "max", "99", 3, "ngModelChange", "ngModel"], [1, "token-number-fields"], [1, "token-field"], ["type", "number", "min", "0", "max", "9", 3, "ngModelChange", "ngModel"], ["multiple", "", 3, "ngModelChange", "ngModel"], ["type", "search", "placeholder", "Filter types", "aria-label", "Filter token types", 3, "ngModelChange", "ngModel"]],
    template: function CardPlayDialogComponent_Template(rf, ctx) {
      if (rf & 1) {
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementStart"](0, "div", 0);
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵlistener"]("click", function CardPlayDialogComponent_Template_div_click_0_listener() {
          return ctx.closed.emit();
        });
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementStart"](1, "section", 1);
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵlistener"]("click", function CardPlayDialogComponent_Template_section_click_1_listener($event) {
          return $event.stopPropagation();
        });
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementStart"](2, "header", 2)(3, "div")(4, "h2", 3);
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtext"](5, "Play...");
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementEnd"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementStart"](6, "p");
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtext"](7);
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementEnd"]()();
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementStart"](8, "button", 4);
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵlistener"]("click", function CardPlayDialogComponent_Template_button_click_8_listener() {
          return ctx.closed.emit();
        });
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtext"](9, "\u00D7");
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementEnd"]()();
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementStart"](10, "label", 5)(11, "span");
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtext"](12, "Card name");
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementEnd"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementStart"](13, "input", 6);
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtwoWayListener"]("ngModelChange", function CardPlayDialogComponent_Template_input_ngModelChange_13_listener($event) {
          _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtwoWayBindingSet"](ctx.playCardName, $event) || (ctx.playCardName = $event);
          return $event;
        });
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementEnd"]()();
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementStart"](14, "datalist", 3);
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵrepeaterCreate"](15, CardPlayDialogComponent_For_16_Template, 1, 1, "option", 7, _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵrepeaterTrackByIdentity"]);
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementEnd"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵconditionalCreate"](17, CardPlayDialogComponent_Conditional_17_Template, 2, 1, "p", 8);
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementStart"](18, "div", 9)(19, "label")(20, "input", 10);
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtwoWayListener"]("ngModelChange", function CardPlayDialogComponent_Template_input_ngModelChange_20_listener($event) {
          _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtwoWayBindingSet"](ctx.playFromDeck, $event) || (ctx.playFromDeck = $event);
          return $event;
        });
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵlistener"]("ngModelChange", function CardPlayDialogComponent_Template_input_ngModelChange_20_listener() {
          return ctx.onPlaySourceChanged();
        });
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementEnd"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementStart"](21, "span");
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtext"](22, "From deck");
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementEnd"]()();
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementStart"](23, "label")(24, "input", 10);
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtwoWayListener"]("ngModelChange", function CardPlayDialogComponent_Template_input_ngModelChange_24_listener($event) {
          _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtwoWayBindingSet"](ctx.playAsToken, $event) || (ctx.playAsToken = $event);
          return $event;
        });
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementEnd"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementStart"](25, "span");
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtext"](26, "Token");
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementEnd"]()();
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementStart"](27, "label")(28, "input", 10);
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtwoWayListener"]("ngModelChange", function CardPlayDialogComponent_Template_input_ngModelChange_28_listener($event) {
          _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtwoWayBindingSet"](ctx.playTapped, $event) || (ctx.playTapped = $event);
          return $event;
        });
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementEnd"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementStart"](29, "span");
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtext"](30, "Tapped");
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementEnd"]()()();
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementStart"](31, "button", 11);
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵlistener"]("click", function CardPlayDialogComponent_Template_button_click_31_listener() {
          return ctx.toggleTokenSection();
        });
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementStart"](32, "span");
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtext"](33, "Create Token");
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementEnd"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementStart"](34, "span", 12);
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtext"](35);
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementEnd"]()();
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵconditionalCreate"](36, CardPlayDialogComponent_Conditional_36_Template, 25, 7, "fieldset", 13);
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵconditionalCreate"](37, CardPlayDialogComponent_Conditional_37_Template, 2, 1, "p", 14);
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementStart"](38, "footer", 15)(39, "button", 16);
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵlistener"]("click", function CardPlayDialogComponent_Template_button_click_39_listener() {
          return ctx.submit();
        });
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtext"](40, " Add ");
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementEnd"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementStart"](41, "button", 17);
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵlistener"]("click", function CardPlayDialogComponent_Template_button_click_41_listener() {
          return ctx.closed.emit();
        });
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtext"](42, "Cancel");
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵelementEnd"]()()()();
      }
      if (rf & 2) {
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵadvance"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵattribute"]("aria-labelledby", ctx.playOptionsId + "-title");
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵadvance"](3);
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵproperty"]("id", ctx.playOptionsId + "-title");
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵadvance"](3);
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtextInterpolate1"]("Choose a card or create tokens for ", ctx.areaTitle, ".");
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵadvance"](6);
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtwoWayProperty"]("ngModel", ctx.playCardName);
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵattribute"]("list", ctx.playOptionsId);
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵadvance"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵproperty"]("id", ctx.playOptionsId);
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵadvance"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵrepeater"](ctx.playCardNames);
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵadvance"](2);
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵconditional"](ctx.sourceCards.length === 0 ? 17 : -1);
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵadvance"](3);
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtwoWayProperty"]("ngModel", ctx.playFromDeck);
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵadvance"](4);
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtwoWayProperty"]("ngModel", ctx.playAsToken);
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵadvance"](4);
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtwoWayProperty"]("ngModel", ctx.playTapped);
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵadvance"](3);
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵattribute"]("aria-expanded", ctx.showTokenSection);
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵadvance"](4);
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵtextInterpolate"](ctx.showTokenSection ? "\u2212" : "+");
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵadvance"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵconditional"](ctx.showTokenSection ? 36 : -1);
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵadvance"]();
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵconditional"](ctx.playError ? 37 : -1);
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵadvance"](2);
        _angular_core__WEBPACK_IMPORTED_MODULE_1__["ɵɵproperty"]("disabled", !ctx.showTokenSection && !ctx.canAddSelectedCard);
      }
    },
    dependencies: [_angular_forms__WEBPACK_IMPORTED_MODULE_2__.NgSelectOption, _angular_forms__WEBPACK_IMPORTED_MODULE_2__["ɵNgSelectMultipleOption"], _angular_forms__WEBPACK_IMPORTED_MODULE_2__.DefaultValueAccessor, _angular_forms__WEBPACK_IMPORTED_MODULE_2__.NumberValueAccessor, _angular_forms__WEBPACK_IMPORTED_MODULE_2__.CheckboxControlValueAccessor, _angular_forms__WEBPACK_IMPORTED_MODULE_2__.SelectControlValueAccessor, _angular_forms__WEBPACK_IMPORTED_MODULE_2__.SelectMultipleControlValueAccessor, _angular_forms__WEBPACK_IMPORTED_MODULE_2__.RadioControlValueAccessor, _angular_forms__WEBPACK_IMPORTED_MODULE_2__.NgControlStatus, _angular_forms__WEBPACK_IMPORTED_MODULE_2__.MaxLengthValidator, _angular_forms__WEBPACK_IMPORTED_MODULE_2__.MinValidator, _angular_forms__WEBPACK_IMPORTED_MODULE_2__.MaxValidator, _angular_forms__WEBPACK_IMPORTED_MODULE_2__.NgModel],
    styles: [".play-dialog-backdrop[_ngcontent-%COMP%] {\n  position: fixed;\n  z-index: 2200;\n  inset: 0;\n  display: grid;\n  place-items: center;\n  padding: 16px;\n  background: rgba(0, 0, 0, 0.65);\n}\n\n.play-dialog[_ngcontent-%COMP%] {\n  box-sizing: border-box;\n  width: min(490px, 100%);\n  max-height: 90vh;\n  overflow: auto;\n  padding: 16px;\n  border: 1px solid var(--theme-border);\n  border-radius: 8px;\n  background: var(--theme-surface);\n  color: var(--theme-text);\n  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.3);\n}\n\n.play-dialog-header[_ngcontent-%COMP%], \n.play-dialog-actions[_ngcontent-%COMP%] {\n  display: flex;\n  align-items: center;\n  justify-content: space-between;\n  gap: 12px;\n}\n\n.play-dialog-header[_ngcontent-%COMP%] {\n  margin-bottom: 14px;\n}\n\n.play-dialog-header[_ngcontent-%COMP%]   h2[_ngcontent-%COMP%] {\n  margin: 0;\n  color: var(--theme-text-strong);\n  font-size: 1.15rem;\n}\n\n.play-dialog-header[_ngcontent-%COMP%]   p[_ngcontent-%COMP%] {\n  margin: 4px 0 0;\n  color: var(--theme-text-muted);\n}\n\n.play-dialog-close[_ngcontent-%COMP%] {\n  border: 0;\n  background: transparent;\n  color: var(--theme-text);\n  cursor: pointer;\n  font-size: 1.5rem;\n}\n\n.play-field[_ngcontent-%COMP%] {\n  display: flex;\n  flex-direction: column;\n  gap: 5px;\n  color: var(--theme-text-strong);\n}\n\n.play-field[_ngcontent-%COMP%]   input[_ngcontent-%COMP%], \n.token-field[_ngcontent-%COMP%]   input[_ngcontent-%COMP%], \n.token-field[_ngcontent-%COMP%]   select[_ngcontent-%COMP%] {\n  box-sizing: border-box;\n  width: 100%;\n  min-width: 0;\n  border: 1px solid var(--theme-border);\n  border-radius: 4px;\n  background: var(--theme-surface);\n  color: var(--theme-text);\n}\n\n.play-field[_ngcontent-%COMP%]   input[_ngcontent-%COMP%] {\n  padding: 8px;\n}\n\n.play-options[_ngcontent-%COMP%] {\n  display: grid;\n  gap: 8px;\n  margin-top: 12px;\n}\n\n.play-options[_ngcontent-%COMP%]   label[_ngcontent-%COMP%] {\n  display: flex;\n  align-items: center;\n  gap: 8px;\n}\n\n.play-dialog-help[_ngcontent-%COMP%] {\n  margin: 8px 0;\n  color: var(--theme-text-muted);\n  font-size: 0.9rem;\n}\n\n.play-dialog-error[_ngcontent-%COMP%] {\n  margin: 10px 0;\n  color: #b91c1c;\n  font-weight: 600;\n}\n\n.play-dialog-actions[_ngcontent-%COMP%] {\n  justify-content: flex-end;\n  margin-top: 16px;\n}\n\n.play-add-button[_ngcontent-%COMP%], \n.play-cancel-button[_ngcontent-%COMP%], \n.token-section-toggle[_ngcontent-%COMP%] {\n  border: 0;\n  border-radius: 5px;\n  color: white;\n  cursor: pointer;\n  font-weight: 700;\n}\n\n.play-add-button[_ngcontent-%COMP%], \n.play-cancel-button[_ngcontent-%COMP%] {\n  padding: 7px 12px;\n}\n\n.play-add-button[_ngcontent-%COMP%] {\n  background: #3498db;\n}\n\n.play-cancel-button[_ngcontent-%COMP%] {\n  background: #7f8c8d;\n}\n\n.play-add-button[_ngcontent-%COMP%]:disabled {\n  cursor: not-allowed;\n  opacity: 0.55;\n}\n\n.token-section-toggle[_ngcontent-%COMP%] {\n  width: 100%;\n  display: flex;\n  align-items: center;\n  justify-content: space-between;\n  margin-top: 14px;\n  padding: 9px 12px;\n  background: #3498db;\n}\n\n.token-section-toggle[_ngcontent-%COMP%]:hover {\n  background: #247eb8;\n}\n\n.token-options[_ngcontent-%COMP%] {\n  display: grid;\n  gap: 10px;\n  margin-top: 10px;\n  padding: 12px;\n  border: 1px solid var(--theme-border);\n  border-radius: 6px;\n  background: var(--theme-surface-muted);\n}\n\n.token-options[_ngcontent-%COMP%]   legend[_ngcontent-%COMP%] {\n  padding: 0 5px;\n  color: var(--theme-text-strong);\n  font-weight: 700;\n}\n\n.token-mode-options[_ngcontent-%COMP%], \n.token-checkbox-options[_ngcontent-%COMP%] {\n  display: flex;\n  flex-wrap: wrap;\n  gap: 14px;\n}\n\n.token-mode-options[_ngcontent-%COMP%]   label[_ngcontent-%COMP%], \n.token-checkbox-options[_ngcontent-%COMP%]   label[_ngcontent-%COMP%] {\n  display: inline-flex;\n  align-items: center;\n  gap: 6px;\n  color: var(--theme-text);\n  cursor: pointer;\n}\n\n.token-field[_ngcontent-%COMP%] {\n  display: flex;\n  min-width: 0;\n  flex-direction: column;\n  gap: 5px;\n  color: var(--theme-text-strong);\n  font-weight: 600;\n}\n\n.token-name-field[_ngcontent-%COMP%], \n.token-quantity-field[_ngcontent-%COMP%] {\n  width: 100%;\n}\n\n.token-field[_ngcontent-%COMP%]   input[_ngcontent-%COMP%] {\n  height: 36px;\n  padding: 7px 8px;\n}\n\n.token-number-fields[_ngcontent-%COMP%] {\n  display: grid;\n  grid-template-columns: 1fr 1fr;\n  gap: 10px;\n}\n\n.token-multi-select-grid[_ngcontent-%COMP%] {\n  display: grid;\n  grid-template-columns: repeat(3, minmax(0, 1fr));\n  gap: 10px;\n  align-items: end;\n}\n\n.token-multi-select-grid[_ngcontent-%COMP%]   select[_ngcontent-%COMP%] {\n  height: 96px;\n  padding: 5px;\n}\n\n.token-multi-select-grid[_ngcontent-%COMP%]   input[_ngcontent-%COMP%] {\n  height: 32px;\n  margin-bottom: 6px;\n}\n\n@media (max-width: 520px) {\n  .token-multi-select-grid[_ngcontent-%COMP%] {\n    grid-template-columns: 1fr;\n  }\n  .token-multi-select-grid[_ngcontent-%COMP%]   select[_ngcontent-%COMP%] {\n    height: 72px;\n  }\n}\n/*# sourceMappingURL=data:application/json;base64,eyJ2ZXJzaW9uIjozLCJzb3VyY2VzIjpbImNhcmQtcGxheS1kaWFsb2cuY29tcG9uZW50LnNjc3MiXSwibmFtZXMiOltdLCJtYXBwaW5ncyI6IkFBQUE7RUFDRSxlQUFBO0VBQ0EsYUFBQTtFQUNBLFFBQUE7RUFDQSxhQUFBO0VBQ0EsbUJBQUE7RUFDQSxhQUFBO0VBQ0EsK0JBQUE7QUFDRjs7QUFFQTtFQUNFLHNCQUFBO0VBQ0EsdUJBQUE7RUFDQSxnQkFBQTtFQUNBLGNBQUE7RUFDQSxhQUFBO0VBQ0EscUNBQUE7RUFDQSxrQkFBQTtFQUNBLGdDQUFBO0VBQ0Esd0JBQUE7RUFDQSx5Q0FBQTtBQUNGOztBQUVBOztFQUVFLGFBQUE7RUFDQSxtQkFBQTtFQUNBLDhCQUFBO0VBQ0EsU0FBQTtBQUNGOztBQUVBO0VBQXNCLG1CQUFBO0FBRXRCOztBQURBO0VBQXlCLFNBQUE7RUFBVywrQkFBQTtFQUFpQyxrQkFBQTtBQU9yRTs7QUFOQTtFQUF3QixlQUFBO0VBQWlCLDhCQUFBO0FBV3pDOztBQVZBO0VBQXFCLFNBQUE7RUFBVyx1QkFBQTtFQUF5Qix3QkFBQTtFQUEwQixlQUFBO0VBQWlCLGlCQUFBO0FBa0JwRzs7QUFoQkE7RUFBYyxhQUFBO0VBQWUsc0JBQUE7RUFBd0IsUUFBQTtFQUFVLCtCQUFBO0FBdUIvRDs7QUF0QkE7OztFQUdFLHNCQUFBO0VBQ0EsV0FBQTtFQUNBLFlBQUE7RUFDQSxxQ0FBQTtFQUNBLGtCQUFBO0VBQ0EsZ0NBQUE7RUFDQSx3QkFBQTtBQXlCRjs7QUF2QkE7RUFBb0IsWUFBQTtBQTJCcEI7O0FBMUJBO0VBQWdCLGFBQUE7RUFBZSxRQUFBO0VBQVUsZ0JBQUE7QUFnQ3pDOztBQS9CQTtFQUFzQixhQUFBO0VBQWUsbUJBQUE7RUFBcUIsUUFBQTtBQXFDMUQ7O0FBcENBO0VBQW9CLGFBQUE7RUFBZSw4QkFBQTtFQUFnQyxpQkFBQTtBQTBDbkU7O0FBekNBO0VBQXFCLGNBQUE7RUFBZ0IsY0FBQTtFQUFnQixnQkFBQTtBQStDckQ7O0FBOUNBO0VBQXVCLHlCQUFBO0VBQTJCLGdCQUFBO0FBbURsRDs7QUFqREE7OztFQUdFLFNBQUE7RUFDQSxrQkFBQTtFQUNBLFlBQUE7RUFDQSxlQUFBO0VBQ0EsZ0JBQUE7QUFvREY7O0FBbERBOztFQUNzQixpQkFBQTtBQXNEdEI7O0FBckRBO0VBQW1CLG1CQUFBO0FBeURuQjs7QUF4REE7RUFBc0IsbUJBQUE7QUE0RHRCOztBQTNEQTtFQUE0QixtQkFBQTtFQUFxQixhQUFBO0FBZ0VqRDs7QUE5REE7RUFDRSxXQUFBO0VBQ0EsYUFBQTtFQUNBLG1CQUFBO0VBQ0EsOEJBQUE7RUFDQSxnQkFBQTtFQUNBLGlCQUFBO0VBQ0EsbUJBQUE7QUFpRUY7O0FBL0RBO0VBQThCLG1CQUFBO0FBbUU5Qjs7QUFsRUE7RUFBaUIsYUFBQTtFQUFlLFNBQUE7RUFBVyxnQkFBQTtFQUFrQixhQUFBO0VBQWUscUNBQUE7RUFBdUMsa0JBQUE7RUFBb0Isc0NBQUE7QUE0RXZJOztBQTNFQTtFQUF3QixjQUFBO0VBQWdCLCtCQUFBO0VBQWlDLGdCQUFBO0FBaUZ6RTs7QUFoRkE7O0VBQzBCLGFBQUE7RUFBZSxlQUFBO0VBQWlCLFNBQUE7QUFzRjFEOztBQXJGQTs7RUFDZ0Msb0JBQUE7RUFBc0IsbUJBQUE7RUFBcUIsUUFBQTtFQUFVLHdCQUFBO0VBQTBCLGVBQUE7QUE2Ri9HOztBQTVGQTtFQUFlLGFBQUE7RUFBZSxZQUFBO0VBQWMsc0JBQUE7RUFBd0IsUUFBQTtFQUFVLCtCQUFBO0VBQWlDLGdCQUFBO0FBcUcvRzs7QUFwR0E7O0VBQ3dCLFdBQUE7QUF3R3hCOztBQXZHQTtFQUFxQixZQUFBO0VBQWMsZ0JBQUE7QUE0R25DOztBQTNHQTtFQUF1QixhQUFBO0VBQWUsOEJBQUE7RUFBZ0MsU0FBQTtBQWlIdEU7O0FBaEhBO0VBQTJCLGFBQUE7RUFBZSxnREFBQTtFQUFrRCxTQUFBO0VBQVcsZ0JBQUE7QUF1SHZHOztBQXRIQTtFQUFrQyxZQUFBO0VBQWMsWUFBQTtBQTJIaEQ7O0FBMUhBO0VBQWlDLFlBQUE7RUFBYyxrQkFBQTtBQStIL0M7O0FBN0hBO0VBQ0U7SUFBMkIsMEJBQUE7RUFpSTNCO0VBaElBO0lBQWtDLFlBQUE7RUFtSWxDO0FBQ0YiLCJmaWxlIjoiY2FyZC1wbGF5LWRpYWxvZy5jb21wb25lbnQuc2NzcyIsInNvdXJjZXNDb250ZW50IjpbIi5wbGF5LWRpYWxvZy1iYWNrZHJvcCB7XHJcbiAgcG9zaXRpb246IGZpeGVkO1xyXG4gIHotaW5kZXg6IDIyMDA7XHJcbiAgaW5zZXQ6IDA7XHJcbiAgZGlzcGxheTogZ3JpZDtcclxuICBwbGFjZS1pdGVtczogY2VudGVyO1xyXG4gIHBhZGRpbmc6IDE2cHg7XHJcbiAgYmFja2dyb3VuZDogcmdiYSgwLCAwLCAwLCAwLjY1KTtcclxufVxyXG5cclxuLnBsYXktZGlhbG9nIHtcclxuICBib3gtc2l6aW5nOiBib3JkZXItYm94O1xyXG4gIHdpZHRoOiBtaW4oNDkwcHgsIDEwMCUpO1xyXG4gIG1heC1oZWlnaHQ6IDkwdmg7XHJcbiAgb3ZlcmZsb3c6IGF1dG87XHJcbiAgcGFkZGluZzogMTZweDtcclxuICBib3JkZXI6IDFweCBzb2xpZCB2YXIoLS10aGVtZS1ib3JkZXIpO1xyXG4gIGJvcmRlci1yYWRpdXM6IDhweDtcclxuICBiYWNrZ3JvdW5kOiB2YXIoLS10aGVtZS1zdXJmYWNlKTtcclxuICBjb2xvcjogdmFyKC0tdGhlbWUtdGV4dCk7XHJcbiAgYm94LXNoYWRvdzogMCA4cHggMjRweCByZ2JhKDAsIDAsIDAsIDAuMyk7XHJcbn1cclxuXHJcbi5wbGF5LWRpYWxvZy1oZWFkZXIsXHJcbi5wbGF5LWRpYWxvZy1hY3Rpb25zIHtcclxuICBkaXNwbGF5OiBmbGV4O1xyXG4gIGFsaWduLWl0ZW1zOiBjZW50ZXI7XHJcbiAganVzdGlmeS1jb250ZW50OiBzcGFjZS1iZXR3ZWVuO1xyXG4gIGdhcDogMTJweDtcclxufVxyXG5cclxuLnBsYXktZGlhbG9nLWhlYWRlciB7IG1hcmdpbi1ib3R0b206IDE0cHg7IH1cclxuLnBsYXktZGlhbG9nLWhlYWRlciBoMiB7IG1hcmdpbjogMDsgY29sb3I6IHZhcigtLXRoZW1lLXRleHQtc3Ryb25nKTsgZm9udC1zaXplOiAxLjE1cmVtOyB9XHJcbi5wbGF5LWRpYWxvZy1oZWFkZXIgcCB7IG1hcmdpbjogNHB4IDAgMDsgY29sb3I6IHZhcigtLXRoZW1lLXRleHQtbXV0ZWQpOyB9XHJcbi5wbGF5LWRpYWxvZy1jbG9zZSB7IGJvcmRlcjogMDsgYmFja2dyb3VuZDogdHJhbnNwYXJlbnQ7IGNvbG9yOiB2YXIoLS10aGVtZS10ZXh0KTsgY3Vyc29yOiBwb2ludGVyOyBmb250LXNpemU6IDEuNXJlbTsgfVxyXG5cclxuLnBsYXktZmllbGQgeyBkaXNwbGF5OiBmbGV4OyBmbGV4LWRpcmVjdGlvbjogY29sdW1uOyBnYXA6IDVweDsgY29sb3I6IHZhcigtLXRoZW1lLXRleHQtc3Ryb25nKTsgfVxyXG4ucGxheS1maWVsZCBpbnB1dCxcclxuLnRva2VuLWZpZWxkIGlucHV0LFxyXG4udG9rZW4tZmllbGQgc2VsZWN0IHtcclxuICBib3gtc2l6aW5nOiBib3JkZXItYm94O1xyXG4gIHdpZHRoOiAxMDAlO1xyXG4gIG1pbi13aWR0aDogMDtcclxuICBib3JkZXI6IDFweCBzb2xpZCB2YXIoLS10aGVtZS1ib3JkZXIpO1xyXG4gIGJvcmRlci1yYWRpdXM6IDRweDtcclxuICBiYWNrZ3JvdW5kOiB2YXIoLS10aGVtZS1zdXJmYWNlKTtcclxuICBjb2xvcjogdmFyKC0tdGhlbWUtdGV4dCk7XHJcbn1cclxuLnBsYXktZmllbGQgaW5wdXQgeyBwYWRkaW5nOiA4cHg7IH1cclxuLnBsYXktb3B0aW9ucyB7IGRpc3BsYXk6IGdyaWQ7IGdhcDogOHB4OyBtYXJnaW4tdG9wOiAxMnB4OyB9XHJcbi5wbGF5LW9wdGlvbnMgbGFiZWwgeyBkaXNwbGF5OiBmbGV4OyBhbGlnbi1pdGVtczogY2VudGVyOyBnYXA6IDhweDsgfVxyXG4ucGxheS1kaWFsb2ctaGVscCB7IG1hcmdpbjogOHB4IDA7IGNvbG9yOiB2YXIoLS10aGVtZS10ZXh0LW11dGVkKTsgZm9udC1zaXplOiAwLjlyZW07IH1cclxuLnBsYXktZGlhbG9nLWVycm9yIHsgbWFyZ2luOiAxMHB4IDA7IGNvbG9yOiAjYjkxYzFjOyBmb250LXdlaWdodDogNjAwOyB9XHJcbi5wbGF5LWRpYWxvZy1hY3Rpb25zIHsganVzdGlmeS1jb250ZW50OiBmbGV4LWVuZDsgbWFyZ2luLXRvcDogMTZweDsgfVxyXG5cclxuLnBsYXktYWRkLWJ1dHRvbixcclxuLnBsYXktY2FuY2VsLWJ1dHRvbixcclxuLnRva2VuLXNlY3Rpb24tdG9nZ2xlIHtcclxuICBib3JkZXI6IDA7XHJcbiAgYm9yZGVyLXJhZGl1czogNXB4O1xyXG4gIGNvbG9yOiB3aGl0ZTtcclxuICBjdXJzb3I6IHBvaW50ZXI7XHJcbiAgZm9udC13ZWlnaHQ6IDcwMDtcclxufVxyXG4ucGxheS1hZGQtYnV0dG9uLFxyXG4ucGxheS1jYW5jZWwtYnV0dG9uIHsgcGFkZGluZzogN3B4IDEycHg7IH1cclxuLnBsYXktYWRkLWJ1dHRvbiB7IGJhY2tncm91bmQ6ICMzNDk4ZGI7IH1cclxuLnBsYXktY2FuY2VsLWJ1dHRvbiB7IGJhY2tncm91bmQ6ICM3ZjhjOGQ7IH1cclxuLnBsYXktYWRkLWJ1dHRvbjpkaXNhYmxlZCB7IGN1cnNvcjogbm90LWFsbG93ZWQ7IG9wYWNpdHk6IDAuNTU7IH1cclxuXHJcbi50b2tlbi1zZWN0aW9uLXRvZ2dsZSB7XHJcbiAgd2lkdGg6IDEwMCU7XHJcbiAgZGlzcGxheTogZmxleDtcclxuICBhbGlnbi1pdGVtczogY2VudGVyO1xyXG4gIGp1c3RpZnktY29udGVudDogc3BhY2UtYmV0d2VlbjtcclxuICBtYXJnaW4tdG9wOiAxNHB4O1xyXG4gIHBhZGRpbmc6IDlweCAxMnB4O1xyXG4gIGJhY2tncm91bmQ6ICMzNDk4ZGI7XHJcbn1cclxuLnRva2VuLXNlY3Rpb24tdG9nZ2xlOmhvdmVyIHsgYmFja2dyb3VuZDogIzI0N2ViODsgfVxyXG4udG9rZW4tb3B0aW9ucyB7IGRpc3BsYXk6IGdyaWQ7IGdhcDogMTBweDsgbWFyZ2luLXRvcDogMTBweDsgcGFkZGluZzogMTJweDsgYm9yZGVyOiAxcHggc29saWQgdmFyKC0tdGhlbWUtYm9yZGVyKTsgYm9yZGVyLXJhZGl1czogNnB4OyBiYWNrZ3JvdW5kOiB2YXIoLS10aGVtZS1zdXJmYWNlLW11dGVkKTsgfVxyXG4udG9rZW4tb3B0aW9ucyBsZWdlbmQgeyBwYWRkaW5nOiAwIDVweDsgY29sb3I6IHZhcigtLXRoZW1lLXRleHQtc3Ryb25nKTsgZm9udC13ZWlnaHQ6IDcwMDsgfVxyXG4udG9rZW4tbW9kZS1vcHRpb25zLFxyXG4udG9rZW4tY2hlY2tib3gtb3B0aW9ucyB7IGRpc3BsYXk6IGZsZXg7IGZsZXgtd3JhcDogd3JhcDsgZ2FwOiAxNHB4OyB9XHJcbi50b2tlbi1tb2RlLW9wdGlvbnMgbGFiZWwsXHJcbi50b2tlbi1jaGVja2JveC1vcHRpb25zIGxhYmVsIHsgZGlzcGxheTogaW5saW5lLWZsZXg7IGFsaWduLWl0ZW1zOiBjZW50ZXI7IGdhcDogNnB4OyBjb2xvcjogdmFyKC0tdGhlbWUtdGV4dCk7IGN1cnNvcjogcG9pbnRlcjsgfVxyXG4udG9rZW4tZmllbGQgeyBkaXNwbGF5OiBmbGV4OyBtaW4td2lkdGg6IDA7IGZsZXgtZGlyZWN0aW9uOiBjb2x1bW47IGdhcDogNXB4OyBjb2xvcjogdmFyKC0tdGhlbWUtdGV4dC1zdHJvbmcpOyBmb250LXdlaWdodDogNjAwOyB9XHJcbi50b2tlbi1uYW1lLWZpZWxkLFxyXG4udG9rZW4tcXVhbnRpdHktZmllbGQgeyB3aWR0aDogMTAwJTsgfVxyXG4udG9rZW4tZmllbGQgaW5wdXQgeyBoZWlnaHQ6IDM2cHg7IHBhZGRpbmc6IDdweCA4cHg7IH1cclxuLnRva2VuLW51bWJlci1maWVsZHMgeyBkaXNwbGF5OiBncmlkOyBncmlkLXRlbXBsYXRlLWNvbHVtbnM6IDFmciAxZnI7IGdhcDogMTBweDsgfVxyXG4udG9rZW4tbXVsdGktc2VsZWN0LWdyaWQgeyBkaXNwbGF5OiBncmlkOyBncmlkLXRlbXBsYXRlLWNvbHVtbnM6IHJlcGVhdCgzLCBtaW5tYXgoMCwgMWZyKSk7IGdhcDogMTBweDsgYWxpZ24taXRlbXM6IGVuZDsgfVxyXG4udG9rZW4tbXVsdGktc2VsZWN0LWdyaWQgc2VsZWN0IHsgaGVpZ2h0OiA5NnB4OyBwYWRkaW5nOiA1cHg7IH1cclxuLnRva2VuLW11bHRpLXNlbGVjdC1ncmlkIGlucHV0IHsgaGVpZ2h0OiAzMnB4OyBtYXJnaW4tYm90dG9tOiA2cHg7IH1cclxuXHJcbkBtZWRpYSAobWF4LXdpZHRoOiA1MjBweCkge1xyXG4gIC50b2tlbi1tdWx0aS1zZWxlY3QtZ3JpZCB7IGdyaWQtdGVtcGxhdGUtY29sdW1uczogMWZyOyB9XHJcbiAgLnRva2VuLW11bHRpLXNlbGVjdC1ncmlkIHNlbGVjdCB7IGhlaWdodDogNzJweDsgfVxyXG59XHJcbiJdfQ== */\n/*# sourceMappingURL=data:application/json;charset=utf-8;base64,eyJ2ZXJzaW9uIjozLCJzb3VyY2VzIjpbIndlYnBhY2s6Ly8uL3NyYy9hcHAvc2hhcmVkL2NhcmQtcGxheS1kaWFsb2cvY2FyZC1wbGF5LWRpYWxvZy5jb21wb25lbnQuc2NzcyJdLCJuYW1lcyI6W10sIm1hcHBpbmdzIjoiQUFBQTtFQUNFLGVBQUE7RUFDQSxhQUFBO0VBQ0EsUUFBQTtFQUNBLGFBQUE7RUFDQSxtQkFBQTtFQUNBLGFBQUE7RUFDQSwrQkFBQTtBQUNGOztBQUVBO0VBQ0Usc0JBQUE7RUFDQSx1QkFBQTtFQUNBLGdCQUFBO0VBQ0EsY0FBQTtFQUNBLGFBQUE7RUFDQSxxQ0FBQTtFQUNBLGtCQUFBO0VBQ0EsZ0NBQUE7RUFDQSx3QkFBQTtFQUNBLHlDQUFBO0FBQ0Y7O0FBRUE7O0VBRUUsYUFBQTtFQUNBLG1CQUFBO0VBQ0EsOEJBQUE7RUFDQSxTQUFBO0FBQ0Y7O0FBRUE7RUFBc0IsbUJBQUE7QUFFdEI7O0FBREE7RUFBeUIsU0FBQTtFQUFXLCtCQUFBO0VBQWlDLGtCQUFBO0FBT3JFOztBQU5BO0VBQXdCLGVBQUE7RUFBaUIsOEJBQUE7QUFXekM7O0FBVkE7RUFBcUIsU0FBQTtFQUFXLHVCQUFBO0VBQXlCLHdCQUFBO0VBQTBCLGVBQUE7RUFBaUIsaUJBQUE7QUFrQnBHOztBQWhCQTtFQUFjLGFBQUE7RUFBZSxzQkFBQTtFQUF3QixRQUFBO0VBQVUsK0JBQUE7QUF1Qi9EOztBQXRCQTs7O0VBR0Usc0JBQUE7RUFDQSxXQUFBO0VBQ0EsWUFBQTtFQUNBLHFDQUFBO0VBQ0Esa0JBQUE7RUFDQSxnQ0FBQTtFQUNBLHdCQUFBO0FBeUJGOztBQXZCQTtFQUFvQixZQUFBO0FBMkJwQjs7QUExQkE7RUFBZ0IsYUFBQTtFQUFlLFFBQUE7RUFBVSxnQkFBQTtBQWdDekM7O0FBL0JBO0VBQXNCLGFBQUE7RUFBZSxtQkFBQTtFQUFxQixRQUFBO0FBcUMxRDs7QUFwQ0E7RUFBb0IsYUFBQTtFQUFlLDhCQUFBO0VBQWdDLGlCQUFBO0FBMENuRTs7QUF6Q0E7RUFBcUIsY0FBQTtFQUFnQixjQUFBO0VBQWdCLGdCQUFBO0FBK0NyRDs7QUE5Q0E7RUFBdUIseUJBQUE7RUFBMkIsZ0JBQUE7QUFtRGxEOztBQWpEQTs7O0VBR0UsU0FBQTtFQUNBLGtCQUFBO0VBQ0EsWUFBQTtFQUNBLGVBQUE7RUFDQSxnQkFBQTtBQW9ERjs7QUFsREE7O0VBQ3NCLGlCQUFBO0FBc0R0Qjs7QUFyREE7RUFBbUIsbUJBQUE7QUF5RG5COztBQXhEQTtFQUFzQixtQkFBQTtBQTREdEI7O0FBM0RBO0VBQTRCLG1CQUFBO0VBQXFCLGFBQUE7QUFnRWpEOztBQTlEQTtFQUNFLFdBQUE7RUFDQSxhQUFBO0VBQ0EsbUJBQUE7RUFDQSw4QkFBQTtFQUNBLGdCQUFBO0VBQ0EsaUJBQUE7RUFDQSxtQkFBQTtBQWlFRjs7QUEvREE7RUFBOEIsbUJBQUE7QUFtRTlCOztBQWxFQTtFQUFpQixhQUFBO0VBQWUsU0FBQTtFQUFXLGdCQUFBO0VBQWtCLGFBQUE7RUFBZSxxQ0FBQTtFQUF1QyxrQkFBQTtFQUFvQixzQ0FBQTtBQTRFdkk7O0FBM0VBO0VBQXdCLGNBQUE7RUFBZ0IsK0JBQUE7RUFBaUMsZ0JBQUE7QUFpRnpFOztBQWhGQTs7RUFDMEIsYUFBQTtFQUFlLGVBQUE7RUFBaUIsU0FBQTtBQXNGMUQ7O0FBckZBOztFQUNnQyxvQkFBQTtFQUFzQixtQkFBQTtFQUFxQixRQUFBO0VBQVUsd0JBQUE7RUFBMEIsZUFBQTtBQTZGL0c7O0FBNUZBO0VBQWUsYUFBQTtFQUFlLFlBQUE7RUFBYyxzQkFBQTtFQUF3QixRQUFBO0VBQVUsK0JBQUE7RUFBaUMsZ0JBQUE7QUFxRy9HOztBQXBHQTs7RUFDd0IsV0FBQTtBQXdHeEI7O0FBdkdBO0VBQXFCLFlBQUE7RUFBYyxnQkFBQTtBQTRHbkM7O0FBM0dBO0VBQXVCLGFBQUE7RUFBZSw4QkFBQTtFQUFnQyxTQUFBO0FBaUh0RTs7QUFoSEE7RUFBMkIsYUFBQTtFQUFlLGdEQUFBO0VBQWtELFNBQUE7RUFBVyxnQkFBQTtBQXVIdkc7O0FBdEhBO0VBQWtDLFlBQUE7RUFBYyxZQUFBO0FBMkhoRDs7QUExSEE7RUFBaUMsWUFBQTtFQUFjLGtCQUFBO0FBK0gvQzs7QUE3SEE7RUFDRTtJQUEyQiwwQkFBQTtFQWlJM0I7RUFoSUE7SUFBa0MsWUFBQTtFQW1JbEM7QUFDRjtBQUNBLDRnUEFBNGdQIiwic291cmNlc0NvbnRlbnQiOlsiLnBsYXktZGlhbG9nLWJhY2tkcm9wIHtcclxuICBwb3NpdGlvbjogZml4ZWQ7XHJcbiAgei1pbmRleDogMjIwMDtcclxuICBpbnNldDogMDtcclxuICBkaXNwbGF5OiBncmlkO1xyXG4gIHBsYWNlLWl0ZW1zOiBjZW50ZXI7XHJcbiAgcGFkZGluZzogMTZweDtcclxuICBiYWNrZ3JvdW5kOiByZ2JhKDAsIDAsIDAsIDAuNjUpO1xyXG59XHJcblxyXG4ucGxheS1kaWFsb2cge1xyXG4gIGJveC1zaXppbmc6IGJvcmRlci1ib3g7XHJcbiAgd2lkdGg6IG1pbig0OTBweCwgMTAwJSk7XHJcbiAgbWF4LWhlaWdodDogOTB2aDtcclxuICBvdmVyZmxvdzogYXV0bztcclxuICBwYWRkaW5nOiAxNnB4O1xyXG4gIGJvcmRlcjogMXB4IHNvbGlkIHZhcigtLXRoZW1lLWJvcmRlcik7XHJcbiAgYm9yZGVyLXJhZGl1czogOHB4O1xyXG4gIGJhY2tncm91bmQ6IHZhcigtLXRoZW1lLXN1cmZhY2UpO1xyXG4gIGNvbG9yOiB2YXIoLS10aGVtZS10ZXh0KTtcclxuICBib3gtc2hhZG93OiAwIDhweCAyNHB4IHJnYmEoMCwgMCwgMCwgMC4zKTtcclxufVxyXG5cclxuLnBsYXktZGlhbG9nLWhlYWRlcixcclxuLnBsYXktZGlhbG9nLWFjdGlvbnMge1xyXG4gIGRpc3BsYXk6IGZsZXg7XHJcbiAgYWxpZ24taXRlbXM6IGNlbnRlcjtcclxuICBqdXN0aWZ5LWNvbnRlbnQ6IHNwYWNlLWJldHdlZW47XHJcbiAgZ2FwOiAxMnB4O1xyXG59XHJcblxyXG4ucGxheS1kaWFsb2ctaGVhZGVyIHsgbWFyZ2luLWJvdHRvbTogMTRweDsgfVxyXG4ucGxheS1kaWFsb2ctaGVhZGVyIGgyIHsgbWFyZ2luOiAwOyBjb2xvcjogdmFyKC0tdGhlbWUtdGV4dC1zdHJvbmcpOyBmb250LXNpemU6IDEuMTVyZW07IH1cclxuLnBsYXktZGlhbG9nLWhlYWRlciBwIHsgbWFyZ2luOiA0cHggMCAwOyBjb2xvcjogdmFyKC0tdGhlbWUtdGV4dC1tdXRlZCk7IH1cclxuLnBsYXktZGlhbG9nLWNsb3NlIHsgYm9yZGVyOiAwOyBiYWNrZ3JvdW5kOiB0cmFuc3BhcmVudDsgY29sb3I6IHZhcigtLXRoZW1lLXRleHQpOyBjdXJzb3I6IHBvaW50ZXI7IGZvbnQtc2l6ZTogMS41cmVtOyB9XHJcblxyXG4ucGxheS1maWVsZCB7IGRpc3BsYXk6IGZsZXg7IGZsZXgtZGlyZWN0aW9uOiBjb2x1bW47IGdhcDogNXB4OyBjb2xvcjogdmFyKC0tdGhlbWUtdGV4dC1zdHJvbmcpOyB9XHJcbi5wbGF5LWZpZWxkIGlucHV0LFxyXG4udG9rZW4tZmllbGQgaW5wdXQsXHJcbi50b2tlbi1maWVsZCBzZWxlY3Qge1xyXG4gIGJveC1zaXppbmc6IGJvcmRlci1ib3g7XHJcbiAgd2lkdGg6IDEwMCU7XHJcbiAgbWluLXdpZHRoOiAwO1xyXG4gIGJvcmRlcjogMXB4IHNvbGlkIHZhcigtLXRoZW1lLWJvcmRlcik7XHJcbiAgYm9yZGVyLXJhZGl1czogNHB4O1xyXG4gIGJhY2tncm91bmQ6IHZhcigtLXRoZW1lLXN1cmZhY2UpO1xyXG4gIGNvbG9yOiB2YXIoLS10aGVtZS10ZXh0KTtcclxufVxyXG4ucGxheS1maWVsZCBpbnB1dCB7IHBhZGRpbmc6IDhweDsgfVxyXG4ucGxheS1vcHRpb25zIHsgZGlzcGxheTogZ3JpZDsgZ2FwOiA4cHg7IG1hcmdpbi10b3A6IDEycHg7IH1cclxuLnBsYXktb3B0aW9ucyBsYWJlbCB7IGRpc3BsYXk6IGZsZXg7IGFsaWduLWl0ZW1zOiBjZW50ZXI7IGdhcDogOHB4OyB9XHJcbi5wbGF5LWRpYWxvZy1oZWxwIHsgbWFyZ2luOiA4cHggMDsgY29sb3I6IHZhcigtLXRoZW1lLXRleHQtbXV0ZWQpOyBmb250LXNpemU6IDAuOXJlbTsgfVxyXG4ucGxheS1kaWFsb2ctZXJyb3IgeyBtYXJnaW46IDEwcHggMDsgY29sb3I6ICNiOTFjMWM7IGZvbnQtd2VpZ2h0OiA2MDA7IH1cclxuLnBsYXktZGlhbG9nLWFjdGlvbnMgeyBqdXN0aWZ5LWNvbnRlbnQ6IGZsZXgtZW5kOyBtYXJnaW4tdG9wOiAxNnB4OyB9XHJcblxyXG4ucGxheS1hZGQtYnV0dG9uLFxyXG4ucGxheS1jYW5jZWwtYnV0dG9uLFxyXG4udG9rZW4tc2VjdGlvbi10b2dnbGUge1xyXG4gIGJvcmRlcjogMDtcclxuICBib3JkZXItcmFkaXVzOiA1cHg7XHJcbiAgY29sb3I6IHdoaXRlO1xyXG4gIGN1cnNvcjogcG9pbnRlcjtcclxuICBmb250LXdlaWdodDogNzAwO1xyXG59XHJcbi5wbGF5LWFkZC1idXR0b24sXHJcbi5wbGF5LWNhbmNlbC1idXR0b24geyBwYWRkaW5nOiA3cHggMTJweDsgfVxyXG4ucGxheS1hZGQtYnV0dG9uIHsgYmFja2dyb3VuZDogIzM0OThkYjsgfVxyXG4ucGxheS1jYW5jZWwtYnV0dG9uIHsgYmFja2dyb3VuZDogIzdmOGM4ZDsgfVxyXG4ucGxheS1hZGQtYnV0dG9uOmRpc2FibGVkIHsgY3Vyc29yOiBub3QtYWxsb3dlZDsgb3BhY2l0eTogMC41NTsgfVxyXG5cclxuLnRva2VuLXNlY3Rpb24tdG9nZ2xlIHtcclxuICB3aWR0aDogMTAwJTtcclxuICBkaXNwbGF5OiBmbGV4O1xyXG4gIGFsaWduLWl0ZW1zOiBjZW50ZXI7XHJcbiAganVzdGlmeS1jb250ZW50OiBzcGFjZS1iZXR3ZWVuO1xyXG4gIG1hcmdpbi10b3A6IDE0cHg7XHJcbiAgcGFkZGluZzogOXB4IDEycHg7XHJcbiAgYmFja2dyb3VuZDogIzM0OThkYjtcclxufVxyXG4udG9rZW4tc2VjdGlvbi10b2dnbGU6aG92ZXIgeyBiYWNrZ3JvdW5kOiAjMjQ3ZWI4OyB9XHJcbi50b2tlbi1vcHRpb25zIHsgZGlzcGxheTogZ3JpZDsgZ2FwOiAxMHB4OyBtYXJnaW4tdG9wOiAxMHB4OyBwYWRkaW5nOiAxMnB4OyBib3JkZXI6IDFweCBzb2xpZCB2YXIoLS10aGVtZS1ib3JkZXIpOyBib3JkZXItcmFkaXVzOiA2cHg7IGJhY2tncm91bmQ6IHZhcigtLXRoZW1lLXN1cmZhY2UtbXV0ZWQpOyB9XHJcbi50b2tlbi1vcHRpb25zIGxlZ2VuZCB7IHBhZGRpbmc6IDAgNXB4OyBjb2xvcjogdmFyKC0tdGhlbWUtdGV4dC1zdHJvbmcpOyBmb250LXdlaWdodDogNzAwOyB9XHJcbi50b2tlbi1tb2RlLW9wdGlvbnMsXHJcbi50b2tlbi1jaGVja2JveC1vcHRpb25zIHsgZGlzcGxheTogZmxleDsgZmxleC13cmFwOiB3cmFwOyBnYXA6IDE0cHg7IH1cclxuLnRva2VuLW1vZGUtb3B0aW9ucyBsYWJlbCxcclxuLnRva2VuLWNoZWNrYm94LW9wdGlvbnMgbGFiZWwgeyBkaXNwbGF5OiBpbmxpbmUtZmxleDsgYWxpZ24taXRlbXM6IGNlbnRlcjsgZ2FwOiA2cHg7IGNvbG9yOiB2YXIoLS10aGVtZS10ZXh0KTsgY3Vyc29yOiBwb2ludGVyOyB9XHJcbi50b2tlbi1maWVsZCB7IGRpc3BsYXk6IGZsZXg7IG1pbi13aWR0aDogMDsgZmxleC1kaXJlY3Rpb246IGNvbHVtbjsgZ2FwOiA1cHg7IGNvbG9yOiB2YXIoLS10aGVtZS10ZXh0LXN0cm9uZyk7IGZvbnQtd2VpZ2h0OiA2MDA7IH1cclxuLnRva2VuLW5hbWUtZmllbGQsXHJcbi50b2tlbi1xdWFudGl0eS1maWVsZCB7IHdpZHRoOiAxMDAlOyB9XHJcbi50b2tlbi1maWVsZCBpbnB1dCB7IGhlaWdodDogMzZweDsgcGFkZGluZzogN3B4IDhweDsgfVxyXG4udG9rZW4tbnVtYmVyLWZpZWxkcyB7IGRpc3BsYXk6IGdyaWQ7IGdyaWQtdGVtcGxhdGUtY29sdW1uczogMWZyIDFmcjsgZ2FwOiAxMHB4OyB9XHJcbi50b2tlbi1tdWx0aS1zZWxlY3QtZ3JpZCB7IGRpc3BsYXk6IGdyaWQ7IGdyaWQtdGVtcGxhdGUtY29sdW1uczogcmVwZWF0KDMsIG1pbm1heCgwLCAxZnIpKTsgZ2FwOiAxMHB4OyBhbGlnbi1pdGVtczogZW5kOyB9XHJcbi50b2tlbi1tdWx0aS1zZWxlY3QtZ3JpZCBzZWxlY3QgeyBoZWlnaHQ6IDk2cHg7IHBhZGRpbmc6IDVweDsgfVxyXG4udG9rZW4tbXVsdGktc2VsZWN0LWdyaWQgaW5wdXQgeyBoZWlnaHQ6IDMycHg7IG1hcmdpbi1ib3R0b206IDZweDsgfVxyXG5cclxuQG1lZGlhIChtYXgtd2lkdGg6IDUyMHB4KSB7XHJcbiAgLnRva2VuLW11bHRpLXNlbGVjdC1ncmlkIHsgZ3JpZC10ZW1wbGF0ZS1jb2x1bW5zOiAxZnI7IH1cclxuICAudG9rZW4tbXVsdGktc2VsZWN0LWdyaWQgc2VsZWN0IHsgaGVpZ2h0OiA3MnB4OyB9XHJcbn1cclxuIl0sInNvdXJjZVJvb3QiOiIifQ== */"]
  });
}

/***/ },

/***/ 4761
/*!********************************************************************!*\
  !*** ./src/app/shared/card-play-dialog/card-play-dialog.module.ts ***!
  \********************************************************************/
(__unused_webpack_module, __webpack_exports__, __webpack_require__) {

__webpack_require__.r(__webpack_exports__);
/* harmony export */ __webpack_require__.d(__webpack_exports__, {
/* harmony export */   CardPlayDialogModule: () => (/* binding */ CardPlayDialogModule)
/* harmony export */ });
/* harmony import */ var _angular_common__WEBPACK_IMPORTED_MODULE_0__ = __webpack_require__(/*! @angular/common */ 9748);
/* harmony import */ var _angular_forms__WEBPACK_IMPORTED_MODULE_1__ = __webpack_require__(/*! @angular/forms */ 4456);
/* harmony import */ var _card_play_dialog_component__WEBPACK_IMPORTED_MODULE_2__ = __webpack_require__(/*! ./card-play-dialog.component */ 1958);
/* harmony import */ var _angular_core__WEBPACK_IMPORTED_MODULE_3__ = __webpack_require__(/*! @angular/core */ 6124);
/* harmony import */ var _angular_core__WEBPACK_IMPORTED_MODULE_4__ = __webpack_require__(/*! @angular/core */ 4363);




class CardPlayDialogModule {
  static ɵfac = function CardPlayDialogModule_Factory(__ngFactoryType__) {
    return new (__ngFactoryType__ || CardPlayDialogModule)();
  };
  static ɵmod = /*@__PURE__*/_angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵdefineNgModule"]({
    type: CardPlayDialogModule
  });
  static ɵinj = /*@__PURE__*/_angular_core__WEBPACK_IMPORTED_MODULE_4__["ɵɵdefineInjector"]({
    imports: [_angular_common__WEBPACK_IMPORTED_MODULE_0__.CommonModule, _angular_forms__WEBPACK_IMPORTED_MODULE_1__.FormsModule]
  });
}
(function () {
  (typeof ngJitMode === "undefined" || ngJitMode) && _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵsetNgModuleScope"](CardPlayDialogModule, {
    declarations: [_card_play_dialog_component__WEBPACK_IMPORTED_MODULE_2__.CardPlayDialogComponent],
    imports: [_angular_common__WEBPACK_IMPORTED_MODULE_0__.CommonModule, _angular_forms__WEBPACK_IMPORTED_MODULE_1__.FormsModule],
    exports: [_card_play_dialog_component__WEBPACK_IMPORTED_MODULE_2__.CardPlayDialogComponent]
  });
})();

/***/ },

/***/ 2012
/*!*****************************************************************!*\
  !*** ./src/app/shared/header-footer/header-footer.component.ts ***!
  \*****************************************************************/
(__unused_webpack_module, __webpack_exports__, __webpack_require__) {

__webpack_require__.r(__webpack_exports__);
/* harmony export */ __webpack_require__.d(__webpack_exports__, {
/* harmony export */   APP_VERSION: () => (/* binding */ APP_VERSION),
/* harmony export */   HeaderFooterComponent: () => (/* binding */ HeaderFooterComponent)
/* harmony export */ });
/* harmony import */ var rxjs__WEBPACK_IMPORTED_MODULE_0__ = __webpack_require__(/*! rxjs */ 9452);
/* harmony import */ var rxjs__WEBPACK_IMPORTED_MODULE_1__ = __webpack_require__(/*! rxjs */ 1318);
/* harmony import */ var rxjs__WEBPACK_IMPORTED_MODULE_2__ = __webpack_require__(/*! rxjs */ 271);
/* harmony import */ var _angular_core__WEBPACK_IMPORTED_MODULE_3__ = __webpack_require__(/*! @angular/core */ 6124);
/* harmony import */ var _angular_common_http__WEBPACK_IMPORTED_MODULE_4__ = __webpack_require__(/*! @angular/common/http */ 698);
/* harmony import */ var _angular_common__WEBPACK_IMPORTED_MODULE_5__ = __webpack_require__(/*! @angular/common */ 9748);




const APP_VERSION = 'version 0.8.2';
class HeaderFooterComponent {
  version$;
  constructor(http) {
    this.version$ = http.get('http://localhost:8080/api/version').pipe((0,rxjs__WEBPACK_IMPORTED_MODULE_2__.map)(response => `version ${response.version}`), (0,rxjs__WEBPACK_IMPORTED_MODULE_1__.catchError)(() => (0,rxjs__WEBPACK_IMPORTED_MODULE_0__.of)(APP_VERSION)));
  }
  static ɵfac = function HeaderFooterComponent_Factory(__ngFactoryType__) {
    return new (__ngFactoryType__ || HeaderFooterComponent)(_angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵdirectiveInject"](_angular_common_http__WEBPACK_IMPORTED_MODULE_4__.HttpClient));
  };
  static ɵcmp = /*@__PURE__*/_angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵdefineComponent"]({
    type: HeaderFooterComponent,
    selectors: [["app-header-footer"]],
    standalone: false,
    decls: 4,
    vars: 3,
    consts: [[1, "app-footer"]],
    template: function HeaderFooterComponent_Template(rf, ctx) {
      if (rf & 1) {
        _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementStart"](0, "footer", 0)(1, "p");
        _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtext"](2);
        _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵpipe"](3, "async");
        _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵelementEnd"]()();
      }
      if (rf & 2) {
        _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵadvance"](2);
        _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵtextInterpolate1"]("Commander Simulator ", _angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵpipeBind1"](3, 1, ctx.version$));
      }
    },
    dependencies: [_angular_common__WEBPACK_IMPORTED_MODULE_5__.AsyncPipe],
    styles: ["\n.app-header[_ngcontent-%COMP%] {\n  background-color: #2c3e50;\n  color: white;\n  padding: 1rem;\n  display: flex;\n  justify-content: space-between;\n  align-items: center;\n}\n\n.app-header[_ngcontent-%COMP%]   h1[_ngcontent-%COMP%] {\n  margin: 0;\n}\n\n.app-header[_ngcontent-%COMP%]   nav[_ngcontent-%COMP%]   a[_ngcontent-%COMP%] {\n  color: white;\n  text-decoration: none;\n  margin-left: 1rem;\n  padding: 0.5rem 1rem;\n  border-radius: 4px;\n  transition: background-color 0.3s;\n}\n\n.app-header[_ngcontent-%COMP%]   nav[_ngcontent-%COMP%]   a[_ngcontent-%COMP%]:hover {\n  background-color: #34495e;\n}\n\n.app-footer[_ngcontent-%COMP%] {\n  background-color: #2c3e50;\n  color: white;\n  text-align: center;\n  position: fixed;\n  bottom: 0;\n  width: 100%;\n  height: 40px;\n  box-sizing: border-box;\n  display: flex;\n  align-items: center;\n  justify-content: center;\n}\n\n.app-footer[_ngcontent-%COMP%]   p[_ngcontent-%COMP%] {\n  margin: 0;\n}\n/*# sourceMappingURL=data:application/json;base64,eyJ2ZXJzaW9uIjozLCJzb3VyY2VzIjpbImhlYWRlci1mb290ZXIuY29tcG9uZW50LnNjc3MiXSwibmFtZXMiOltdLCJtYXBwaW5ncyI6IkFBQUEsNkJBQUE7QUFFQTtFQUNFLHlCQUFBO0VBQ0EsWUFBQTtFQUNBLGFBQUE7RUFDQSxhQUFBO0VBQ0EsOEJBQUE7RUFDQSxtQkFBQTtBQUFGOztBQUdBO0VBQ0UsU0FBQTtBQUFGOztBQUdBO0VBQ0UsWUFBQTtFQUNBLHFCQUFBO0VBQ0EsaUJBQUE7RUFDQSxvQkFBQTtFQUNBLGtCQUFBO0VBQ0EsaUNBQUE7QUFBRjs7QUFHQTtFQUNFLHlCQUFBO0FBQUY7O0FBR0E7RUFDRSx5QkFBQTtFQUNBLFlBQUE7RUFDQSxrQkFBQTtFQUNBLGVBQUE7RUFDQSxTQUFBO0VBQ0EsV0FBQTtFQUNBLFlBQUE7RUFDQSxzQkFBQTtFQUNBLGFBQUE7RUFDQSxtQkFBQTtFQUNBLHVCQUFBO0FBQUY7O0FBR0E7RUFDRSxTQUFBO0FBQUYiLCJmaWxlIjoiaGVhZGVyLWZvb3Rlci5jb21wb25lbnQuc2NzcyIsInNvdXJjZXNDb250ZW50IjpbIi8qIEhlYWRlciBhbmQgRm9vdGVyIFN0eWxlcyAqL1xyXG5cclxuLmFwcC1oZWFkZXIge1xyXG4gIGJhY2tncm91bmQtY29sb3I6ICMyYzNlNTA7XHJcbiAgY29sb3I6IHdoaXRlO1xyXG4gIHBhZGRpbmc6IDFyZW07XHJcbiAgZGlzcGxheTogZmxleDtcclxuICBqdXN0aWZ5LWNvbnRlbnQ6IHNwYWNlLWJldHdlZW47XHJcbiAgYWxpZ24taXRlbXM6IGNlbnRlcjtcclxufVxyXG5cclxuLmFwcC1oZWFkZXIgaDEge1xyXG4gIG1hcmdpbjogMDtcclxufVxyXG5cclxuLmFwcC1oZWFkZXIgbmF2IGEge1xyXG4gIGNvbG9yOiB3aGl0ZTtcclxuICB0ZXh0LWRlY29yYXRpb246IG5vbmU7XHJcbiAgbWFyZ2luLWxlZnQ6IDFyZW07XHJcbiAgcGFkZGluZzogMC41cmVtIDFyZW07XHJcbiAgYm9yZGVyLXJhZGl1czogNHB4O1xyXG4gIHRyYW5zaXRpb246IGJhY2tncm91bmQtY29sb3IgMC4zcztcclxufVxyXG5cclxuLmFwcC1oZWFkZXIgbmF2IGE6aG92ZXIge1xyXG4gIGJhY2tncm91bmQtY29sb3I6ICMzNDQ5NWU7XHJcbn1cclxuXHJcbi5hcHAtZm9vdGVyIHtcclxuICBiYWNrZ3JvdW5kLWNvbG9yOiAjMmMzZTUwO1xyXG4gIGNvbG9yOiB3aGl0ZTtcclxuICB0ZXh0LWFsaWduOiBjZW50ZXI7XHJcbiAgcG9zaXRpb246IGZpeGVkO1xyXG4gIGJvdHRvbTogMDtcclxuICB3aWR0aDogMTAwJTtcclxuICBoZWlnaHQ6IDQwcHg7XHJcbiAgYm94LXNpemluZzogYm9yZGVyLWJveDtcclxuICBkaXNwbGF5OiBmbGV4O1xyXG4gIGFsaWduLWl0ZW1zOiBjZW50ZXI7XHJcbiAganVzdGlmeS1jb250ZW50OiBjZW50ZXI7XHJcbn1cclxuXHJcbi5hcHAtZm9vdGVyIHAge1xyXG4gIG1hcmdpbjogMDtcclxufSJdfQ== */\n/*# sourceMappingURL=data:application/json;charset=utf-8;base64,eyJ2ZXJzaW9uIjozLCJzb3VyY2VzIjpbIndlYnBhY2s6Ly8uL3NyYy9hcHAvc2hhcmVkL2hlYWRlci1mb290ZXIvaGVhZGVyLWZvb3Rlci5jb21wb25lbnQuc2NzcyJdLCJuYW1lcyI6W10sIm1hcHBpbmdzIjoiQUFBQSw2QkFBQTtBQUVBO0VBQ0UseUJBQUE7RUFDQSxZQUFBO0VBQ0EsYUFBQTtFQUNBLGFBQUE7RUFDQSw4QkFBQTtFQUNBLG1CQUFBO0FBQUY7O0FBR0E7RUFDRSxTQUFBO0FBQUY7O0FBR0E7RUFDRSxZQUFBO0VBQ0EscUJBQUE7RUFDQSxpQkFBQTtFQUNBLG9CQUFBO0VBQ0Esa0JBQUE7RUFDQSxpQ0FBQTtBQUFGOztBQUdBO0VBQ0UseUJBQUE7QUFBRjs7QUFHQTtFQUNFLHlCQUFBO0VBQ0EsWUFBQTtFQUNBLGtCQUFBO0VBQ0EsZUFBQTtFQUNBLFNBQUE7RUFDQSxXQUFBO0VBQ0EsWUFBQTtFQUNBLHNCQUFBO0VBQ0EsYUFBQTtFQUNBLG1CQUFBO0VBQ0EsdUJBQUE7QUFBRjs7QUFHQTtFQUNFLFNBQUE7QUFBRjtBQUNBLDR5REFBNHlEIiwic291cmNlc0NvbnRlbnQiOlsiLyogSGVhZGVyIGFuZCBGb290ZXIgU3R5bGVzICovXHJcblxyXG4uYXBwLWhlYWRlciB7XHJcbiAgYmFja2dyb3VuZC1jb2xvcjogIzJjM2U1MDtcclxuICBjb2xvcjogd2hpdGU7XHJcbiAgcGFkZGluZzogMXJlbTtcclxuICBkaXNwbGF5OiBmbGV4O1xyXG4gIGp1c3RpZnktY29udGVudDogc3BhY2UtYmV0d2VlbjtcclxuICBhbGlnbi1pdGVtczogY2VudGVyO1xyXG59XHJcblxyXG4uYXBwLWhlYWRlciBoMSB7XHJcbiAgbWFyZ2luOiAwO1xyXG59XHJcblxyXG4uYXBwLWhlYWRlciBuYXYgYSB7XHJcbiAgY29sb3I6IHdoaXRlO1xyXG4gIHRleHQtZGVjb3JhdGlvbjogbm9uZTtcclxuICBtYXJnaW4tbGVmdDogMXJlbTtcclxuICBwYWRkaW5nOiAwLjVyZW0gMXJlbTtcclxuICBib3JkZXItcmFkaXVzOiA0cHg7XHJcbiAgdHJhbnNpdGlvbjogYmFja2dyb3VuZC1jb2xvciAwLjNzO1xyXG59XHJcblxyXG4uYXBwLWhlYWRlciBuYXYgYTpob3ZlciB7XHJcbiAgYmFja2dyb3VuZC1jb2xvcjogIzM0NDk1ZTtcclxufVxyXG5cclxuLmFwcC1mb290ZXIge1xyXG4gIGJhY2tncm91bmQtY29sb3I6ICMyYzNlNTA7XHJcbiAgY29sb3I6IHdoaXRlO1xyXG4gIHRleHQtYWxpZ246IGNlbnRlcjtcclxuICBwb3NpdGlvbjogZml4ZWQ7XHJcbiAgYm90dG9tOiAwO1xyXG4gIHdpZHRoOiAxMDAlO1xyXG4gIGhlaWdodDogNDBweDtcclxuICBib3gtc2l6aW5nOiBib3JkZXItYm94O1xyXG4gIGRpc3BsYXk6IGZsZXg7XHJcbiAgYWxpZ24taXRlbXM6IGNlbnRlcjtcclxuICBqdXN0aWZ5LWNvbnRlbnQ6IGNlbnRlcjtcclxufVxyXG5cclxuLmFwcC1mb290ZXIgcCB7XHJcbiAgbWFyZ2luOiAwO1xyXG59Il0sInNvdXJjZVJvb3QiOiIifQ== */"]
  });
}

/***/ },

/***/ 4699
/*!**************************************************************!*\
  !*** ./src/app/shared/header-footer/header-footer.module.ts ***!
  \**************************************************************/
(__unused_webpack_module, __webpack_exports__, __webpack_require__) {

__webpack_require__.r(__webpack_exports__);
/* harmony export */ __webpack_require__.d(__webpack_exports__, {
/* harmony export */   HeaderFooterModule: () => (/* binding */ HeaderFooterModule)
/* harmony export */ });
/* harmony import */ var _angular_common__WEBPACK_IMPORTED_MODULE_0__ = __webpack_require__(/*! @angular/common */ 9748);
/* harmony import */ var _header_footer_component__WEBPACK_IMPORTED_MODULE_1__ = __webpack_require__(/*! ./header-footer.component */ 2012);
/* harmony import */ var _angular_core__WEBPACK_IMPORTED_MODULE_2__ = __webpack_require__(/*! @angular/core */ 6124);
/* harmony import */ var _angular_core__WEBPACK_IMPORTED_MODULE_3__ = __webpack_require__(/*! @angular/core */ 4363);



class HeaderFooterModule {
  static ɵfac = function HeaderFooterModule_Factory(__ngFactoryType__) {
    return new (__ngFactoryType__ || HeaderFooterModule)();
  };
  static ɵmod = /*@__PURE__*/_angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵdefineNgModule"]({
    type: HeaderFooterModule
  });
  static ɵinj = /*@__PURE__*/_angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵdefineInjector"]({
    imports: [_angular_common__WEBPACK_IMPORTED_MODULE_0__.CommonModule]
  });
}
(function () {
  (typeof ngJitMode === "undefined" || ngJitMode) && _angular_core__WEBPACK_IMPORTED_MODULE_2__["ɵɵsetNgModuleScope"](HeaderFooterModule, {
    declarations: [_header_footer_component__WEBPACK_IMPORTED_MODULE_1__.HeaderFooterComponent],
    imports: [_angular_common__WEBPACK_IMPORTED_MODULE_0__.CommonModule],
    exports: [_header_footer_component__WEBPACK_IMPORTED_MODULE_1__.HeaderFooterComponent]
  });
})();

/***/ },

/***/ 2116
/*!******************************!*\
  !*** ./src/entities/Card.ts ***!
  \******************************/
(__unused_webpack_module, __webpack_exports__, __webpack_require__) {

__webpack_require__.r(__webpack_exports__);
/* harmony export */ __webpack_require__.d(__webpack_exports__, {
/* harmony export */   Card: () => (/* binding */ Card)
/* harmony export */ });
/* harmony import */ var _CounterType__WEBPACK_IMPORTED_MODULE_0__ = __webpack_require__(/*! ./CounterType */ 4956);
/* harmony import */ var _CardType__WEBPACK_IMPORTED_MODULE_1__ = __webpack_require__(/*! ./CardType */ 1996);
/* harmony import */ var _ManaCost__WEBPACK_IMPORTED_MODULE_2__ = __webpack_require__(/*! ./ManaCost */ 6920);



class Card {
  id = null;
  gameInstanceId = null;
  alternativeTitle = null;
  permanent;
  manaAsString;
  mana;
  type;
  colour = [];
  sfyllId = null;
  inExile = false;
  inGraveyard = false;
  faceDown = false;
  foretold = false;
  canBePlayedFromExile = false;
  canBePlayedFromGraveyard = false;
  name;
  text;
  power;
  toughness;
  tapped = false;
  summoningSick = false;
  counters = new Array();
  attached = [];
  legendary = false;
  planeswalkerLoyalty = 0;
  isToken = false;
  temporaryToken = false;
  stackCount = 1;
  stackInstanceIds = [];
  isCommander = false;
  commanderManaTax = 0; // increases by two everytime it is cast from the command zone
  inCommanderZone = false; // true if the card is in the command zone
  inExilePlayable = false; // true if the card is in exile and playable , like after an adventure was cast or certain red cards that exile top of library to play
  powerIncreaseFromText = 0; // some cards have text that increases equipped creatures power and toughness, like equipment or auras, this is the amount of increase from that text
  toughnessIncreaseFromText = 0; // some cards have text that increases equipped creatures power and toughness, like equipment or auras, this is the amount of increase from that text
  rawStats = true; // if true, show regular power toughness, if false, show power and toughness with equipment and counters applied
  constructor(name, text, manaCost, types, power = 0, toughness = 0) {
    this.name = name;
    this.text = text;
    this.mana = typeof manaCost === 'string' ? _ManaCost__WEBPACK_IMPORTED_MODULE_2__.ManaCost.parse(manaCost) : manaCost;
    this.manaAsString = typeof manaCost === 'string' ? manaCost : manaCost.toString();
    this.power = power;
    this.toughness = toughness;
    this.type = types.map(type => _CardType__WEBPACK_IMPORTED_MODULE_1__.CardType.from(type));
    this.permanent = this.type.some(type => type.is(_CardType__WEBPACK_IMPORTED_MODULE_1__.CardType.CREATURE) || type.is(_CardType__WEBPACK_IMPORTED_MODULE_1__.CardType.ARTIFACT) || type.is(_CardType__WEBPACK_IMPORTED_MODULE_1__.CardType.ENCHANTMENT) || type.is(_CardType__WEBPACK_IMPORTED_MODULE_1__.CardType.LAND) || type.is(_CardType__WEBPACK_IMPORTED_MODULE_1__.CardType.PLANESWALKER));
    this.parsePTIncreasesFromText();
  }
  getName() {
    return this.name;
  }
  getText() {
    return this.text;
  }
  // Creatures without Haste become summoning sick when they enter the battlefield.
  applySummoningSickness() {
    const isCreature = this.type.some(type => type.is(_CardType__WEBPACK_IMPORTED_MODULE_1__.CardType.CREATURE));
    this.summoningSick = isCreature && !/\bhaste\b/i.test(this.text ?? '');
  }
  getManaCost() {
    return this.manaAsString || this.mana.toString();
  }
  getMana() {
    return this.mana;
  }
  setMana(mana) {
    this.mana = mana;
    this.manaAsString = mana.toString();
  }
  setManaAsString(manaAsString) {
    this.manaAsString = manaAsString;
    this.mana = _ManaCost__WEBPACK_IMPORTED_MODULE_2__.ManaCost.parse(manaAsString);
  }
  getType() {
    return this.type;
  }
  setType(types) {
    this.type = types.map(type => _CardType__WEBPACK_IMPORTED_MODULE_1__.CardType.from(type));
    this.permanent = this.type.some(type => type.is(_CardType__WEBPACK_IMPORTED_MODULE_1__.CardType.CREATURE) || type.is(_CardType__WEBPACK_IMPORTED_MODULE_1__.CardType.ARTIFACT) || type.is(_CardType__WEBPACK_IMPORTED_MODULE_1__.CardType.ENCHANTMENT) || type.is(_CardType__WEBPACK_IMPORTED_MODULE_1__.CardType.LAND) || type.is(_CardType__WEBPACK_IMPORTED_MODULE_1__.CardType.PLANESWALKER));
  }
  getTypes() {
    return this.type.map(type => type.name);
  }
  getAttachedEquipmentOrAuras() {
    return this.attached;
  }
  setAttachedEquipmentOrAuras(cards) {
    this.attached = cards;
  }
  get attachedEquipmentOrAuras() {
    return this.attached;
  }
  set attachedEquipmentOrAuras(cards) {
    this.attached = cards;
  }
  getPower() {
    return this.power;
  }
  getToughness() {
    return this.toughness;
  }
  getModifiedPower() {
    const counterModifier = this.counters.reduce((total, counter) => {
      if (counter.getType() === _CounterType__WEBPACK_IMPORTED_MODULE_0__.CounterType.PLUS_ONE_PLUS_ONE) {
        return total + counter.getAmount();
      }
      if (counter.getType() === _CounterType__WEBPACK_IMPORTED_MODULE_0__.CounterType.MINUS_ONE_MINUS_ONE) {
        return total - counter.getAmount();
      }
      return total;
    }, 0);
    const attachmentModifier = this.attached.reduce((total, attachedCard) => total + attachedCard.getPowerIncreaseFromText(), 0);
    return this.power + counterModifier + attachmentModifier;
  }
  getModifiedToughness() {
    const counterModifier = this.counters.reduce((total, counter) => {
      if (counter.getType() === _CounterType__WEBPACK_IMPORTED_MODULE_0__.CounterType.PLUS_ONE_PLUS_ONE) {
        return total + counter.getAmount();
      }
      if (counter.getType() === _CounterType__WEBPACK_IMPORTED_MODULE_0__.CounterType.MINUS_ONE_MINUS_ONE) {
        return total - counter.getAmount();
      }
      return total;
    }, 0);
    const attachmentModifier = this.attached.reduce((total, attachedCard) => total + attachedCard.getToughnessIncreaseFromText(), 0);
    return this.toughness + counterModifier + attachmentModifier;
  }
  getPowerIncreaseFromText() {
    return this.powerIncreaseFromText;
  }
  getToughnessIncreaseFromText() {
    return this.toughnessIncreaseFromText;
  }
  addCounter(counter) {
    if (!this.counters) {
      this.counters = [];
    }
    const existingCounter = this.counters.find(c => c.getType() === counter.getType() && c.getName() === counter.getName());
    if (existingCounter) {
      existingCounter.setAmount(existingCounter.getAmount() + counter.getAmount());
    } else {
      this.counters.push(counter);
    }
  }
  reduceCounterAmount(counterType, amount) {
    const counter = this.counters.find(c => c.getType() === counterType);
    if (counter) {
      const newAmount = counter.getAmount() - amount;
      if (newAmount <= 0) {
        this.counters = this.counters.filter(c => c !== counter);
      } else {
        counter.setAmount(newAmount);
      }
    }
  }
  /**
   * parses Power and toughness increases  (! and decreaes -+3/-3 cards exist!) from the card text and sets the powerIncreaseFromText and toughnessIncreaseFromText properties accordingly
   * setting it in fields saves on cpu cycles when calculating power and toughness
   */
  parsePTIncreasesFromText() {
    const powerIncreaseMatch = this.text.match(/(?:Equipped|Enchanted) creature gets \+(\d+)\/\+(\d+)/);
    if (powerIncreaseMatch) {
      this.powerIncreaseFromText = parseInt(powerIncreaseMatch[1], 10);
      this.toughnessIncreaseFromText = parseInt(powerIncreaseMatch[2], 10);
    }
  }
}

/***/ },

/***/ 1996
/*!**********************************!*\
  !*** ./src/entities/CardType.ts ***!
  \**********************************/
(__unused_webpack_module, __webpack_exports__, __webpack_require__) {

__webpack_require__.r(__webpack_exports__);
/* harmony export */ __webpack_require__.d(__webpack_exports__, {
/* harmony export */   CardType: () => (/* binding */ CardType)
/* harmony export */ });
class CardType {
  name;
  static CREATURE = new CardType('CREATURE');
  static INSTANT = new CardType('INSTANT');
  static SORCERY = new CardType('SORCERY');
  static ENCHANTMENT = new CardType('ENCHANTMENT');
  static ARTIFACT = new CardType('ARTIFACT');
  static LAND = new CardType('LAND');
  static PLANESWALKER = new CardType('PLANESWALKER');
  static LEGENDARY = new CardType('LEGENDARY');
  static WORLD = new CardType('WORLD');
  static ONGOING = new CardType('ONGOING');
  static SNAPSHOT = new CardType('SNAPSHOT');
  static knownTypes = [CardType.CREATURE, CardType.INSTANT, CardType.SORCERY, CardType.ENCHANTMENT, CardType.ARTIFACT, CardType.LAND, CardType.PLANESWALKER, CardType.LEGENDARY, CardType.WORLD, CardType.ONGOING, CardType.SNAPSHOT];
  constructor(name) {
    this.name = name;
  }
  static from(value) {
    if (value instanceof CardType) {
      return value;
    }
    const name = value.trim();
    const knownType = CardType.knownTypes.find(type => type.name.toLocaleLowerCase() === name.toLocaleLowerCase());
    return knownType ?? new CardType(name);
  }
  is(value) {
    return this.name.toLocaleLowerCase() === CardType.from(value).name.toLocaleLowerCase();
  }
  toString() {
    return this.name;
  }
}

/***/ },

/***/ 4548
/*!*********************************!*\
  !*** ./src/entities/Counter.ts ***!
  \*********************************/
(__unused_webpack_module, __webpack_exports__, __webpack_require__) {

__webpack_require__.r(__webpack_exports__);
/* harmony export */ __webpack_require__.d(__webpack_exports__, {
/* harmony export */   Counter: () => (/* binding */ Counter)
/* harmony export */ });
class Counter {
  type;
  amount;
  name;
  constructor(type, amount, name) {
    this.type = type;
    this.amount = amount;
    this.name = name;
  }
  getType() {
    return this.type;
  }
  getAmount() {
    return this.amount;
  }
  getName() {
    return this.name;
  }
  setCounterType(type) {
    this.type = type;
  }
  setAmount(amount) {
    this.amount = amount;
  }
  setName(name) {
    this.name = name;
  }
}

/***/ },

/***/ 4956
/*!*************************************!*\
  !*** ./src/entities/CounterType.ts ***!
  \*************************************/
(__unused_webpack_module, __webpack_exports__, __webpack_require__) {

__webpack_require__.r(__webpack_exports__);
/* harmony export */ __webpack_require__.d(__webpack_exports__, {
/* harmony export */   CounterType: () => (/* binding */ CounterType)
/* harmony export */ });
var CounterType;
(function (CounterType) {
  CounterType["PLUS_ONE_PLUS_ONE"] = "+1/+1";
  CounterType["MINUS_ONE_MINUS_ONE"] = "-1/-1";
  CounterType["CHARGE"] = "Charge";
  CounterType["LOYALTY"] = "Loyalty";
  CounterType["POISON"] = "Poison";
  CounterType["ENERGY"] = "Energy";
  CounterType["STUN"] = "Stun";
  CounterType["SAGA"] = "Saga";
  CounterType["QUEST"] = "Quest";
  CounterType["PERSIST"] = "Persist";
  CounterType["PROGRESS"] = "Progress";
  CounterType["OTHER"] = "Other";
})(CounterType || (CounterType = {}));

/***/ },

/***/ 1842
/*!*************************************!*\
  !*** ./src/entities/GameSession.ts ***!
  \*************************************/
(__unused_webpack_module, __webpack_exports__, __webpack_require__) {

__webpack_require__.r(__webpack_exports__);
/* harmony export */ __webpack_require__.d(__webpack_exports__, {
/* harmony export */   NEW_SAVE_SLOT: () => (/* binding */ NEW_SAVE_SLOT)
/* harmony export */ });
const NEW_SAVE_SLOT = '__new_save__';

/***/ },

/***/ 6920
/*!**********************************!*\
  !*** ./src/entities/ManaCost.ts ***!
  \**********************************/
(__unused_webpack_module, __webpack_exports__, __webpack_require__) {

__webpack_require__.r(__webpack_exports__);
/* harmony export */ __webpack_require__.d(__webpack_exports__, {
/* harmony export */   ManaCost: () => (/* binding */ ManaCost)
/* harmony export */ });
class ManaCost {
  colorless;
  coloredMana;
  alternativeCosts;
  phyrexian;
  canPayWithLife;
  constructor(colorless = 0, coloredMana = {}, alternativeCosts = [], phyrexian = false, canPayWithLife = false) {
    this.colorless = colorless;
    this.coloredMana = coloredMana;
    this.alternativeCosts = alternativeCosts;
    this.phyrexian = phyrexian;
    this.canPayWithLife = canPayWithLife;
  }
  static parse(value) {
    const manaCost = new ManaCost();
    if (!value) {
      return manaCost;
    }
    const symbols = value.matchAll(/\{([^}]+)\}/g);
    for (const symbolMatch of symbols) {
      const symbol = symbolMatch[1].trim();
      if (/^\d+$/.test(symbol)) {
        manaCost.colorless += Number(symbol);
        continue;
      }
      manaCost.coloredMana[symbol] = (manaCost.coloredMana[symbol] ?? 0) + 1;
      if (symbol.toLocaleUpperCase().endsWith('/P')) {
        manaCost.phyrexian = true;
        manaCost.canPayWithLife = true;
      }
    }
    return manaCost;
  }
  toString() {
    const symbols = [];
    if (this.colorless > 0) {
      symbols.push(`{${this.colorless}}`);
    }
    for (const [symbol, count] of Object.entries(this.coloredMana)) {
      for (let index = 0; index < count; index++) {
        symbols.push(`{${symbol}}`);
      }
    }
    return symbols.join('');
  }
}

/***/ },

/***/ 9519
/*!*******************************!*\
  !*** ./src/entities/Phase.ts ***!
  \*******************************/
(__unused_webpack_module, __webpack_exports__, __webpack_require__) {

__webpack_require__.r(__webpack_exports__);
/* harmony export */ __webpack_require__.d(__webpack_exports__, {
/* harmony export */   Phase: () => (/* binding */ Phase)
/* harmony export */ });
var Phase;
(function (Phase) {
  Phase["UPKEEP"] = "Upkeep";
  Phase["DRAW"] = "Draw";
  Phase["MAIN"] = "Main";
  Phase["COMBAT"] = "Combat";
  Phase["MAIN_2"] = "Main 2";
  Phase["END_STEP"] = "End Step";
})(Phase || (Phase = {}));

/***/ },

/***/ 2915
/*!********************************!*\
  !*** ./src/entities/Player.ts ***!
  \********************************/
(__unused_webpack_module, __webpack_exports__, __webpack_require__) {

__webpack_require__.r(__webpack_exports__);
/* harmony export */ __webpack_require__.d(__webpack_exports__, {
/* harmony export */   Player: () => (/* binding */ Player)
/* harmony export */ });
/* harmony import */ var _Card__WEBPACK_IMPORTED_MODULE_0__ = __webpack_require__(/*! ./Card */ 2116);

class Player {
  name;
  playerId;
  lifePoints;
  hand;
  lands;
  deck;
  graveyard;
  battlefield = [];
  exiled;
  editmode = false;
  commander = null; // each player always has a commander, a legendary creature or planeswalker that starts in the command zone, can be played as if in hand
  commandZone = [];
  poisonCounters = 0;
  commanderDamageByPlayerId = {};
  humanPlayer = true; // if false, this player is an AI player, and will have its own logic to play cards and make decisions
  constructor(name, playerId) {
    this.name = name;
    this.playerId = playerId;
    this.lifePoints = 40;
    this.hand = [];
    this.lands = [];
    this.deck = [];
    this.graveyard = [];
    this.battlefield = [];
    this.exiled = [];
    this.commandZone = [];
  }
  initTestData() {
    // TOD: add randomized commander test data , each of the 4 player ids needs a unique one
    this.hand = [new _Card__WEBPACK_IMPORTED_MODULE_0__.Card('Lightning Bolt', 'Deal 3 damage to any target.', '{R}', ['Instant']), new _Card__WEBPACK_IMPORTED_MODULE_0__.Card('Counterspell', 'Counter target spell.', '{U}{U}', ['Instant'])];
    this.lands = [new _Card__WEBPACK_IMPORTED_MODULE_0__.Card('Forest', 'Tap: Add G.', '', ['Land']), new _Card__WEBPACK_IMPORTED_MODULE_0__.Card('Mountain', 'Tap: Add R.', '', ['Land'])];
    this.battlefield = [new _Card__WEBPACK_IMPORTED_MODULE_0__.Card('Serra Angel', 'Flying, vigilance.', '{3}{W}{W}', ['Creature', 'Angel'], 4, 4)];
    this.graveyard = [new _Card__WEBPACK_IMPORTED_MODULE_0__.Card('Doom Blade', 'Destroy target nonblack creature.', '{1}{B}', ['Instant'])];
    this.exiled = [new _Card__WEBPACK_IMPORTED_MODULE_0__.Card('Pacifism', 'Enchanted creature cannot attack or block.', '{1}{W}', ['Enchantment'])];
    this.deck = [new _Card__WEBPACK_IMPORTED_MODULE_0__.Card('Forest', 'Tap: Add G.', '', ['Land']), new _Card__WEBPACK_IMPORTED_MODULE_0__.Card('Mountain', 'Tap: Add R.', '', ['Land']), new _Card__WEBPACK_IMPORTED_MODULE_0__.Card('Lightning Bolt', 'Deal 3 damage to any target.', '{R}', ['Instant']), new _Card__WEBPACK_IMPORTED_MODULE_0__.Card('Counterspell', 'Counter target spell.', '{U}{U}', ['Instant']), new _Card__WEBPACK_IMPORTED_MODULE_0__.Card('Doom Blade', 'Destroy target nonblack creature.', '{1}{B}', ['Instant']), new _Card__WEBPACK_IMPORTED_MODULE_0__.Card('Sol Ring', 'Tap: Add two colorless mana.', '{1}', ['Artifact']), new _Card__WEBPACK_IMPORTED_MODULE_0__.Card('Command Tower', 'Add one mana of any color in your commander’s color identity.', '', ['Land']), new _Card__WEBPACK_IMPORTED_MODULE_0__.Card('Arcane Signet', 'Tap: Add one mana of any color in your commander’s color identity.', '{2}', ['Artifact']), new _Card__WEBPACK_IMPORTED_MODULE_0__.Card('Pacifism', 'Enchanted creature cannot attack or block.', '{1}{W}', ['Enchantment']), new _Card__WEBPACK_IMPORTED_MODULE_0__.Card('Shivan Dragon', 'Flying. {R}: Shivan Dragon gets +1/+0 until end of turn.', '{4}{R}{R}', ['Creature'], 5, 5)];
    this.commander = new _Card__WEBPACK_IMPORTED_MODULE_0__.Card(`${this.name}'s Commander`, 'Demo commander card for interaction testing.', '{2}{G}', ['Legendary', 'Creature'], 3, 3);
    this.commander.isCommander = true;
    this.commander.legendary = true;
    this.commander.inCommanderZone = true;
  }
  addLife(amount) {
    this.lifePoints += amount;
  }
  reduceLife(amount) {
    this.lifePoints -= amount;
  }
  setLifeTo(amount) {
    this.lifePoints = amount;
  }
  drawFromTopOfDeck() {
    if (this.deck.length > 0) {
      const drawnCard = this.deck.shift(); // Remove the top card from the deck
      if (drawnCard) {
        this.hand.push(drawnCard); // Add the drawn card to the hand
      }
    } else {
      console.warn(`Player ${this.name} has no cards left in the deck to draw.`);
    }
  }
}

/***/ },

/***/ 5897
/*!****************************************!*\
  !*** ./src/enums/AccessLeaseStatus.ts ***!
  \****************************************/
(__unused_webpack_module, __webpack_exports__, __webpack_require__) {

__webpack_require__.r(__webpack_exports__);
/* harmony export */ __webpack_require__.d(__webpack_exports__, {
/* harmony export */   AccessLeaseStatus: () => (/* binding */ AccessLeaseStatus)
/* harmony export */ });
var AccessLeaseStatus;
(function (AccessLeaseStatus) {
  AccessLeaseStatus["ACTIVE"] = "ACTIVE";
  AccessLeaseStatus["CONSUMED"] = "CONSUMED";
  AccessLeaseStatus["EXPIRED"] = "EXPIRED";
  AccessLeaseStatus["REVOKED"] = "REVOKED";
})(AccessLeaseStatus || (AccessLeaseStatus = {}));

/***/ },

/***/ 2818
/*!******************************************!*\
  !*** ./src/enums/AccessRequestFilter.ts ***!
  \******************************************/
(__unused_webpack_module, __webpack_exports__, __webpack_require__) {

__webpack_require__.r(__webpack_exports__);
/* harmony export */ __webpack_require__.d(__webpack_exports__, {
/* harmony export */   AccessRequestFilter: () => (/* binding */ AccessRequestFilter)
/* harmony export */ });
var AccessRequestFilter;
(function (AccessRequestFilter) {
  AccessRequestFilter["PENDING"] = "PENDING";
  AccessRequestFilter["APPROVED"] = "APPROVED";
  AccessRequestFilter["DENIED"] = "DENIED";
  AccessRequestFilter["EXPIRED"] = "EXPIRED";
  AccessRequestFilter["CANCELLED"] = "CANCELLED";
  AccessRequestFilter["ALL"] = "ALL";
})(AccessRequestFilter || (AccessRequestFilter = {}));

/***/ },

/***/ 5517
/*!**********************************!*\
  !*** ./src/enums/AccessScope.ts ***!
  \**********************************/
(__unused_webpack_module, __webpack_exports__, __webpack_require__) {

__webpack_require__.r(__webpack_exports__);
/* harmony export */ __webpack_require__.d(__webpack_exports__, {
/* harmony export */   AccessScope: () => (/* binding */ AccessScope)
/* harmony export */ });
var AccessScope;
(function (AccessScope) {
  AccessScope["HAND_VIEW"] = "HAND_VIEW";
  AccessScope["LIBRARY_TOP_N"] = "LIBRARY_TOP_N";
  AccessScope["LIBRARY_SEARCH"] = "LIBRARY_SEARCH";
  AccessScope["DRAW"] = "DRAW";
  AccessScope["DISCARD"] = "DISCARD";
  AccessScope["SCRY"] = "SCRY";
  AccessScope["SURVEIL"] = "SURVEIL";
  AccessScope["SEARCH_AND_MOVE"] = "SEARCH_AND_MOVE";
})(AccessScope || (AccessScope = {}));

/***/ },

/***/ 6983
/*!*********************************!*\
  !*** ./src/enums/AccessZone.ts ***!
  \*********************************/
(__unused_webpack_module, __webpack_exports__, __webpack_require__) {

__webpack_require__.r(__webpack_exports__);
/* harmony export */ __webpack_require__.d(__webpack_exports__, {
/* harmony export */   AccessZone: () => (/* binding */ AccessZone)
/* harmony export */ });
var AccessZone;
(function (AccessZone) {
  AccessZone["HAND"] = "HAND";
  AccessZone["LIBRARY"] = "LIBRARY";
  AccessZone["GRAVEYARD"] = "GRAVEYARD";
  AccessZone["EXILE"] = "EXILE";
})(AccessZone || (AccessZone = {}));

/***/ },

/***/ 6363
/*!*************************************!*\
  !*** ./src/enums/EndpointMethod.ts ***!
  \*************************************/
(__unused_webpack_module, __webpack_exports__, __webpack_require__) {

__webpack_require__.r(__webpack_exports__);
/* harmony export */ __webpack_require__.d(__webpack_exports__, {
/* harmony export */   EndpointMethod: () => (/* binding */ EndpointMethod)
/* harmony export */ });
var EndpointMethod;
(function (EndpointMethod) {
  EndpointMethod["GET"] = "GET";
  EndpointMethod["POST"] = "POST";
  EndpointMethod["LEASE"] = "LEASE";
})(EndpointMethod || (EndpointMethod = {}));

/***/ },

/***/ 4429
/*!*********************!*\
  !*** ./src/main.ts ***!
  \*********************/
(__unused_webpack_module, __webpack_exports__, __webpack_require__) {

__webpack_require__.r(__webpack_exports__);
/* harmony import */ var _angular_platform_browser__WEBPACK_IMPORTED_MODULE_0__ = __webpack_require__(/*! @angular/platform-browser */ 4967);
/* harmony import */ var _angular_core__WEBPACK_IMPORTED_MODULE_1__ = __webpack_require__(/*! @angular/core */ 7580);
/* harmony import */ var _app_app_module__WEBPACK_IMPORTED_MODULE_2__ = __webpack_require__(/*! ./app/app.module */ 635);



_angular_platform_browser__WEBPACK_IMPORTED_MODULE_0__.platformBrowser().bootstrapModule(_app_app_module__WEBPACK_IMPORTED_MODULE_2__.AppModule, {
  applicationProviders: [(0,_angular_core__WEBPACK_IMPORTED_MODULE_1__.provideZoneChangeDetection)()]
}).catch(err => console.error(err));

/***/ },

/***/ 4527
/*!*****************************************!*\
  !*** ./src/services/AdminApiService.ts ***!
  \*****************************************/
(__unused_webpack_module, __webpack_exports__, __webpack_require__) {

__webpack_require__.r(__webpack_exports__);
/* harmony export */ __webpack_require__.d(__webpack_exports__, {
/* harmony export */   AdminApiService: () => (/* binding */ AdminApiService)
/* harmony export */ });
/* harmony import */ var rxjs__WEBPACK_IMPORTED_MODULE_0__ = __webpack_require__(/*! rxjs */ 7919);
/* harmony import */ var rxjs__WEBPACK_IMPORTED_MODULE_1__ = __webpack_require__(/*! rxjs */ 1318);
/* harmony import */ var rxjs__WEBPACK_IMPORTED_MODULE_2__ = __webpack_require__(/*! rxjs */ 6647);
/* harmony import */ var _angular_core__WEBPACK_IMPORTED_MODULE_3__ = __webpack_require__(/*! @angular/core */ 4363);
/* harmony import */ var _angular_common_http__WEBPACK_IMPORTED_MODULE_4__ = __webpack_require__(/*! @angular/common/http */ 698);



/** Calls /api/admin routes with the human session cookie and CSRF token, prompting for a login on 401. */
class AdminApiService {
  http;
  baseUrl = 'http://localhost:8080/api/admin';
  constructor(http) {
    this.http = http;
  }
  get(path) {
    return this.withLogin(() => this.http.get(`${this.baseUrl}${path}`, this.options()));
  }
  put(path, body) {
    return this.withLogin(() => this.http.put(`${this.baseUrl}${path}`, body, this.options()));
  }
  post(path, body = {}) {
    return this.withLogin(() => this.http.post(`${this.baseUrl}${path}`, body, this.options()));
  }
  options() {
    const match = document.cookie.match(/(?:^|; )XSRF-TOKEN=([^;]*)/);
    return {
      withCredentials: true,
      headers: {
        'X-XSRF-TOKEN': match ? decodeURIComponent(match[1]) : ''
      }
    };
  }
  withLogin(call) {
    return call().pipe((0,rxjs__WEBPACK_IMPORTED_MODULE_1__.catchError)(error => error?.status === 401 ? this.login().pipe((0,rxjs__WEBPACK_IMPORTED_MODULE_2__.switchMap)(() => call())) : (0,rxjs__WEBPACK_IMPORTED_MODULE_0__.throwError)(() => error)));
  }
  login() {
    const password = window.prompt('Admin password (see the backend log if app.admin.password is not set)');
    if (password === null) {
      return (0,rxjs__WEBPACK_IMPORTED_MODULE_0__.throwError)(() => new Error('Admin login was cancelled.'));
    }
    return this.http.post(`${this.baseUrl}/login`, {
      password
    }, {
      withCredentials: true
    });
  }
  static ɵfac = function AdminApiService_Factory(__ngFactoryType__) {
    return new (__ngFactoryType__ || AdminApiService)(_angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵinject"](_angular_common_http__WEBPACK_IMPORTED_MODULE_4__.HttpClient));
  };
  static ɵprov = /*@__PURE__*/_angular_core__WEBPACK_IMPORTED_MODULE_3__["ɵɵdefineInjectable"]({
    token: AdminApiService,
    factory: AdminApiService.ɵfac,
    providedIn: 'root'
  });
}

/***/ },

/***/ 7119
/*!*************************************************!*\
  !*** ./src/services/AiAccessAdminApiService.ts ***!
  \*************************************************/
(__unused_webpack_module, __webpack_exports__, __webpack_require__) {

__webpack_require__.r(__webpack_exports__);
/* harmony export */ __webpack_require__.d(__webpack_exports__, {
/* harmony export */   AiAccessAdminApiService: () => (/* binding */ AiAccessAdminApiService)
/* harmony export */ });
/* harmony import */ var _angular_core__WEBPACK_IMPORTED_MODULE_0__ = __webpack_require__(/*! @angular/core */ 4363);
/* harmony import */ var _AdminApiService__WEBPACK_IMPORTED_MODULE_1__ = __webpack_require__(/*! ./AdminApiService */ 4527);


class AiAccessAdminApiService {
  admin;
  constructor(admin) {
    this.admin = admin;
  }
  listRequests(status) {
    return this.admin.get(`/ai/access-requests?status=${encodeURIComponent(status)}`);
  }
  approve(id, grants) {
    return this.admin.post(`/ai/access-requests/${id}/decision`, {
      approve: true,
      grants
    });
  }
  deny(id, reason) {
    return this.admin.post(`/ai/access-requests/${id}/decision`, {
      approve: false,
      reason
    });
  }
  listLeases(filters = {}) {
    const query = this.query({
      gameSessionId: filters.gameSessionId,
      seat: filters.seat
    });
    return this.admin.get(`/ai/access-leases${query}`);
  }
  revokeLease(id) {
    return this.admin.post(`/ai/access-leases/${id}/revoke`);
  }
  listAudit(filters = {}) {
    const query = this.query({
      gameSessionId: filters.gameSessionId,
      turnNumber: filters.turnNumber,
      seat: filters.seat,
      from: filters.from,
      to: filters.to
    });
    return this.admin.get(`/ai/access-audit${query}`);
  }
  query(filters) {
    const params = new URLSearchParams();
    Object.entries(filters).forEach(([key, value]) => {
      if (value !== undefined && value !== '') {
        params.set(key, String(value));
      }
    });
    const encoded = params.toString();
    return encoded ? `?${encoded}` : '';
  }
  static ɵfac = function AiAccessAdminApiService_Factory(__ngFactoryType__) {
    return new (__ngFactoryType__ || AiAccessAdminApiService)(_angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵinject"](_AdminApiService__WEBPACK_IMPORTED_MODULE_1__.AdminApiService));
  };
  static ɵprov = /*@__PURE__*/_angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵdefineInjectable"]({
    token: AiAccessAdminApiService,
    factory: AiAccessAdminApiService.ɵfac,
    providedIn: 'root'
  });
}

/***/ },

/***/ 6059
/*!**************************************!*\
  !*** ./src/services/DeckShuffler.ts ***!
  \**************************************/
(__unused_webpack_module, __webpack_exports__, __webpack_require__) {

__webpack_require__.r(__webpack_exports__);
/* harmony export */ __webpack_require__.d(__webpack_exports__, {
/* harmony export */   shuffleDeck: () => (/* binding */ shuffleDeck)
/* harmony export */ });
/**
 * Shuffles a deck with the same move-by-random-steps algorithm as the backend
 * FreshGameInitializer: every card is moved forward by 1..size positions (wrapping around).
 */
function shuffleDeck(deck, randomSteps = size => 1 + Math.floor(Math.random() * size)) {
  const size = deck.length;
  const shuffled = [...deck];
  for (const card of deck) {
    const currentPosition = shuffled.indexOf(card);
    const targetPosition = (currentPosition + randomSteps(size)) % size;
    shuffled.splice(targetPosition, 0, shuffled.splice(currentPosition, 1)[0]);
  }
  return shuffled;
}

/***/ },

/***/ 5851
/*!*********************************************!*\
  !*** ./src/services/GameStateApiService.ts ***!
  \*********************************************/
(__unused_webpack_module, __webpack_exports__, __webpack_require__) {

__webpack_require__.r(__webpack_exports__);
/* harmony export */ __webpack_require__.d(__webpack_exports__, {
/* harmony export */   DEFAULT_GAME_RULES: () => (/* binding */ DEFAULT_GAME_RULES),
/* harmony export */   GameStateApiService: () => (/* binding */ GameStateApiService)
/* harmony export */ });
/* harmony import */ var _entities_Card__WEBPACK_IMPORTED_MODULE_0__ = __webpack_require__(/*! ../entities/Card */ 2116);
/* harmony import */ var _entities_CardType__WEBPACK_IMPORTED_MODULE_1__ = __webpack_require__(/*! ../entities/CardType */ 1996);
/* harmony import */ var _entities_Counter__WEBPACK_IMPORTED_MODULE_2__ = __webpack_require__(/*! ../entities/Counter */ 4548);
/* harmony import */ var _entities_CounterType__WEBPACK_IMPORTED_MODULE_3__ = __webpack_require__(/*! ../entities/CounterType */ 4956);
/* harmony import */ var _entities_Phase__WEBPACK_IMPORTED_MODULE_4__ = __webpack_require__(/*! ../entities/Phase */ 9519);
/* harmony import */ var _entities_Player__WEBPACK_IMPORTED_MODULE_5__ = __webpack_require__(/*! ../entities/Player */ 2915);
/* harmony import */ var _angular_core__WEBPACK_IMPORTED_MODULE_6__ = __webpack_require__(/*! @angular/core */ 4363);
/* harmony import */ var _angular_common_http__WEBPACK_IMPORTED_MODULE_7__ = __webpack_require__(/*! @angular/common/http */ 698);








const DEFAULT_GAME_RULES = {
  gameMode: 'COMMANDER',
  playerCount: 4,
  startingLife: 40,
  manaRule: 'MTG',
  peaceTimeTurns: 0
};
class GameStateApiService {
  http;
  apiUrl = 'http://localhost:8080/api/game';
  aiApiUrl = 'http://localhost:8080/api/ai/v1';
  constructor(http) {
    this.http = http;
  }
  load(slot) {
    return this.http.get(`${this.apiUrl}/${encodeURIComponent(slot)}`);
  }
  save(slot, state) {
    return this.http.put(`${this.apiUrl}/${encodeURIComponent(slot)}`, this.toStateDto(slot, state));
  }
  saveLatest(state) {
    return this.http.put(`${this.apiUrl}/latest`, this.toStateDto('latest', state));
  }
  createSave(title, state) {
    return this.http.post(`${this.apiUrl}/saves`, {
      title,
      state: this.toStateDto('new', state)
    });
  }
  getPlannedPlay() {
    return this.http.get(`${this.aiApiUrl}/game/planned-play`);
  }
  updatePlannedPlay(play) {
    return this.http.put(`${this.aiApiUrl}/game/planned-play`, play);
  }
  createTokens(slot, request) {
    return this.http.post(`${this.apiUrl}/${encodeURIComponent(slot)}/tokens`, request);
  }
  actOnStack(slot, request) {
    return this.http.post(`${this.apiUrl}/${encodeURIComponent(slot)}/battlefield/stacks/action`, request);
  }
  toStateDto(slot, state) {
    return {
      slotKey: slot,
      turnNumber: state.turnNumber,
      currentPhase: state.currentPhase,
      currentPlayerId: state.currentPlayer,
      version: state.version,
      rules: state.rules ?? DEFAULT_GAME_RULES,
      players: state.players.map(player => ({
        playerId: player.playerId,
        name: player.name,
        lifePoints: player.lifePoints,
        poisonCounters: player.poisonCounters,
        humanPlayer: player.humanPlayer,
        commanderDamageByPlayerId: player.commanderDamageByPlayerId,
        commander: player.commander ? this.toCardDto(player.commander) : null,
        deck: player.deck.map(card => this.toCardDto(card)),
        hand: player.hand.map(card => this.toCardDto(card)),
        graveyard: player.graveyard.map(card => this.toCardDto(card)),
        battlefield: player.battlefield.map(card => this.toCardDto(card)),
        exiled: player.exiled.map(card => this.toCardDto(card)),
        lands: player.lands.map(card => this.toCardDto(card)),
        commandZone: player.commandZone.map(card => this.toCardDto(card))
      }))
    };
  }
  hydrate(dto) {
    const cardsByInstanceId = new Map();
    const cardsByDto = new Map();
    const seenDtos = [];
    const hydrateCard = cardDto => {
      const byInstanceId = cardDto.gameInstanceId === null ? undefined : cardsByInstanceId.get(cardDto.gameInstanceId);
      if (byInstanceId) {
        cardsByDto.set(cardDto, byInstanceId);
        return byInstanceId;
      }
      const types = (cardDto.type ?? []).map(type => _entities_CardType__WEBPACK_IMPORTED_MODULE_1__.CardType.from(type.name));
      const manaCost = cardDto.manaAsString ?? cardDto.manaCost ?? '';
      const card = new _entities_Card__WEBPACK_IMPORTED_MODULE_0__.Card(cardDto.name, cardDto.text ?? '', manaCost, types, this.toNumber(cardDto.power), this.toNumber(cardDto.toughness));
      card.id = cardDto.id;
      card.gameInstanceId = cardDto.gameInstanceId;
      card.sfyllId = cardDto.scryfallId ?? cardDto.sfyllId;
      card.colour = [...(cardDto.colour ?? [])];
      card.tapped = cardDto.tapped;
      card.summoningSick = cardDto.summoningSick ?? false;
      card.isToken = cardDto.isToken;
      card.legendary = cardDto.legendary ?? false;
      card.temporaryToken = cardDto.temporaryToken ?? false;
      card.isCommander = cardDto.isCommander;
      card.commanderManaTax = cardDto.commanderManaTax;
      card.planeswalkerLoyalty = cardDto.planeswalkerLoyalty;
      card.powerIncreaseFromText = cardDto.powerIncreaseFromText;
      card.toughnessIncreaseFromText = cardDto.toughnessIncreaseFromText;
      card.inExile = cardDto.inExile;
      card.inGraveyard = cardDto.inGraveyard;
      card.faceDown = cardDto.faceDown;
      card.foretold = cardDto.foretold;
      card.canBePlayedFromExile = cardDto.canBePlayedFromExile;
      card.canBePlayedFromGraveyard = cardDto.canBePlayedFromGraveyard;
      card.inExilePlayable = cardDto.inExilePlayable;
      card.counters = (cardDto.counters ?? []).map(counter => new _entities_Counter__WEBPACK_IMPORTED_MODULE_2__.Counter(this.counterType(counter.type), counter.amount, counter.name));
      if (card.gameInstanceId !== null) {
        cardsByInstanceId.set(card.gameInstanceId, card);
      }
      cardsByDto.set(cardDto, card);
      seenDtos.push(cardDto);
      return card;
    };
    const players = dto.players.map(playerDto => {
      const player = new _entities_Player__WEBPACK_IMPORTED_MODULE_5__.Player(playerDto.name, playerDto.playerId);
      player.lifePoints = playerDto.lifePoints;
      player.poisonCounters = playerDto.poisonCounters;
      player.humanPlayer = playerDto.humanPlayer;
      player.commanderDamageByPlayerId = {
        ...(playerDto.commanderDamageByPlayerId ?? {})
      };
      player.deck = (playerDto.deck ?? []).map(hydrateCard);
      player.hand = (playerDto.hand ?? []).map(hydrateCard);
      player.graveyard = (playerDto.graveyard ?? []).map(hydrateCard);
      player.battlefield = (playerDto.battlefield ?? []).map(hydrateCard);
      player.exiled = (playerDto.exiled ?? []).map(hydrateCard);
      player.lands = (playerDto.lands ?? []).map(hydrateCard);
      player.commandZone = (playerDto.commandZone ?? []).map(hydrateCard);
      player.commander = playerDto.commander ? hydrateCard(playerDto.commander) : null;
      return player;
    });
    for (const cardDto of seenDtos) {
      const card = cardsByDto.get(cardDto);
      if (card) {
        card.setAttachedEquipmentOrAuras((cardDto.attached ?? []).map(attached => hydrateCard(attached)));
      }
    }
    return {
      slotKey: dto.slotKey,
      turnNumber: dto.turnNumber,
      currentPhase: this.phase(dto.currentPhase),
      currentPlayer: dto.currentPlayerId ?? 1,
      version: dto.version,
      players,
      rules: dto.rules ?? DEFAULT_GAME_RULES
    };
  }
  toCardDto(card, includeAttachments = true) {
    return {
      gameInstanceId: card.gameInstanceId,
      id: card.id,
      sfyllId: card.sfyllId,
      scryfallId: card.sfyllId,
      name: card.getName(),
      text: card.getText(),
      manaAsString: card.manaAsString,
      manaCost: card.getManaCost(),
      typeLine: null,
      type: card.getType().map(type => ({
        name: type.name
      })),
      colour: card.colour,
      power: String(card.getPower()),
      toughness: String(card.getToughness()),
      tapped: card.tapped,
      summoningSick: card.summoningSick,
      isToken: card.isToken,
      legendary: card.legendary,
      temporaryToken: card.temporaryToken,
      isCommander: card.isCommander,
      commanderManaTax: card.commanderManaTax,
      planeswalkerLoyalty: card.planeswalkerLoyalty,
      powerIncreaseFromText: card.powerIncreaseFromText,
      toughnessIncreaseFromText: card.toughnessIncreaseFromText,
      inExile: card.inExile,
      inGraveyard: card.inGraveyard,
      faceDown: card.faceDown,
      foretold: card.foretold,
      canBePlayedFromExile: card.canBePlayedFromExile,
      canBePlayedFromGraveyard: card.canBePlayedFromGraveyard,
      inExilePlayable: card.inExilePlayable,
      counters: card.counters.map(counter => ({
        type: counter.getType(),
        amount: counter.getAmount(),
        name: counter.getName()
      })),
      attached: includeAttachments ? card.getAttachedEquipmentOrAuras().map(attached => this.toCardDto(attached, false)) : []
    };
  }
  counterType(value) {
    return Object.values(_entities_CounterType__WEBPACK_IMPORTED_MODULE_3__.CounterType).find(type => type === value) ?? _entities_CounterType__WEBPACK_IMPORTED_MODULE_3__.CounterType.OTHER;
  }
  phase(value) {
    return Object.values(_entities_Phase__WEBPACK_IMPORTED_MODULE_4__.Phase).find(phase => phase === value) ?? _entities_Phase__WEBPACK_IMPORTED_MODULE_4__.Phase.UPKEEP;
  }
  toNumber(value) {
    if (value === null || value.trim() === '') {
      return 0;
    }
    const parsed = Number(value);
    return Number.isFinite(parsed) ? parsed : 0;
  }
  static ɵfac = function GameStateApiService_Factory(__ngFactoryType__) {
    return new (__ngFactoryType__ || GameStateApiService)(_angular_core__WEBPACK_IMPORTED_MODULE_6__["ɵɵinject"](_angular_common_http__WEBPACK_IMPORTED_MODULE_7__.HttpClient));
  };
  static ɵprov = /*@__PURE__*/_angular_core__WEBPACK_IMPORTED_MODULE_6__["ɵɵdefineInjectable"]({
    token: GameStateApiService,
    factory: GameStateApiService.ɵfac,
    providedIn: 'root'
  });
}

/***/ },

/***/ 5388
/*!**********************************************!*\
  !*** ./src/services/PlayerSeatApiService.ts ***!
  \**********************************************/
(__unused_webpack_module, __webpack_exports__, __webpack_require__) {

__webpack_require__.r(__webpack_exports__);
/* harmony export */ __webpack_require__.d(__webpack_exports__, {
/* harmony export */   PlayerSeatApiService: () => (/* binding */ PlayerSeatApiService)
/* harmony export */ });
/* harmony import */ var _angular_core__WEBPACK_IMPORTED_MODULE_0__ = __webpack_require__(/*! @angular/core */ 4363);
/* harmony import */ var _AdminApiService__WEBPACK_IMPORTED_MODULE_1__ = __webpack_require__(/*! ./AdminApiService */ 4527);


class PlayerSeatApiService {
  admin;
  constructor(admin) {
    this.admin = admin;
  }
  listSeats() {
    return this.admin.get('/seats');
  }
  setHuman(seat, human) {
    return this.admin.put(`/seats/${seat}/human`, {
      human
    });
  }
  getApiKey(seat) {
    return this.admin.get(`/seats/${seat}/api-key`);
  }
  regenerateApiKey(seat) {
    return this.admin.post(`/seats/${seat}/api-key`);
  }
  static ɵfac = function PlayerSeatApiService_Factory(__ngFactoryType__) {
    return new (__ngFactoryType__ || PlayerSeatApiService)(_angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵinject"](_AdminApiService__WEBPACK_IMPORTED_MODULE_1__.AdminApiService));
  };
  static ɵprov = /*@__PURE__*/_angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵdefineInjectable"]({
    token: PlayerSeatApiService,
    factory: PlayerSeatApiService.ɵfac,
    providedIn: 'root'
  });
}

/***/ },

/***/ 9444
/*!************************************************!*\
  !*** ./src/services/PreparedDeckApiService.ts ***!
  \************************************************/
(__unused_webpack_module, __webpack_exports__, __webpack_require__) {

__webpack_require__.r(__webpack_exports__);
/* harmony export */ __webpack_require__.d(__webpack_exports__, {
/* harmony export */   PreparedDeckApiService: () => (/* binding */ PreparedDeckApiService)
/* harmony export */ });
/* harmony import */ var _angular_core__WEBPACK_IMPORTED_MODULE_0__ = __webpack_require__(/*! @angular/core */ 4363);
/* harmony import */ var _angular_common_http__WEBPACK_IMPORTED_MODULE_1__ = __webpack_require__(/*! @angular/common/http */ 698);


class PreparedDeckApiService {
  http;
  apiUrl = 'http://localhost:8080/api';
  constructor(http) {
    this.http = http;
  }
  listDecks() {
    return this.http.get(`${this.apiUrl}/prepared-decks`);
  }
  getDeckDetails(id) {
    return this.http.get(`${this.apiUrl}/prepared-decks/${id}`);
  }
  updateDeckDetails(id, name, description, cards) {
    return this.http.put(`${this.apiUrl}/prepared-decks/${id}`, {
      name,
      description,
      cards
    });
  }
  getDeckUsage(id) {
    return this.http.get(`${this.apiUrl}/prepared-decks/${id}/usage`);
  }
  deleteDeck(id) {
    return this.http.delete(`${this.apiUrl}/prepared-decks/${id}`);
  }
  getAssignments() {
    return this.http.get(`${this.apiUrl}/game/deck-assignments`);
  }
  saveAssignments(assignments) {
    const body = {
      assignments: assignments.map(({
        playerId,
        preparedDeckId
      }) => ({
        playerId,
        preparedDeckId
      }))
    };
    return this.http.put(`${this.apiUrl}/game/deck-assignments`, body);
  }
  static ɵfac = function PreparedDeckApiService_Factory(__ngFactoryType__) {
    return new (__ngFactoryType__ || PreparedDeckApiService)(_angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵinject"](_angular_common_http__WEBPACK_IMPORTED_MODULE_1__.HttpClient));
  };
  static ɵprov = /*@__PURE__*/_angular_core__WEBPACK_IMPORTED_MODULE_0__["ɵɵdefineInjectable"]({
    token: PreparedDeckApiService,
    factory: PreparedDeckApiService.ɵfac,
    providedIn: 'root'
  });
}

/***/ }

},
/******/ __webpack_require__ => { // webpackRuntimeModules
/******/ var __webpack_exec__ = (moduleId) => (__webpack_require__(moduleId))
/******/ __webpack_require__.O(0, [502], () => (__webpack_exec__(4429)));
/******/ var __webpack_exports__ = __webpack_require__.O();
/******/ }
]);
//# sourceMappingURL=main.js.map