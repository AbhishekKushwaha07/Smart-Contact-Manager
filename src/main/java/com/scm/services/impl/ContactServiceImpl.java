package com.scm.services.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.scm.entities.Contact;
import com.scm.entities.User;
import com.scm.helper.ResourceNotFoundException;
import com.scm.repositories.ContactRepo;
import com.scm.services.ContactService;



@Service
public class ContactServiceImpl implements ContactService {

  @Autowired
  private ContactRepo contactRepo;

  @Override
  public Contact saveContact(Contact contact) {

    try {

      String contactId = UUID.randomUUID().toString();

      contact.setId(contactId);
      return contactRepo.save(contact);

    } catch (Exception e) {
      e.printStackTrace();
      return null;
    }

  }

  @Override
  public Contact updateContact(Contact contact) {

    try {

      Contact oldContact = contactRepo.findById(contact.getId())
          .orElseThrow(() -> new ResourceNotFoundException("Contact not found for the give id"));

      oldContact.setName(contact.getName());
      oldContact.setEmail(contact.getEmail());
      oldContact.setPhoneNumber(contact.getPhoneNumber());
      oldContact.setAddress(contact.getAddress());
      oldContact.setDescription(contact.getDescription());
      oldContact.setFavorite(contact.isFavorite());
      oldContact.setWebsiteLink(contact.getWebsiteLink());
      oldContact.setLinkedInLink(contact.getLinkedInLink());

      if (contact.getPicture() != null && !contact.getPicture().isEmpty()) {
        oldContact.setPicture(contact.getPicture());
        oldContact.setCloudinaryImagePublicId(contact.getCloudinaryImagePublicId());

      }
      return contactRepo.save(oldContact);

    } catch (Exception e) {
      e.printStackTrace();
      return null;
    }

  }

  @Override
  public List<Contact> getAllContact() {
    List<Contact> lst = new ArrayList<>();
    try {

      lst = contactRepo.findAll();

      return lst;

    } catch (Exception e) {
      e.printStackTrace();
      lst.clear();
      return lst;
    }
  }

  @Override
  public void deleteContact(String Id) {

    try {
      var contact = contactRepo.findById(Id)
          .orElseThrow(() -> new ResourceNotFoundException("Contact not found for the give id"));

      contactRepo.delete(contact);

    } catch (Exception e) {
      e.printStackTrace();

    }
  }

  @Override
  public Contact getContactById(String Id) {

    try {

      return contactRepo.findById(Id)
          .orElseThrow(() -> new ResourceNotFoundException("Contact not found with given id"));

    } catch (Exception e) {
      e.printStackTrace();
      return null;
    }
  }

  @Override
  public List<Contact> getContactByUserId(String userId) {

    List<Contact> lst = new ArrayList<>();
    try {

      lst = contactRepo.findByUserId(userId);
      return lst;

    } catch (Exception e) {
      e.printStackTrace();
      lst.clear();
      return lst;
    }

  }

  @Override
  public Page<Contact> getByUser(User user, int pageNumber, int pageSize, String sortBy, String direction) {

    Sort sort = direction.equals("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();

    var pageable = PageRequest.of(pageNumber, pageSize, sort);

    try {

      return contactRepo.findByUser(user, pageable);

    } catch (Exception e) {

      e.printStackTrace();
      return Page.empty();

    }
  }

  @Override
  public Page<Contact> searchByName(String nameKeyword, int pageNumber, int pageSize, String sortBy, String direction,
      User user) {

    try {

      Sort sort = direction.equals("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();

      var pageable = PageRequest.of(pageNumber, pageSize, sort);

      return contactRepo.findByUserAndNameContaining(user, nameKeyword, pageable);

    } catch (Exception e) {

      e.printStackTrace();
      return Page.empty();
    }
  }

  @Override
  public Page<Contact> searchByEmail(String emailKeyword, int pageNumber, int pageSize, String sortBy,
      String direction, User user) {

    try {

      Sort sort = direction.equals("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();

      var pageable = PageRequest.of(pageNumber, pageSize, sort);

      return contactRepo.findByUserAndEmailContaining(user, emailKeyword, pageable);

    } catch (Exception e) {

      e.printStackTrace();
      return Page.empty();
    }

  }

  @Override
  public Page<Contact> searchByPhone(String phoneKeyword, int pageNumber, int pageSize, String sortBy,
      String direction, User user) {

    try {

      Sort sort = direction.equals("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();

      var pageable = PageRequest.of(pageNumber, pageSize, sort);

      return contactRepo.findByUserAndPhoneNumberContaining(user, phoneKeyword, pageable);

    } catch (Exception e) {

      e.printStackTrace();
      return Page.empty();
    }

  }
}
