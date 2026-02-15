package com.store.controller;

import com.store.entity.Book;

import com.store.entity.MyBookList;
import com.store.services.BookService;
import com.store.services.MyBookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.List;
@CrossOrigin(origins = "http://localhost:5173")
@Controller
@RequestMapping("/")
public class BookController {

    @Autowired
    private BookService bookService;

    @Autowired
    private MyBookService myBookService;

    @GetMapping("/home")
    public String home() {
        return "home";
    }

    @GetMapping("/book_register")
    public String bookRegister() {
        return "bookRegister";
    }

    @GetMapping("/available_books")
    public String getAllBooks(Model model) {
        List<Book> list = bookService.getAllBooks();
        model.addAttribute("book", list);
        return "availableBooks";
    }

    @GetMapping("/my_books")
    public String myBooks(Model model) {
        List<MyBookList> myList = myBookService.getAllBooks();
        model.addAttribute("myBook", myList);
        
        // We send the bookService to the HTML so Thymeleaf can look up the image by ID
        model.addAttribute("bookService", bookService); 
        return "myBooks";
    }

    @PostMapping("/save")
    public String addBook(@ModelAttribute Book book,
                          @RequestParam(value = "imageFile", required = false) MultipartFile file) throws IOException {

        if (file != null && !file.isEmpty()) {
            String fileName = file.getOriginalFilename();
            
            // This targets the actual target folder that the browser reads from
            String uploadDir = new File("target/classes/static/images/").getAbsolutePath();
            
            File uploadFolder = new File(uploadDir);
            if (!uploadFolder.exists()) uploadFolder.mkdirs();

            File saveFile = new File(uploadFolder + File.separator + fileName);
            file.transferTo(saveFile);

            book.setImage(fileName); 
        }

        bookService.save(book);
        return "redirect:/available_books";
    }

    @GetMapping("/editBook/{id}")
    public String editList(@PathVariable("id") int id, Model model) {
        Book b = bookService.findById(id);
        model.addAttribute("book", b);
        return "editBook";
    }

    @PostMapping("/edit/{id}")
    public String editBook(@PathVariable("id") int id,
                           @ModelAttribute Book book,
                           @RequestParam(value = "imageFile", required = false) MultipartFile file) throws IOException {

        if (file != null && !file.isEmpty()) {
            String fileName = file.getOriginalFilename();
            String uploadDir = Paths.get("src/main/resources/static/images/").toAbsolutePath().toString();
            
            File uploadFolder = new File(uploadDir);
            if (!uploadFolder.exists()) uploadFolder.mkdirs();

            File saveFile = new File(uploadDir + File.separator + fileName);
            file.transferTo(saveFile);

            book.setImage(fileName);
        } else {
            Book existingBook = bookService.findById(id);
            book.setImage(existingBook.getImage());
        }

        book.setId(id); 
        bookService.update(book);
        return "redirect:/available_books";
    }

    @GetMapping("/list/{id}")
    public String getMyList(@PathVariable("id") int id) {
        Book book = bookService.findById(id);
        MyBookList myBookList = new MyBookList(book.getId(), book.getName(), book.getAuthor(), book.getPrice());
        myBookService.saveMyBooks(myBookList);
        return "redirect:/my_books";
    }

    @GetMapping("/deleteBook/{id}")
    public String deleteList(@PathVariable("id") int id) {
        bookService.deleteById(id);
        return "redirect:/available_books";
    }
}