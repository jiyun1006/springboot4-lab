package com.inspirecamp7.myspringboot4lab.repository;

import com.inspirecamp7.myspringboot4lab.entity.Book;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class BookRepositoryTest {
    @Autowired
    BookRepository bookRepository;

    // Transactional 안이기 때문에 수정 테스트에서 book과 updatedBook은 같은 객체로 되어버림.
    @Autowired
    EntityManager em;

    Book book1;
    Book book2;


    @BeforeEach
    void setUp(){
        book1 = bookRepository.save(Book.builder().title("스프링 부트 입문").author("홍길동").isbn("9788956746425")
                .publishDate(LocalDate.of(2025,5,7)).price(30000).build());
        book2 = bookRepository.save(Book.builder().title("JPA 프로그래밍").author("박둘리").isbn("9788956746432")
                .publishDate(LocalDate.of(2025,4,30)).price(35000
        ).build());
        bookRepository.saveAll(List.of(book1, book2));

    }

    @Test
    void testCreateBook(){

        assertThat(book1.getId()).isNotNull();
        assertThat(book1.getTitle()).isEqualTo("스프링 부트 입문");
    }

    @Test
    void testFindByIsbn(){
        Optional<Book> result = bookRepository.findByIsbn("9788956746425");

        assertThat(result).isPresent();
        assertThat(result.get().getTitle()).isEqualTo("스프링 부트 입문");
    }

    @Test
    void testFindByAuthor(){
        List<Book> result = bookRepository.findByAuthor("홍길동");

        // 홍길동 책 한권인지 개수 확인 및 제목 확인
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getTitle()).isEqualTo("스프링 부트 입문");

        // 람다식(메서드 참조 이용한 코드)
//        assertThat(result).extracting(Book -> Book.getAuthor()).containsOnly("홍길동");
        assertThat(result).extracting(Book::getAuthor).containsOnly("홍길동");

    }

    @Test
    void testUpdateBook(){
        Book book = bookRepository.findByIsbn("9788956746425").orElseThrow();

        book.setPrice(10000);
        em.flush();
        em.clear();
        Book updatedBook = bookRepository.findById(book.getId()).orElseThrow();
        assertThat(updatedBook.getPrice()).isEqualTo(10000);
    }

    @Test
    void testDeleteBook(){
        Book book = bookRepository.findByIsbn("9788956746425").orElseThrow();

        bookRepository.deleteById(book.getId());
        assertThat(bookRepository.findById(book.getId())).isEmpty();
    }
}