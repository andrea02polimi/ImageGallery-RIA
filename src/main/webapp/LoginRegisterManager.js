//quando ricarico la pagina ripulisco tutti i campi
window.addEventListener("load", () => {
  let username = document.getElementById('registerUsername');
  let email = document.getElementById('registerInputEmail');
  let password = document.getElementById('registerPassword');
  let repeatPassword = document.getElementById('registerRepeatPassword');

  let loginUsername = document.getElementById('loginUsername');
  let loginPass = document.getElementById('loginPass');

  username.value = '';
  email.value = '';
  password.value = '';
  repeatPassword.value = '';

  loginUsername.value = '';
  loginPass.value = '';

}, false);

(function() { // avoid variables ending up in the global scope

  document.getElementById("login-button").addEventListener('click', (e) => {
    e.preventDefault();

    let form = document.getElementById("loginForm");

    let username = document.getElementById('loginUsername');
    let password = document.getElementById('loginPass');

    let formData = null;
    if(username!=null && password!=null){
      // Salvo i valori dei campi del form
      formData = {
        username: username.value,
        password: password.value
      };
    }


    if (form.checkValidity()) {
      makeCall("POST", 'Login', form,
          function(req) {
            if (req.readyState === XMLHttpRequest.DONE) {
              let message = req.responseText;

              switch (req.status) {
                case 200:
                  sessionStorage.setItem('username', message);
                  window.location.href = "home.html";
                  break;
                case 400: // bad request
                  document.getElementById("LoginErrormessage").textContent = message;
                  document.getElementById("LoginErrormessage").hidden = false;
                  if(formData!==null){
                    // Ripristina i valori dei campi del form
                    username.value = formData.username;
                    password.value = formData.password;
                  }
                  break;
                case 401: // unauthorized
                  document.getElementById("LoginErrormessage").textContent = message;
                  document.getElementById("LoginErrormessage").hidden = false;
                  if(formData!==null){
                    // Ripristina i valori dei campi del form
                    username.value = formData.username;
                    password.value = formData.password;
                  }
                  break;
                case 500: // server error
                  document.getElementById("LoginErrormessage").textContent = message;
                  document.getElementById("LoginErrormessage").hidden = false;
                  if(formData!==null){
                    // Ripristina i valori dei campi del form
                    username.value = formData.username;
                    password.value = formData.password;
                  }
                  break;
              }
            }
          }
      );
    } else {
      form.reportValidity();
    }
  });
})();

(function() {

  document.getElementById("registerbtn").addEventListener('click', (e) => {
    e.preventDefault();

    let form = document.getElementById("registerForm");


    let username = document.getElementById('registerUsername');
    let email = document.getElementById('registerInputEmail');
    let password = document.getElementById('registerPassword');
    let repeatPassword = document.getElementById('registerRepeatPassword');


    let formData = null;
    if(username!==null && email!==null && password!==null && repeatPassword!=null ){
      // Salvo i valori dei campi del form
      formData = {
        username: username.value,
        email: email.value,
        password: password.value,
        repeatPassword: repeatPassword.value
      };

      repeatPassword.setCustomValidity("");
      email.setCustomValidity("");
      const regex = new RegExp("^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$");
      if(!regex.exec(email.value)){
        email.setCustomValidity("Wrong email format");
        form.reportValidity();
        return false;
      }
      if(password.value!==repeatPassword.value){
        repeatPassword.setCustomValidity("The two passwords must be identical");
        form.reportValidity();
        return false;
      }
    }


    if (form.checkValidity()) {
      makeCall("POST", 'Register', form,
          function(req) {
            if (req.readyState === XMLHttpRequest.DONE) {
              let message = req.responseText;

              switch (req.status) {
                case 200:
                  sessionStorage.setItem('username', message);
                  window.location.href = "home.html";
                  break;
                case 400: // bad request
                  document.getElementById("RegisterErrormessage").textContent = message;
                  document.getElementById("RegisterErrormessage").hidden = false;

                  if(formData!==null){
                    // Ripristina i valori dei campi del form
                    username.value = formData.username;
                    email.value = formData.email;
                    password.value = formData.password;
                    repeatPassword.value = formData.repeatPassword;
                  }
                  break;
                case 500: // server error
                  document.getElementById("RegisterErrormessage").textContent = message;
                  document.getElementById("RegisterErrormessage").hidden = false;
                  break;
              }
            }
          }
      );
    } else {
      form.reportValidity();
    }
  });
})();
