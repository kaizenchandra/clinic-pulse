import {Injectable} from '@angular/core';
import {HttpEvent, HttpHandler, HttpInterceptor, HttpRequest} from '@angular/common/http';
import {Observable, throwError} from 'rxjs';
import {catchError} from 'rxjs/operators';
import {Router} from '@angular/router';
import {AlertService} from '../services/alert.service';
import {NgxSpinnerService} from "ngx-spinner";

@Injectable()
export class ErrorInterceptor implements HttpInterceptor {
  constructor(
    private router: Router,
    private alertService: AlertService,
    private spinnerService: NgxSpinnerService
  ) {
  }

  intercept(request: HttpRequest<any>, next: HttpHandler): Observable<HttpEvent<any>> {
    return next.handle(request).pipe(catchError(err => {
      if (err.status === 401) {
        console.log(err);
        this.alertService.getErrorMessage(err.error['errors']);
        this.router.navigate(['/login']);
        localStorage.removeItem('currentUser');
        localStorage.removeItem('role');
      }
      if (err.status == 400) {
        this.alertService.getErrorMessage(err.error);
      }
      if (err.status == 403) {
        this.alertService.getErrorMessage(err.error.errors);
      }
      if (err.status == 404) {
        this.alertService.getErrorMessage(err.error.errors[0]);
      }
      this.spinnerService.hide();
      const error = err.error.message || err.statusText;
      return throwError(error);
    }))
  }
}
