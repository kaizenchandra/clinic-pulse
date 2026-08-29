var DISCOVERY_DOCS = ["https://www.googleapis.com/discovery/v1/apis/calendar/v3/rest"];
var SCOPES = "https://www.googleapis.com/auth/calendar";
var data;

function loadPicker(sendData) {
  this.data = sendData;
  gapi.load('auth', {'callback': onAuthApiLoad});
}

function onAuthApiLoad() {
  gapi.auth.authorize(
    {
      'apiKey': 'AIzaSyDyQmDwVqCND94o8Ty2ORWQahmLXnute90',
      'client_id': '312456411033-i1lmlluqs0h747krkc0os5oal0hbjlcf.apps.googleusercontent.com',
      discoveryDocs: DISCOVERY_DOCS,
      scope: SCOPES
    },
    handleAuthResult);
}

function handleAuthResult(authResult) {
  if (authResult && !authResult.error) {
    makeApiCall();
  }
}

function makeApiCall() {
  gapi.client.load('calendar', 'v3', function () {
    var request = gapi.client.calendar.events.insert({
      'calendarId': 'primary',
      'resource': this.data
    });

    request.execute(function (event) {
      if (event.status == 'confirmed') {
        toastr.options = {
          "progressBar": true,
          "preventDuplicates": true,
          "showDuration": "100",
          "hideDuration": "1000",
          "showEasing": "swing",
          "hideEasing": "linear",
          "showMethod": "show",
          "hideMethod": "hide"
        };
        toastr.success('Appointment added to calendar successfully');
      } else {
        toastr.error('Server error');
      }
    });
  });
}
