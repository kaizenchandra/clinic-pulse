import {Injectable} from '@angular/core';
import {HttpClient, HttpHeaders, HttpResponse} from '@angular/common/http';
import {environment} from "../../../../environments/environment";
import {Observable} from 'rxjs';

declare var $: any;

const httpOptions = {
  headers: new HttpHeaders({'Content-Type': 'application/json'})
};

@Injectable({
  providedIn: 'root'
})

export class HomeService {

  constructor(
    private http: HttpClient
  ) {
  }

  /*---------------------------------------Search Doctor start---------------------------------------------------- */
  searchData(data): Observable<HttpResponse<Object>> {
    return this.http.post<HttpResponse<Object>>(environment.appUrl + '/search?' + $.param(data), {observe: 'response'});
  }

  /*---------------------------------------Search Doctor end---------------------------------------------------- */

}
