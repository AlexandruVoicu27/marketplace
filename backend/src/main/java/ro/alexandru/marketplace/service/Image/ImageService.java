package ro.alexandru.marketplace.service.Image;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import ro.alexandru.marketplace.exceptions.BadRequestException;
import ro.alexandru.marketplace.exceptions.NotFoundException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

// Photos are files in a folder; the database keeps only their address (Product.imageUrl)
@Service
public class ImageService {

    // the only names we ever give: a UUID and the type
    private static final String NAME = "[0-9a-f-]{36}\\.(jpg|png|webp)";

    private final Path folder;

    public ImageService(@Value("${app.upload-dir}") String uploadDir) throws IOException {
        this.folder = Path.of(uploadDir).toAbsolutePath().normalize();
        Files.createDirectories(folder);     // does nothing if it already exists
    }

    // saves the photo and returns its new name
    public String save(MultipartFile file) throws IOException {
        byte[] bytes = file.getBytes();
        // a random name: two photos called "photo.jpg" don't overwrite each other
        String name = UUID.randomUUID() + "." + findType(bytes);
        Files.write(folder.resolve(name), bytes);
        return name;
    }

    public Path find(String name) {
        // the check also stops names like "../../secret.txt" from leaving the folder
        if (!name.matches(NAME) || !Files.isRegularFile(folder.resolve(name))) {
            throw new NotFoundException("Photo not found");
        }
        return folder.resolve(name);
    }

    // looks at the first bytes of the file, because anyone can rename virus.exe to photo.jpg
    private static String findType(byte[] bytes) {
        String start = new String(bytes, 0, Math.min(bytes.length, 12), StandardCharsets.ISO_8859_1);
        if (start.startsWith("\u00FF\u00D8\u00FF")) return "jpg";
        if (start.startsWith("\u0089PNG\r\n\u001A\n")) return "png";
        if (start.startsWith("RIFF") && start.endsWith("WEBP")) return "webp";
        throw new BadRequestException("The photo must be a JPG, PNG or WebP file");
    }
}
