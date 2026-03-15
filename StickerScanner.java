package com.stickerrestore;

import android.content.Context;
import android.os.Environment;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class StickerScanner {

    // Possíveis localizações da pasta de stickers do WhatsApp
    private static final String[] WHATSAPP_PATHS = {
        "Android/media/com.whatsapp/WhatsApp/Media/WhatsApp Stickers",
        "WhatsApp/Media/WhatsApp Stickers",
        "Android/media/com.whatsapp.w4b/WhatsApp Business/Media/WhatsApp Stickers"
    };

    public static List<StickerPack> scan(Context context) {
        List<StickerPack> packs = new ArrayList<>();
        File storage = Environment.getExternalStorageDirectory();

        for (String path : WHATSAPP_PATHS) {
            File stickerDir = new File(storage, path);
            if (stickerDir.exists() && stickerDir.isDirectory()) {
                packs.addAll(buildPacksFromDir(stickerDir));
            }
        }

        return packs;
    }

    private static List<StickerPack> buildPacksFromDir(File stickerDir) {
        List<StickerPack> packs = new ArrayList<>();
        File[] files = stickerDir.listFiles();

        if (files == null || files.length == 0) return packs;

        // Agrupa os arquivos em packs de até 30 figurinhas (limite do WhatsApp)
        List<String> currentPack = new ArrayList<>();
        int packIndex = 1;

        for (File file : files) {
            if (isValidSticker(file)) {
                currentPack.add(file.getAbsolutePath());
                if (currentPack.size() == 30) {
                    packs.add(createPack(packIndex, new ArrayList<>(currentPack)));
                    currentPack.clear();
                    packIndex++;
                }
            }
        }

        // Último pack com o que sobrou (mínimo 3 figurinhas exigido pelo WhatsApp)
        if (currentPack.size() >= 3) {
            packs.add(createPack(packIndex, new ArrayList<>(currentPack)));
        }

        return packs;
    }

    private static boolean isValidSticker(File file) {
        if (!file.isFile()) return false;
        String name = file.getName().toLowerCase();
        return name.endsWith(".webp") || name.endsWith(".png");
    }

    private static StickerPack createPack(int index, List<String> files) {
        String id = "restored_pack_" + index + "_" + System.currentTimeMillis();
        String name = "Figurinhas Restauradas " + index;
        String publisher = "StickerRestore";
        return new StickerPack(id, name, publisher, files);
    }
}
