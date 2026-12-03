package com.example.library.storage;

import com.example.library.model.Book;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

public class BookStorage {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private final Path dataDir;
    private final Path jsonFile;
    private final Path coversDir;

//    public BookStorage() {
//        String home = System.getProperty("user.home");
//        this.dataDir = Paths.get(home, ".library-app");
//        this.jsonFile = dataDir.resolve("library.json");
//        this.coversDir = dataDir.resolve("media", "covers");
//        try {
//            Files.createDirectories(coversDir);
//        } catch (IOException e) {
//            throw new RuntimeException("Не удалось создать папку данных: " + dataDir, e);
//        }
//    }


    public BookStorage() {
        // Берем текущую рабочую папку (откуда запустили java -jar)
        String currentDir = System.getProperty("user.dir");
        this.dataDir = Paths.get(currentDir);

        // Файл library.json будет прямо в этой папке
        this.jsonFile = dataDir.resolve("library.json");

        // Папка media/covers тоже будет рядом с JAR
        this.coversDir = dataDir.resolve("media").resolve("covers");

        try {
            Files.createDirectories(coversDir);
        } catch (IOException e) {
            throw new RuntimeException("Не удалось создать папку данных: " + dataDir, e);
        }
    }


    public Path getDataDir() {
        return dataDir;
    }

    public Path getCoversDir() {
        return coversDir;
    }

    // --- загрузка ---
    public List<Book> load() {
        if (!Files.exists(jsonFile)) return new ArrayList<>();
        try {
            String json = Files.readString(jsonFile);
            List<Book> books = GSON.fromJson(json, new TypeToken<List<Book>>() {}.getType());
            return books != null ? books : new ArrayList<>();
        } catch (IOException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    // --- сохранение (атомарное) ---
    public void save(List<Book> books) {
        try {
            Path tmp = dataDir.resolve("library.json.tmp");
            Files.writeString(tmp, GSON.toJson(books));
            Files.move(tmp, jsonFile, StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException e) {
            throw new RuntimeException("Ошибка сохранения JSON: " + e.getMessage(), e);
        }
    }

    // --- кэш обложки по URL ---
    public Path cacheCover(String url) throws IOException {
        if (url == null || url.isBlank()) return null;
        String hash = Integer.toHexString(url.hashCode());
        Path file = coversDir.resolve(hash + ".img");
        if (!Files.exists(file)) {
            try (InputStream in = new URL(url).openStream()) {
                Files.copy(in, file, StandardCopyOption.REPLACE_EXISTING);
            }
        }
        return file;
    }

    public Path resolveCoverFile(Book book) {
        if (book.getCoverFile() == null || book.getCoverFile().isBlank()) return null;
        Path p = dataDir.resolve(book.getCoverFile());
        return Files.exists(p) ? p : null;
    }
}