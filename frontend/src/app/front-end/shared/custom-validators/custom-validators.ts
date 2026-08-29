import {AbstractControl, FormControl} from '@angular/forms';

export class CustomValidators {

  static passwordMatchValidator(control: AbstractControl) {
    const password: string = control.get('password').value; // get password from our password form control
    const confirmPassword: string = control.get('confirmPassword').value; // get password from our confirmPassword form control
    // compare is the password math
    if (password !== confirmPassword) {
      // if they don't match, set an error in our confirmPassword form control
      control.get('confirmPassword').setErrors({NoPassswordMatch: true});
    }
  }

  // Remove white spaces

  static removeSpaces(control: FormControl) {
    if (control && control.value) {
      let removedSpaces = control.value.split(' ').join('');
      control.value !== removedSpaces && control.setValue(removedSpaces);
    }
  }

  static isWhitespace(control: AbstractControl) {
    const isWhitespace = (control.value || '').trim().length === 0;
    const isValid = !isWhitespace;
    return isValid ? null : {'whitespace': true};
  }

  static validateDOB(control: AbstractControl) {
    let dobYear = (control.value);
    let currentYear = new Date().getFullYear();
    if (dobYear != null) {
      if ((dobYear.slice(6)) > currentYear) {
        return {'yearError': true};
      } else {
        return null;
      }
    }

  }

  static expirationDate(control: AbstractControl) {
    let dobYear = (control.value);
    let currentYear = new Date().getFullYear();
    if (dobYear != null) {
      if ((dobYear.slice(6)) < currentYear) {
        return {'yearError': true};
      } else {
        return null;
      }
    }

  }

  static date(control: AbstractControl) {
    let dobYear = (control.value);
    let currentYear = new Date().getFullYear();
    if (dobYear != null) {
      if ((dobYear.slice(6)) != currentYear) {
        return {'yearError': true};
      } else {
        return null;
      }
    }

  }
}
