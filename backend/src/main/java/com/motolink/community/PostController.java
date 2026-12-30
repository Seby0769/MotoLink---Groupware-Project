package com.motolink.community;

import com.motolink.community.dto.CommentRequest;
import com.motolink.community.dto.CommentResponse;
import com.motolink.community.dto.PostResponse;
import com.motolink.security.CurrentUser;
import com.motolink.user.dto.PhotoResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/posts")
public class PostController {

    private final PostService postService;

    public PostController(PostService postService) {
        this.postService = postService;
    }

    // ---------- Postari ----------

    @GetMapping
    public List<PostResponse> getPosts(@AuthenticationPrincipal CurrentUser currentUser,
                                       @RequestParam(defaultValue = "0") int page) {
        return postService.getPosts(currentUser.getId(), page);
    }

    // Formular multipart: campul "text" si, optional, imaginea in campul "file"
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public PostResponse createPost(@AuthenticationPrincipal CurrentUser currentUser,
                                   @RequestParam("text") String text,
                                   @RequestParam(value = "file", required = false) MultipartFile file) {
        return postService.createPost(currentUser.getId(), text, file);
    }

    @GetMapping("/{id}/photo")
    public ResponseEntity<byte[]> getPhoto(@PathVariable Long id) {
        PhotoResponse photo = postService.getPhoto(id);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(photo.getContentType()))
                .body(photo.getData());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletePost(@AuthenticationPrincipal CurrentUser currentUser, @PathVariable Long id) {
        postService.deletePost(currentUser.getId(), id);
    }

    // ---------- Like-uri ----------

    @PutMapping("/{id}/like")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void like(@AuthenticationPrincipal CurrentUser currentUser, @PathVariable Long id) {
        postService.like(currentUser.getId(), id);
    }

    @DeleteMapping("/{id}/like")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unlike(@AuthenticationPrincipal CurrentUser currentUser, @PathVariable Long id) {
        postService.unlike(currentUser.getId(), id);
    }

    // ---------- Comentarii ----------

    @GetMapping("/{id}/comments")
    public List<CommentResponse> getComments(@PathVariable Long id) {
        return postService.getComments(id);
    }

    @PostMapping("/{id}/comments")
    @ResponseStatus(HttpStatus.CREATED)
    public CommentResponse addComment(@AuthenticationPrincipal CurrentUser currentUser, @PathVariable Long id,
                                      @Valid @RequestBody CommentRequest request) {
        return postService.addComment(currentUser.getId(), id, request);
    }

    @DeleteMapping("/{id}/comments/{commentId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteComment(@AuthenticationPrincipal CurrentUser currentUser, @PathVariable Long id,
                              @PathVariable Long commentId) {
        postService.deleteComment(currentUser.getId(), id, commentId);
    }
}
