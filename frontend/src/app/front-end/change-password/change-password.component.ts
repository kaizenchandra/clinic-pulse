import {Component, OnInit} from '@angular/core';
import {FormBuilder, FormGroup, Validators} from '@angular/forms';
import {CustomValidators} from '../shared/custom-validators/custom-validators';
import {AuthenticateService} from '../shared/services/authenticate.service';
import {AlertService} from '@app/shared/services/alert.service';

@Component({
  selector: 'app-change-password',
  templateUrl: './change-password.component.html',
  styleUrls: ['./change-password.component.css']
})
export class ChangePasswordComponent implements OnInit {

  changePasswordForm: FormGroup;
  submitted: boolean = false;

  constructor(
    private formBuilder: FormBuilder,
    private alertService: AlertService,
    private authService: AuthenticateService
  ) {
  }

  ngOnInit() {
    this.changePasswordForm = this.formBuilder.group({
      oldPassword: ['', [Validators.required, Validators.minLength(6), Validators.pattern("^(?=.*?[A-Z])(?=.*?[a-z])(?=.*?[0-9])(?=.*?[#?!@$%^&*-]).{6,}$"), CustomValidators.removeSpaces, CustomValidators.isWhitespace, Validators.maxLength(16)]],
      password: ['', [Validators.required, Validators.minLength(6), Validators.pattern("^(?=.*?[A-Z])(?=.*?[a-z])(?=.*?[0-9])(?=.*?[#?!@$%^&*-]).{6,}$"), CustomValidators.removeSpaces, CustomValidators.isWhitespace, Validators.maxLength(16)]],
      confirmPassword: ['', [Validators.required, CustomValidators.removeSpaces, CustomValidators.isWhitespace]],
    }, {
      validator: CustomValidators.passwordMatchValidator,
    })
  }

  // Change user password
  onSubmit() {
    this.submitted = true;
    if (this.changePasswordForm.invalid) {
      return;
    }
    this.authService.changePassword(this.changePasswordForm.value).subscribe((res: any) => {
      if (res.status == 200) {
        this.alertService.getSuccessMessage('New password updated successfully');
        this.changePasswordForm.reset();
        this.submitted = false;
      } else {
        this.alertService.getErrorMessage('password not updated');
      }
    });
  }
}
