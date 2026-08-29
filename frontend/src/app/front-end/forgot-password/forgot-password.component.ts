import {Component, OnInit} from '@angular/core';
import {Router} from '@angular/router';
import {FormBuilder, FormGroup, Validators} from '@angular/forms';
import {CustomValidators} from '../shared/custom-validators/custom-validators';
import {AuthenticateService} from '../shared/services/authenticate.service';
import {AlertService} from '@app/shared/services/alert.service';

@Component({
  selector: 'app-forgot-password',
  templateUrl: './forgot-password.component.html',
  styleUrls: ['./forgot-password.component.css']
})
export class ForgotPasswordComponent implements OnInit {

  forgotPasswordForm: FormGroup;
  submitted: boolean = false;

  constructor(
    private formBuilder: FormBuilder,
    private alertService: AlertService,
    private authService: AuthenticateService,
    private router: Router
  ) {
  }

  ngOnInit() {
    this.forgotPasswordForm = this.formBuilder.group({
      email: ['', [Validators.required, Validators.email, Validators.maxLength(50),
        Validators.pattern('^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$'), CustomValidators.removeSpaces]],
    });
  }

  // forgot user password
  onSubmit() {
    this.submitted = true;
    if (this.forgotPasswordForm.invalid) {
      return;
    }

    this.authService.forgotPassword(this.forgotPasswordForm.value).subscribe((res: any) => {
      if (res.status == 200) {
        this.alertService.getSuccessMessage('Reset password link has been sent to email.');
        this.forgotPasswordForm.reset();
        this.submitted = false;
        this.router.navigate(['/login']);
      }
    })
  }
}
