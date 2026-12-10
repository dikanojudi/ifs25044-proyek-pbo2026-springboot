package org.delcom.ifs25044springbootcvlens.framework.view;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.server.streams.UploadHandler;

/** Upload gambar (maks. 5 MB, 1 file) yang menyimpan isi file di memori sampai tombol Simpan ditekan. */
public final class ImageUpload {

    /** File yang sudah dipilih tetapi belum disimpan ke storage. */
    public static final class Pending {
        public String name;
        public byte[] data;
    }

    private ImageUpload() {
    }

    public static Upload create(Pending pending, String buttonLabel) {
        Upload upload = new Upload(UploadHandler.inMemory((metadata, data) -> {
            pending.name = metadata.fileName();
            pending.data = data;
        }));
        upload.setMaxFiles(1);
        upload.setMaxFileSize(5 * 1024 * 1024);
        upload.setAcceptedFileTypes("image/png", "image/jpeg", "image/gif", "image/webp");
        upload.setUploadButton(new Button(buttonLabel, VaadinIcon.UPLOAD.create()));
        upload.addFileRemovedListener(e -> {
            pending.name = null;
            pending.data = null;
        });
        return upload;
    }
}
