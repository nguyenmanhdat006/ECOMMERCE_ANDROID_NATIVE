package com.example.ecommerce.util;

import android.content.ContentResolver;
import android.content.Context;
import android.net.Uri;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;

// Đổi ảnh người dùng chọn (Uri) thành các phần "files" của yêu cầu multipart để tải lên backend.
public final class UploadFiles {

    private UploadFiles() {
    }

    public static List<MultipartBody.Part> fromUris(Context context, List<Uri> uris) throws IOException {
        ContentResolver resolver = context.getContentResolver();
        List<MultipartBody.Part> parts = new ArrayList<>();
        int index = 1;
        for (Uri uri : uris) {
            String type = resolver.getType(uri);
            if (type == null) {
                type = "image/jpeg";
            }
            byte[] bytes = readAll(resolver, uri);
            RequestBody body = RequestBody.create(bytes, MediaType.parse(type));
            parts.add(MultipartBody.Part.createFormData("files", "image-" + index + extension(type), body));
            index++;
        }
        return parts;
    }

    private static byte[] readAll(ContentResolver resolver, Uri uri) throws IOException {
        try (InputStream input = resolver.openInputStream(uri);
             ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            if (input == null) {
                throw new IOException("Không đọc được ảnh");
            }
            byte[] buffer = new byte[8192];
            int read;
            while ((read = input.read(buffer)) != -1) {
                output.write(buffer, 0, read);
            }
            return output.toByteArray();
        }
    }

    private static String extension(String type) {
        if (type.endsWith("png")) {
            return ".png";
        }
        if (type.endsWith("webp")) {
            return ".webp";
        }
        return ".jpg";
    }
}
