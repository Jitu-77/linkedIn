package com.jitu.linkedIn.postService.controller;

import com.jitu.linkedIn.postService.auth.AuthContextHolder;
import com.jitu.linkedIn.postService.dto.PostCreateRequestDto;
import com.jitu.linkedIn.postService.dto.PostDto;
import com.jitu.linkedIn.postService.service.PostService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
@Slf4j
@RestController
@RequestMapping("/core")
@RequiredArgsConstructor
public class PostController {
    private final PostService postService;

//    @PostMapping
//    public ResponseEntity<PostDto> createPost(@RequestBody PostCreateRequestDto postCreateRequestDto) {
//    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
//    public ResponseEntity<PostDto> createPost(
//            @RequestPart("post") PostCreateRequestDto postCreateRequestDto,
//            @RequestPart(value = "file", required = false) MultipartFile file
//    ) {
//        PostDto postDto = postService.createPost(postCreateRequestDto,file);
//        return new ResponseEntity<>(postDto, HttpStatus.CREATED);
//    }


    private final ObjectMapper objectMapper;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<PostDto> createPost(
            @RequestPart("post") String postJson,
            @RequestPart(value = "file", required = false) MultipartFile file
    ) throws JsonProcessingException {

        PostCreateRequestDto postCreateRequestDto =
                objectMapper.readValue(postJson, PostCreateRequestDto.class);

        PostDto postDto = postService.createPost(postCreateRequestDto, file);

        return new ResponseEntity<>(postDto, HttpStatus.CREATED);
    }

    @GetMapping("/{postId}")
    public ResponseEntity<PostDto> getPost(@PathVariable Long postId) {
        Long userId = AuthContextHolder.getCurrentUserId();
        log.info("USERID IN CONTROLLER:{}",userId);
        PostDto postDto = postService.getPostById(postId);
        return ResponseEntity.ok(postDto);
    }

    @GetMapping("/users/{userId}/allPosts")
    public ResponseEntity<List<PostDto>> getAllPostsOfUser(@PathVariable Long userId) {
        List<PostDto> posts = postService.getAllPostsOfUser(userId);
        return ResponseEntity.ok(posts);
    }

}
