import {Component, OnInit} from '@angular/core';
import {ActivatedRoute, Router} from '@angular/router';
import {FormBuilder, FormGroup, Validators} from '@angular/forms';
import {CustomValidators} from '../shared/custom-validators/custom-validators';
import {AuthenticateService} from '../shared/services/authenticate.service';
import {AlertService} from '@app/shared/services/alert.service';

@Component({
  selector: 'app-reset-password',
  templateUrl: './reset-password.component.html',
  styleUrls: ['./reset-password.component.css']
})
export class ResetPasswordComponent implements OnInit {

  resetPasswordForm: FormGroup;
  submitted: boolean = false;
  resetToken: null;

  constructor(
    private formBuilder: FormBuilder,
    private alertService: AlertService,
    private authService: AuthenticateService,
    private activeRoute: ActivatedRoute,
    private route: Router
  ) {
  }

  ngOnInit() {
    this.activeRoute.queryParams.subscribe(params => {
      this.resetToken = params.token;
      console.log(this.resetToken);
    });

    this.resetPasswordForm = this.formBuilder.group({
      token: [this.resetToken],
      password: ['', [Validators.required, Validators.minLength(6), Validators.pattern("^(?=.*?[A-Z])(?=.*?[a-z])(?=.*?[0-9])(?=.*?[#?!@$%^&*-]).{6,}$"), CustomValidators.removeSpaces, CustomValidators.isWhitespace, Validators.maxLength(16)]],
      confirmPassword: ['', [Validators.required, CustomValidators.removeSpaces, CustomValidators.isWhitespace]],
    }, {
      validator: CustomValidators.passwordMatchValidator,
    });
  }

  // reset user password
  onSubmit() {
    this.submitted = true;
    if (this.resetPasswordForm.invalid) {
      return;
    }

    this.authService.resetPassword(this.resetPasswordForm.value).subscribe((res: any) => {
      if (res.status == 200) {
        this.alertService.getSuccessMessage('Password reset successfully');
        this.resetPasswordForm.reset();
        this.submitted = false;
        this.route.navigate(['/login']);
      }

    })
  }

}
