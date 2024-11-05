document.addEventListener("DOMContentLoaded", function () {
    const urlParams = new URLSearchParams(window.location.search);
    const msg = urlParams.get("msg");

    if (msg === "account-add-success") {
        // Display success notification with Toastr
        toastr.success("Account successfully created!");
    } else if (msg === "account-update-success") {
        // Display success notification with Toastr
        toastr.success("Account successfully updated!");
    }
});