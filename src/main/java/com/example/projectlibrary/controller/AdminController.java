package com.example.projectlibrary.controller;

import com.example.projectlibrary.model.*;
import com.example.projectlibrary.service.SoldProduct.ISoldProductService;
import com.example.projectlibrary.service.authenticate.IAuthenticateService;
import com.example.projectlibrary.service.book.IBookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.FileCopyUtils;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;
import javax.validation.Valid;

import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private IAuthenticateService authenticateService;

    @Autowired
    private IBookService bookService;

    @Autowired
    private ISoldProductService soldProductService;

    @Value("${img_path}")
    private String bookUpload;

    @Value("${img_user_avatar_path}")
    private String avatarUpload;

    @GetMapping("/homeBookAdmin")
    public String homeAdmin(Model model) {
        bookService.updateAvailableByQuantity(bookService.findAll());
        model.addAttribute("books", bookService.findAll());
        return "admin/home-book-admin";
    }

    @GetMapping("/addBook")
    public ModelAndView showAddBookForm() {
        ModelAndView modelAndView = new ModelAndView("crud/book/create-and-update-book");
        modelAndView.addObject("book", new BookForm());
        modelAndView.addObject("formTitle", "📖 Tạo sách");
        modelAndView.addObject("isEdit", false);
        return modelAndView;
    }

    @GetMapping("/editBook/{id}")
    public ModelAndView showEditBookForm(@PathVariable Long id) {
        Book book = bookService.findById(id);
        BookForm bookForm = new BookForm(book.getId(), book.getTitle(), book.getAuthor(), book.getPublished(), book.getQuantity(), book.getDescription(), book.getPrice(), book.isAvailable(), book.getCategory());
        ModelAndView modelAndView = new ModelAndView("crud/book/create-and-update-book");
        modelAndView.addObject("image", book.getImage());
        modelAndView.addObject("book", bookForm);
        modelAndView.addObject("formTitle", "✏️ Cập nhật sách");
        modelAndView.addObject("isEdit", true);
        return modelAndView;
    }

    @PostMapping("/saveBook")
    public String saveBook(@ModelAttribute("book") BookForm bookForm) {
        MultipartFile multipartFile = bookForm.getImage();
        String fileName = null;

        // Nếu người dùng upload ảnh mới
        if (multipartFile != null && !multipartFile.isEmpty()) {
            fileName = multipartFile.getOriginalFilename();
            Path uploadPath = Paths.get(bookUpload, fileName);
            try {
                FileCopyUtils.copy(multipartFile.getBytes(), uploadPath.toFile());
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        }

        Book book;

        // Nếu là cập nhật (bookForm có ID)
        if (bookForm.getId() != null) {
            book = bookService.findById(bookForm.getId());
            if (book == null) {
                // Không tìm thấy sách để cập nhật
                return "redirect:/admin/homeBookAdmin";
            }

            // Cập nhật thông tin
            book.setTitle(bookForm.getTitle());
            book.setAuthor(bookForm.getAuthor());
            book.setPublished(bookForm.getPublished());
            book.setQuantity(bookForm.getQuantity());
            book.setDescription(bookForm.getDescription());
            book.setPrice(bookForm.getPrice());
            book.setAvailable(bookForm.isAvailable());
            book.setCategory(bookForm.getCategory());

            // Nếu có ảnh mới thì cập nhật
            if (fileName != null) {
                book.setImage(fileName);
            }
        } else {
            // Nếu là thêm mới
            book = new Book(
                    null,
                    fileName != null ? fileName : "", // nếu không có ảnh, gán rỗng
                    bookForm.getTitle(),
                    bookForm.getAuthor(),
                    bookForm.getPublished(),
                    bookForm.getQuantity(),
                    bookForm.getDescription(),
                    bookForm.getPrice(),
                    bookForm.isAvailable(),
                    bookForm.getCategory()
            );
        }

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
    public ModelAndView create() {
        ModelAndView modelAndView = new ModelAndView("crud/admin/create-user");
        modelAndView.addObject("user", new UserForm());
        modelAndView.addObject("formTitle", "👤 Tạo tài khoản");
        return modelAndView;
    }


    @PostMapping("/createUser")
    public String processRegister(@ModelAttribute("user") @Valid UserForm user, BindingResult bindingResult, Model model, HttpSession session) {
        User userMain = (User) session.getAttribute("userMain");
        boolean isCreate = (user.getId() == null || user.getId() == 0);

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
            return "crud/admin/create-user";
        }

        MultipartFile multipartFile = user.getImage();
        String fileName = null;

        if (multipartFile != null && !multipartFile.isEmpty()) {
            fileName = multipartFile.getOriginalFilename();
            Path uploadPath = Paths.get(avatarUpload, fileName);
            try {
                FileCopyUtils.copy(multipartFile.getBytes(), uploadPath.toFile());
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        }

        User userToSave = new User(
                user.getId(),
                fileName != null ? fileName : "",
                user.getUsername(),
                user.getPassword(),
                user.getRole(),
                user.getEmail()
        );
        authenticateService.save(userToSave);
        long id = session.getAttribute("userMain") != null ? ((User) session.getAttribute("userMain")).getId() : 0;
        session.setAttribute("userMain", authenticateService.findById(id));
        return "redirect:/admin/homeUserAdmin";
    }

    @GetMapping("/informationUser")
    public ModelAndView informationUser(HttpSession session) {
        User user = (User) session.getAttribute("userMain");
        UserForm userForm = new UserForm(user.getId(), user.getUsername(), user.getPassword(), user.getEmail(), user.getRole(), user.getAddress(), user.getPhoneNumber());
        ModelAndView modelAndView = new ModelAndView("user/home-setting-user");
        modelAndView.addObject("avatarPath",
                user != null && user.getImage() != null
                        ? "/image/avatar/" + user.getImage()
                        : "/image/avatar/default-avatar.png");
        modelAndView.addObject("userMain", userForm);
        modelAndView.addObject("user", user);
        return modelAndView;
    }

    @PostMapping("/upload-avatar")
    public String uploadAvatar(@RequestParam("file") MultipartFile file, HttpSession session, RedirectAttributes redirectAttributes) {
        User user = (User) session.getAttribute("userMain");
        String fileName = null;
        if (file != null && !file.isEmpty()) {
            fileName = file.getOriginalFilename();
            Path uploadPath = Paths.get(avatarUpload, fileName);
            try {
                FileCopyUtils.copy(file.getBytes(), uploadPath.toFile());
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        }
        user.setImage(fileName);
        authenticateService.save(user);
        session.setAttribute("userMain", user);
        return "redirect:/admin/informationUser";
    }

    @PostMapping("/updateUser")
    public String updateUser(@ModelAttribute("user") @Valid User user, HttpSession session) {
        User userMain = (User) session.getAttribute("userMain");
        userMain.setUsername(user.getUsername());
        userMain.setEmail(user.getEmail());
        userMain.setAddress(user.getAddress());
        userMain.setPhoneNumber(user.getPhoneNumber());
        authenticateService.save(userMain);
        session.setAttribute("userMain", userMain);
        return "redirect:/admin/informationUser";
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
            soldProductInfoList.add(new SoldProductInfo(user.getUsername(), book.getTitle(), soldProduct.getQuantity(), book.getPrice()));
        }

        model.addAttribute("soldInfos", soldProductInfoList);
        return "admin/home-sold-product-admin";
    }
}
