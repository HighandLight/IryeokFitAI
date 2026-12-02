package com.parkjunhyung.IryeokFitAi.domain.resume.service;

import io.awspring.cloud.s3.S3Template;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.services.s3.S3Client;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;

@Service
public class S3Service {
    private final S3Template s3Template;
    private final S3Client s3Client;
    private final String bucketName;
    private final String directory;
    private final String cdnDomain;

    public S3Service(
            S3Template s3Template,
            S3Client s3Client,
            @Value("${spring.cloud.aws.s3.bucket}") String bucketName,
            @Value("${spring.cloud.aws.s3.directory}") String directory,
            @Value("${spring.cloud.aws.s3.cdn-domain}") String cdnDomain
    ) {
        this.s3Template = s3Template;
        this.s3Client = s3Client;
        this.bucketName = bucketName;
        this.directory = directory;
        this.cdnDomain = cdnDomain;
    }

    private String encodeUserId(Long userId) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(userId.toString().getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hashBytes);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    public String uploadPdf(Long userId, Long resumeId, MultipartFile file) throws IOException {
        String encodedUserId = encodeUserId(userId);
        String key = directory + "/" + encodedUserId + "/resumes/" + resumeId + "/original.pdf";
        InputStream inputStream = file.getInputStream();

        System.out.println("업로드: " + file.getOriginalFilename() + ", 크기: " + file.getSize() + " bytes");

        s3Template.upload(bucketName, key, inputStream);
        return "https://" + cdnDomain + "/" + key;
    }

    public List<String> pdfToJpg(Long userId, Long resumeId, MultipartFile file) throws IOException {
        List<String> uploadedImageUrls = new ArrayList<>();
        String encodedUserId = encodeUserId(userId);

        try (PDDocument document = PDDocument.load(file.getInputStream())) {
            PDFRenderer renderer = new PDFRenderer(document);

            for (int pageIndex = 0; pageIndex < document.getNumberOfPages(); pageIndex++) {
                BufferedImage image = renderer.renderImageWithDPI(pageIndex, 150F); // 150 DPI 해상도
                ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
                ImageIO.write(image, "jpg", outputStream);
                ByteArrayInputStream imageInputStream = new ByteArrayInputStream(outputStream.toByteArray());

                String key = directory + "/" + encodedUserId + "/resumes/" + resumeId + "/images/page_" + (pageIndex + 1) + ".jpg";
                s3Template.upload(bucketName, key, imageInputStream);

                uploadedImageUrls.add("https://" + cdnDomain + "/" + key);
            }
        }
        return uploadedImageUrls;
    }
}
