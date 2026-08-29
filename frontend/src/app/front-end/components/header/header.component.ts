import {Component, OnInit} from '@angular/core';
import {Observable} from 'rxjs';
import {AuthenticateService} from '../../shared/services/authenticate.service';
import {Router} from '@angular/router';

@Component({
  selector: 'app-header',
  templateUrl: './header.component.html',
  styleUrls: ['./header.component.css']
})
export class HeaderComponent implements OnInit {

  isLoggedIn: Observable<boolean>;
  showLogout: boolean = false;

  // image:string;

  constructor(
    private authService: AuthenticateService,
    private router: Router,
  ) {
  }

  ngOnInit() {
    this.isLoggedIn = this.authService.isLoggedIn;
    this.isLoggedIn.subscribe((data: boolean) => {
      this.showLogout = !data;
    });
    // if(this.authService.doctorDetails) {
    //     this.image = environment.appUrl + this.authService.doctorDetails['imagePath'];
    // } else {
    //     if(this.authService.patientDetails) {
    //         this.image = environment.appUrl + this.authService.patientDetails['profile']['imagePath'];
    //     }
    // }
  }

  onLogout() {
    this.authService.logout();
    this.router.navigate(['/login']);
  }

}
