package com.smart.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import com.smart.dao.UserRepository;
import com.smart.entities.User;
import com.smart.helper.Message;

import jakarta.servlet.http.HttpSession;

import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class HomeController {

	@Autowired
	private UserRepository userRepository;

	// home
	@GetMapping("/home")
	public String home(Model model) {
		model.addAttribute("title", "Home - Smart Contact Manager");
		return "home";
	}
	
	//about
	@GetMapping("/about")
	public String about(Model model) {
		model.addAttribute("title", "About - Smart Contact Manager");
		return "about";
	}
	
	//contact
		@GetMapping("/contact")
		public String contact(Model model) {
			model.addAttribute("title", "Contact - Smart Contact Manager");
			return "contact";
		}

	// signup
	@GetMapping("/signup")
	public String signup(Model model) {
		model.addAttribute("title", "Register - Smart Contact Manager");
		model.addAttribute("user", new User());
		return "signup";
	}

	// login
	@GetMapping("/login")
	public String login(Model model) {
		model.addAttribute("title", "Login - Smart Contact Manager");
		return "login";
	}

	// register user
	@PostMapping("/do_register")
	public String registerUser(@ModelAttribute User user, @RequestParam(defaultValue = "false") boolean agreement,
			RedirectAttributes redirectAttributes) {

		try {

			if (!agreement) {
				throw new Exception("Please accept Terms and Conditions");
			}

			User existingUser = userRepository.findByEmail(user.getEmail());

			if (existingUser != null) {
				redirectAttributes.addFlashAttribute("message",
						new Message("Account already exists! Please Login.", "alert-warning"));

				return "redirect:/login";
			}

			user.setRole("ROLE_USER");
			user.setEnabled(true);
			user.setImageUrl("default.png");

			userRepository.save(user);

			redirectAttributes.addFlashAttribute("message", new Message("Successfully Registered !!", "alert-success"));

			return "redirect:/signup";

		} catch (Exception e) {

			redirectAttributes.addFlashAttribute("message",
					new Message("Something went wrong !! " + e.getMessage(), "alert-danger"));

			return "redirect:/signup";
		}
	}

	@PostMapping("/do_login")
	public String doLogin(@RequestParam String email, @RequestParam String password, HttpSession session,
			RedirectAttributes redirectAttributes) {

		User user = userRepository.findByEmail(email);

		if (user == null) {
			redirectAttributes.addFlashAttribute("message", new Message("User not found!", "alert-danger"));
			return "redirect:/login";
		}

		if (!user.getPassword().equals(password)) {
			redirectAttributes.addFlashAttribute("message", new Message("Wrong password!", "alert-danger"));
			return "redirect:/login";
		}
		session.setAttribute("email", user.getEmail());
		session.setAttribute("user", user);

		return "redirect:/user/index";
	}
	
	
	
	
	//email message
	
	@Autowired
	private JavaMailSender mailSender;

	@PostMapping("/send-message")
	public String sendMessage(

	        @RequestParam("name") String name,
	        @RequestParam("email") String email,
	        @RequestParam("subject") String subject,
	        @RequestParam("message") String message,

	        Model model) {

	    SimpleMailMessage mail = new SimpleMailMessage();

	    mail.setTo("smartcontactmanager.support@gmail.com");

	    mail.setSubject("New Contact Message : " + subject);

	    mail.setText(
	            "Name : " + name +
	            "\nEmail : " + email +
	            "\n\nMessage : \n" + message);

	    mailSender.send(mail);

	    model.addAttribute("success",
	            "Message Sent Successfully!");

	    return "contact";
	}
}