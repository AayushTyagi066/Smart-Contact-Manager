package com.smart.dao;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.smart.entities.Contact;

public interface ContactRepository
        extends JpaRepository<Contact, Integer> {

    // find contacts by user id
    List<Contact> findByUserId(int userId);

}