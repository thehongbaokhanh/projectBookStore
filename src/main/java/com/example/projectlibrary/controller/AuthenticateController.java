package com.example.projectlibrary.controller;

import com.example.projectlibrary.model.User;
import com.example.projectlibrary.model.UserForm;
import com.example.projectlibrary.service.authenticate.IAuthenticateService;
import com.example.projectlibrary.service.book.IBookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.servlet.http.HttpSession;
import javax.validation.Valid;

@Controller
@RequestMapping("/authenticate")
public class AuthenticateController {
    @Autowired
    private IAuthenticateService authenticateService;

    @Autowired
    private IBookService bookService;

    @GetMapping("")
    public String index(Model model) {
        User user = new User();
        model.addAttribute("userLogin", user);
        return "authenticate/logIn";
    }

    @PostMapping("/login")
    public String login(RedirectAttributes redirectAttributes, @ModelAttribute User user, HttpSession session) {
        long id = authenticateService.getIdByUsernameAndPassword(user.getUsername(), user.getPassword());
        if (id == -1) {
            redirectAttributes.addFlashAttribute("errorMessage", "Wrong username or password");
            return "redirect:/authenticate";
        }else if (authenticateService.findById(id).getRole().equals("admin")) {
            User user1 = authenticateService.findById(id);
            session.setAttribute("userMain", user1);
            return "redirect:/admin/homeBookAdmin";
        } else {
            User user1 = authenticateService.findById(id);
            session.setAttribute("userMain", user1);
            return "redirect:/homeWorkSpace";
        }
    }

    @GetMapping("/register")
    public String register(Model model) {
        UserForm user = new UserForm();
        model.addAttribute("user", user);
        return "authenticate/register";
    }

    @PostMapping("/register")
    public String processRegister(@ModelAttribute("user") @Valid UserForm user, BindingResult bindingResult, Model model) {

        // Kiểm tra confirm password
        if (!user.getPassword().equals(user.getConfirmPassword())) {
            bindingResult.rejectValue("confirmPassword", "error.authenticate", "Mật khẩu xác nhận không khớp");
        }

        // Kiểm tra username đã tồn tại
        if (authenticateService.existsByUsername(user.getUsername())) {
            bindingResult.rejectValue("username", "error.authenticate", "Tên đăng nhập đã tồn tại");
        }

        if (bindingResult.hasErrors()) {
            return "authenticate/register";
        }
        user.setRole("user");
        User userMain = new User(user.getId(), user.getUsername(), user.getPassword(), user.getEmail(), user.getRole());
        authenticateService.save(userMain);
        return "redirect:/authenticate";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/authenticate";
    }

}
