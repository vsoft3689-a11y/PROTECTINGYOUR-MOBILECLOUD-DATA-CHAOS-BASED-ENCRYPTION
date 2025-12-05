package com.encryption.service;

import com.dropbox.core.DbxException;
import com.dropbox.core.DbxRequestConfig;
import com.dropbox.core.v2.DbxClientV2;
import com.dropbox.core.v2.files.FileMetadata;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

@Service
@ConditionalOnProperty(name = "dropbox.enabled", havingValue = "true", matchIfMissing = false)
public class DropboxService {

    private DbxClientV2 client;
    private final String basePath;
    private final boolean enabled;
    private String initializationError;

    public DropboxService(@Value("${dropbox.enabled:false}") boolean enabled,
                         @Value("${dropbox.access-token:}") String accessToken,
                         @Value("${dropbox.base-path:/cloud-encryption}") String basePath) {
        this.enabled = enabled;
        this.basePath = basePath.endsWith("/") ? basePath : basePath + "/";
        this.initializationError = null;
        
        if (enabled && (accessToken == null || accessToken.isEmpty() || accessToken.equals("YOUR_DROPBOX_ACCESS_TOKEN"))) {
            this.initializationError = "Dropbox access token is not configured";
            System.err.println("WARNING: " + this.initializationError + ". Dropbox will be disabled.");
            this.client = null;
            return;
        }
        
        if (enabled) {
            try {
                DbxRequestConfig config = DbxRequestConfig.newBuilder("cloud-encryption-system").build();
                this.client = new DbxClientV2(config, accessToken);
            } catch (Exception e) {
                this.initializationError = "Failed to initialize Dropbox client: " + e.getMessage();
                System.err.println("WARNING: " + this.initializationError + ". Dropbox will be disabled.");
                e.printStackTrace();
                this.client = null;
            }
        } else {
            this.client = null;
        }
    }

    public String uploadFile(String filePath, byte[] fileContent) throws IOException {
        if (!isEnabled()) {
            throw new IllegalStateException("Dropbox is not enabled" + 
                (initializationError != null ? ": " + initializationError : ""));
        }

        String fullPath = null;
        try {
            // Ensure filePath doesn't start with / to avoid double slashes
            if (filePath.startsWith("/")) {
                filePath = filePath.substring(1);
            }
            
            // Construct full path
            fullPath = basePath + filePath;
            
            // Normalize path (remove double slashes, etc.)
            fullPath = fullPath.replace("//", "/");
            
            // Create directory structure if needed
            createDirectoryIfNeeded(fullPath);
            
            // Upload file
            try (InputStream in = new ByteArrayInputStream(fileContent)) {
                FileMetadata metadata = client.files().uploadBuilder(fullPath)
                        .uploadAndFinish(in);
                return metadata.getPathDisplay();
            }
        } catch (DbxException e) {
            String errorDetails = String.format(
                "Dropbox upload failed - Path: %s, Error: %s, ErrorType: %s, Cause: %s",
                fullPath != null ? fullPath : (basePath + filePath), 
                e.getMessage(), 
                e.getClass().getSimpleName(),
                e.getCause() != null ? e.getCause().getMessage() : "N/A"
            );
            throw new IOException(errorDetails, e);
        } catch (Exception e) {
            String errorDetails = String.format(
                "Dropbox upload failed - Path: %s, Error: %s, ErrorType: %s, Cause: %s",
                fullPath != null ? fullPath : (basePath + filePath),
                e.getMessage(), 
                e.getClass().getSimpleName(),
                e.getCause() != null ? e.getCause().getMessage() : "N/A"
            );
            throw new IOException(errorDetails, e);
        }
    }

    public byte[] downloadFile(String filePath) throws IOException {
        if (!isEnabled()) {
            throw new IllegalStateException("Dropbox is not enabled" + 
                (initializationError != null ? ": " + initializationError : ""));
        }

        try {
            try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
                client.files().download(filePath)
                        .download(out);
                return out.toByteArray();
            }
        } catch (DbxException e) {
            throw new IOException("Failed to download file from Dropbox: " + e.getMessage(), e);
        }
    }

    public void deleteFile(String filePath) throws IOException {
        if (!isEnabled()) {
            throw new IllegalStateException("Dropbox is not enabled" + 
                (initializationError != null ? ": " + initializationError : ""));
        }

        try {
            client.files().deleteV2(filePath);
        } catch (DbxException e) {
            // Ignore if file doesn't exist
            String errorMsg = e.getMessage();
            if (errorMsg != null && !errorMsg.contains("not_found")) {
                throw new IOException("Failed to delete file from Dropbox: " + errorMsg, e);
            }
        }
    }

    public boolean isEnabled() {
        if (!enabled) {
            return false;
        }
        if (client == null) {
            if (initializationError != null) {
                System.err.println("Dropbox is disabled: " + initializationError);
            }
            return false;
        }
        return true;
    }

    private void createDirectoryIfNeeded(String filePath) {
        try {
            int lastSlash = filePath.lastIndexOf('/');
            if (lastSlash > 0) {
                String dirPath = filePath.substring(0, lastSlash);
                try {
                    client.files().createFolderV2(dirPath);
                } catch (DbxException e) {
                    // Directory already exists, ignore
                    String errorMsg = e.getMessage();
                    if (errorMsg != null && !errorMsg.contains("path/conflict")) {
                        // Other error, but don't fail upload
                    }
                }
            }
        } catch (Exception e) {
            // Ignore directory creation errors
        }
    }

    public String getFullPath(String relativePath) {
        return basePath + relativePath;
    }
}
