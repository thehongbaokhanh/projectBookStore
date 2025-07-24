package com.example.projectlibrary.controller;

import com.example.projectlibrary.model.*;
import com.example.projectlibrary.service.SoldProduct.ISoldProductService;
import com.example.projectlibrary.service.authenticate.IAuthenticateService;
import com.example.projectlibrary.service.book.IBookService;
import com.sun.org.apache.bcel.internal.generic.MONITORENTER;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;
import javax.validation.Valid;

import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private IAuthenticateService authenticateService;

    @Autowired
    private IBookService bookService;

    @Autowired
    private ISoldProductService soldProductService;

    @GetMapping("/homeBookAdmin")
    public String homeAdmin(Model model) {
        model.addAttribute("books", bookService.findAll());
        return "admin/home-book-admin";
    }

    @GetMapping("/addBook")
    public String showAddBookForm(Model model) {
        model.addAttribute("book", new Book());
        model.addAttribute("formTitle", "📕 Thêm sách mới");
        model.addAttribute("isEdit", false);
        return "crud/book/create-and-update-book";
    }

    @GetMapping("/editBook/{id}")
    public String showEditBookForm(@PathVariable Long id, Model model) {
        Book book = bookService.findById(id);
        model.addAttribute("book", book);
        model.addAttribute("formTitle", "✏️ Cập nhật sách");
        model.addAttribute("isEdit", true);
        return "crud/book/create-and-update-book";
    }

    @PostMapping("/saveBook")
    public String saveBook(@ModelAttribute("book") Book book) {
        bookService.save(book);
        return "redirect:/admin/homeBookAdmin";
    }

    @GetMapping("/deleteBook/{id}")
    public String deleteBook(@PathVariable Long id) {
        bookService.delete(id);
        return "redirect:/admin/homeBookAdmin";
    }

    @PostMapping("/searchBook")
    public String searchBook(@RequestParam String keyword, Model model) {
        model.addAttribute("books", bookService.findByTitle(keyword));
        return "admin/home-book-admin";
    }

    @GetMapping("/homeUserAdmin")
    public String allUser(Model model, HttpSession session) {
        User userMain = (User) session.getAttribute("userMain");
        model.addAttribute("userMain", userMain);
        model.addAttribute("users", authenticateService.findAllByRole());
        boolean isSearch = false;
        model.addAttribute("isSearch", isSearch);
        return "admin/home-user-admin";
    }

    @GetMapping("/addUser")
    public String create(Model model) {
        model.addAttribute("user", new User());
        model.addAttribute("formTitle", "👤 Tạo tài khoản");
        model.addAttribute("isEdit", false);
        return "crud/admin/create-and-update-user";
    }

    @GetMapping("/editUser/{id}")
    public String editUser(@PathVariable Long id, Model model) {
        model.addAttribute("user", authenticateService.findById(id));
        model.addAttribute("formTitle", "✏️ Cập nhật tài khoản");
        model.addAttribute("isEdit", true);
        return "crud/admin/create-and-update-user";
    }

    @PostMapping("/saveUser")
    public String processRegister(@ModelAttribute("user") @Valid User user,
                                  BindingResult bindingResult, Model model, HttpSession session) {
        User userMain = (User) session.getAttribute("userMain");
        boolean isCreate = (user.getId() == null || user.getId() == 0);

        // Kiểm tra confirm password
        if (!user.getPassword().equals(user.getConfirmPassword())) {
            bindingResult.rejectValue("confirmPassword", "error.authenticate", "Mật khẩu xác nhận không khớp");
        }

        // Chỉ kiểm tra trùng username khi thêm mới
        if (isCreate && authenticateService.existsByUsername(user.getUsername())) {
            bindingResult.rejectValue("username", "error.authenticate", "Tên đăng nhập đã tồn tại");
        }

        // Nếu là update và user đang chỉnh là chính mình thì không cho đổi role
        if (!isCreate && userMain != null && userMain.getId().equals(user.getId()) && !userMain.getRole().equals(user.getRole())) {
            bindingResult.rejectValue("role", "error.authenticate", "Không thể thay đổi quyền của bản thân.");
        }

        if (bindingResult.hasErrors()) {
            model.addAttribute("formTitle", isCreate ? "Thêm người dùng mới" : "Cập nhật người dùng");
            model.addAttribute("isEdit", !isCreate);
            return "crud/admin/create-and-update-user";
        }

        authenticateService.save(user);
        long id = session.getAttribute("userMain") != null ? ((User) session.getAttribute("userMain")).getId() : 0;
        session.setAttribute("userMain", authenticateService.findById(id));
        return "redirect:/admin/homeUserAdmin";
    }

    @PostMapping("/searchUser")
    public String searchUser(@RequestParam("keyword") String keyword, Model model, HttpSession session) {
        User userMain = (User) session.getAttribute("userMain");
        model.addAttribute("userMain", userMain);

        if (keyword == null || keyword.trim().isEmpty()) {
            return "redirect:/admin/homeUserAdmin";
        }

        // Nếu tìm đúng chính user đang đăng nhập
        if (keyword.equals(userMain.getUsername())) {
            List<User> matchedUsers = new ArrayList<>();
            matchedUsers.add(userMain); // chỉ chứa chính userMain
            model.addAttribute("users", matchedUsers);
        } else {
            // Tìm các user theo từ khóa
            model.addAttribute("users", authenticateService.findAuthenticateByUsername(keyword));
        }

        model.addAttribute("isSearch", true);
        return "admin/home-user-admin";
    }


    @GetMapping("/settings")
    public String settings(Model model, HttpSession session) {
        User user = (User) session.getAttribute("userMain");
        model.addAttribute("userMain", user);
        return "admin/home-setting-admin";
    }

    @GetMapping("/rent")
    public String rent(Model model) {
        List<SoldProduct> soldProducts = soldProductService.findAll();
        List<SoldProductInfo> soldProductInfoList = new ArrayList<>();

        for (SoldProduct soldProduct : soldProducts) {
            Book book = soldProduct.getBook();
            User user = soldProduct.getUser();
            soldProductInfoList.add(new SoldProductInfo(
                    user.getUsername(),
                    book.getTitle(),
                    soldProduct.getQuantity(),
                    book.getPrice()
            ));
        }

        model.addAttribute("soldInfos", soldProductInfoList);
        return "admin/home-soldProduct-admin";
    }
}
