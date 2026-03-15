package com.stickerrestore;

import java.util.List;

public class StickerPack {
    public String identifier;
    public String name;
    public String publisher;
    public List<String> stickerFiles; // caminhos absolutos dos arquivos
    public String trayImagePath;      // primeira figurinha como ícone do pack

    public StickerPack(String identifier, String name, String publisher, List<String> stickerFiles) {
        this.identifier = identifier;
        this.name = name;
        this.publisher = publisher;
        this.stickerFiles = stickerFiles;
        if (!stickerFiles.isEmpty()) {
            this.trayImagePath = stickerFiles.get(0);
        }
    }

    public int getSize() {
        return stickerFiles != null ? stickerFiles.size() : 0;
    }
}
