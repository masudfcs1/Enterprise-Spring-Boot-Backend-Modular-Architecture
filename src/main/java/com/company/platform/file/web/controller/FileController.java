package com.company.platform.file.web.controller;

import com.company.platform.file.api.dto.FileMetadataDto;
import com.company.platform.file.application.service.FileApplicationService;
import com.company.platform.shared.pagination.PageRequestParams;
import com.company.platform.shared.pagination.PageResponse;
import com.company.platform.shared.response.ApiResponse;
import com.company.platform.shared.security.AuthenticatedUser;
import com.company.platform.shared.security.CurrentUserProvider;
import com.company.platform.shared.security.RoleConstants;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/files")
@Tag(name = "Files", description = "File upload, download, metadata catalog, and storage abstraction")
public class FileController {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("createdAt", "originalFilename", "sizeBytes");

    private final FileApplicationService fileService;
    private final CurrentUserProvider currentUserProvider;

    public FileController(FileApplicationService fileService, CurrentUserProvider currentUserProvider) {
        this.fileService = fileService;
        this.currentUserProvider = currentUserProvider;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAuthority('file:write') or hasRole('ADMIN')")
    @Operation(summary = "Upload a file with optional organization scope")
    public ResponseEntity<ApiResponse<FileMetadataDto>> upload(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "organizationId", required = false) UUID organizationId) {
        AuthenticatedUser actor = currentUserProvider.requireCurrentUser();
        FileMetadataDto metadata = fileService.upload(file, organizationId, actor.userId(), actor.hasRole(RoleConstants.ROLE_ADMIN));
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(metadata));
    }

    @GetMapping
    @PreAuthorize("hasAuthority('file:read') or hasRole('ADMIN')")
    @Operation(summary = "List active files for the caller or an organization")
    public ApiResponse<PageResponse<FileMetadataDto>> list(
            @RequestParam(required = false) UUID organizationId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {
        AuthenticatedUser actor = currentUserProvider.requireCurrentUser();
        Pageable pageable = PageRequestParams.toPageable(page, size, sortBy, direction, ALLOWED_SORT_FIELDS, "createdAt");
        return ApiResponse.ok(PageResponse.from(fileService.listFiles(
                organizationId, actor.userId(), actor.hasRole(RoleConstants.ROLE_ADMIN), pageable)));
    }

    @GetMapping("/{fileId}")
    @PreAuthorize("hasAuthority('file:read') or hasRole('ADMIN')")
    @Operation(summary = "Get file metadata by id")
    public ApiResponse<FileMetadataDto> getMetadata(@PathVariable UUID fileId) {
        AuthenticatedUser actor = currentUserProvider.requireCurrentUser();
        return ApiResponse.ok(fileService.getMetadata(fileId, actor.userId(), actor.hasRole(RoleConstants.ROLE_ADMIN)));
    }

    @GetMapping("/{fileId}/download")
    @PreAuthorize("hasAuthority('file:read') or hasRole('ADMIN')")
    @Operation(summary = "Download file binary content")
    public ResponseEntity<byte[]> download(@PathVariable UUID fileId) {
        AuthenticatedUser actor = currentUserProvider.requireCurrentUser();
        var downloaded = fileService.download(fileId, actor.userId(), actor.hasRole(RoleConstants.ROLE_ADMIN));
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType(downloaded.metadata().contentType()));
        headers.setContentDisposition(ContentDisposition.attachment().filename(downloaded.metadata().originalFilename()).build());
        headers.setContentLength(downloaded.content().length);
        return new ResponseEntity<>(downloaded.content(), headers, HttpStatus.OK);
    }

    @DeleteMapping("/{fileId}")
    @PreAuthorize("hasAuthority('file:write') or hasRole('ADMIN')")
    @Operation(summary = "Soft-delete metadata and remove file from storage")
    public ApiResponse<Void> delete(@PathVariable UUID fileId) {
        AuthenticatedUser actor = currentUserProvider.requireCurrentUser();
        fileService.delete(fileId, actor.userId(), actor.hasRole(RoleConstants.ROLE_ADMIN));
        return ApiResponse.ok();
    }
}
