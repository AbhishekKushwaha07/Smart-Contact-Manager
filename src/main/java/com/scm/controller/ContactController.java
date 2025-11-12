package com.scm.controller;

import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.graphql.GraphQlProperties.Http;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.scm.entities.Contact;
import com.scm.entities.User;
import com.scm.forms.ContactForm;
import com.scm.forms.ContactSearchForm;
import com.scm.helper.AppConstants;
import com.scm.helper.Helper;
import com.scm.helper.Message;
import com.scm.helper.MessageType;
import com.scm.services.ContactService;
import com.scm.services.ImageService;
import com.scm.services.UserService;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

@Controller
@RequestMapping("/user/contact")
public class ContactController {

  @Autowired
  private ContactService contactService;

  @Autowired
  private UserService userService;

  @Autowired
  private ImageService imageService;

  private Logger logger = LoggerFactory.getLogger(ContactController.class);

  // add contact page handler

  @GetMapping("/add")
  public String addContactView(Model model) {
    model.addAttribute("contactForm", new ContactForm());
    return "user/add_contact";
  }

  // save form details into database
  @PostMapping("/add")
  public String saveContact(@Valid @ModelAttribute ContactForm contactForm, BindingResult result,
      Authentication authentication, HttpSession session) {

    // validate form input error

    if (result.hasErrors()) {
      session.setAttribute("message", Message.builder()
          .content("Correct the following errors!!!")
          .type(MessageType.red)
          .build());
      return "user/add_contact";
    }

    String username = Helper.getEmailOfLoggedinUser(authentication);

    User user = userService.getUserByEmail(username);

    Contact contact = new Contact();
    contact.setName(contactForm.getName());
    contact.setEmail(contactForm.getEmail());
    contact.setPhoneNumber(contactForm.getPhoneNumber());
    contact.setAddress(contactForm.getAddress());
    contact.setDescription(contactForm.getDescription());
    contact.setFavorite(contactForm.isFavorite());
    contact.setWebsiteLink(contactForm.getWebsiteLink());
    contact.setLinkedInLink(contactForm.getLinkedInLink());
    contact.setUser(user);

    if (contactForm.getContactImage() != null && !contactForm.getContactImage().isEmpty()) {

      String fileName = UUID.randomUUID().toString();

      String fileURL = imageService.uploadImage(contactForm.getContactImage(), fileName);

      contact.setPicture(fileURL);
      contact.setCloudinaryImagePublicId(fileName);

    }

    contactService.saveContact(contact);

    session.setAttribute("message", Message.builder()
        .content("You successfully add a new contact..")
        .type(MessageType.green)
        .build());

    return "redirect:/user/contact/add";
  }

  @RequestMapping
  public String viewContacts(

      @RequestParam(value = "page", defaultValue = "0", required = false) int pageNumber,
      @RequestParam(value = "size", defaultValue = AppConstants.PAGE_SIZE + "", required = false) int pageSize,
      @RequestParam(value = "sortBy", defaultValue = "name", required = false) String sortBy,
      @RequestParam(value = "direction", defaultValue = "asc", required = false) String direction,
      Authentication authentication, Model model) {

    String email = Helper.getEmailOfLoggedinUser(authentication);

    User user = userService.getUserByEmail(email);

    Page<Contact> pageContacts = contactService.getByUser(user, pageNumber, pageSize, sortBy, direction);

    model.addAttribute("pageContacts", pageContacts);
    model.addAttribute("contacts", pageContacts.getContent());
    model.addAttribute("pageSize", AppConstants.PAGE_SIZE);
    model.addAttribute("contactSearchForm", new ContactSearchForm());

    return "user/contacts";
  }

  // search contact handler
  @GetMapping("/search")
  public String searchContact(

      @ModelAttribute("contactSearchForm") ContactSearchForm contactSearchForm,
      @RequestParam(value = "page", defaultValue = "0") int pageNumber,
      @RequestParam(value = "size", defaultValue = AppConstants.PAGE_SIZE + "") int pageSize,
      @RequestParam(value = "sortBy", defaultValue = "name") String sortBy,
      @RequestParam(value = "direction", defaultValue = "asc") String direction,
      Model model,
      Authentication authentication) {

    User user = userService.getUserByEmail(Helper.getEmailOfLoggedinUser(authentication));

    Page<Contact> pageContacts = null;

    if (contactSearchForm.getField().equals("name")) {
      pageContacts = contactService.searchByName(contactSearchForm.getKeyword(), pageNumber, pageSize, sortBy,
          direction, user);

    } else if (contactSearchForm.getField().equals("email")) {
      pageContacts = contactService.searchByEmail(contactSearchForm.getKeyword(), pageNumber, pageSize, sortBy,
          direction, user);

    } else if (contactSearchForm.getField().equals("phone")) {
      pageContacts = contactService.searchByPhone(contactSearchForm.getKeyword(), pageNumber, pageSize, sortBy,
          direction, user);

    } else if (contactSearchForm.getField().equals(null)) {
      model.addAttribute("error", "Please select a field to search");
      return "user/contacts";
    }

    model.addAttribute("pageContacts", pageContacts);
    model.addAttribute("contacts", pageContacts.getContent());
    model.addAttribute("pageSize", AppConstants.PAGE_SIZE);
    model.addAttribute("contactSearchForm", contactSearchForm);

    System.out.println("Search Results: " + pageContacts.getContent());

    return "user/search";
  }

  // delete contact handler

  @GetMapping("/delete/{id}")
  public String deleteContact(@PathVariable("id") String id, HttpSession session) {

    contactService.deleteContact(id);
    session.setAttribute("message", Message
        .builder()
        .content("Contact deleted successfully")
        .type(MessageType.green)
        .build());
    return "redirect:/user/contact";
  }

  // view contact details handler
  @GetMapping("/view/{id}")
  public String viewContactDetailsToUpdate(@PathVariable("id") String id, Model model) {

    Contact contact = contactService.getContactById(id);

    ContactForm contactForm = new ContactForm();
    contactForm.setName(contact.getName());
    contactForm.setEmail(contact.getEmail());
    contactForm.setAddress(contact.getAddress());
    contactForm.setPhoneNumber(contact.getPhoneNumber());
    contactForm.setDescription(contact.getDescription());
    contactForm.setFavorite(contact.isFavorite());
    contactForm.setWebsiteLink(contact.getWebsiteLink());
    contactForm.setLinkedInLink(contact.getLinkedInLink());
    contactForm.setPicture(contact.getPicture());

    model.addAttribute("contactForm", contactForm);
    model.addAttribute("contactId", id);
    return "user/update_contact_view";
  }

  @PostMapping("/update/{id}")
  public String updateContact(@PathVariable("id") String id,
      @Valid @ModelAttribute("contactForm") ContactForm contactForm,
      BindingResult result,
      Model model, HttpSession session) {

    if (result.hasErrors()) {
      session.setAttribute("message", Message.builder()
          .content("Correct the following errors!!!")
          .type(MessageType.red)
          .build());
      model.addAttribute("contactId", id);
      return "user/update_contact_view";
    }

    var con = new Contact();

    con.setId(id);
    con.setName(contactForm.getName());
    con.setEmail(contactForm.getEmail());
    con.setAddress(contactForm.getAddress());
    con.setPhoneNumber(contactForm.getPhoneNumber());
    con.setDescription(contactForm.getDescription());
    con.setFavorite(contactForm.isFavorite());
    con.setWebsiteLink(contactForm.getWebsiteLink());
    con.setLinkedInLink(contactForm.getLinkedInLink());

    // process image if new image is uploaded
    if (contactForm.getContactImage().isEmpty() == false && contactForm.getContactImage() != null) {

      String fileName = UUID.randomUUID().toString();

      String imageURL = imageService.uploadImage(contactForm.getContactImage(), fileName);

      con.setPicture(imageURL);
      con.setCloudinaryImagePublicId(fileName);
    }

    var updatedContact = contactService.updateContact(con);

    logger.info("Updated Contact: {}", updatedContact);

    session.setAttribute("message", Message
        .builder()
        .content("Contact update successfully")
        .type(MessageType.green)
        .build());

    return "redirect:/user/contact/view/" + id;
  }

}