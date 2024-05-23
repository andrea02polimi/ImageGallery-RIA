/**
 * 
 */
(function() { // avoid variables ending up in the global scope

  document.getElementById("loginbtn").addEventListener('click', (e) => {
    //var form = e.target.closest("form");
    var form = document.getElementById('inputForm');
    var data = new FormData(form);
	for (var [key, value] of data) {
	    console.log(key, value)
	}
    if (form.checkValidity()) {
      makeCall("POST", 'LoginRIA', form,
        function(x) {
          if (x.readyState == XMLHttpRequest.DONE) {
            var message = x.responseText;
            switch (x.status) {
              case 200:
            	sessionStorage.setItem('username', message);
                window.location.href = "/ProgettoTIW2024-GestioneImmagini-VersioneRIA/home.html";
                break;
              case 400: // bad request
                document.getElementById("errorMsgLogin").textContent = message;
                break;
              case 401: // unauthorized
                  document.getElementById("errorMsgLogin").textContent = message;
                  break;
              case 500: // server error
            	document.getElementById("errorMsgLogin").textContent = message;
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
