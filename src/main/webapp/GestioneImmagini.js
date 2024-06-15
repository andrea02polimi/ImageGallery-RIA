{
    let pageOrchestrator = new PageOrchestrator();
    let welcomeMessage;
    let myAlbumsList;
    let otherAlbumsList;
    let albumDetails;
    let selectedAlbum = null;
    let selectedAlbumId = -1;
    let selectedImage;
    let formButtonOrchestrator;
    let startIndexBkp;
    let mine;
    let firstTime = true;

    window.addEventListener("load", () => {
        if (sessionStorage.getItem("username") == null || sessionStorage.getItem("username") === "") {
            window.location.href = "index.html"; //redirect
        } else {
            pageOrchestrator.start(); // initialize the components
            pageOrchestrator.refresh();// display initial content
        }
    }, false);

    function PageOrchestrator(){
        this.start = function () {
            document.getElementById("alertWindow").setAttribute("hidden", true);
            document.getElementById("updateOrderButton").setAttribute("hidden", true);
            const closeAlertButton = document.getElementById('closeAlertButton');
            closeAlertButton.addEventListener('click', function() {
                this.parentElement.setAttribute('hidden', 'true');
            });
            welcomeMessage = new DisplayUsername(sessionStorage.getItem('username'));
            myAlbumsList = new GetAlbumList(document.getElementById("myAlbumsList"));
            otherAlbumsList = new GetAlbumList(document.getElementById("otherAlbumsList"));
            formButtonOrchestrator = new FormButtonOrchestrator(
                document.getElementById("createAlbumButton"),
                document.getElementById('loadImageButton'),
                document.getElementById('addCommentButton'),
                document.getElementById('deleteImageButton'),
                document.getElementById('returnDefaultOrderButton')
            );
            albumDetails = new AlbumDetails(
                document.getElementById("albumName"),
                document.getElementById("fiveImages"),
                document.getElementById("precButton"),
                document.getElementById("succButton"),
                document.getElementById("myModal"),
                document.getElementsByClassName("close")[0],
                document.getElementById("modalImage"),
                document.getElementById("commentList"),
                document.getElementById("imageToAddContainer")
            );

            formButtonOrchestrator.launch();

            document.getElementById("precButton").addEventListener('click', (e) => {
                showAlert("Please select an album before!!");
            });
            document.getElementById("succButton").addEventListener('click', (e) => {
                showAlert("Please select an album before!!");
            });
        };

        this.refresh = function () {
            document.getElementById('containerToHideInitially').style.display="none";

            welcomeMessage.show();
            myAlbumsList.show("myAlbums");
            otherAlbumsList.show("otherAlbums");
        };
    }

    function DisplayUsername(username){
        this.usr = username;
        this.show = function(){
            let usernameElement = document.getElementById("loggedUsername");
            usernameElement.textContent = this.usr;
        }
    }

    function GetAlbumList(albumList) {
        this.albumList = albumList;
        this.show = function(owner){
            var self = this;
            if(owner !== "otherAlbums"){
                owner = "";
                mine = true;
            }else{
                mine = false;
            }
            makeCall("GET", "GetAlbums?" + owner, null, function (req){
                if(req.readyState === 4){
                    var message = req.responseText;
                    if(req.status === 200) {
                        var albumsList = JSON.parse(message);
                        self.update(albumsList);
                    }else if (req.status === 403) {
                        window.location.href = req.getResponseHeader("Location");
                        window.sessionStorage.removeItem('username');
                    }
                    else {
                        showAlert("Error while getting your albums");
                    }
                }
            })
        }

        this.update = function (albums) {
            this.albumList.innerHTML = "";

            albums.forEach(function(album) {
                let row = document.createElement("li");
                row.className = "list-group-item list-group-item-action";

                let link = document.createElement("a");
                link.textContent = album.title;

                link.setAttribute('idAlbum', album.idAlbum);
                row.addEventListener("click", (e) => {

                    if (selectedAlbum) {
                        selectedAlbum.classList.remove("active");
                    }
                    // Aggiorna l'elemento selezionato con quello appena cliccato
                    selectedAlbum = row;
                    selectedAlbumId = album.idAlbum;

                    // Aggiunge la classe 'active' all'elemento appena cliccato
                    row.classList.add("active");

                    if(mine){
                        document.getElementById('toBeInvisible').style.display="block";
                        document.getElementById('deleteImageButton').style.display="block";
                    }else{
                        document.getElementById('toBeInvisible').style.display="none";
                        document.getElementById('myImagedOrdinabili').innerHTML = "";
                        document.getElementById('deleteImageButton').style.display="none";
                    }

                    if(firstTime){
                        document.getElementById('deleteItAfterSelectAlbum').remove();
                    }
                    firstTime = false;

                    albumDetails.show(link.getAttribute("idAlbum"));
                }, false);

                row.appendChild(link);
                albumList.appendChild(row);
            });
        }
    }

    function AlbumDetails(
        albumTitle,
        fiveImages,
        precButton,
        succButton,
        modal,
        span,
        modalImage,
        commentList,
        imageToAddContainer
    ){
        this.albumTitle = albumTitle;
        this.fiveImages = fiveImages;
        this.precButton = precButton;
        this.succButton = succButton;
        this.thumbnails = [];
        this.modal = modal;
        this.span = span;
        this.modalImage = modalImage;
        this.commentList = commentList;
        this.imageToAddContainer = imageToAddContainer;

        this.show = function (idAlbum) {

            var self = this;
            this.thumbnails = [];
            makeCall("GET", "GetAlbumDetails?idAlbum="+idAlbum, null,function (req){
                if(req.readyState === 4){
                    var message = req.responseText;
                    if (req.status === 200) {
                        var albumDetails = JSON.parse(message);
                        for (let i = 0; i < albumDetails.albumImages.length; i++) {
                            let img = new Image();
                            img.src = "GetImage?imagePath=" + encodeURIComponent(albumDetails.albumImages[i].path);
                            img.idImage = albumDetails.albumImages[i].idImage;
                            img.title = albumDetails.albumImages[i].title;
                            img.description = albumDetails.albumImages[i].description;
                            img.user = albumDetails.albumImages[i].user;
                            img.date = albumDetails.albumImages[i].date;
                            img.comments = albumDetails.comments[i];
                            self.thumbnails.push(img);
                        }

                        if(selectedAlbumId === idAlbum){
                            self.update(albumDetails,startIndexBkp);
                        }else{
                            self.update(albumDetails, 0);
                        }

                    }else if (req.status === 403) {
                        window.location.href = req.getResponseHeader("Location");
                        window.sessionStorage.removeItem('username');
                    } else {
                        showAlert(message + "Please select a valid album!");

                        self.fiveImages.innerHTML = "";
                        self.albumTitle.innerHTML = "";
                        self.imageToAddContainer.innerHTML = "";
                        document.getElementById('myImagedOrdinabili').innerHTML = "";

                        succButton.classList.add('invisible');

                        // Rimuovo qualsiasi ascoltatore di eventi precedente
                        let new_succButton = succButton.cloneNode(true);
                        succButton.parentNode.replaceChild(new_succButton, succButton);
                        succButton = new_succButton;

                        // Aggiungo l'ascoltatore di eventi per mostrare un messaggio di allerta
                        succButton.addEventListener('click', (e) => {
                            showAlert("No more images to show!!");
                        });

                        precButton.classList.add('invisible');

                        // Rimuovo qualsiasi ascoltatore di eventi precedente
                        let new_precButton = precButton.cloneNode(true);
                        precButton.parentNode.replaceChild(new_precButton, precButton);
                        precButton = new_precButton;

                        // Aggiungo l'ascoltatore di eventi per mostrare un messaggio di allerta
                        precButton.addEventListener('click', (e) => {
                            showAlert("No more images to show!!");
                        });
                    }
                }
            })
        }

        this.update = function(album, start_index){
            startIndexBkp = start_index;

            document.getElementById('containerToHideInitially').style.display="block";

            this.albumTitle.innerHTML = "";
            this.albumTitle.textContent = album.album.title;

            this.fiveImages.innerHTML = "";
            for(let i = start_index; i < start_index + 5; i++){
                if(i>=this.thumbnails.length){
                    let imageContainer = document.createElement("div");
                    let image = document.createElement("img");
                    image.classList.add("img-thumbnail","empty-thumbnail");
                    image.style.width = "2000px";
                    image.style.height = "10px";
                    imageContainer.appendChild(image);
                    fiveImages.appendChild(imageContainer);
                }else{
                    let imageContainer = document.createElement("div");

                    let titleElement = document.createElement("h5");
                    titleElement.classList.add("image-title");
                    titleElement.innerText = this.thumbnails[i].title;
                    imageContainer.appendChild(titleElement);

                    let image = document.createElement("img");
                    image.classList.add("img-thumbnail");
                    image.src = this.thumbnails[i].src;
                    image.idImage = this.thumbnails[i].idImage;
                    image.title = this.thumbnails[i].title;
                    image.description = this.thumbnails[i].description;
                    image.user = this.thumbnails[i].user;
                    image.date = this.thumbnails[i].date;
                    image.comments = this.thumbnails[i].comments;
                    imageContainer.appendChild(image);
                    fiveImages.appendChild(imageContainer);

                    image.addEventListener('mouseenter', (e)=>{
                        selectedImage = image.idImage;
                        this.openModalImageView(image);
                    });
                }
            }
            fiveImages.style.display = "flex";
            fiveImages.style.flexWrap = "nowrap";
            fiveImages.style.gap = "20px";

            if(start_index>0){
                precButton.classList.remove('invisible');

                // Rimuovo qualsiasi ascoltatore di eventi precedente
                let new_precButton = precButton.cloneNode(true);
                precButton.parentNode.replaceChild(new_precButton, precButton);
                precButton = new_precButton;

                precButton.addEventListener('click', (e) => {
                    albumDetails.update(album, start_index-5);
                })
            }else{
                precButton.classList.add('invisible');

                // Rimuovo qualsiasi ascoltatore di eventi precedente
                let new_precButton = precButton.cloneNode(true);
                precButton.parentNode.replaceChild(new_precButton, precButton);
                precButton = new_precButton;

                // Aggiungo l'ascoltatore di eventi per mostrare un messaggio di allerta
                precButton.addEventListener('click', (e) => {
                    showAlert("No more images to show!!");
                });
            }

            if(start_index+5<this.thumbnails.length) {
                succButton.classList.remove('invisible');

                // Rimuovo qualsiasi ascoltatore di eventi precedente
                let new_succButton = succButton.cloneNode(true);
                succButton.parentNode.replaceChild(new_succButton, succButton);
                succButton = new_succButton;

                succButton.addEventListener('click', (e) => {
                    albumDetails.update(album, start_index+5);
                })
            }else{
                succButton.classList.add('invisible');

                // Rimuovo qualsiasi ascoltatore di eventi precedente
                let new_succButton = succButton.cloneNode(true);
                succButton.parentNode.replaceChild(new_succButton, succButton);
                succButton = new_succButton;

                // Aggiungo l'ascoltatore di eventi per mostrare un messaggio di allerta
                succButton.addEventListener('click', (e) => {
                    showAlert("No more images to show!!");
                });
            }

            this.imageToAddContainer.innerHTML="";
            document.getElementById('myImagedOrdinabili').innerHTML = "";

            if(album.images.length===1 && album.images[0].idImage === -1){
                document.getElementById('toBeInvisible').style.display="none";
                album.images.length = 0;
            }else{
                document.getElementById('toBeInvisible').style.display="block";
            }

            for(let i = 0; i < album.images.length; i++){
                // Creare i vari elementi per la card
                const card = document.createElement('div');
                card.className = 'card';
                card.style.maxWidth = '18rem';

                const img = document.createElement('img');
                img.className = 'card-img-top';
                img.alt = 'Card image cap';
                img.src = "GetImage?imagePath=" + encodeURIComponent(album.images[i].path);

                const cardBody = document.createElement('div');
                cardBody.className = 'card-body';

                const cardTitle = document.createElement('h5');
                cardTitle.className = 'card-title';
                cardTitle.textContent = album.images[i].title;

                const cardText = document.createElement('p');
                cardText.className = 'card-text';
                cardText.textContent = album.images[i].description;

                const form = document.createElement('form');
                form.id='addImageForm';
                form.action = '#';
                //form.method = 'POST';

                const inputImage = document.createElement('input');
                inputImage.type = 'hidden';
                inputImage.name = 'idImage';
                inputImage.value = album.images[i].idImage;

                const inputAlbum = document.createElement('input');
                inputAlbum.type = 'hidden';
                inputAlbum.name = 'idAlbum';
                inputAlbum.value = album.album.idAlbum;

                const submitButton = document.createElement('button');
                submitButton.type = 'submit';
                submitButton.className = 'btn btn-primary';
                submitButton.textContent = 'Add';

                const formData = new FormData();
                formData.append("idImage",inputImage.value);
                formData.append("idAlbum",inputAlbum.value);

                // Assembla gli elementi
                form.appendChild(inputImage);
                form.appendChild(inputAlbum);
                form.appendChild(submitButton);

                cardBody.appendChild(cardTitle);
                cardBody.appendChild(cardText);
                cardBody.appendChild(form);

                card.appendChild(img);
                card.appendChild(cardBody);

                submitButton.addEventListener('click', (e) => {
                    e.stopImmediatePropagation();
                    e.preventDefault();
                    makeCall("POST","AddImageToAlbum",form,function (req){
                        if (req.readyState == XMLHttpRequest.DONE) {
                            var message = req.responseText;
                            switch (req.status) {
                                case 200:
                                    albumDetails.show(album.album.idAlbum);
                                    break;
                                case 400:
                                    showAlert(message);
                                    break;
                                case 401:
                                    showAlert(message);
                                    break;
                                case 500:
                                    showAlert(message);
                                    break;
                                case 403:
                                    window.location.href = req.getResponseHeader("Location");
                                    window.sessionStorage.removeItem('username');
                            }
                        }
                    })
                });

                this.imageToAddContainer.appendChild(card);
            }

            document.getElementById('myImagedOrdinabili').innerHTML = "";

            for(let i = 0; i < this.thumbnails.length; i++) {
                let row = document.createElement("tr");
                row.draggable = true;
                row.setAttribute("idImage", this.thumbnails[i].idImage);

                row.addEventListener('dragstart', (event) => {
                    this.row = event.target;
                    event.target.style.opacity = "0.5";
                });

                row.addEventListener('dragend', (event) => {
                    event.target.style.opacity = "";
                });

                row.addEventListener('dragover', (event) => {
                    event.preventDefault();
                });

                row.addEventListener('dragenter', (event) => {
                    event.preventDefault();
                    event.target.parentNode.classList.add('drag-over');
                });

                row.addEventListener('dragleave', (event) => {
                    event.target.parentNode.classList.remove('drag-over');
                });

                row.addEventListener('drop', (event) => {
                    event.preventDefault();
                    event.target.parentNode.classList.remove('drag-over');
                    if(this.row !== event.target.parentNode) {
                        let rows = Array.from(event.target.parentNode.parentNode.children);
                        let new_index = rows.indexOf(event.target.parentNode);
                        let old_index = rows.indexOf(this.row);
                        if (old_index === -1) return;
                        if (new_index > old_index) {
                            event.target.parentNode.after(this.row);
                        } else {
                            event.target.parentNode.before(this.row);
                        }
                        document.getElementById("updateOrderButton").removeAttribute("hidden");
                        updateOrder();
                    }
                });

                let title = document.createElement("td");
                title.textContent = this.thumbnails[i].title;
                row.appendChild(title);
                document.getElementById('myImagedOrdinabili').appendChild(row);
            }

            function updateOrder() {
                let order = [];
                let rows = document.getElementById('myImagedOrdinabili').children;
                for (let row of rows) {
                    order.push(row.getAttribute('idImage'));
                }
                return order;
            }

            document.getElementById("updateOrderButton").addEventListener('click', (e) => {
                e.stopImmediatePropagation();
                e.preventDefault();
                sendOrderToServlet();
            });

            function sendOrderToServlet() {
                let order = updateOrder();
                document.getElementById("updateOrderButton").setAttribute("hidden", true);

                const form = document.createElement('form');
                const inputElement = document.createElement('input');
                inputElement.type = 'hidden';
                inputElement.name = 'imageOrder';
                inputElement.value = JSON.stringify(order);
                form.appendChild(inputElement);

                const inputElement2 = document.createElement('input');
                inputElement2.type = 'hidden';
                inputElement2.name = 'idAlbum';
                inputElement2.value = selectedAlbumId;
                form.appendChild(inputElement2);

                makeCall("POST","UpdateImagesOrder",form,function (req){
                    if (req.readyState == XMLHttpRequest.DONE) {
                        var message = req.responseText;
                        switch (req.status) {
                            case 200:
                                albumDetails.show(selectedAlbumId);
                                break;
                            case 400:
                                showAlert(message);
                                break;
                            case 401:
                                showAlert(message);
                                break;
                            case 500:
                                showAlert(message);
                                break;
                            case 403:
                                window.location.href = req.getResponseHeader("Location");
                                window.sessionStorage.removeItem('username');
                        }
                    }
                })
            }
        }

        this.openModalImageView = function (image){

            this.span.onclick = function() {
                modal.style.display = "none";
            }

            this.modalImage.src = image.src;
            commentList.innerHTML = '';
            for(let i = 0; i < image.comments.length; i++){
                let commentElement = document.createElement("li");
                commentElement.className = "list-group-item";

                let commentRow = document.createElement("div");
                commentRow.className = "row";

                let userCol = document.createElement("div");
                userCol.className = "col-2";
                let userStrong = document.createElement("strong");
                userStrong.textContent = image.comments[i].user;
                userCol.appendChild(userStrong);

                let textCol = document.createElement("div");
                textCol.className = "col-9";
                textCol.textContent = image.comments[i].text;

                commentRow.appendChild(userCol);
                commentRow.appendChild(textCol);
                commentElement.appendChild(commentRow);

                commentList.appendChild(commentElement);
            }

            document.getElementById('modalImageTitle').textContent = image.title;
            document.getElementById('modalImageDescription').textContent = "Description: " + image.description;
            document.getElementById('modalImageDate').textContent = "Uploaded on date: " + image.date;
            document.getElementById('modalImageUploader').textContent = "Uploaded by: " + image.user;

            this.modal.style.display = "block";
        }
    }

    function FormButtonOrchestrator(
        createAlbumButton,
        loadImageButton,
        addCommentButton,
        deleteImageButton,
        returnDefaultOrderButton
    ){
        this.createAlbumButton = createAlbumButton;
        this.loadImageButton = loadImageButton;
        this.addCommentButton = addCommentButton;
        this.deleteImageButton = deleteImageButton;
        this.returnDefaultOrderButton = returnDefaultOrderButton;

        this.launch = function (){
            this.launchCreateAlbum();
            this.launchLoadImage();
            this.launchAddComment();
            this.launchDeleteImage();
            this.launchReturnDefaultOrderButton();
        }

        this.launchCreateAlbum = function (){
            this.createAlbumButton.addEventListener('click', (e) => {
                e.stopImmediatePropagation();
                e.preventDefault();
                const form = document.getElementById('createAlbumForm');

                let inputTitle = document.getElementById('createAlbumTitle');

                if(inputTitle === null) {
                    showAlert("Album title cannot be null!");
                    return;
                }

                if(inputTitle!==null){
                    const input = inputTitle.value.trim();

                    inputTitle.setCustomValidity("");

                    if(input === ""){
                        inputTitle.setCustomValidity("Album title cannot be empty!");
                        form.reportValidity();
                        return false;
                    }
                }

                makeCall("POST","CreateAlbum",form,function (req){
                    e.stopImmediatePropagation();
                    e.preventDefault();
                    if (req.readyState == XMLHttpRequest.DONE) {
                        var message = req.responseText;
                        switch (req.status) {
                            case 200:
                                myAlbumsList.show("myAlbums");
                                break;
                            case 400:
                                showAlert(message);
                                break;
                            case 401:
                                showAlert(message);
                                break;
                            case 500:
                                showAlert(message);
                                break;
                            case 403:
                                window.location.href = req.getResponseHeader("Location");
                                window.sessionStorage.removeItem('username');
                        }
                    }
                })
            });
        }

        this.launchLoadImage = function (){
            this.loadImageButton.addEventListener('click', (e) => {
                e.stopImmediatePropagation();
                e.preventDefault();
                const form = document.getElementById('loadImageForm')

                let imageTitle = document.getElementById('imageTitle');
                let imageDescription = document.getElementById('imageDescription');
                let imageFile = document.getElementById('imageFile');

                if(imageFile == null) {
                    showAlert("Image file cannot be null!")
                    return;
                }

                imageFile.setCustomValidity("");

                if(imageFile.value === ""){
                    imageFile.setCustomValidity("Image file cannot be empty!");
                    form.reportValidity();
                    return false;
                }

                let formData = null;
                if(imageTitle!==null && imageDescription!==null){
                    // Salvo i valori dei campi del form
                    formData = {
                        imageTitle: imageTitle.value,
                        imageDescription: imageDescription.value,
                    };
                }

                makeCall("POST","LoadImage",form,function (req){
                    e.stopImmediatePropagation();
                    e.preventDefault();
                    if (req.readyState == XMLHttpRequest.DONE) {
                        var message = req.responseText;
                        switch (req.status) {
                            case 200:
                                if(selectedAlbumId !== -1){
                                    albumDetails.show(selectedAlbumId);
                                }
                                imageTitle.value = '';
                                imageDescription.value = '';
                                break;
                            case 400:
                                showAlert(message);
                                if(formData!==null){
                                    imageTitle.value = formData.imageTitle;
                                    imageDescription.value = formData.imageDescription;
                                }
                                break;
                            case 401:
                                showAlert(message);
                                if(formData!==null){
                                    imageTitle.value = formData.imageTitle;
                                    imageDescription.value = formData.imageDescription;
                                }
                                break;
                            case 500:
                                showAlert(message);
                                if(formData!==null){
                                    imageTitle.value = formData.imageTitle;
                                    imageDescription.value = formData.imageDescription;
                                }
                                break;
                            case 403:
                                window.location.href = req.getResponseHeader("Location");
                                window.sessionStorage.removeItem('username');
                        }
                    }
                })
            });
        }

        this.launchAddComment = function (){
            this.addCommentButton.addEventListener('click', (e) => {
                e.stopImmediatePropagation();
                e.preventDefault();
                const form = document.getElementById('commentForm')

                let inputComment = document.getElementById('InputComment');
                if(inputComment !== null) {
                    const input = inputComment.value.trim();

                    inputComment.setCustomValidity("");

                    if(input === ""){
                        inputComment.setCustomValidity("Comment cannot be empty!");
                        form.reportValidity();
                        return false;
                    }
                }

                if(inputComment === null){
                    showAlert("Comment cannot be empty!");
                    return false;
                }

                const commentValue = inputComment.value;

                const inputElement = document.createElement('input');
                inputElement.type = 'hidden';
                inputElement.name = 'idImage';
                inputElement.value = selectedImage;
                form.appendChild(inputElement);

                makeCall("POST","AddComment",form,function (req){
                    e.stopImmediatePropagation();
                    e.preventDefault();
                    if (req.readyState == XMLHttpRequest.DONE) {
                        var message = req.responseText;
                        switch (req.status) {
                            case 200:
                                let commentElement = document.createElement("li");
                                commentElement.className = "list-group-item";

                                let commentRow = document.createElement("div");
                                commentRow.className = "row";

                                let userCol = document.createElement("div");
                                userCol.className = "col-2";
                                let userStrong = document.createElement("strong");
                                userStrong.textContent = sessionStorage.getItem("username");
                                userCol.appendChild(userStrong);

                                let textCol = document.createElement("div");
                                textCol.className = "col-9";
                                textCol.textContent = commentValue;

                                commentRow.appendChild(userCol);
                                commentRow.appendChild(textCol);
                                commentElement.appendChild(commentRow);

                                let commentList = document.getElementById("commentList");
                                if (commentList.firstChild) {
                                    commentList.insertBefore(commentElement, commentList.firstChild);
                                } else {
                                    commentList.appendChild(commentElement);
                                }
                                albumDetails.show(selectedAlbumId);
                                break;
                            case 400:
                                showAlert(message);
                                break;
                            case 401:
                                showAlert(message);
                                break;
                            case 500:
                                showAlert(message);
                                break;
                            case 403:
                                window.location.href = req.getResponseHeader("Location");
                                window.sessionStorage.removeItem('username');
                        }
                    }
                })
            });
        }

        this.launchDeleteImage = function (){
            this.deleteImageButton.addEventListener('click', (e) => {
                e.stopImmediatePropagation();
                e.preventDefault();
                const form = document.createElement('form')

                const inputElement = document.createElement('input');
                inputElement.type = 'hidden';
                inputElement.name = 'idImage';
                inputElement.value = selectedImage;
                form.appendChild(inputElement);

                const inputElement2 = document.createElement('input');
                inputElement2.type = 'hidden';
                inputElement2.name = 'idAlbum';
                inputElement2.value = selectedAlbumId;
                form.appendChild(inputElement);

                makeCall("POST","DeleteImage",form,function (req){
                    e.stopImmediatePropagation();
                    e.preventDefault();
                    if (req.readyState == XMLHttpRequest.DONE) {
                        var message = req.responseText;
                        switch (req.status) {
                            case 200:
                                albumDetails.show(selectedAlbumId);
                                document.getElementById("myModal").style.display="none";
                                break;
                            case 400:
                                showAlert(message);
                                break;
                            case 401:
                                showAlert(message);
                                break;
                            case 500:
                                showAlert(message);
                                break;
                            case 403:
                                window.location.href = req.getResponseHeader("Location");
                                window.sessionStorage.removeItem('username');
                        }
                    }
                })
            });
        }

        this.launchReturnDefaultOrderButton = function() {
            this.returnDefaultOrderButton.addEventListener('click', (e) => {
                e.stopImmediatePropagation();
                e.preventDefault();

                const form = document.createElement('form');
                const inputElement = document.createElement('input');
                inputElement.type = 'hidden';
                inputElement.name = 'imageOrder';
                inputElement.value = "returnDefault";
                form.appendChild(inputElement);

                const inputElement2 = document.createElement('input');
                inputElement2.type = 'hidden';
                inputElement2.name = 'idAlbum';
                inputElement2.value = selectedAlbumId;
                form.appendChild(inputElement2);

                makeCall("POST","UpdateImagesOrder",form,function (req){
                    if (req.readyState == XMLHttpRequest.DONE) {
                        var message = req.responseText;
                        switch (req.status) {
                            case 200:
                                albumDetails.show(selectedAlbumId);
                                break;
                            case 400:
                                showAlert(message);
                                break;
                            case 401:
                                showAlert(message);
                                break;
                            case 500:
                                showAlert(message);
                                break;
                            case 403:
                                window.location.href = req.getResponseHeader("Location");
                                window.sessionStorage.removeItem('username');
                        }
                    }
                })
            });
        }
    }

    function showAlert(message) {
        const alertContainer = document.getElementById("alertWindow");
        const alertMessage = document.getElementById("alertMessage");

        alertMessage.textContent = message;
        alertContainer.removeAttribute("hidden");

        window.scrollTo({ top: 0, behavior: 'smooth' });

        if (document.getElementById('myModal').style.display == "block") {
            document.getElementById('myModal').scrollTo({ top: 0, behavior: 'smooth' });
            document.getElementById('myModal').appendChild(alertContainer);
        }
    }
}