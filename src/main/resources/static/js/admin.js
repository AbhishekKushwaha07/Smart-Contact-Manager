console.log("Admin JS file is loaded");

document
  .querySelector("#image_file_input")
  .addEventListener("change", function () {
    let file = event.target.files[0];

    let reader = new FileReader();
    reader.onload = function () {
      document
        .querySelector("#upload_image_preview")
        .setAttribute("src", reader.result);
    };

    reader.readAsDataURL(file);
  });
