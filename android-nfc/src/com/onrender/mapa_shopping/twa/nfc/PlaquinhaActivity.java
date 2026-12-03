package com.onrender.mapa_shopping.twa.nfc;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.nfc.NfcAdapter;
import android.nfc.cardemulation.CardEmulation;
import android.os.Bundle;
import android.provider.Settings;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/**
 * Tela "Modo plaquinha NFC" (escondida, só para o dono).
 * Aberta pelo site com tamanduai://plaquinha?codigo=QR3-L1&nome=Entrada...
 */
public class PlaquinhaActivity extends Activity implements SharedPreferences.OnSharedPreferenceChangeListener {
    private static final int AZUL = 0xFF1D4ED8, VERDE = 0xFF15803D, CINZA = 0xFF475569, VERMELHO = 0xFFB91C1C;

    private SharedPreferences prefs;
    private NfcAdapter nfc;
    private CardEmulation ce;
    private ComponentName servico;

    private TextView tPonto, tLink, tStatus, tDica, tLeituras;
    private Button bAtivar, bConfig;
    private View bolinha;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = Plaquinha.prefs(this);
        servico = new ComponentName(this, PlaquinhaService.class);
        nfc = NfcAdapter.getDefaultAdapter(this);
        if (nfc != null && getPackageManager().hasSystemFeature(PackageManager.FEATURE_NFC_HOST_CARD_EMULATION)) {
            try { ce = CardEmulation.getInstance(nfc); } catch (Exception e) { ce = null; }
        }
        lerPedido(getIntent());
        montarTela();
    }

    @Override
    protected void onNewIntent(Intent i) {
        super.onNewIntent(i);
        setIntent(i);
        lerPedido(i);
        atualizar();
    }

    /** Pega o ponto escolhido no site. Só aceita códigos de ponto conhecidos pelo formato. */
    private void lerPedido(Intent i) {
        Uri u = i != null ? i.getData() : null;
        if (u == null) return;
        String codigo = Plaquinha.limparCodigo(u.getQueryParameter("codigo"));
        if (codigo == null) return;
        String nome = u.getQueryParameter("nome");
        if (nome == null || nome.trim().isEmpty()) nome = codigo;
        if (nome.length() > 80) nome = nome.substring(0, 80);
        String antigo = prefs.getString(Plaquinha.K_CODIGO, null);
        SharedPreferences.Editor ed = prefs.edit().putString(Plaquinha.K_CODIGO, codigo).putString(Plaquinha.K_NOME, nome);
        if (!codigo.equals(antigo)) ed.putInt(Plaquinha.K_LEITURAS, 0);
        ed.apply();
    }

    private int dp(float v) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, getResources().getDisplayMetrics());
    }

    private TextView texto(float sp, int cor, boolean negrito) {
        TextView t = new TextView(this);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        t.setTextColor(cor);
        if (negrito) t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setGravity(Gravity.CENTER_HORIZONTAL);
        return t;
    }

    private Button botao(String rotulo, int fundo, int corTexto) {
        Button bt = new Button(this);
        bt.setText(rotulo);
        bt.setAllCaps(false);
        bt.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
        bt.setTextColor(corTexto);
        bt.setTypeface(Typeface.DEFAULT_BOLD);
        GradientDrawable g = new GradientDrawable();
        g.setColor(fundo);
        g.setCornerRadius(dp(28));
        if (fundo == Color.WHITE) g.setStroke(dp(1.5f), 0xFFCBD5E1);
        bt.setBackground(g);
        bt.setMinHeight(dp(54));
        bt.setStateListAnimator(null);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(12);
        bt.setLayoutParams(lp);
        return bt;
    }

    private void montarTela() {
        getWindow().setStatusBarColor(AZUL);
        ScrollView sv = new ScrollView(this);
        sv.setBackgroundColor(0xFFF8FAFC);
        sv.setFillViewport(true);
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setGravity(Gravity.CENTER_HORIZONTAL);
        col.setPadding(dp(24), dp(28), dp(24), dp(28));
        sv.addView(col);

        ImageView icone = new ImageView(this);
        try { icone.setImageDrawable(getPackageManager().getApplicationIcon(getPackageName())); } catch (Exception e) { /* sem ícone */ }
        col.addView(icone, new LinearLayout.LayoutParams(dp(72), dp(72)));

        TextView titulo = texto(24, 0xFF0F172A, true);
        titulo.setText("Modo plaquinha NFC");
        titulo.setPadding(0, dp(12), 0, dp(4));
        col.addView(titulo);
        TextView sub = texto(15, CINZA, false);
        sub.setText("Este celular vira a plaquinha do ponto abaixo.");
        col.addView(sub);

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER_HORIZONTAL);
        card.setPadding(dp(18), dp(18), dp(18), dp(18));
        GradientDrawable cg = new GradientDrawable();
        cg.setColor(Color.WHITE);
        cg.setCornerRadius(dp(20));
        cg.setStroke(dp(1), 0xFFE2E8F0);
        card.setBackground(cg);
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        clp.topMargin = dp(20);
        col.addView(card, clp);

        tPonto = texto(20, 0xFF0F172A, true);
        card.addView(tPonto);
        tLink = texto(13, CINZA, false);
        tLink.setTypeface(Typeface.MONOSPACE);
        tLink.setPadding(0, dp(4), 0, 0);
        card.addView(tLink);

        LinearLayout linha = new LinearLayout(this);
        linha.setOrientation(LinearLayout.HORIZONTAL);
        linha.setGravity(Gravity.CENTER);
        linha.setPadding(0, dp(16), 0, 0);
        bolinha = new View(this);
        linha.addView(bolinha, new LinearLayout.LayoutParams(dp(12), dp(12)));
        tStatus = texto(16, 0xFF0F172A, true);
        tStatus.setPadding(dp(8), 0, 0, 0);
        linha.addView(tStatus);
        card.addView(linha);

        tLeituras = texto(14, VERDE, false);
        tLeituras.setPadding(0, dp(6), 0, 0);
        card.addView(tLeituras);

        tDica = texto(15, CINZA, false);
        tDica.setPadding(dp(4), dp(18), dp(4), dp(4));
        col.addView(tDica);

        bAtivar = botao("Ativar", AZUL, Color.WHITE);
        bAtivar.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { alternar(); }
        });
        col.addView(bAtivar);

        bConfig = botao("Ligar o NFC nas configurações", Color.WHITE, AZUL);
        bConfig.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { abrirConfigNfc(); }
        });
        col.addView(bConfig);

        Button bVoltar = botao("Voltar para o mapa", Color.WHITE, 0xFF0F172A);
        bVoltar.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { finish(); }
        });
        col.addView(bVoltar);

        TextView rodape = texto(12, 0xFF94A3B8, false);
        rodape.setText("Funciona só com esta tela aberta e a tela ligada. Para trocar o ponto, volte para o mapa e escolha outro.");
        rodape.setPadding(0, dp(20), 0, 0);
        col.addView(rodape);

        setContentView(sv);
    }

    private void alternar() {
        boolean quer = !prefs.getBoolean(Plaquinha.K_QUER, false);
        prefs.edit().putBoolean(Plaquinha.K_QUER, quer).putInt(Plaquinha.K_LEITURAS, 0).apply();
        aplicar();
        atualizar();
    }

    private void abrirConfigNfc() {
        try { startActivity(new Intent(Settings.ACTION_NFC_SETTINGS)); }
        catch (Exception e) {
            try { startActivity(new Intent(Settings.ACTION_WIRELESS_SETTINGS)); } catch (Exception ignored) { }
        }
    }

    private boolean nfcPronto() {
        return nfc != null && ce != null && nfc.isEnabled();
    }

    /** Liga/desliga a transmissão de acordo com o pedido do dono e o estado do NFC. */
    private void aplicar() {
        boolean ligar = prefs.getBoolean(Plaquinha.K_QUER, false) && nfcPronto()
                && prefs.getString(Plaquinha.K_CODIGO, null) != null;
        prefs.edit().putBoolean(Plaquinha.K_ATIVO, ligar).apply();
        if (ce != null) {
            try {
                if (ligar) ce.setPreferredService(this, servico);
                else ce.unsetPreferredService(this);
            } catch (Exception ignored) { }
        }
        if (ligar) getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        else getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
    }

    private void cor(int c) {
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.OVAL);
        g.setColor(c);
        bolinha.setBackground(g);
    }

    private void atualizar() {
        String codigo = prefs.getString(Plaquinha.K_CODIGO, null);
        String nome = prefs.getString(Plaquinha.K_NOME, codigo);
        tPonto.setText(codigo == null ? "Nenhum ponto escolhido" : nome);
        tLink.setText(codigo == null ? "Abra pelo mapa e escolha um ponto" : Plaquinha.link(codigo));
        boolean ativo = prefs.getBoolean(Plaquinha.K_ATIVO, false);
        int leituras = prefs.getInt(Plaquinha.K_LEITURAS, 0);
        tLeituras.setVisibility(ativo && leituras > 0 ? View.VISIBLE : View.GONE);
        tLeituras.setText(leituras == 1 ? "Lida 1 vez" : "Lida " + leituras + " vezes");
        bConfig.setVisibility(View.GONE);
        bAtivar.setEnabled(true);
        bAtivar.setAlpha(1f);

        if (nfc == null) {
            cor(VERMELHO); tStatus.setText("Este celular não tem NFC");
            tDica.setText("Use outro celular Android com NFC para fazer de plaquinha.");
            bAtivar.setEnabled(false); bAtivar.setAlpha(.4f); return;
        }
        if (ce == null) {
            cor(VERMELHO); tStatus.setText("Este celular não consegue imitar plaquinha");
            tDica.setText("O NFC dele só lê plaquinhas. Tente com outro Android.");
            bAtivar.setEnabled(false); bAtivar.setAlpha(.4f); return;
        }
        if (!nfc.isEnabled()) {
            cor(VERMELHO); tStatus.setText("O NFC está desligado");
            tDica.setText("Ligue o NFC em Configurações > Conexões > NFC e volte para esta tela.");
            bConfig.setVisibility(View.VISIBLE);
            bAtivar.setText(prefs.getBoolean(Plaquinha.K_QUER, false) ? "Desativar" : "Ativar");
            return;
        }
        if (codigo == null) {
            cor(CINZA); tStatus.setText("Escolha um ponto no mapa");
            tDica.setText("");
            bAtivar.setEnabled(false); bAtivar.setAlpha(.4f); return;
        }
        if (ativo) {
            cor(VERDE); tStatus.setText("Transmitindo");
            tDica.setText("Deixe a tela ligada. Encoste a parte de trás do outro celular (desbloqueado) na parte de trás deste. Ele abre o mapa já neste ponto.");
            bAtivar.setText("Desativar");
        } else {
            cor(CINZA); tStatus.setText("Desligada");
            tDica.setText("Toque em Ativar para este celular começar a funcionar como a plaquinha.");
            bAtivar.setText("Ativar");
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        prefs.registerOnSharedPreferenceChangeListener(this);
        aplicar();
        atualizar();
    }

    @Override
    protected void onPause() {
        prefs.unregisterOnSharedPreferenceChangeListener(this);
        prefs.edit().putBoolean(Plaquinha.K_ATIVO, false).apply();
        if (ce != null) {
            try { ce.unsetPreferredService(this); } catch (Exception ignored) { }
        }
        super.onPause();
    }

    @Override
    public void onSharedPreferenceChanged(SharedPreferences sp, String chave) {
        if (Plaquinha.K_LEITURAS.equals(chave)) {
            runOnUiThread(new Runnable() { @Override public void run() { atualizar(); } });
        }
    }
}
