/**
 * 
 */
{
	
  	let pageOrchestrator = new PageOrchestrator(); // main controller
	
	window.addEventListener("load", () => {
	  if (sessionStorage.getItem("username") == null) {
	    window.location.href = "index.html";
	  } else {
	    pageOrchestrator.start(); // initialize the components
	    pageOrchestrator.refresh();
	  } // display initial content
	}, false);
	
	function PageOrchestrator() {
		this.start = function() {
			welcomeMessage = new displayUsername(sessionStorage.getItem('username'));
			welcomeMessage.show();
			
		};
		this.refresh = function () {
			
		};
	}
	
	function displayUsername(username){
		this.usr = username;
		this.show = function(){
			let usernameElement = document.getElementById("loggedUsername");
			usernameElement.textContent = this.usr;
		}
	}
	
	function UserAlbums(){
		this.reset = function(){
			
		};
		this.show = function() {
			
		};
		this.update = function() {
			
		}
	}
	
	/*
	function AlbumsList(){
		
	}
	
	function AlbumDetail(){
		
	}
	
	function ImageDetail(){
		
	}*/
};