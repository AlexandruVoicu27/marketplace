package ro.alexandru.marketplace.controller.Image;

import lombok.RequiredArgsConstructor;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import ro.alexandru.marketplace.dto.Images.ImageResponse;
import ro.alexandru.marketplace.service.Image.ImageService;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Duration;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ImageController {

    private final ImageService imageService;

    //incarca o poza (doar SELLER, vezi SecurityConfig); in Postman: Body -> form-data, cheia "file"
    @PostMapping("/seller/images")
    @ResponseStatus(HttpStatus.CREATED)
    public ImageResponse upload(@RequestParam("file") MultipartFile file) throws IOException {
        return new ImageResponse("/api/images/" + imageService.save(file));
    }

    //arata poza (oricine, si guest)
    @GetMapping("/images/{name}")
    public ResponseEntity<Resource> show(@PathVariable String name) {
        Path file = imageService.find(name);
        String type = name.endsWith(".jpg") ? "image/jpeg" : name.endsWith(".png") ? "image/png" : "image/webp";
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(type))
                // a photo never changes under the same name, so the browser can keep it for a year
                .cacheControl(CacheControl.maxAge(Duration.ofDays(365)).cachePublic().immutable())
                .body(new FileSystemResource(file));
    }
}
