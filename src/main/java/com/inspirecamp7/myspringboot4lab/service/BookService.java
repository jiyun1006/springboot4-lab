package com.inspirecamp7.myspringboot4lab.service;

import com.inspirecamp7.myspringboot4lab.controller.dto.BookDTO;
import com.inspirecamp7.myspringboot4lab.entity.Book;
import com.inspirecamp7.myspringboot4lab.entity.BookDetail;
import com.inspirecamp7.myspringboot4lab.entity.Publisher;
import com.inspirecamp7.myspringboot4lab.exception.BusinessException;
import com.inspirecamp7.myspringboot4lab.exception.ErrorCode;
import com.inspirecamp7.myspringboot4lab.repository.BookRepository;
import com.inspirecamp7.myspringboot4lab.repository.PublisherRepository;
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
    private final PublisherRepository publisherRepository;

    // 조회 기능 4가지
    public List<BookDTO.Response> getAllBooks(){
        return bookRepository.findAll()
                .stream()
                .map(BookDTO.Response::fromEntity)
                .toList();
    }

    public List<BookDTO.Response> getBooksByAuthor(String author){
        return bookRepository.findByAuthor(author)
                .stream()
                .map(BookDTO.Response::fromEntity)
                .toList();
    }

    public List<BookDTO.Response> getBooksByAuthorContaining(String author){
        return bookRepository.findByAuthorContainingIgnoreCase(author)
                .stream()
                .map(BookDTO.Response::fromEntity)
                .toList();
    }

    public List<BookDTO.Response> getBooksByTitleContaining(String title){
        return bookRepository.findByTitleContainingIgnoreCase(title)
                .stream()
                .map(BookDTO.Response::fromEntity)
                .toList();
    }

    public BookDTO.Response getBookById(Long id){
        Book book = bookRepository.findByIdWithAllDetails(id)
                .orElseThrow(() -> new BusinessException("Id에 맞는 책이 없습니다.", HttpStatus.NOT_FOUND));
        return BookDTO.Response.fromEntity(book);
    }


    public BookDTO.Response getBookByIsbn(String isbn){
        Book book = bookRepository.findByIsbn(isbn)
                .orElseThrow(() -> new BusinessException("ISBN에 맞는 책이 없습니다.", HttpStatus.NOT_FOUND));
        return BookDTO.Response.fromEntity(book);
    }

    // Publisher 부분
    public List<BookDTO.Response> getBooksByPublisherId(Long publisherId){
        return bookRepository.findByPublisherId(publisherId)
                .stream()
                .map(BookDTO.Response::fromEntity)
                .toList();
    }

    // DTO create
    @Transactional
    public BookDTO.Response createBook(BookDTO.Request request){
        if (bookRepository.existsByIsbn(request.getIsbn())) {
            throw new BusinessException("이미 존재하는 ISBN입니다.", HttpStatus.CONFLICT);
        }

        Publisher publisher = publisherRepository.findById(request.getPublisherId()).orElseThrow(()
                -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND,"Publisher", "id", request.getPublisherId()));

        Book book = Book.builder()
                .title(request.getTitle())
                .author(request.getAuthor())
                .isbn(request.getIsbn())
                .price(request.getPrice())
                .publishDate(request.getPublishDate())
                .build();

        if (request.getDetailRequest() != null) {
            BookDTO.BookDetailDTO d = request.getDetailRequest();
            BookDetail detail = BookDetail.builder()
                    .description(d.getDescription())
                    .language(d.getLanguage())
                    .pageCount(d.getPageCount())
                    .publisher(d.getPublisher())
                    .coverImageUrl(d.getCoverImageUrl())
                    .edition(d.getEdition())
                    .build();
            book.setBookDetail(detail);
        }

        publisher.addBook(book);

        Book saved = bookRepository.save(book);
        return BookDTO.Response.fromEntity(saved);
    }

    @Transactional
    public void deleteBook(Long id){
        Book book = bookRepository.findById(id).orElseThrow(() ->
                new BusinessException("해당 ID값은 존재하지 않습니다.", HttpStatus.NOT_FOUND));
        bookRepository.delete(book);
    }

    @Transactional
    public BookDTO.Response updateBook(Long id, BookDTO.Request request){
        Book book = bookRepository.findById(id).orElseThrow(() ->
                new BusinessException("해당 ID값은 존재하지 않습니다.", HttpStatus.NOT_FOUND));

        if(request.getTitle() != null){ // 일반적인 if 문
            book.setTitle(request.getTitle());
        }

        // Optional 버전
        Optional.ofNullable(request.getAuthor()).ifPresent(book::setAuthor);
        Optional.ofNullable(request.getPrice()).ifPresent(book::setPrice);
        Optional.ofNullable(request.getPublishDate()).ifPresent(book::setPublishDate);

        if (request.getIsbn() != null && !request.getIsbn().equals(book.getIsbn())) {
            if (bookRepository.existsByIsbn(request.getIsbn())) {
                throw new BusinessException("이미 존재하는 ISBN입니다.", HttpStatus.CONFLICT);
            }
            book.setIsbn(request.getIsbn());
        }

        Long newPublisherId = request.getPublisherId();
        Publisher oldPublisher = book.getPublisher();

        if (newPublisherId != null
                && (oldPublisher == null || !oldPublisher.getId().equals(newPublisherId))) {
            Publisher newPublisher = publisherRepository.findById(newPublisherId)
                    .orElseThrow(() -> new BusinessException(
                            ErrorCode.RESOURCE_NOT_FOUND, "Publisher", "id", newPublisherId));
            if (oldPublisher != null) {
                oldPublisher.removeBook(book);
            }
            newPublisher.addBook(book);
        }

        return BookDTO.Response.fromEntity(book);

    }

    // PATCH 기능
    @Transactional
    public BookDTO.Response patchBook(Long id, BookDTO.PatchRequest request){
        Book book = bookRepository.findById(id).orElseThrow(() ->
                new BusinessException("해당 ID값은 존재하지 않습니다.", HttpStatus.NOT_FOUND));

        Optional.ofNullable(request.getTitle()).ifPresent(book::setTitle);
        Optional.ofNullable(request.getAuthor()).ifPresent(book::setAuthor);
        Optional.ofNullable(request.getPrice()).ifPresent(book::setPrice);
        Optional.ofNullable(request.getPublishDate()).ifPresent(book::setPublishDate);

        if (request.getIsbn() != null && !request.getIsbn().equals(book.getIsbn())) {
            if (bookRepository.existsByIsbn(request.getIsbn())) {
                throw new BusinessException("이미 존재하는 ISBN입니다.", HttpStatus.CONFLICT);
            }
            book.setIsbn(request.getIsbn());
        }

        if (request.getDetailRequest() != null) {
            BookDTO.BookDetailPatchRequest d = request.getDetailRequest();
            BookDetail detail = book.getBookDetail();
            if (detail == null) {
                detail = BookDetail.builder().build();
                book.setBookDetail(detail);
            }
            Optional.ofNullable(d.getDescription()).ifPresent(detail::setDescription);
            Optional.ofNullable(d.getLanguage()).ifPresent(detail::setLanguage);
            Optional.ofNullable(d.getPageCount()).ifPresent(detail::setPageCount);
            Optional.ofNullable(d.getPublisher()).ifPresent(detail::setPublisher);
            Optional.ofNullable(d.getCoverImageUrl()).ifPresent(detail::setCoverImageUrl);
            Optional.ofNullable(d.getEdition()).ifPresent(detail::setEdition);
        }

        return BookDTO.Response.fromEntity(book);
    }

    @Transactional
    public BookDTO.Response patchBookDetail(Long id, BookDTO.BookDetailPatchRequest request){
        Book book = bookRepository.findById(id).orElseThrow(() ->
                new BusinessException("해당하는 ID가 없습니다.", HttpStatus.NOT_FOUND));
        BookDetail detail = book.getBookDetail();
        if (detail == null) {
            detail = BookDetail.builder().build();
            book.setBookDetail(detail);
        }

        Optional.ofNullable(request.getDescription()).ifPresent(detail::setDescription);
        Optional.ofNullable(request.getLanguage()).ifPresent(detail::setLanguage);
        Optional.ofNullable(request.getPageCount()).ifPresent(detail::setPageCount);
        Optional.ofNullable(request.getPublisher()).ifPresent(detail::setPublisher);
        Optional.ofNullable(request.getCoverImageUrl()).ifPresent(detail::setCoverImageUrl);
        Optional.ofNullable(request.getEdition()).ifPresent(detail::setEdition);

        return BookDTO.Response.fromEntity(book);
    }
}
