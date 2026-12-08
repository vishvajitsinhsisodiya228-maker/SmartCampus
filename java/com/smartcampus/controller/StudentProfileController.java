package com.smartcampus.controller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.security.core.Authentication;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.smartcampus.entity.User;
import com.smartcampus.repository.UserRepository;

@Controller
@RequestMapping("/student/profile")
public class StudentProfileController {

    @Autowired
    private UserRepository userRepository;

    private final Path uploadDirectory = Paths.get("uploads/profile");

    // ==============================
    // PROFILE PAGE
    // GET /student/profile
    // ==============================
    @GetMapping
    public String showProfile(Authentication authentication, Model model) {

        User student = getLoggedInStudent(authentication);

        model.addAttribute("student", student);

        return "student/student-profile";
    }

    // ==============================
    // EDIT PROFILE PAGE
    // GET /student/profile/edit
    // ==============================
    @GetMapping("/edit")
    public String editProfile(Authentication authentication, Model model) {

        User student = getLoggedInStudent(authentication);

        model.addAttribute("student", student);

        return "student/student-profile-edit";
    }

    // ==============================
    // SAVE EDITED PROFILE
    // POST /student/profile/edit
    // ==============================
    @PostMapping("/edit")
    public String updateProfile(
            @RequestParam("fullName") String fullName,
            @RequestParam("language") String language,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        User student = getLoggedInStudent(authentication);

        if (fullName == null || fullName.trim().isEmpty()) {
            redirectAttributes.addFlashAttribute(
                    "error", "Full name cannot be empty.");
            return "redirect:/student/profile/edit";
        }

        student.setFullName(fullName.trim());

        // Language is kept unchanged if your Language enum value
        // does not match the submitted value.
        try {
            if (language != null && !language.trim().isEmpty()) {
                student.setLanguage(
                        com.smartcampus.entity.Language.valueOf(
                                language.trim().toUpperCase()));
            }
        } catch (IllegalArgumentException ignored) {
            // Keep the existing language.
        }

        userRepository.save(student);

        redirectAttributes.addFlashAttribute(
                "success", "Profile updated successfully.");

        return "redirect:/student/profile";
    }

    // ==============================
    // UPLOAD PROFILE PHOTO
    // POST /student/profile/photo
    // ==============================
    @PostMapping("/photo")
    public String uploadProfilePhoto(
            @RequestParam("profileImage") MultipartFile file,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        if (file == null || file.isEmpty()) {
            redirectAttributes.addFlashAttribute(
                    "error", "Please select an image.");
            return "redirect:/student/profile";
        }

        String contentType = file.getContentType();

        if (contentType == null ||
                !(contentType.equals("image/jpeg")
                || contentType.equals("image/jpg")
                || contentType.equals("image/png"))) {

            redirectAttributes.addFlashAttribute(
                    "error", "Only JPG, JPEG and PNG images are allowed.");
            return "redirect:/student/profile";
        }

        try {
            Files.createDirectories(uploadDirectory);

            User student = getLoggedInStudent(authentication);

            String originalFilename = file.getOriginalFilename();
            String extension = "";

            if (originalFilename != null &&
                    originalFilename.lastIndexOf(".") >= 0) {
                extension = originalFilename.substring(
                        originalFilename.lastIndexOf("."));
            }

            String fileName = "student_" + student.getId() + extension;
            Path filePath = uploadDirectory.resolve(fileName);

            Files.copy(
                    file.getInputStream(),
                    filePath,
                    StandardCopyOption.REPLACE_EXISTING);

            student.setProfileImage(fileName);
            userRepository.save(student);

            redirectAttributes.addFlashAttribute(
                    "success", "Profile photo updated successfully.");

        } catch (IOException e) {
            redirectAttributes.addFlashAttribute(
                    "error", "Unable to upload profile photo.");
        }

        return "redirect:/student/profile";
    }

    // ==============================
    // SERVE PROFILE IMAGE
    // GET /student/profile/image/{filename}
    // ==============================
    @GetMapping("/image/{filename:.+}")
    public ResponseEntity<Resource> getProfileImage(
            @PathVariable String filename) {

        try {

            // Allow only JPG, JPEG and PNG profile images
            String lowerName = filename.toLowerCase();

            if (!(lowerName.endsWith(".jpg")
                    || lowerName.endsWith(".jpeg")
                    || lowerName.endsWith(".png"))) {

                return ResponseEntity.badRequest().build();
            }

            Path filePath = uploadDirectory
                    .toAbsolutePath()
                    .normalize()
                    .resolve(filename)
                    .normalize();

            // Security check
            Path baseDirectory = uploadDirectory
                    .toAbsolutePath()
                    .normalize();

            if (!filePath.startsWith(baseDirectory)) {
                return ResponseEntity.badRequest().build();
            }

            if (!Files.exists(filePath) || !Files.isReadable(filePath)) {
                return ResponseEntity.notFound().build();
            }

            Resource resource = new UrlResource(filePath.toUri());

            if (!resource.exists() || !resource.isReadable()) {
                return ResponseEntity.notFound().build();
            }

            MediaType mediaType;

            if (lowerName.endsWith(".png")) {
                mediaType = MediaType.IMAGE_PNG;
            } else {
                mediaType = MediaType.IMAGE_JPEG;
            }

            return ResponseEntity.ok()
                    .contentType(mediaType)
                    .header(
                            HttpHeaders.CACHE_CONTROL,
                            "no-cache, no-store, must-revalidate")
                    .body(resource);

        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    // ==============================
    // LOGGED-IN STUDENT
    // ==============================
    private User getLoggedInStudent(Authentication authentication) {

        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Student not found"));
    }
}
