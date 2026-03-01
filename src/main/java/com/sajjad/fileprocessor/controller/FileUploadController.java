package com.sajjad.fileprocessor.controller;

import com.sajjad.fileprocessor.model.UploadedFile;
import com.sajjad.fileprocessor.service.FileParserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/upload")
public class FileUploadController {

    private final FileParserService fileParserService;

    /** Show the upload page. */
    @GetMapping
    public String showUploadPage() {
        return "upload";
    }

    /** Handle the multipart file upload. */
    @PostMapping
    public String handleUpload(@RequestParam("files") MultipartFile[] files,
            Authentication auth,
            RedirectAttributes redirectAttributes) {
        String uploader = auth != null ? auth.getName() : "anonymous";
        int successCount = 0;
        int failCount = 0;

        for (MultipartFile file : files) {
            if (file.isEmpty())
                continue;
            UploadedFile result = fileParserService.upload(file, uploader);
            if (result.getStatus() == UploadedFile.ProcessingStatus.PROCESSED) {
                successCount++;
            } else {
                failCount++;
            }
        }

        redirectAttributes.addFlashAttribute("successCount", successCount);
        redirectAttributes.addFlashAttribute("failCount", failCount);
        return "redirect:/upload";
    }

    /** Homepage — redirect to upload page. */
    @GetMapping("/")
    public String home() {
        return "redirect:/upload";
    }
}
