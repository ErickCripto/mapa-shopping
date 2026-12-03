package com.onrender.mapa_shopping.twa.nfc;

import android.content.SharedPreferences;
import android.nfc.cardemulation.HostApduService;
import android.os.Bundle;

import java.util.Arrays;

/**
 * Faz o celular se comportar como uma plaquinha NFC (NFC Forum Type 4 Tag).
 * Outro celular que encostar lê o link do ponto e abre o site/app nele.
 * Só responde enquanto a tela "Modo plaquinha NFC" estiver aberta e ativada.
 */
public class PlaquinhaService extends HostApduService {
    private static final byte[] OK = {(byte) 0x90, 0x00};
    private static final byte[] NAO_ACHOU = {0x6A, (byte) 0x82};
    private static final byte[] ERRO = {0x6F, 0x00};
    private static final byte[] AID_NDEF = {(byte) 0xD2, 0x76, 0x00, 0x00, (byte) 0x85, 0x01, 0x01};
    private static final int ARQ_NENHUM = 0, ARQ_CC = 1, ARQ_NDEF = 2;

    private int arquivo = ARQ_NENHUM;
    private boolean selecionado = false;
    private byte[] ndefArquivo = null;
    private boolean contou = false;

    @Override
    public byte[] processCommandApdu(byte[] apdu, Bundle extras) {
        SharedPreferences p = Plaquinha.prefs(this);
        String codigo = p.getString(Plaquinha.K_CODIGO, null);
        if (!p.getBoolean(Plaquinha.K_ATIVO, false) || codigo == null || apdu == null || apdu.length < 4) {
            return NAO_ACHOU;
        }
        int cla = apdu[0] & 0xFF, ins = apdu[1] & 0xFF, p1 = apdu[2] & 0xFF, p2 = apdu[3] & 0xFF;
        if (cla != 0x00) return ERRO;

        if (ins == 0xA4) { // SELECT
            if (apdu.length < 5) return ERRO;
            int lc = apdu[4] & 0xFF;
            if (apdu.length < 5 + lc) return ERRO;
            byte[] dados = Arrays.copyOfRange(apdu, 5, 5 + lc);
            if (p1 == 0x04) { // pelo nome (AID)
                selecionado = Arrays.equals(dados, AID_NDEF);
                arquivo = ARQ_NENHUM;
                if (selecionado) {
                    byte[] ndef = Plaquinha.mensagemNdef(codigo);
                    ndefArquivo = new byte[2 + ndef.length];
                    ndefArquivo[0] = (byte) (ndef.length >> 8);
                    ndefArquivo[1] = (byte) ndef.length;
                    System.arraycopy(ndef, 0, ndefArquivo, 2, ndef.length);
                    contou = false;
                }
                return selecionado ? OK : NAO_ACHOU;
            }
            if (p1 == 0x00 && selecionado && lc == 2) { // pelo número do arquivo
                if (dados[0] == (byte) 0xE1 && dados[1] == 0x03) { arquivo = ARQ_CC; return OK; }
                if (dados[0] == (byte) 0xE1 && dados[1] == 0x04) { arquivo = ARQ_NDEF; return OK; }
            }
            return NAO_ACHOU;
        }

        if (ins == 0xB0) { // READ BINARY
            byte[] fonte;
            if (arquivo == ARQ_CC) fonte = cc();
            else if (arquivo == ARQ_NDEF && ndefArquivo != null) fonte = ndefArquivo;
            else return NAO_ACHOU;
            int inicio = (p1 << 8) | p2;
            int le = apdu.length >= 5 ? (apdu[4] & 0xFF) : 0;
            if (le == 0) le = 256;
            if (inicio > fonte.length) return new byte[]{0x6B, 0x00};
            int fim = Math.min(fonte.length, inicio + le);
            byte[] r = new byte[fim - inicio + 2];
            System.arraycopy(fonte, inicio, r, 0, fim - inicio);
            r[r.length - 2] = (byte) 0x90;
            r[r.length - 1] = 0x00;
            if (arquivo == ARQ_NDEF && fim == fonte.length && inicio > 0 && !contou) {
                contou = true;
                p.edit().putInt(Plaquinha.K_LEITURAS, p.getInt(Plaquinha.K_LEITURAS, 0) + 1).apply();
            }
            return r;
        }
        return new byte[]{0x6D, 0x00};
    }

    /** Capability Container: diz ao leitor onde está o NDEF e que é só leitura. */
    private byte[] cc() {
        int max = ndefArquivo != null ? ndefArquivo.length : 0x00FF;
        return new byte[]{
                0x00, 0x0F,             // tamanho do CC
                0x20,                   // versão 2.0
                0x00, 0x3B,             // máximo por leitura
                0x00, 0x34,             // máximo por escrita
                0x04, 0x06,             // bloco do arquivo NDEF
                (byte) 0xE1, 0x04,      // número do arquivo NDEF
                (byte) (max >> 8), (byte) max,
                0x00,                   // leitura liberada
                (byte) 0xFF             // escrita proibida
        };
    }

    @Override
    public void onDeactivated(int reason) {
        selecionado = false;
        arquivo = ARQ_NENHUM;
    }
}
