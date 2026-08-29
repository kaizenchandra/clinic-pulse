import {Injectable} from '@angular/core';
import {HttpEvent, HttpHandler, HttpInterceptor, HttpRequest} from '@angular/common/http';
import {Observable} from 'rxjs';

@Injectable()
export class JwtInterceptor implements HttpInterceptor {
  constructor() {
  }

  intercept(request: HttpRequest<any>, next: HttpHandler): Observable<HttpEvent<any>> {

    let currentUser = JSON.parse(localStorage.getItem('currentUser'));
    const api = 'https://maps.googleapis.com/maps/api/geocode/';
    if (currentUser && currentUser.token && (api != request.url.slice(0, 45))) {
      const cloned = request.clone({
        setHeaders: {
          Authorization: `${currentUser.token}`,
        }
      })
      return next.handle(cloned);
    }
    return next.handle(request);
  }
}
