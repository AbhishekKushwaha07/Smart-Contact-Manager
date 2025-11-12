package com.scm.forms;

import org.hibernate.validator.constraints.Length;
import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ContactForm {

  @NotBlank(message = "Name is required")
  private String name;

  @Email(message = "Invalid email format")
  @NotBlank(message = "email is requried!!")
  private String email;

  @NotBlank(message = "Phone number is required")
  @Length(min = 10, max = 15, message = "Phone number must contain 10 to 15 character")
  private String phoneNumber;

  @NotBlank(message = "Address is required")
  private String address;

  @NotBlank(message = "Description is required")
  private String description;

  private boolean favorite;
  private String websiteLink;
  private String linkedInLink;

  private MultipartFile contactImage;

  private String picture;

}
