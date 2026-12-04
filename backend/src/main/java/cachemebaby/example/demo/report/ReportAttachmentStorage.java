package cachemebaby.example.demo.report;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import java.util.UUID;

public final class ReportAttachmentStorage {
    private final Path directory;

    public ReportAttachmentStorage(Path directory) {
        this.directory = Objects.requireNonNull(directory, "Choose a folder for report attachments.");
    }

    // Only discard the unique file just written for a failed submission.
    void discard(Report.Attachment attachment) throws IOException {
        String filename = UUID.fromString(attachment.fileReference()).toString();
        Files.deleteIfExists(directory.resolve(filename));
    }

    public Path pathFor(Report.Attachment attachment) {
        return directory.resolve(UUID.fromString(attachment.fileReference()).toString());
    }

    // The caller supplies the media type and closes the input stream after saving.
    public Report.Attachment save(Report.MediaType type, InputStream contents) throws IOException {
        if (type == null || contents == null) {
            throw new IllegalArgumentException("Provide a photo or video and its contents.");
        }

        Files.createDirectories(directory);
        Path pending = Files.createTempFile(directory, "upload-", ".part");
        try {
            try (OutputStream output = Files.newOutputStream(pending)) {
                if (contents.transferTo(output) == 0) {
                    throw new IllegalArgumentException("The attachment is empty.");
                }
            }

            // Give the report a permanent reference only after the whole file has been written.
            String reference = UUID.randomUUID().toString();
            Files.move(pending, directory.resolve(reference));
            return new Report.Attachment(type, reference);
        } finally {
            Files.deleteIfExists(pending);
        }
    }
}
