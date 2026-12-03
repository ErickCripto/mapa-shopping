import com.android.apksig.ApkSigner;
import java.io.*; import java.security.*; import java.security.cert.X509Certificate; import java.util.*;
public class Assina { public static void main(String[] a) throws Exception {
  char[] pw=a[3].toCharArray(); KeyStore ks=KeyStore.getInstance("PKCS12"); ks.load(new FileInputStream(a[2]),pw);
  PrivateKey k=(PrivateKey)ks.getKey("tamanduai",pw); X509Certificate c=(X509Certificate)ks.getCertificate("tamanduai");
  ApkSigner.SignerConfig sc=new ApkSigner.SignerConfig.Builder("tamanduai",k,Collections.singletonList(c)).build();
  new ApkSigner.Builder(Collections.singletonList(sc)).setInputApk(new File(a[0])).setOutputApk(new File(a[1])).setMinSdkVersion(24).setV1SigningEnabled(false).setV2SigningEnabled(true).build().sign();
}}
