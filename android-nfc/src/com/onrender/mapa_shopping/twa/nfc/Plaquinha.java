package com.onrender.mapa_shopping.twa.nfc;

import android.content.Context;
import android.content.SharedPreferences;

import java.nio.charset.Charset;
import java.util.regex.Pattern;

/** Dados compartilhados entre a tela e o serviço do "Modo plaquinha NFC". */
final class Plaquinha {
    static final String PREFS = "plaquinha_nfc";
    static final String K_CODIGO = "codigo";
    static final String K_NOME = "nome";
    static final String K_ATIVO = "ativo";
    static final String K_QUER = "quer_ativo";
    static final String K_LEITURAS = "leituras";
    static final String SITE = "mapa-shopping.onrender.com/#";
    /** Só aceita códigos de ponto como QR3-L1, QR12-G2, QRF-E1 (nada de links de fora). */
    static final Pattern CODIGO_OK = Pattern.compile("^QR[A-Z0-9]{0,4}-[A-Z0-9]{1,12}$");

    private Plaquinha() {}

    static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    static String limparCodigo(String s) {
        if (s == null) return null;
        String c = s.trim().toUpperCase(java.util.Locale.ROOT);
        return CODIGO_OK.matcher(c).matches() ? c : null;
    }

    /** Link que a plaquinha transmite, igual ao das plaquinhas QR/NFC físicas. */
    static String link(String codigo) {
        return "https://" + SITE + codigo.toLowerCase(java.util.Locale.ROOT);
    }

    /** Mensagem NDEF com um registro de URI (prefixo 0x04 = "https://"). */
    static byte[] mensagemNdef(String codigo) {
        byte[] resto = (SITE + codigo.toLowerCase(java.util.Locale.ROOT)).getBytes(Charset.forName("UTF-8"));
        int payload = 1 + resto.length;
        byte[] msg = new byte[4 + payload];
        msg[0] = (byte) 0xD1; // MB + ME + SR + TNF "well known"
        msg[1] = 0x01;        // tamanho do tipo
        msg[2] = (byte) payload;
        msg[3] = 'U';         // tipo URI
        msg[4] = 0x04;        // "https://"
        System.arraycopy(resto, 0, msg, 5, resto.length);
        return msg;
    }
}
