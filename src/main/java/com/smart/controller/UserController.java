package com.smart.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.smart.dao.ContactRepository;
import com.smart.dao.UserRepository;
import com.smart.entities.Contact;
import com.smart.entities.User;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/user")
public class UserController {

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private ContactRepository contactRepository;

	@GetMapping("/index")
	public String dashboard(Model model, HttpSession session) {

		String email = (String) session.getAttribute("email");

		if (email == null) {
			return "redirect:/login";
		}

		User user = userRepository.findByEmail(email);

		List<Contact> contacts = contactRepository.findByUserId(user.getId());

		model.addAttribute("user", user); 
		model.addAttribute("contacts", contacts);
		model.addAttribute("title", "User Dashboard");

		return "normal/user_dashboard";
	}
}