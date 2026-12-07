package com.inspirecamp7.myspringboot4lab.entity;


import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name="book_details")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookDetail {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String description;
    private String language;
    private Integer pageCount;
    private String publisher;
    private String coverImageUrl;
    private String edition;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(unique = true, name="book_id")
    private Book book;
}
