package com.expensetracker.util;

import com.expensetracker.exception.BadRequestException;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import static org.junit.jupiter.api.Assertions.assertThrows;

class FileUploadUtilTest {
    private final FileUploadUtil util = new FileUploadUtil();

    @Test
    void rejectsEmptyAndUnsupportedFiles() {
        MockMultipartFile empty = new MockMultipartFile("file", "receipt.pdf", "application/pdf", new byte[0]);
        assertThrows(BadRequestException.class, () -> util.uploadFile(empty, "receipts"));

        MockMultipartFile exe = new MockMultipartFile("file", "payload.exe", "application/octet-stream", new byte[]{1, 2});
        assertThrows(BadRequestException.class, () -> util.uploadFile(exe, "receipts"));
    }

    @Test
    void rejectsPathTraversalInUploadFolder() {
        MockMultipartFile valid = new MockMultipartFile("file", "receipt.png", "image/png", new byte[]{1, 2, 3});
        assertThrows(BadRequestException.class, () -> util.uploadFile(valid, "../../etc"));
    }
}
