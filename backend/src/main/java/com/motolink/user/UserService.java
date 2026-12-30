package com.motolink.user;

import com.motolink.common.ImageUtils;
import com.motolink.common.TextUtils;
import com.motolink.common.exception.ConflictException;
import com.motolink.common.exception.NotFoundException;
import com.motolink.user.dto.MyProfileResponse;
import com.motolink.user.dto.PhotoResponse;
import com.motolink.user.dto.PublicProfileResponse;
import com.motolink.user.dto.RegisterRequest;
import com.motolink.user.dto.UpdateProfileRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.Locale;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final UserPhotoRepository userPhotoRepository;
    private final PasswordEncoder passwordEncoder;

    // Dependency injection prin constructor: Spring ne da obiectele de care avem nevoie
    public UserService(UserRepository userRepository,
                       UserPhotoRepository userPhotoRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.userPhotoRepository = userPhotoRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // ---------- Inregistrare ----------

    @Transactional
    public MyProfileResponse register(RegisterRequest request) {
        String username = normalize(request.getUsername());
        String email = normalize(request.getEmail());

        if (userRepository.existsByUsername(username)) {
            throw new ConflictException("Username-ul este deja folosit");
        }
        if (userRepository.existsByEmail(email)) {
            throw new ConflictException("Emailul este deja folosit");
        }

        String passwordHash = passwordEncoder.encode(request.getPassword());
        User user = userRepository.save(new User(username, email, passwordHash));
        return toMyProfile(user);
    }

    // ---------- Profil ----------

    @Transactional(readOnly = true)
    public MyProfileResponse getMyProfile(Long userId) {
        return toMyProfile(findUser(userId));
    }

    @Transactional(readOnly = true)
    public PublicProfileResponse getPublicProfile(Long userId) {
        return toPublicProfile(findUser(userId));
    }

    // PUT: toate campurile sunt inlocuite; un camp gol sau lipsa devine null
    @Transactional
    public MyProfileResponse updateProfile(Long userId, UpdateProfileRequest request) {
        User user = findUser(userId);
        user.setDisplayName(TextUtils.clean(request.getDisplayName()));
        user.setMotorcycle(TextUtils.clean(request.getMotorcycle()));
        user.setCity(TextUtils.clean(request.getCity()));
        user.setBio(TextUtils.clean(request.getBio()));
        user.setExperienceLevel(request.getExperienceLevel());
        // Nu e nevoie de save(): in interiorul unei tranzactii, Hibernate salveaza
        // automat modificarile facute pe un obiect citit din baza.
        return toMyProfile(user);
    }

    // ---------- Poza de profil ----------

    @Transactional
    public void uploadPhoto(Long userId, MultipartFile file) {
        byte[] data = ImageUtils.readImage(file);

        User user = findUser(userId);
        UserPhoto photo = userPhotoRepository.findById(userId).orElse(null);
        if (photo == null) {
            userPhotoRepository.save(new UserPhoto(user, file.getContentType(), data));
        } else {
            // Userul are deja o poza: o inlocuim
            photo.setContentType(file.getContentType());
            photo.setData(data);
        }
    }

    @Transactional(readOnly = true)
    public PhotoResponse getPhoto(Long userId) {
        UserPhoto photo = userPhotoRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("Userul nu are poza de profil"));
        return new PhotoResponse(photo.getContentType(), photo.getData());
    }

    @Transactional
    public void deletePhoto(Long userId) {
        if (!userPhotoRepository.existsById(userId)) {
            throw new NotFoundException("Userul nu are poza de profil");
        }
        userPhotoRepository.deleteById(userId);
    }

    // ---------- Metode ajutatoare ----------

    private User findUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("Userul nu exista"));
    }

    // Username si email: fara spatii la capete si cu litere mici ("Alex" == "alex")
    private static String normalize(String value) {
        return value.trim().toLowerCase(Locale.ROOT);
    }

    private static MyProfileResponse toMyProfile(User user) {
        return new MyProfileResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getDisplayName(),
                user.getMotorcycle(),
                user.getCity(),
                user.getBio(),
                user.getExperienceLevel(),
                user.getCreatedAt());
    }

    private static PublicProfileResponse toPublicProfile(User user) {
        return new PublicProfileResponse(
                user.getId(),
                user.getUsername(),
                user.getDisplayName(),
                user.getMotorcycle(),
                user.getCity(),
                user.getBio(),
                user.getExperienceLevel());
    }
}
