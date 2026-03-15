package com.stickerrestore;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.UriMatcher;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.List;

public class StickerContentProvider extends ContentProvider {

    private static final int METADATA = 1;
    private static final int STICKERS = 2;
    private static final int STICKERS_ASSET = 3;

    private UriMatcher uriMatcher;
    private static List<StickerPack> cachedPacks;

    @Override
    public boolean onCreate() {
        String authority = getContext().getPackageName() + ".stickercontentprovider";
        uriMatcher = new UriMatcher(UriMatcher.NO_MATCH);
        uriMatcher.addURI(authority, "metadata", METADATA);
        uriMatcher.addURI(authority, "stickers/*", STICKERS);
        uriMatcher.addURI(authority, "stickers_asset/*/*", STICKERS_ASSET);
        return true;
    }

    @Nullable
    @Override
    public Cursor query(@NonNull Uri uri, @Nullable String[] projection,
                        @Nullable String selection, @Nullable String[] selectionArgs,
                        @Nullable String sortOrder) {

        if (cachedPacks == null) {
            cachedPacks = StickerScanner.scan(getContext());
        }

        switch (uriMatcher.match(uri)) {
            case METADATA:
                return getPacksMetadata();
            case STICKERS:
                String packId = uri.getLastPathSegment();
                return getStickersForPack(packId);
        }
        return null;
    }

    private Cursor getPacksMetadata() {
        MatrixCursor cursor = new MatrixCursor(new String[]{
                "sticker_pack_id",
                "sticker_pack_name",
                "sticker_pack_publisher",
                "sticker_pack_icon",
                "android_play_store_link",
                "ios_app_store_link"
        });

        for (StickerPack pack : cachedPacks) {
            cursor.addRow(new Object[]{
                    pack.identifier,
                    pack.name,
                    pack.publisher,
                    !pack.stickerFiles.isEmpty() ? new File(pack.stickerFiles.get(0)).getName() : "",
                    "",
                    ""
            });
        }
        return cursor;
    }

    private Cursor getStickersForPack(String packId) {
        MatrixCursor cursor = new MatrixCursor(new String[]{"sticker_file_name", "sticker_emoji"});

        for (StickerPack pack : cachedPacks) {
            if (pack.identifier.equals(packId)) {
                for (String filePath : pack.stickerFiles) {
                    cursor.addRow(new Object[]{
                            new File(filePath).getName(),
                            ""
                    });
                }
                break;
            }
        }
        return cursor;
    }

    @Nullable
    @Override
    public ParcelFileDescriptor openFile(@NonNull Uri uri, @NonNull String mode)
            throws FileNotFoundException {

        if (uriMatcher.match(uri) == STICKERS_ASSET) {
            List<String> segments = uri.getPathSegments();
            if (segments.size() >= 3) {
                String packId = segments.get(1);
                String fileName = segments.get(2);

                if (cachedPacks != null) {
                    for (StickerPack pack : cachedPacks) {
                        if (pack.identifier.equals(packId)) {
                            for (String filePath : pack.stickerFiles) {
                                if (new File(filePath).getName().equals(fileName)) {
                                    return ParcelFileDescriptor.open(
                                            new File(filePath),
                                            ParcelFileDescriptor.MODE_READ_ONLY
                                    );
                                }
                            }
                        }
                    }
                }
            }
        }
        throw new FileNotFoundException("Arquivo não encontrado: " + uri);
    }

    @Nullable
    @Override
    public String getType(@NonNull Uri uri) { return null; }

    @Nullable
    @Override
    public Uri insert(@NonNull Uri uri, @Nullable ContentValues values) { return null; }

    @Override
    public int delete(@NonNull Uri uri, @Nullable String selection, @Nullable String[] selectionArgs) { return 0; }

    @Override
    public int update(@NonNull Uri uri, @Nullable ContentValues values, @Nullable String selection, @Nullable String[] selectionArgs) { return 0; }
}
