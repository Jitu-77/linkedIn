package com.jitu.linkedIn.postService.service;

import com.jitu.linkedIn.postService.auth.AuthContextHolder;
import com.jitu.linkedIn.postService.client.ConnectionsServiceClient;
import com.jitu.linkedIn.postService.client.UploaderServiceClient;
import com.jitu.linkedIn.postService.dto.PersonDto;
import com.jitu.linkedIn.postService.dto.PostCreateRequestDto;
import com.jitu.linkedIn.postService.dto.PostDto;
import com.jitu.linkedIn.postService.entity.Post;
import com.jitu.linkedIn.postService.event.PostCreated;
import com.jitu.linkedIn.postService.exception.ResourceNotFoundException;
import com.jitu.linkedIn.postService.repository.PostRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class PostService {

    private final PostRepository postRepository;
    private final ModelMapper modelMapper;
    private final ConnectionsServiceClient connectionsServiceClient;
    private final KafkaTemplate<Long, PostCreated> postCreatedKafkaTemplate;
    private final UploaderServiceClient uploaderServiceClient;

    public PostDto createPost(PostCreateRequestDto postCreateRequestDto, MultipartFile file) {
        Long userId = AuthContextHolder.getCurrentUserId();
        log.info("Creating post for user with id: {}", userId);

//        ResponseEntity<String> imageUrl = uploaderServiceClient.uploadFile(file);

        Post post = modelMapper.map(postCreateRequestDto, Post.class);
        log.info("Creating post : {}", post.toString());
        post.setUserId(userId);
//        post.setImageUrl(imageUrl.getBody());
        // Upload only if a file exists
        if (file != null && !file.isEmpty()) {
            log.info("to uploader service");
            ResponseEntity<String> imageUrl =
                    uploaderServiceClient.uploadFile(file);
            log.info("uploader service response:{}",imageUrl.getBody());
            post.setImageUrl(imageUrl.getBody());
        }
        post = postRepository.save(post);
        // Find 1st degree conn and sent details ----------
        List<PersonDto> personDtoList = connectionsServiceClient.getFirstDegreeConnections(userId);
        log.info("personDtoList:{}",personDtoList);

        for(PersonDto person: personDtoList) { // send notification to each connection
            PostCreated postCreated = PostCreated.builder()
                    .postId(post.getId())
                    .content(post.getContent())
                    .userId(person.getUserId())
                    .ownerUserId(userId)
                    .build();
            log.info("SENDING NOTIFICATION post_created_topic: {},:{}",person,postCreated);
            postCreatedKafkaTemplate.send("post_created_topic", postCreated);
        }
        //--------------------------------------------
        return modelMapper.map(post, PostDto.class);
    }
    public PostDto getPostById(Long postId) {
        log.info("Getting the post with ID: {}", postId);
        Long userId = AuthContextHolder.getCurrentUserId();
        log.info("USERID IN SERVICE:{}",userId);

        Post post = postRepository.findById(postId).orElseThrow(() -> new ResourceNotFoundException("Post not found " +
                "with ID: "+postId));
        return modelMapper.map(post, PostDto.class);
    }

    public List<PostDto> getAllPostsOfUser(Long userId) {
        log.info("Getting all the posts of a user with ID: {}", userId);
        List<Post> postList = postRepository.findByUserId(userId);

        return postList
                .stream()
                .map((element) -> modelMapper.map(element, PostDto.class))
                .collect(Collectors.toList());
    }
}
