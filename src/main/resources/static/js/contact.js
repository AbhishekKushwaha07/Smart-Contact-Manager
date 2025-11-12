console.log("Contact JS file loaded successfully.");
const baseURL = "http://localhost:8080";
const viewContactModal = document.getElementById("view_contact_modal");

// options with default values
const options = {
  placement: "bottom-right",
  backdrop: "dynamic",
  backdropClasses: "bg-gray-900/50 dark:bg-gray-900/80 fixed inset-0 z-40",
  closable: true,
  onHide: () => {
    console.log("modal is hidden");
  },
  onShow: () => {
    console.log("modal is shown");
  },
  onToggle: () => {
    console.log("modal has been toggled");
  },
};

// instance options object
const instanceOptions = {
  id: "view_contact_modal",
  override: true,
};

const modal = new Modal(viewContactModal, options, instanceOptions);

function showContactModal() {
  modal.show();
}

function hideContactModal() {
  modal.hide();
}

function loadContactData(contactId) {
  console.log("Loading contact data for ID:", contactId);

  fetch(`${baseURL}/api/contact/${contactId}`)
    .then((response) => response.json())
    .then((data) => {
      console.log("Contact data received:", data);

      // Populate modal fields with contact data
      document.getElementById("contact_modal_name").innerText = data.name;

      document.getElementById("contact_modal_email").innerText = data.email;

      document.getElementById("contact_modal_phone").innerText =
        data.phoneNumber;

      const profileImage = document.getElementById("contact_modal_image");
      profileImage.src = data.picture || "/images/default-profile.png";

      document.getElementById("contact_modal_message").innerText =
        data.description || "N/A";

      document.getElementById("contact_modal_location").innerText =
        data.address || "N/A";

      document.getElementById("contact_modal_favorite").innerText =
        data.favorite ? "Yes, this is your favorite contact" : "No";

      const websiteLink = document.getElementById("contact_modal_websiteLink");
      if (data.websiteLink) {
        websiteLink.href = data.websiteLink;
        websiteLink.innerText = data.websiteLink;
      } else {
        websiteLink.innerText = "N/A";
      }

      const linkedInLink = document.getElementById(
        "contact_modal_linkedInLink"
      );
      if (data.linkedInLink) {
        linkedInLink.href = data.linkedInLink;
        linkedInLink.innerText = data.linkedInLink;
      } else {
        linkedInLink.innerText = "N/A";
      }

      // Show the modal
      showContactModal();
    })
    .catch((error) => {
      console.error("Error loading contact data:", error);
    });
}

//delete contact

function deleteContact(contactId) {
  Swal.fire({
    title: "Are you sure you want to delete this contact?",
    showDenyButton: true,

    confirmButtonText: "Delete",
    denyButtonText: `Don't delete`,
  }).then((result) => {
    /* Read more about isConfirmed, isDenied below */
    if (result.isConfirmed) {
      const deleteUrl = `${baseURL}/user/contact/delete/${contactId}`;
      window.location.replace(deleteUrl);
      // Swal.fire("Deleted!", "", "success");
    } else if (result.isDenied) {
      Swal.fire("Changes are not saved", "", "info");
    }
  });
}
