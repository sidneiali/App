package com.stickerrestore;

import android.content.Context;
import android.content.Intent;

public class StickerInstaller {

    private static final String ACTION_ADD_PACK = "com.whatsapp.intent.action.ENABLE_STICKER_PACK";

    public static void install(Context context, StickerPack pack) {
        Intent intent = new Intent();
        intent.setAction(ACTION_ADD_PACK);
        intent.putExtra("sticker_pack_id", pack.identifier);
        intent.putExtra("sticker_pack_authority", context.getPackageName() + ".stickercontentprovider");
        intent.putExtra("sticker_pack_name", pack.name);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

        try {
            context.startActivity(intent);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
