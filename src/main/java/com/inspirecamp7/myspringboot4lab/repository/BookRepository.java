package com.inspirecamp7.myspringboot4lab.repository;

import com.inspirecamp7.myspringboot4lab.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BookRepository extends JpaRepository<Book, Long> {
    Optional<Book> findByIsbn(String isbn);
    List<Book> findByAuthor(String author);
    List<Book> findByAuthorContainingIgnoreCase(String author);
    List<Book> findByTitleContainingIgnoreCase(String title);
    boolean existsByIsbn(String isbn);

    @Query("select b from Book b left join fetch b.bookDetail where b.id = :id")
    Optional<Book> findByIdWithBookDetail(@Param("id") Long id);

    @Query("SELECT b FROM Book b JOIN FETCH b.bookDetail WHERE b.isbn = :isbn")
    Optional<Book> findByIsbnWithBookDetail(@Param("isbn") String isbn);

    //Publisher 관련 새로 추가된 메서드
    List<Book> findByPublisherId(Long publisherId);
    Long countByPublisherId(@Param("publisherId") Long publisherId);

    @Query("select b from Book b left join fetch b.bookDetail left join fetch b.publisher where b.id = :id")
    Optional<Book> findByIdWithAllDetails(@Param("id") Long id);

}
