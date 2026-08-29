import {Injectable} from '@angular/core';
import {HttpClient, HttpHeaders} from '@angular/common/http';

const httpOptions = {
  headers: new HttpHeaders({'Content-Type': 'application/json'})
};

@Injectable({
  providedIn: 'root'
})
export class GoogleCalendarService {

  constructor(private http: HttpClient) {
  }

  getCalendar() {
    let data = {
      client_id: '312456411033-i1lmlluqs0h747krkc0os5oal0hbjlcf.apps.googleusercontent.com',
      "end": {
        date: "2020-01-25"
      },
      "start": {
        date: "2020-01-24"
      },
      "description": "APPOINTMENT"
    }
    return this.http.get('https://www.googleapis.com/auth/calendar.events', httpOptions);
  }
}
