package com.motolink.community;

import com.motolink.common.ImageUtils;
import com.motolink.common.TextUtils;
import com.motolink.common.exception.BadRequestException;
import com.motolink.common.exception.NotFoundException;
import com.motolink.community.dto.CommentRequest;
import com.motolink.community.dto.CommentResponse;
import com.motolink.community.dto.PostResponse;
import com.motolink.user.User;
import com.motolink.user.UserRepository;
import com.motolink.user.dto.PhotoResponse;
import com.motolink.user.dto.UserSummaryResponse;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class PostService {

    private static final int PAGE_SIZE = 20;
    private static final int MAX_TEXT_LENGTH = 1000;

    private final PostRepository postRepository;
    private final PostPhotoRepository photoRepository;
    private final PostLikeRepository likeRepository;
    private final PostCommentRepository commentRepository;
    private final UserRepository userRepository;

    public PostService(PostRepository postRepository, PostPhotoRepository photoRepository,
                       PostLikeRepository likeRepository, PostCommentRepository commentRepository,
                       UserRepository userRepository) {
        this.postRepository = postRepository;
        this.photoRepository = photoRepository;
        this.likeRepository = likeRepository;
        this.commentRepository = commentRepository;
        this.userRepository = userRepository;
    }

    // ---------- Postari ----------

    // Cele mai noi primele, cate 20 pe pagina; prima pagina este 0
    @Transactional(readOnly = true)
    public List<PostResponse> getPosts(Long userId, int page) {
        if (page < 0) {
            throw new BadRequestException("Pagina nu poate fi negativa");
        }
        return toResponses(postRepository.findAllByOrderByIdDesc(PageRequest.of(page, PAGE_SIZE)), userId);
    }

    @Transactional
    public PostResponse createPost(Long userId, String text, MultipartFile file) {
        String cleanText = TextUtils.clean(text);
        if (cleanText == null) {
            throw new BadRequestException("Textul postarii este obligatoriu");
        }
        if (cleanText.length() > MAX_TEXT_LENGTH) {
            throw new BadRequestException("Textul poate avea cel mult " + MAX_TEXT_LENGTH + " de caractere");
        }
        // Un formular fara poza aleasa trimite un fisier gol
        boolean hasPhoto = file != null && !file.isEmpty();
        byte[] data = hasPhoto ? ImageUtils.readImage(file) : null;

        Post post = postRepository.save(new Post(userRepository.getReferenceById(userId), cleanText, hasPhoto));
        if (hasPhoto) {
            photoRepository.save(new PostPhoto(post, file.getContentType(), data));
        }
        return toResponses(List.of(post), userId).getFirst();
    }

    @Transactional(readOnly = true)
    public PhotoResponse getPhoto(Long postId) {
        PostPhoto photo = photoRepository.findById(postId)
                .orElseThrow(() -> new NotFoundException("Postarea nu are poza"));
        return new PhotoResponse(photo.getContentType(), photo.getData());
    }

    @Transactional
    public void deletePost(Long userId, Long postId) {
        Post post = findPost(postId);
        checkAuthor(post.getAuthor(), userId);
        // Intai ce depinde de postare, altfel baza de date refuza stergerea
        likeRepository.deleteByPostId(postId);
        commentRepository.deleteByPostId(postId);
        if (post.hasPhoto()) {
            photoRepository.deleteById(postId);
        }
        postRepository.delete(post);
    }

    // ---------- Like-uri ----------

    // Daca am apreciat deja postarea, nu se schimba nimic
    @Transactional
    public void like(Long userId, Long postId) {
        Post post = findPost(postId);
        if (!likeRepository.existsByPostIdAndUserId(postId, userId)) {
            likeRepository.save(new PostLike(post, userRepository.getReferenceById(userId)));
        }
    }

    @Transactional
    public void unlike(Long userId, Long postId) {
        likeRepository.deleteByPostIdAndUserId(postId, userId);
    }

    // ---------- Comentarii ----------

    @Transactional(readOnly = true)
    public List<CommentResponse> getComments(Long postId) {
        findPost(postId);
        return commentRepository.findByPostIdOrderById(postId).stream()
                .map(PostService::toComment)
                .toList();
    }

    @Transactional
    public CommentResponse addComment(Long userId, Long postId, CommentRequest request) {
        PostComment comment = new PostComment(findPost(postId), userRepository.getReferenceById(userId),
                TextUtils.clean(request.getText()));
        return toComment(commentRepository.save(comment));
    }

    @Transactional
    public void deleteComment(Long userId, Long postId, Long commentId) {
        PostComment comment = commentRepository.findByIdAndPostId(commentId, postId)
                .orElseThrow(() -> new NotFoundException("Comentariul nu exista"));
        checkAuthor(comment.getAuthor(), userId);
        commentRepository.delete(comment);
    }

    // ---------- Metode ajutatoare ----------

    private Post findPost(Long postId) {
        return postRepository.findById(postId)
                .orElseThrow(() -> new NotFoundException("Postarea nu exista"));
    }

    private static void checkAuthor(User author, Long userId) {
        if (!author.getId().equals(userId)) {
            throw new AccessDeniedException("Nu esti autorul");
        }
    }

    // Like-urile si comentariile se numara o singura data pentru toata lista
    private List<PostResponse> toResponses(List<Post> posts, Long userId) {
        List<Long> ids = posts.stream().map(Post::getId).toList();
        Map<Long, Long> likes = toMap(likeRepository.countByPosts(ids));
        Map<Long, Long> comments = toMap(commentRepository.countByPosts(ids));
        Set<Long> likedIds = likeRepository.findLikedPostIds(userId, ids);
        return posts.stream()
                .map(post -> new PostResponse(post.getId(), UserSummaryResponse.from(post.getAuthor()),
                        post.getText(), post.hasPhoto(),
                        likes.getOrDefault(post.getId(), 0L), comments.getOrDefault(post.getId(), 0L),
                        likedIds.contains(post.getId()), post.getCreatedAt()))
                .toList();
    }

    private static Map<Long, Long> toMap(List<PostCount> counts) {
        return counts.stream().collect(Collectors.toMap(PostCount::getPostId, PostCount::getTotal));
    }

    private static CommentResponse toComment(PostComment comment) {
        return new CommentResponse(comment.getId(), UserSummaryResponse.from(comment.getAuthor()),
                comment.getText(), comment.getCreatedAt());
    }
}
