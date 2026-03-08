# Image Gallery - RIA (Rich Internet Application) Version

This project implements a Rich Internet Application for managing an image gallery using a client–server architecture with asynchronous communication.

After authentication, the entire application runs within a single page. User interactions do not trigger full page reloads; instead, the client communicates with the server through asynchronous requests and dynamically updates the relevant portions of the interface.

The application supports user registration and login with both client-side and server-side validation. Once logged in, users can view their albums, create new ones, and access albums created by other users.

Album visualization is handled dynamically on the client side. When an album is opened, the client retrieves all the required information for the album and its images through a single server request. Navigation between blocks of images is then managed locally without additional server calls.

When the user hovers over a thumbnail, a modal window appears showing the full image, metadata, existing comments, and a form for adding new comments. The application also validates that comments are not empty before sending them to the server.

Additionally, users can define a custom ordering of images inside an album using a drag-and-drop interface. The new order can be saved and stored on the server so that it is used in subsequent accesses instead of the default ordering by creation date.

The interface dynamically reports server-side errors through in-page alert messages, ensuring a responsive and interactive user experience typical of single-page web applications.
