/**
 * 
 */

	function makeCall(method, url, formElement, cback, reset = true) {
	    var req = new XMLHttpRequest(); // visible by closure
	    req.onreadystatechange = function() {
	      cback(req)
	    }; // closure
	    req.open(method, url);
	    if (formElement == null) {
	      req.send();
	      console.log("form elemnt null");
	    } else {
			var data = new FormData(formElement);
			for (var [key, value] of data) {
			    console.log(key, value)
			}
	      	req.send(new FormData(formElement));
	      	console.log("form element not null ", new FormData(formElement));
	    }
	    if (formElement !== null && reset === true) {
	      formElement.reset();
	    }
	  }
