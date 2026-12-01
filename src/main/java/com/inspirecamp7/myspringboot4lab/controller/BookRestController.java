package com.inspirecamp7.myspringboot4lab.controller;


import com.inspirecamp7.myspringboot4lab.entity.Book;
import com.inspirecamp7.myspringboot4lab.exception.BusinessException;
import com.inspirecamp7.myspringboot4lab.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/books")
@RequiredArgsConstructor
public class BookRestController {
    private final BookRepository bookRepository;

    @PostMapping
    public Book create(@RequestBody Book book){
        return bookRepository.save(book);
    }

    @GetMapping
    public List<Book> getBooks(){
        return bookRepository.findAll();
    }


    // map, orElse 방법
    @GetMapping("/{id}")
    public ResponseEntity<Book> getBookById(@PathVariable Long id ){
        return bookRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // BusinessException 방법
    @GetMapping("/isbn/{isbn}")
    public Book getBookByIsbn(@PathVariable String isbn){
        return bookRepository.findByIsbn(isbn)
                .orElseThrow(() -> new BusinessException("해당 ISBN : " + isbn + "이 존재하지 않습니다.", HttpStatus.NOT_FOUND));
    }

    @PutMapping("/{id}")
    public Book updateBook(@PathVariable Long id, @RequestBody Book bookDetail ){
        Book book = bookRepository.findById(id).orElseThrow(() -> new BusinessException("해당 ID : " + id + "의 책이 없습니다", HttpStatus.NOT_FOUND));
        book.setTitle(bookDetail.getTitle());
        book.setPrice(bookDetail.getPrice());
        book.setAuthor(bookDetail.getAuthor());
        book.setIsbn(bookDetail.getIsbn());
        book.setPublishDate(bookDetail.getPublishDate());

        return bookRepository.save(book);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBook(@PathVariable Long id){
        Book book = bookRepository.findById(id).orElseThrow(() -> new BusinessException("존재하지 않는 ID 입니다", HttpStatus.NOT_FOUND));
        bookRepository.delete(book);
        return ResponseEntity.noContent().build();
    }




}
