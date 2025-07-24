package com.example.projectlibrary.controller;

import com.example.projectlibrary.model.User;
import com.example.projectlibrary.model.Book;
import com.example.projectlibrary.model.SoldProduct;
import com.example.projectlibrary.model.Cart;
import com.example.projectlibrary.service.authenticate.IAuthenticateService;
import com.example.projectlibrary.service.book.IBookService;
import com.example.projectlibrary.service.SoldProduct.ISoldProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;
import javax.validation.Valid;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

@Controller
@RequestMapping("/homeWorkSpace")
public class UserController {

    @Autowired
    private IBookService bookService;

    @Autowired
    private IAuthenticateService authenticateService;

    @Autowired
    private ISoldProductService soldProductService;

    private Cart cart;

    @GetMapping("")
    public String index(Model model, HttpSession session) {
        cart = (Cart) session.getAttribute("cartList");
        if (cart == null) {
            cart = new Cart(new ArrayList<>());
        }
        model.addAttribute("cartList", cart.getSoldProductList());
        model.addAttribute("cartItemCount", cart.getSoldProductList().size());
        bookService.updateAvailableByQuantity(bookService.findAll());
        model.addAttribute("books", bookService.findAll());
        return "user/home-book-user";
    }

    @GetMapping("/settings")
    public String settings(Model model, HttpSession session) {
        User user = (User) session.getAttribute("userMain");
        model.addAttribute("userMain", user);
        return "user/home-setting-user";
    }

    @GetMapping("/editUser/{id}")
    public String editUser(@PathVariable Long id, Model model) {
        model.addAttribute("user", authenticateService.findById(id));
        model.addAttribute("formTitle", "✏️ Cập nhật tài khoản");
        model.addAttribute("isEdit", true);
        return "crud/user/create-and-update-user";
    }

    @PostMapping("/saveUser")
    public String processRegister(@ModelAttribute("user") @Valid User user,
                                  BindingResult bindingResult, Model model, HttpSession session) {
        boolean isCreate = (user.getId() == null || user.getId() == 0);
        // Kiểm tra confirm password
        if (!user.getPassword().equals(user.getConfirmPassword())) {
            bindingResult.rejectValue("confirmPassword", "error.authenticate", "Mật khẩu xác nhận không khớp");
        }
        // Chỉ kiểm tra trùng username khi thêm mới
        if (isCreate && authenticateService.existsByUsername(user.getUsername())) {
            bindingResult.rejectValue("username", "error.authenticate", "Tên đăng nhập đã tồn tại");
        }
        if (bindingResult.hasErrors()) {
            model.addAttribute("formTitle", isCreate ? "Thêm người dùng mới" : "Cập nhật người dùng");
            model.addAttribute("isEdit", !isCreate);
            return "crud/user/create-and-update-user";
        }
        authenticateService.save(user);
        session.setAttribute("userMain", authenticateService.findById(user.getId()));
        return "redirect:/homeWorkSpace/settings";
    }
    @GetMapping("/search")
    public String search(@RequestParam("keyword") String keyword, Model model) {
        model.addAttribute("books", bookService.findByTitle(keyword));
        model.addAttribute("keyword", keyword); // Để giữ lại chữ đã nhập
        return "user/home-book-user";
    }
    @GetMapping("/rent/{id}")
    public String rentBook(@PathVariable Long id, Model model, HttpSession session) {
        cart = (Cart) session.getAttribute("cartList");
        if (cart == null) {
            cart = new Cart(new ArrayList<>());
        }
        model.addAttribute("cartItemCount", cart.getSoldProductList().size());
        model.addAttribute("book", bookService.findById(id));
        return "user/home-book-rent-request";
    }
    @PostMapping("/rent/confirmRent/{id}")
    public String confirmRent(@PathVariable Long id, @RequestParam("quantity") int quantity, HttpSession session) {
        User user = (User) session.getAttribute("userMain");
        Book book = bookService.findById(id);
        SoldProduct soldProduct = new SoldProduct(user, book, quantity);
        cart.getSoldProductList().add(soldProduct);
        session.setAttribute("cartList", cart);
        return "redirect:/homeWorkSpace";
    }
    @GetMapping("/cart")
    public String cart(Model model, HttpSession session) {
        cart = (Cart) session.getAttribute("cartList");
        if (cart == null) {
            cart = new Cart(new ArrayList<>());
        }
        model.addAttribute("cartList", cart.getSoldProductList());
        model.addAttribute("cartItemCount", cart.getSoldProductList().size());
        return "user/home-cart-user";
    }

    @GetMapping("/cart/remove/{id}")
    public String removeCart(@PathVariable Long id, HttpSession session) {
        cart = (Cart) session.getAttribute("cartList");
        if (cart == null) {
            cart = new Cart(new ArrayList<>());
        }
        List<SoldProduct> cartList = cart.getSoldProductList();

        for (SoldProduct item : cartList) {
            if (item.getId().equals(id)) {
                cartList.remove(item);
                break;
            }
        }
        session.setAttribute("cartList", cart);
        return "redirect:/homeWorkSpace/cart";
    }

    @GetMapping("/cart/checkoutItem/{id}")
    public String clearCart(@PathVariable Long id, HttpSession session) {
        Cart cart = (Cart) session.getAttribute("cartList");
        if (cart == null) {
            cart = new Cart(new ArrayList<>());
        }

        List<SoldProduct> updatedCartList = new ArrayList<>(cart.getSoldProductList());
        SoldProduct selectedItem = null;

        // Tìm sản phẩm theo id
        for (SoldProduct item : cart.getSoldProductList()) {
            if (item.getId().equals(id)) {
                selectedItem = item;
                break;
            }
        }

        if (selectedItem != null) {
            updatedCartList.remove(selectedItem);            // xóa khỏi cart
            soldProductService.save(selectedItem);           // lưu vào DB
            cart.setSoldProductList(updatedCartList);        // cập nhật giỏ hàng

            String title = selectedItem.getBook().getTitle();          // lấy tiêu đề sách
            int soldQuantity = selectedItem.getQuantity();   // lấy số lượng mua

            Book book = bookService.findByTitle(title).get(0);
            if (book != null) {
                int updatedQuantity = book.getQuantity() - soldQuantity;
                bookService.updateQuantityByTitle(title, updatedQuantity);
            }
        }

        session.setAttribute("cartList", cart);
        return "redirect:/homeWorkSpace";
    }

}