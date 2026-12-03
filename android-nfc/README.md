# Modo plaquinha NFC (app Android)

Parte nativa que faz o celular Android **imitar uma plaquinha NFC** (Host Card Emulation, NFC Forum Type 4 Tag).
O outro celular encosta e lê o link do ponto, por exemplo `https://mapa-shopping.onrender.com/#qr3-l1`,
igual às plaquinhas QR/NFC físicas.

- `src/.../PlaquinhaService.java`: responde ao leitor NFC (seleção do app NDEF, arquivo CC e arquivo NDEF).
- `src/.../PlaquinhaActivity.java`: tela "Modo plaquinha NFC" (Ativar/Desativar, aviso de NFC desligado, atalho para as configurações).
- `res/xml/plaquinha_apdu.xml`: registra o AID `D2760000850101` (app NDEF).

A tela é aberta pelo site com `tamanduai://plaquinha?codigo=QR3-L1&nome=...` (só aceita códigos de ponto).
No site ela fica **escondida**: segurar 2 s o ícone do Bandi da tela inicial (ou abrir `#plaquinha`) e digitar a senha do dono.

## Como o APK foi gerado

O APK do PWABuilder (TWA) foi aberto com o apktool 3.0.3 (`d -s`), recebeu estas classes como `classes2.dex`
e as entradas no `AndroidManifest.xml` (permissão NFC, `PlaquinhaActivity`, `PlaquinhaService`), e foi remontado:

```sh
javac --release 8 -cp android.jar -d out/classes src/com/onrender/mapa_shopping/twa/nfc/*.java
java -cp dalvik-dx-16.0.1.jar com.android.dx.command.Main --dex --min-sdk-version=24 --output=classes2.dex out/classes
apktool b -o built.apk pasta-decodificada
python3 tools/zipalign.py built.apk aligned.apk
java --add-exports java.base/sun.security.x509=ALL-UNNAMED --add-exports java.base/sun.security.pkcs=ALL-UNNAMED \
  -cp apksig-2.3.0.jar:tools Assina aligned.apk tamanduai.apk <keystore> <senha>
```

A chave (keystore) **não fica no repositório**. A impressão digital dela foi acrescentada em `.well-known/assetlinks.json`.
