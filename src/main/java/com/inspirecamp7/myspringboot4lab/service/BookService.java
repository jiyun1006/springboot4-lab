package com.inspirecamp7.myspringboot4lab.service;

import com.inspirecamp7.myspringboot4lab.controller.dto.BookDTO;
import com.inspirecamp7.myspringboot4lab.entity.Book;
import com.inspirecamp7.myspringboot4lab.exception.BusinessException;
import com.inspirecamp7.myspringboot4lab.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BookService {
    private final BookRepository bookRepository;

    // 조회 기능 4가지
    public List<BookDTO.BookResponse> getAllBooks(){
        return bookRepository.findAll()
                .stream()
                .map(BookDTO.BookResponse::from)
                .toList();
    }

    public List<BookDTO.BookResponse> getBooksByAuthor(String author){
        return bookRepository.findByAuthor(author)
                .stream()
                .map(BookDTO.BookResponse::from)
                .toList();
    }

    public BookDTO.BookResponse getBookById(Long id){
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Id에 맞는 책이 없습니다.", HttpStatus.NOT_FOUND));
        return BookDTO.BookResponse.from(book);
    }


    public BookDTO.BookResponse getBookByIsbn(String isbn){
        Book book = bookRepository.findByIsbn(isbn)
                .orElseThrow(() -> new BusinessException("ISBN에 맞는 책이 없습니다.", HttpStatus.NOT_FOUND));
        return BookDTO.BookResponse.from(book);
    }

    // DTO create
    @Transactional
    public BookDTO.BookResponse createBook(BookDTO.BookCreateRequest request){
        Book entity = request.toEntity();
        Book saved = bookRepository.save(entity);
        return BookDTO.BookResponse.from(saved);
    }

    @Transactional
    public void deleteBook(Long id){
        Book book = bookRepository.findById(id).orElseThrow(() ->
                new BusinessException("해당 ID값은 존재하지 않습니다.", HttpStatus.NOT_FOUND));
        bookRepository.delete(book);
    }

    @Transactional
    public BookDTO.BookResponse updateBook(Long id, BookDTO.BookUpdateRequest request){
        Book book = bookRepository.findById(id).orElseThrow(() ->
                new BusinessException("해당 ID값은 존재하지 않습니다.", HttpStatus.NOT_FOUND));

        if(request.getTitle() != null){ // 일반적인 if 문
            book.setTitle(request.getTitle());
        }

        // Optional 버전
        Optional.ofNullable(request.getAuthor()).ifPresent(book::setAuthor);
        Optional.ofNullable(request.getPrice()).ifPresent(book::setPrice);
        Optional.ofNullable(request.getPublishDate()).ifPresent(book::setPublishDate);

        return BookDTO.BookResponse.from(book);

    }
}
