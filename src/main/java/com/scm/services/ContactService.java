package com.scm.services;

import java.util.List;

import org.springframework.data.domain.Page;

import com.scm.entities.Contact;
import com.scm.entities.User;

public interface ContactService {

  // save contact
  Contact saveContact(Contact contact);

  // update Contact
  Contact updateContact(Contact contact);

  // getall contact
  List<Contact> getAllContact();

  // delete contact
  void deleteContact(String Id);

  // get contact by id
  Contact getContactById(String Id);

  // search contact by name
  Page<Contact> searchByName(String nameKeyword, int pageNumber, int pageSize, String sortBy, String direction,
      User user);

  // search contact by email
  Page<Contact> searchByEmail(String emailKeyword, int pageNumber, int pageSize, String sortBy, String direction,
      User user);

  // search contact by phone
  Page<Contact> searchByPhone(String phoneKeyword, int pageNumber, int pageSize, String sortBy, String direction,
      User user);

  // get contact by userId
  List<Contact> getContactByUserId(String userId);

  Page<Contact> getByUser(User user, int pageNumber, int pageSize, String sortBy, String direction);
}
