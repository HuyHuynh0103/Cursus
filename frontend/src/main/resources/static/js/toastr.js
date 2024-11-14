document.addEventListener("DOMContentLoaded", function () {
    const urlParams = new URLSearchParams(window.location.search);
    const msg = urlParams.get("msg");

    if (msg === "account-add-success") {
        // Display success notification with Toastr
        toastr.success("Account successfully created!");
        // delete the msg parameter from the URL
        window.history.replaceState({}, document.title, window.location.pathname);
    } else if (msg === "account-update-success") {
        // Display success notification with Toastr
        toastr.success("Account successfully updated!");
        // delete the msg parameter from the URL
        window.history.replaceState({}, document.title, window.location.pathname);
    }
});

