package com.eduardo.olaandroid;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.database.Cursor;
import android.net.Uri;
import android.os.Environment;
import android.os.ParcelFileDescriptor;

import java.io.File;
import java.io.FileNotFoundException;

/** Entrega o APK de atualização ao instalador e a foto compartilhada
 * (53.0) ao programa inteligente escolhido, só com permissão dada. */
public class ApkProvider extends ContentProvider {
    @Override public boolean onCreate() { return true; }

    @Override
    public ParcelFileDescriptor openFile(Uri uri, String mode) throws FileNotFoundException {
        String nome = uri.getLastPathSegment();
        if (nome == null || nome.contains("/")) {
            throw new FileNotFoundException("arquivo inválido");
        }
        File f;
        if (nome.endsWith(".apk")) {
            File pasta = getContext().getExternalFilesDir(
                    Environment.DIRECTORY_DOWNLOADS);
            if (pasta == null) pasta = getContext().getFilesDir();
            f = new File(pasta, nome);
        } else if (nome.endsWith(".jpg") || nome.endsWith(".png")
                    || nome.endsWith(".txt")) {
            // 53.0/55.0: foto ou arquivo compartilhado.
            f = new File(new File(getContext().getCacheDir(),
                    "compartilhar"), nome);
        } else {
            throw new FileNotFoundException("arquivo inválido");
        }
        if (!f.exists()) throw new FileNotFoundException("não baixado");
        return ParcelFileDescriptor.open(f, ParcelFileDescriptor.MODE_READ_ONLY);
    }

    @Override public String getType(Uri uri) {
        String nome = uri.getLastPathSegment();
        if (nome != null && nome.endsWith(".jpg")) return "image/jpeg";
        if (nome != null && nome.endsWith(".png")) return "image/png";
        if (nome != null && nome.endsWith(".txt")) return "text/plain";
        return "application/vnd.android.package-archive";
    }

    @Override public Cursor query(Uri uri, String[] p, String s, String[] a, String o) {
        return null;
    }

    @Override public Uri insert(Uri uri, ContentValues values) { return null; }

    @Override public int delete(Uri uri, String s, String[] a) { return 0; }

    @Override public int update(Uri uri, ContentValues v, String s, String[] a) { return 0; }
}
