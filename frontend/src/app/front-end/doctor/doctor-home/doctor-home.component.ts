import {Component, OnInit} from '@angular/core';
import {FormBuilder, FormGroup, Validators} from '@angular/forms';
import {DoctorService} from '../../shared/services/doctor.service';
import {LocationService} from '../../shared/services/location.service';
import {CustomValidators} from '../../shared/custom-validators/custom-validators';
import {AlertService} from '../../../shared/services/alert.service';
import {AuthenticateService} from '../../shared/services/authenticate.service';
import {SpecialityService} from '../../shared/services/speciality.service';
import {InsuranceService} from '../../shared/services/insurance.service';
import {GeocoderService} from '../../shared/services/geocoder.service';
import Swal from 'sweetalert2/dist/sweetalert2.js';

@Component({
  selector: 'app-doctor-home',
  templateUrl: './doctor-home.component.html',
  styleUrls: ['./doctor-home.component.css']
})
export class DoctorHomeComponent implements OnInit {

  personalInfoForm: FormGroup;
  contactForm: FormGroup;
  certificationForm: FormGroup;
  educationForm: FormGroup;
  addressForm: FormGroup;
  submitted: boolean = false;
  contactSubmit: boolean = false;
  certificationSubmit: boolean = false;
  educationSubmit: boolean = false;
  addressSubmit: boolean = false;
  file: any;
  selectedImage: any;
  states: Array<Object> = [];
  countries: Array<Object> = [];
  cities: Array<Object> = [];
  certificates = [];
  educations: Array<Object> = [];
  addresses: Array<Object> = [];
  editCertificates: boolean = false;
  certificateIndex: number;
  editEductions: boolean = false;
  editAddresses: boolean = false;
  dropdownList = [];
  selectedItems = [];
  dropdownSettings = {};
  insurances = [];
  selectedData = [];

  constructor(
    private doctorService: DoctorService,
    private formBuilder: FormBuilder,
    private alertService: AlertService,
    private locationService: LocationService,
    private authenticateService: AuthenticateService,
    public specialityService: SpecialityService,
    private insuranceService: InsuranceService,
    private geocoderService: GeocoderService
  ) {
  }

  ngOnInit() {

    this.insuranceService.getInsurance().subscribe(
      (res: any) => {
        if (res.status == 200) {
          this.insurances = res.body;
          this.insurances = this.insurances.map((oneInsurance) => {
            return Object.assign({value: oneInsurance.id}, {label: oneInsurance.name})
          });
        }
      }
    )
    this.locationService.getCountry().subscribe(
      (res: any) => {
        this.countries = res;
      }
    )
    this.personalInfoForm = this.formBuilder.group({
      image: ['', Validators.required],
      firstName: ['', [Validators.required, CustomValidators.removeSpaces, CustomValidators.isWhitespace, Validators.pattern('[a-zA-Z]+'), Validators.maxLength(10)]],
      middleName: ['', CustomValidators.removeSpaces],
      lastName: ['', [Validators.required, CustomValidators.removeSpaces, CustomValidators.isWhitespace, Validators.pattern('[a-zA-Z]+'), Validators.maxLength(10)]],
      speciality: ['', Validators.required],
      email: ['', [Validators.required, Validators.email, Validators.maxLength(50),
        Validators.pattern("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$"), CustomValidators.removeSpaces, CustomValidators.isWhitespace]],
      phoneNumber: ['', [Validators.required, CustomValidators.removeSpaces, CustomValidators.isWhitespace, Validators.minLength(10), Validators.maxLength(10), Validators.pattern('[0-9]+')]],
      dob: ['', [Validators.required, CustomValidators.removeSpaces, CustomValidators.validateDOB, CustomValidators.isWhitespace, Validators.pattern('^(0[1-9]|1[0-9]|2[0-9]|3[0-1])-(0[1-9]|1[0-2])-((19|20)\\d\\d)$')]],
      doctorInfo: ['', [Validators.required, Validators.pattern("[a-zA-Z][a-zA-Z '.,-]+[a-zA-Z.]$"), Validators.maxLength(200)]]
    });
    this.contactForm = this.formBuilder.group({
      cellphone1: ['', [Validators.required, CustomValidators.removeSpaces, CustomValidators.isWhitespace, Validators.minLength(10), Validators.maxLength(10), Validators.pattern('[0-9]+')]],
      cellphone2: [''],
      email: [''],
      emergencyContact: [''],
      homeContact: ['', [Validators.required, CustomValidators.removeSpaces, CustomValidators.isWhitespace, Validators.minLength(10), Validators.maxLength(10), Validators.pattern('[0-9]+')]],
      otherContact: ['']
    });
    this.certificationForm = this.formBuilder.group({
      certificateFile: ['', Validators.required],
      type: ['', [Validators.required, CustomValidators.removeSpaces, CustomValidators.isWhitespace]],
      issuingAuthority: ['', [Validators.required, CustomValidators.removeSpaces, CustomValidators.isWhitespace]],
      certificationNumber: ['', [Validators.required, CustomValidators.removeSpaces, CustomValidators.isWhitespace, Validators.maxLength(20), Validators.pattern('[0-9]+')]],
      note: ['', Validators.required],
      issueDate: ['', [Validators.required, CustomValidators.removeSpaces, CustomValidators.validateDOB, CustomValidators.isWhitespace, Validators.pattern('^(0[1-9]|1[0-9]|2[0-9]|3[0-1])-(0[1-9]|1[0-2])-((19|20)\\d\\d)$')]],
      expirationDate: ['', [Validators.required, CustomValidators.removeSpaces, CustomValidators.expirationDate, CustomValidators.isWhitespace, Validators.pattern('^(0[1-9]|1[0-9]|2[0-9]|3[0-1])-(0[1-9]|1[0-2])-((19|20)\\d\\d)$')]],
      validationDate: ['', [Validators.required, CustomValidators.removeSpaces, CustomValidators.expirationDate, CustomValidators.isWhitespace, Validators.pattern('^(0[1-9]|1[0-9]|2[0-9]|3[0-1])-(0[1-9]|1[0-2])-((19|20)\\d\\d)$')]],
    });
    this.educationForm = this.formBuilder.group({
      eId: [''],
      degree: ['', Validators.required],
      institution: ['', Validators.required],
      startDate: ['', [Validators.required, CustomValidators.removeSpaces, CustomValidators.validateDOB, CustomValidators.isWhitespace, Validators.pattern('^(0[1-9]|1[0-9]|2[0-9]|3[0-1])-(0[1-9]|1[0-2])-((19|20)\\d\\d)$')]],
      endDate: ['', [Validators.required, CustomValidators.removeSpaces, CustomValidators.validateDOB, CustomValidators.isWhitespace, Validators.pattern('^(0[1-9]|1[0-9]|2[0-9]|3[0-1])-(0[1-9]|1[0-2])-((19|20)\\d\\d)$')]],
      graduated: ['', Validators.required],
      major: ['', Validators.required],
      country: ['USA', Validators.required],
      cityeId: ['', Validators.required],
      state: ['', Validators.required]
    });
    this.addressForm = this.formBuilder.group({
      addressId: [''],
      addressLineOne: ['', [Validators.required, Validators.maxLength(60)]],
      addressLineTwo: ['', [Validators.maxLength(60)]],
      country: ['USA', Validators.required],
      state: ['', Validators.required],
      cityeId: ['', Validators.required],
      zipcode: ['', [Validators.required, Validators.pattern('[0-9]+'), Validators.maxLength(8)]]
    });

    this.getDoctorInfo();
  }

  // Select the insurances
  update(event) {
    this.selectedItems = event;
  }

  // get doctor info
  getDoctorInfo() {
    this.authenticateService.getDoctorInfo().subscribe(
      (res: any) => {
        if (res.status == 200) {
          this.authenticateService.doctorDetails = res.body;
          this.personalInfoForm.patchValue({
            firstName: res.body.firstName,
            middleName: res.body.middleName,
            lastName: res.body.lastName,
            speciality: res.body.speciality,
            email: res.body.email,
            phoneNumber: res.body.phoneNumber,
            dob: res.body.dob,
            doctorInfo: res.body.doctorInfo
          });
          this.contactForm.patchValue({
            cellphone1: res.body.contacts.cellphone1,
            cellphone2: res.body.contacts.cellphone2,
            email: res.body.email,
            emergencyContact: res.body.contacts.emergencyContact,
            homeContact: res.body.contacts.homeContact,
            otherContact: res.body.contacts.otherContact
          });
          if (res.body.certification != null) {
            this.certificates = res.body.certification;
          }
          if (res.body.educations != null) {
            this.educations = res.body.educations;
          }
          if (res.body.addresses) {
            this.addresses = res.body.addresses;
          }
          // Getting the selected Insurances
          if (res.body.insurances != null) {
            var promise = new Promise((resolve) => {
              setTimeout(() => {
                this.selectedData = res.body.insurances.map((oneInsurance) => {
                  return oneInsurance.id;
                });
                resolve();
              }, 1000);
            });
          }

        } else {
          this.alertService.getErrorMessage('Server error');
        }
      }
    )
  }

  // update personal details
  onSubmit() {
    this.submitted = true;
    if (this.personalInfoForm.value.middleName == '') {
      delete (this.personalInfoForm.value.middleName);
    }
    if (this.personalInfoForm.invalid) {
      return;
    }
    if (this.selectedImage == undefined) {
      return;
    }
    this.doctorService.updateProfile(this.personalInfoForm.value).subscribe(
      (res: any) => {
        if (res.status == 200) {
          this.authenticateService.doctorDetails = res.body;
          let formData = new FormData();
          formData.append('image', this.selectedImage);
          this.doctorService.uploadImage(formData).subscribe((res: any) => {
            this.alertService.getSuccessMessage('Profile updated successfully');
            this.getDoctorInfo();
          })
        } else {
          this.alertService.getErrorMessage('Profile not updated');
        }
      }
    )
  }

  // update contact details
  onContactSubmit() {
    this.contactSubmit = true;
    if (this.contactForm.invalid) {
      return;
    }
    this.doctorService.updateContact(this.contactForm.value).subscribe(
      (res: any) => {
        if (res.status == 202) {
          this.alertService.getSuccessMessage('Contact updated successfully');
        } else {
          this.alertService.getErrorMessage('Contact not updated');
        }
      }
    )
  }

  // select file for certificate
  onFileChange(event) {
    if (event.target.files[0].type == 'image/png' || event.target.files[0].type == 'image/jpeg' || event.target.files[0].type == 'image/jpg' || event.target.files[0].type == 'application/pdf') {
      this.file = event.target.files[0];
    } else {
      this.certificationForm.patchValue({
        certificateFile: ''
      });
      this.alertService.getErrorMessage('Please select jpg, png, jpeg or pdf file');
    }
  }

  // select Profile image of doctor
  profileImage(event) {
    if (event.target.files && event.target.files.length > 0) {
      if (event.target.files[0].type == 'image/png' || event.target.files[0].type == 'image/jpeg' || event.target.files[0].type == 'image/jpg') {
        this.selectedImage = event.target.files[0];
      } else {
        this.personalInfoForm.patchValue({
          image: ''
        });
        this.alertService.getErrorMessage('Please select jpg, png or jpeg file');
      }
    }
  }

  // add or update certificate details
  onCertificateSubmit() {
    this.certificationSubmit = true;
    if (this.certificationForm.invalid) {
      return;
    }
    if (this.file == undefined) {
      return;
    }
    let formData = new FormData();
    if (this.file != null) {
      formData.append('certificateFile', this.file);
    }
    formData.append('type', this.certificationForm.value.type);
    formData.append('issuingAuthority', this.certificationForm.value.issuingAuthority);
    formData.append('certificationNumber', this.certificationForm.value.certificationNumber);
    formData.append('note', this.certificationForm.value.note);
    formData.append('issueDate', this.certificationForm.value.issueDate);
    formData.append('expirationDate', this.certificationForm.value.expirationDate);
    formData.append('validationDate', this.certificationForm.value.validationDate);
    this.doctorService.updateCertificate(formData).subscribe(
      (res: any) => {
        if (res.status == 201) {
          this.alertService.getSuccessMessage('Certificate updated successfully');
          this.certificationSubmit = false;
          this.certificationForm.reset();
          this.getDoctorInfo();
        } else {
          this.alertService.getErrorMessage('Certificate not updated');
        }
      }
    )
  }

  // add or update education details of doctor
  onEducationSubmit() {
    this.educationSubmit = true;
    if (this.educationForm.invalid) {
      return;
    }
    this.doctorService.updateEducation(this.educationForm.value).subscribe(
      (res: any) => {
        if (res.status == 200) {
          this.alertService.getSuccessMessage('Education details updated');
          this.educationSubmit = false;
          this.editEductions = false;
          this.educationForm.reset();
          this.getDoctorInfo();
        } else {
          this.alertService.getErrorMessage('Education details not updated');
        }
      }
    )
  }

  // add or update address
  onAddressSubmit() {
    if (this.addresses.length == 2 && !this.editAddresses) {
      this.alertService.getErrorMessage('You can not add more than two address');
      return;
    }
    this.addressSubmit = true;
    if (this.addressForm.invalid) {
      return;
    }
    this.geocoderService.getLocation(this.addressForm.value).subscribe(
      (res: any) => {
        if (res.body.status == "OK") {
          this.addressForm.value.latitude = res.body.results[0].geometry.location.lat;
          this.addressForm.value.longitude = res.body.results[0].geometry.location.lng;
          this.doctorService.addAddress(this.addressForm.value).subscribe(
            (res: any) => {
              if (res.status == 200) {
                this.alertService.getSuccessMessage('Address updated successfully');
                this.editAddresses = false;
                this.addressSubmit = false;
                this.addressForm.reset();
                this.getDoctorInfo();
              }
            })
        } else {
          this.alertService.getErrorMessage('Address not found');
        }
      }
    )
  }

  // get states
  getStates(country) {

    this.locationService.getState(country).subscribe(
      (res: any) => {
        this.states = res;
      }
    )
  }

  // get cities
  getCities(state, data) {
    console.log(data);
    if (data == 'education') {
      this.educationForm.patchValue({
        cityeId: ''
      })
    } else {
      this.addressForm.patchValue({
        cityeId: ''
      })
    }
    this.locationService.getCity(state).subscribe(
      (res: any) => {
        this.cities = res;
      }
    )
  }

  // edit certificate of doctor
  editCertificate(certificate) {
    this.certificationForm.patchValue({
      certificateFile: '',
      type: certificate.type,
      issuingAuthority: certificate.issuingAuthority,
      certificationNumber: certificate.certificationNumber,
      note: certificate.note,
      issueDate: certificate.issueDate,
      expirationDate: certificate.expirationDate,
      validationDate: certificate.validationDate
    });
    this.editCertificates = true;
  }

  // edit education of doctor
  editEducation(education, data) {
    this.getStates(education.countryCode);
    this.getCities(education.stateCode, data);
    this.educationForm.patchValue({
      eId: education.eId,
      degree: education.degree,
      institution: education.institution,
      startDate: education.startDate,
      endDate: education.endDate,
      graduated: education.graduated,
      major: education.major,
      country: education.countryCode,
      state: education.stateCode,
      cityeId: education.cityeId
    });
    this.editEductions = true;
  }

  // edit address of doctor
  editAddress(address, data) {
    this.getStates(address.countryCode);
    this.getCities(address.stateCode, data);
    this.addressForm.patchValue({
      addressId: address.addressId,
      addressLineOne: address.addressLineOne,
      addressLineTwo: address.addressLineTwo,
      country: address.countryCode,
      state: address.stateCode,
      cityeId: address.cityeId,
      zipcode: address.zipcode,
    });
    this.editAddresses = true;
  }

  // delete certificate detail of doctor
  deleteCertificate(certificate, index) {
    Swal.fire({
      title: 'Are you want to delete this record?',
      icon: 'warning',
      showCancelButton: true,
      confirmButtonText: 'Delete',
      cancelButtonText: 'Cancel'
    }).then((result) => {
      if (result.value) {
        this.doctorService.deleteCertificate(certificate.eId).subscribe(
          (res: any) => {
            if (res.status == 200) {
              this.alertService.getSuccessMessage('Certificate details deleted successfully');
              this.certificates.splice(index, 1);
            }
          }
        )
      }
    })
  }

  // delete education detail of docotor
  deleteEducation(education, index) {
    Swal.fire({
      title: 'Are you want to delete this education record?',
      icon: 'warning',
      showCancelButton: true,
      confirmButtonText: 'Delete',
      cancelButtonText: 'Cancel'
    }).then((result) => {
      if (result.value) {
        this.doctorService.deleteEducation(education.eId).subscribe(
          (res: any) => {
            if (res.status == 200) {
              this.alertService.getSuccessMessage('Education details deleted successfully');
              this.educations.splice(index, 1);
            }
          }
        )
      }
    })
  }

  // set primary address for doctor
  setPrimaryAddress(address) {
    Swal.fire({
      title: 'Are you want to set this primary address?',
      icon: 'warning',
      showCancelButton: true,
      confirmButtonText: 'Yes, change it!',
      cancelButtonText: 'No, keep it'
    }).then((result) => {
      if (result.value) {
        this.doctorService.setAddress(address.addressId).subscribe(
          (res: any) => {
            if (res.status == 200) {
              this.alertService.getSuccessMessage('Primary address set successfully');
              this.getDoctorInfo();
            }
          }
        )
      } else {
        this.getDoctorInfo();
      }
    })
  }

  // Reset Data on tab change
  tabData() {
    this.certificationForm.reset();
    this.educationForm.reset();
    this.addressForm.reset();
    this.editCertificates = false;
    this.editEductions = false;
    this.editAddresses = false;
  }

  // Update insurance details
  selectInsurance() {
    if (this.selectedItems.length == 0) {
      this.alertService.getErrorMessage('Please select insurance first');
      return;
    } else {
      let data = this.selectedItems.map((oneItem) => {
        return Object.assign({id: oneItem})
      });
      this.insuranceService.postInsurance(data).subscribe(
        (res: any) => {
          if (res.status == 200) {
            this.alertService.getSuccessMessage('Insurance details updated successfully');
          }
        }
      )
    }
  }
}
