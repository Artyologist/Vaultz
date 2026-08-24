package com.example.vaultz;
import java.nio.file.*;
import org.springframework.http.*;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;

@Controller
@RequestMapping("/files")
public class FileController {

    private final FileRepository fileRepository;

    public FileController(FileRepository fileRepository) {
        this.fileRepository = fileRepository;
    }

    // ADD FILE PAGE
    @GetMapping("/add")
    public String addFilePage(HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null) {
            return "redirect:/login";
        }
        return "FilePage";
    }
    // REAL DOWNLOAD POINT - 
    @GetMapping("/delete/{id}")
    public String deleteFile(@PathVariable Long id, HttpSession session) {

        User user = (User) session.getAttribute("loggedInUser");
        if (user == null) return "redirect:/login";

        fileRepository.deleteById(id);
        return "redirect:/";
    }
    
    @GetMapping("/download/{id}")
    public ResponseEntity<byte[]> downloadFile(@PathVariable Long id) throws Exception {

        StoredFile file = fileRepository.findById(id).orElse(null);
        if (file == null) {
            return ResponseEntity.notFound().build();
        }

        Path path = Paths.get(file.getFilePath());
        byte[] data = Files.readAllBytes(path);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + file.getOriginalName() + "\"")
                .body(data);
    }
    // FILE RENAME - 
    @PostMapping("/rename/{id}")
    public String renameFile(@PathVariable Long id,
                             @RequestParam String newName,
                             HttpSession session,
                             RedirectAttributes redirectAttributes) {

        User user = (User) session.getAttribute("loggedInUser");
        if (user == null) return "redirect:/login";

        StoredFile file = fileRepository.findById(id).orElse(null);

        if (file != null) {
            file.setName(newName);
            fileRepository.save(file);
            redirectAttributes.addFlashAttribute(
                    "successMsg", "File renamed successfully!"
            );
        }

        return "redirect:/";
    }

    
    // FILE UPLOAD
    @PostMapping("/upload")
    public String uploadFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam("saveName") String saveName,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        User user = (User) session.getAttribute("loggedInUser");
        if (user == null) return "redirect:/login";

        try {
            String uploadDir = "uploads/";
            Files.createDirectories(Paths.get(uploadDir));

            String storedFileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
            Path filePath = Paths.get(uploadDir + storedFileName);

            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

            StoredFile storedFile = new StoredFile();
            storedFile.setUserId(user.getId());
            storedFile.setName(saveName);
            storedFile.setOriginalName(file.getOriginalFilename());
            storedFile.setSizeBytes(file.getSize());
            storedFile.setSizeReadable(file.getSize() / 1024 + " KB");
            String originalName = file.getOriginalFilename();
            String extension = "";

            if (originalName != null && originalName.contains(".")) {
                extension = originalName
                        .substring(originalName.lastIndexOf("."))
                        .toLowerCase();
            }

            storedFile.setExtension(extension);

            storedFile.setAddedAt(LocalDateTime.now());
            storedFile.setFilePath(filePath.toString());

            fileRepository.save(storedFile);

            redirectAttributes.addFlashAttribute(
                    "successMsg", "File uploaded successfully!"
            );

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(
                    "successMsg", "File upload failed!"
            );
        }

        return "redirect:/";
    }

}
