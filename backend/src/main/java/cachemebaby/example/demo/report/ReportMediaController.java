package cachemebaby.example.demo.report;

import cachemebaby.example.demo.account.Account;
import cachemebaby.example.demo.account.AccountRepository;

import org.springframework.core.io.FileSystemResource;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.Files;
import java.security.Principal;

@RestController
public class ReportMediaController {
    private final ReportRepository reports;
    private final ReportAttachmentStorage storage;
    private final AccountRepository accounts;

    public ReportMediaController(
            ReportRepository reports, ReportAttachmentStorage storage, AccountRepository accounts) {
        this.reports = reports;
        this.storage = storage;
        this.accounts = accounts;
    }

    @GetMapping("/media/reports/{id}")
    public ResponseEntity<FileSystemResource> attachment(Principal user, @PathVariable long id)
            throws IOException {
        var actor = accounts.signedIn(user);
        var report =
                reports.find(id)
                        .filter(
                                r ->
                                        actor.role() == Account.Role.OFFICIAL_ADMIN
                                                || r.residentId() == actor.accountId())
                        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        var path =
                storage.pathFor(
                        report.attachment()
                                .orElseThrow(
                                        () -> new ResponseStatusException(HttpStatus.NOT_FOUND)));
        if (!Files.isRegularFile(path)) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        // Never serve user-supplied markup inline. Only recognized passive media gets a preview.
        byte[] head;
        try (var input = Files.newInputStream(path)) {
            head = input.readNBytes(16);
        }
        String magic = new String(head, java.nio.charset.StandardCharsets.ISO_8859_1);
        String type = "application/octet-stream";
        if (magic.startsWith("\u00ff\u00d8\u00ff")) type = "image/jpeg";
        else if (magic.startsWith("\u0089PNG\r\n\u001a\n")) type = "image/png";
        else if (magic.startsWith("GIF87a") || magic.startsWith("GIF89a")) type = "image/gif";
        else if (magic.startsWith("RIFF") && magic.startsWith("WEBP", 8)) type = "image/webp";
        else if (magic.startsWith("ftyp", 4)
                && report.attachment().get().type() == Report.MediaType.VIDEO) type = "video/mp4";
        else if (magic.startsWith("\u001a\u0045\u00df\u00a3")) type = "video/webm";
        var disposition =
                type.equals("application/octet-stream")
                        ? ContentDisposition.attachment()
                        : ContentDisposition.inline();
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .contentType(MediaType.parseMediaType(type))
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        disposition
                                .filename(
                                        "report-"
                                                + id
                                                + "."
                                                + type.substring(type.indexOf('/') + 1))
                                .build()
                                .toString())
                .body(new FileSystemResource(path));
    }
}
