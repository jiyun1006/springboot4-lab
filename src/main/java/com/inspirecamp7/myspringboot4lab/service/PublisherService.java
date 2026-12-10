package com.inspirecamp7.myspringboot4lab.service;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.inspirecamp7.myspringboot4lab.controller.dto.PublisherDTO;
import com.inspirecamp7.myspringboot4lab.entity.Book;
import com.inspirecamp7.myspringboot4lab.entity.Publisher;
import com.inspirecamp7.myspringboot4lab.exception.BusinessException;
import com.inspirecamp7.myspringboot4lab.exception.ErrorCode;
import com.inspirecamp7.myspringboot4lab.repository.BookRepository;
import com.inspirecamp7.myspringboot4lab.repository.PublisherRepository;
import jakarta.persistence.CascadeType;
import jakarta.persistence.FetchType;
import jakarta.persistence.OneToMany;
import lombok.Builder;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PublisherService {
    private final PublisherRepository publisherRepository;
    private final BookRepository bookRepository;

    public List<PublisherDTO.SimpleResponse> getAllPublishers(){
        return publisherRepository.findAll()
                .stream()
                .map(publisher -> {
                    Long bookCnt = bookRepository.countByPublisherId(publisher.getId());
                    return PublisherDTO.SimpleResponse.fromEntityWithCount(publisher, bookCnt);
                })
                .toList();
    }

    public PublisherDTO.Response getPublisherById(Long id){
        Publisher publisher = publisherRepository.findByIdWithBooks(id).orElseThrow(()
                -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "Publisher", "id", id));
        return PublisherDTO.Response.fromEntity(publisher);
    }

    public PublisherDTO.Response getPublisherByName(String name){
        Publisher publisher = publisherRepository.findByName(name).orElseThrow(()
                -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "Publisher", "name", name));
        return PublisherDTO.Response.fromEntity(publisher);
    }

    @Transactional
    public PublisherDTO.Response createPublisher(PublisherDTO.Request request){
        if(publisherRepository.existsByName(request.getName())){
            throw new BusinessException(ErrorCode.PUBLISHER_NAME_DUPLICATE, request.getName());
        }

        Publisher publisher = Publisher.builder()
                .name(request.getName())
                .establishedDate(request.getEstablishedDate())
                .address(request.getAddress())
                .build();

        Publisher saved = publisherRepository.save(publisher);
        return PublisherDTO.Response.fromEntity(saved);
    }

    @Transactional
    public PublisherDTO.Response updatePublisher(Long id, PublisherDTO.Request request){

        Publisher publisher = publisherRepository.findById(id).orElseThrow(()
                -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "Publisher", "id", id));

        if(request.getName() != null &&  !request.getName().equals(publisher.getName())
                && publisherRepository.existsByName(request.getName())){
            throw new BusinessException(ErrorCode.PUBLISHER_NAME_DUPLICATE, request.getName());
        }

        Optional.ofNullable(request.getName()).ifPresent(publisher::setName);
        Optional.ofNullable(request.getAddress()).ifPresent(publisher::setAddress);
        Optional.ofNullable(request.getEstablishedDate()).ifPresent(publisher::setEstablishedDate);

        return PublisherDTO.Response.fromEntity(publisher);
    }

    @Transactional
    public void deletePublisher(Long id){
        Publisher publisher = publisherRepository.findById(id).orElseThrow(()
                -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "Publisher", "id", id));
        Long bookCnt = bookRepository.countByPublisherId(id);
        if(bookCnt > 0 ){
            throw new BusinessException(ErrorCode.PUBLISHER_HAS_BOOKS, id, bookCnt);
        }
        publisherRepository.delete(publisher);
    }


}
