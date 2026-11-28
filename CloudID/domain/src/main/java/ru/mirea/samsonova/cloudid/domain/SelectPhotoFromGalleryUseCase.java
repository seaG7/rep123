package ru.mirea.samsonova.cloudid.domain;

/** Подготовка и валидация выбранного снимка из галереи или камеры */
public class SelectPhotoFromGalleryUseCase {
    public String execute(String rawUri) {
        if (rawUri == null) {
            return "";
        }
        String trimmed = rawUri.trim();
        if (trimmed.isEmpty()) {
            return "";
        }
        if (trimmed.startsWith("file://") || trimmed.startsWith("content://")
                || trimmed.startsWith("https://") || trimmed.startsWith("http://")) {
            return trimmed;
        }
        return "";
    }
}
