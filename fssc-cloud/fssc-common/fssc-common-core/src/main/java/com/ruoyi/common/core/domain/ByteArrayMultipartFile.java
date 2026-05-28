package com.ruoyi.common.core.domain;

import lombok.Data;
import lombok.NonNull;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;

@Data
public class ByteArrayMultipartFile implements MultipartFile {

    String name;

    String originalFilename;

    String contentType;

    @NonNull
    byte[] bytes;

    public ByteArrayMultipartFile(String name, String originalFilename, String contentType, byte[] bytes) {
        this.name = name;
        this.originalFilename = originalFilename;
        this.contentType = contentType;
        this.bytes = bytes;
    }

    @Override
    public boolean isEmpty () {
        return bytes.length == 0;
    }

    @Override
    public long getSize () {
        return bytes.length;
    }

    @Override
    public InputStream getInputStream () {
        return new ByteArrayInputStream(bytes);
    }

    @Override
    public void transferTo (File destination) throws IOException {
        OutputStream outputStream = null;
        try {
            outputStream = new FileOutputStream(destination);
            outputStream.write(bytes);
        } finally {
            if (outputStream != null) {
                outputStream.close();
            }
        }
    }

}
