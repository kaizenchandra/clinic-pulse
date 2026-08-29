import {Component, OnInit} from '@angular/core';
import {FormBuilder, FormGroup, Validators} from '@angular/forms';
import {Router} from '@angular/router';
import {AuthenticateService} from '../shared/services/authenticate.service';
import {AlertService} from '../../shared/services/alert.service';
import {CustomValidators} from '../shared/custom-validators/custom-validators';
import {AuthService, FacebookLoginProvider, GoogleLoginProvider} from 'angular-6-social-login';

@Component({
  selector: 'app-login',
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.css']
})

export class LoginComponent implements OnInit {

  loginForm: FormGroup;
  submitted = false;
  accountType: string = 'PATIENT';
  showTemplate: string;
  login = 'Login';

  constructor(
    private formBuilder: FormBuilder,
    private router: Router,
    private alertService: AlertService,
    private authService: AuthenticateService,
    private socialAuthService: AuthService
  ) {
  }

  ngOnInit() {
    let userRole = JSON.parse(localStorage.getItem('role'));
    if (localStorage.getItem('currentUser') && userRole.role == 'DOCTOR') {
      this.router.navigate(['/doctor/home']);
    }
    if (localStorage.getItem('currentUser') && userRole.role == 'PATIENT') {
      this.router.navigate(['/patient/home']);
    }
    this.loginForm = this.formBuilder.group({
      email: ['', [Validators.required, Validators.email, Validators.maxLength(50),
        Validators.pattern('^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$'), CustomValidators.removeSpaces]],
      password: ['', [Validators.required, Validators.minLength(6), Validators.maxLength(16), Validators.pattern("^(?=.*?[A-Z])(?=.*?[a-z])(?=.*?[0-9])(?=.*?[#?!@$%^&*-]).{6,}$"), CustomValidators.removeSpaces]],
    })
  }

  /*---------------------Login Method Start-----------------------------------------*/
  onSubmit() {
    this.submitted = true;
    if (this.loginForm.invalid) {
      return;
    }
    this.loginForm.value['role'] = this.accountType;
    this.authService.login(this.loginForm.value).subscribe(
      (res: any) => {
        if (res.status == 200) {
          this.alertService.getSuccessMessage('Login successfully');
          if (res.body.role == 'PATIENT') {
            this.router.navigate(['/patient/home']);
          } else {
            this.router.navigate(['/doctor/home']);
          }
        } else {
          this.alertService.getErrorMessage('Some thing went wrong');
        }
      }
    )
  }

  /*---------------------Login Method End-----------------------------------------*/

  /*-------Set User Type--------------------------------------------------------*/
  userRole(type) {
    this.accountType = type;
    if (this.accountType == 'DOCTOR') {
      this.showTemplate = 'pageOne';
      this.loginForm.reset();
      this.submitted = false;
    } else {
      this.loginForm.reset();
      this.submitted = false;
    }
  }

  /*-------Set User Type End----------------------------------------------------*/

  /*------------------Google Login---------------------------------------------*/
  socialSignIn(socialPlatform: string) {
    console.log(socialPlatform);
    let socialPlatformProvider;
    if (socialPlatform == "facebook") {
      socialPlatformProvider = FacebookLoginProvider.PROVIDER_ID;
    } else if (socialPlatform == "google") {
      socialPlatformProvider = GoogleLoginProvider.PROVIDER_ID;
    }
    this.socialAuthService.signIn(socialPlatformProvider).then((res) => {
      let sendData = {
        'name': res.name,
        'email': res.email,
        'imageUrl': res.image,
        'role': this.accountType
      }
      this.authService.socialLogin(sendData).subscribe(
        (res: any) => {
          if (res.status == 200) {
            this.alertService.getSuccessMessage('Login Successfully');
            if (res.body.role == 'PATIENT') {
              this.router.navigate(['/patient/home']);
            }
          }
        }
      )
    })
  }
}
