// Function to update the file name label and preview the video
function updateFileName(input) {
    // Check if a file is selected
    if (input.files && input.files[0]) {
        const file = input.files[0];

        // Update the file name label
        const fileLabel = document.querySelector(".custom-file-label");
        fileLabel.textContent = file.name;

        // Create a URL for the video file and set it as the video source
        const videoPreview = document.getElementById("videoPreview");
        videoPreview.src = URL.createObjectURL(file);

        // Display the video preview
        videoPreview.style.display = "block";
    }else{
        // Hide the video preview
        const videoPreview = document.getElementById("videoPreview");
        videoPreview.style.display = "none";
    }
}