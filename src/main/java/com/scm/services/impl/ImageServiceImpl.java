package com.scm.services.impl;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.cloudinary.Cloudinary;
import com.cloudinary.Transformation;
import com.cloudinary.utils.ObjectUtils;
import com.scm.helper.AppConstants;
import com.scm.services.ImageService;

@Service
public class ImageServiceImpl implements ImageService {

  @Autowired
  private Cloudinary cloudinary;

  @Override
  public String uploadImage(MultipartFile contactImage, String fileName) {

    try {

      // logic to upload image to cloudinary

      byte[] data = new byte[contactImage.getInputStream().available()];

      contactImage.getInputStream().read(data);
      cloudinary.uploader().upload(data, ObjectUtils.asMap(
          "public_id", fileName));

      return this.getUrlFromPublicId(fileName);

    } catch (Exception ex) {
      ex.printStackTrace();
      return null;
    }
  }

  @Override
  public String getUrlFromPublicId(String publicId) {

    try {
      return cloudinary
          .url()
          .transformation(
              new Transformation<>()
                  .width(AppConstants.CONTACT_IMAGE_WIDTH)
                  .height(AppConstants.CONTACT_IMAGE_HEIGHT)
                  .crop(AppConstants.CONTACT_IMAGE_CROP))
          .generate(publicId);
    } catch (Exception e) {
      e.printStackTrace();
      return null;
    }

  }

}
