package com.smart.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import com.smart.dao.ContactRepository;
import com.smart.dao.UserRepository;
import com.smart.entities.Contact;
import com.smart.entities.User;
import com.smart.helper.Message;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/user")
public class ContactController {

	@Autowired
	private ContactRepository contactRepository;

	@Autowired
	private UserRepository userRepository;

	// ================== ADD CONTACT PAGE ==================
	@GetMapping("/add-contact")
	public String openAddContactForm(Model model, HttpSession session) {

		String email = (String) session.getAttribute("email");

		if (email == null) {
			return "redirect:/login";
		}

		model.addAttribute("title", "Add Contact");
		model.addAttribute("contact", new Contact());

		return "normal/add_contact";
	}

	// ================== SAVE CONTACT ==================
	@PostMapping("/process-contact")
	public String saveContact(@ModelAttribute Contact contact, HttpSession session) {

		try {

			String email = (String) session.getAttribute("email");

			if (email == null) {
				return "redirect:/login";
			}

			User user = userRepository.findByEmail(email);

			// attach user
			contact.setUser(user);

			// default image
			if (contact.getImage() == null || contact.getImage().isEmpty()) {
				contact.setImage("default.png");
			}

			contactRepository.save(contact);

			session.setAttribute("message", new Message("Contact saved successfully !!", "alert-success"));

		} catch (Exception e) {

			e.printStackTrace();

			session.setAttribute("message", new Message("Something went wrong !!", "alert-danger"));
		}

		return "redirect:/user/contacts";
	}

	// ================== VIEW CONTACTS ==================
	@GetMapping("/contacts")
	public String viewContacts(Model model, HttpSession session) {

	    String email = (String) session.getAttribute("email");

	    if (email == null) {
	        return "redirect:/login";
	    }

	    User user = userRepository.findByEmail(email);

	    List<Contact> contacts = contactRepository.findByUserId(user.getId());

	    model.addAttribute("title", "View Contacts");
	    model.addAttribute("contacts", contacts);
	    model.addAttribute("user", user);

	    return "normal/view_contacts";
	}

	// ================== DELETE CONTACT ==================
	@GetMapping("/delete-contact/{cId}")
	public String deleteContact(@PathVariable("cId") int cId, HttpSession session) {

		try {

			String email = (String) session.getAttribute("email");

			if (email == null) {
				return "redirect:/login";
			}

			User user = userRepository.findByEmail(email);

			Contact contact = contactRepository.findById(cId).orElse(null);

			if (contact == null || contact.getUser().getId() != user.getId()) {

				session.setAttribute("message", new Message("Unauthorized Access !!", "alert-danger"));

				return "redirect:/user/contacts";
			}

			contactRepository.delete(contact);

			session.setAttribute("message", new Message("Contact deleted successfully !!", "alert-success"));

		} catch (Exception e) {

			e.printStackTrace();

			session.setAttribute("message", new Message("Error deleting contact !!", "alert-danger"));
		}

		return "redirect:/user/contacts";
	}

	// ================== OPEN UPDATE FORM ==================
	@GetMapping("/update-contact/{cId}")
	public String openUpdateForm(@PathVariable("cId") int cId, Model model, HttpSession session) {

		String email = (String) session.getAttribute("email");

		if (email == null) {
			return "redirect:/login";
		}

		Contact contact = contactRepository.findById(cId).orElse(null);

		if (contact == null || !contact.getUser().getEmail().equals(email)) {

			return "redirect:/user/contacts";
		}

		model.addAttribute("title", "Update Contact");
		model.addAttribute("contact", contact);

		return "normal/update_contact";
	}

	// ================== UPDATE CONTACT ==================
	@PostMapping("/process-update")
	public String updateContact(@ModelAttribute Contact contact, HttpSession session) {

		try {

			String email = (String) session.getAttribute("email");

			if (email == null) {
				return "redirect:/login";
			}

			User user = userRepository.findByEmail(email);

			Contact oldContact = contactRepository.findById(contact.getcId()).orElse(null);

			if (oldContact == null || oldContact.getUser().getId() != user.getId()) {

				session.setAttribute("message", new Message("Unauthorized Update !!", "alert-danger"));

				return "redirect:/user/contacts";
			}

			// keep user + image
			contact.setUser(user);
			contact.setImage(oldContact.getImage());

			contactRepository.save(contact);

			session.setAttribute("message", new Message("Contact updated successfully !!", "alert-success"));

		} catch (Exception e) {

			e.printStackTrace();

			session.setAttribute("message", new Message("Error updating contact !!", "alert-danger"));
		}

		return "redirect:/user/contacts";
	}
}