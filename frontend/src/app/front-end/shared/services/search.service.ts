import {Injectable} from '@angular/core';
import {GeocoderService} from './geocoder.service';
import {AlertService} from '../../../shared/services/alert.service'

@Injectable({
  providedIn: 'root'
})
export class SearchService {

  queryParams;

  constructor(
    private alertService: AlertService,
    private geoCoderService: GeocoderService
  ) {
  }

  onSearch(data) {
    let sendData = {};
    if (data.field1 != '') {
      Object.assign(sendData, {'field1': data.field1});
    }
    if (data.field3 != '') {
      Object.assign(sendData, {'field3': data.field3});
    }
    if (data.field2 != '' && data.field2 != undefined) {
      console.log(data.field2)
      this.geoCoderService.getZipLocation(data.field2).subscribe(
        (res: any) => {
          if (res.body.status == 'OK') {
            Object.assign(sendData, {'field2': data.field2});
            Object.assign(sendData, {'lat': res.body.results[0].geometry.location.lat});
            Object.assign(sendData, {'lng': res.body.results[0].geometry.location.lng});
            this.queryParams = window.btoa(JSON.stringify(sendData));
          } else {
            this.alertService.getErrorMessage('Zip code not found');
          }
        }
      )
    } else {
      this.queryParams = window.btoa(JSON.stringify(sendData));
    }
  }

  getData() {
    return this.queryParams;
  }
}
