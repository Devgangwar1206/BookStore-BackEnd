package com.store.controller;

import com.store.entity.Book;
import com.store.entity.MyBookList;
import com.store.services.BookService;
import com.store.services.MyBookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/api")
public class BookApiController {

    @Autowired
    private BookService bookService;

    @Autowired
    private MyBookService myBookService;

    // ================= BOOK APIs =================

    // GET ALL BOOKS
    @GetMapping("/books")
    public List<Book> getAllBooks() {
        return bookService.getAllBooks();
    }

    // GET BOOK BY ID
    @GetMapping("/books/{id}")
    public Book getBookById(@PathVariable int id) {
        return bookService.findById(id);
    }

    // ADD BOOK
    @PostMapping("/books")
    public Book addBook(@RequestBody Book book) {
        bookService.save(book);
        return book;
    }

    // UPDATE BOOK
    @PutMapping("/books/{id}")
    public Book updateBook(@PathVariable int id, @RequestBody Book book) {
        book.setId(id);
        bookService.update(book);
        return book;
    }

    // DELETE BOOK
    @DeleteMapping("/books/{id}")
    public void deleteBook(@PathVariable int id) {
        bookService.deleteById(id);
    }

    // ================= MY BOOK (CART) APIs =================
    @PostMapping("/mybooks/{bookId}")
    public void addToCart(@PathVariable int bookId) {
        Book book = bookService.findById(bookId);

        MyBookList myBook = new MyBookList(
            book.getId(),
            book.getAuthor(),
            book.getName(),
            book.getPrice()
        );

        myBookService.saveMyBooks(myBook);
    }


    // GET MY BOOKS (CART)
    @GetMapping("/mybooks")
    public List<MyBookList> getMyBooks() {
        return myBookService.getAllBooks();
    }
}
