package dev.kos.mail.ui;
import android.content.Context;
import android.content.SharedPreferences;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Base64;
import java.nio.ByteBuffer;
import java.security.KeyStore;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
/** AES-GCM credential storage using a non-exportable Android Keystore key. */
final class MailCredentialStore {
 private static final String PREFS="kos-mail-secure", ALIAS="kos.mail.credentials.v1";
 private final SharedPreferences prefs;
 MailCredentialStore(Context c){prefs=c.getSharedPreferences(PREFS,Context.MODE_PRIVATE);}
 void save(String password)throws Exception{Cipher c=Cipher.getInstance("AES/GCM/NoPadding");c.init(Cipher.ENCRYPT_MODE,key());byte[] encrypted=c.doFinal(password.getBytes(java.nio.charset.StandardCharsets.UTF_8));byte[] iv=c.getIV();ByteBuffer b=ByteBuffer.allocate(iv.length+encrypted.length);b.put(iv).put(encrypted);prefs.edit().putString("password",Base64.encodeToString(b.array(),Base64.NO_WRAP)).apply();}
 String read()throws Exception{String s=prefs.getString("password",null);if(s==null)return null;ByteBuffer b=ByteBuffer.wrap(Base64.decode(s,Base64.NO_WRAP));byte[] iv=new byte[12];b.get(iv);byte[] encrypted=new byte[b.remaining()];b.get(encrypted);Cipher c=Cipher.getInstance("AES/GCM/NoPadding");c.init(Cipher.DECRYPT_MODE,key(),new GCMParameterSpec(128,iv));return new String(c.doFinal(encrypted),java.nio.charset.StandardCharsets.UTF_8);}
 void clear(){prefs.edit().clear().apply();}
 private SecretKey key()throws Exception{KeyStore ks=KeyStore.getInstance("AndroidKeyStore");ks.load(null);if(ks.containsAlias(ALIAS))return(SecretKey)ks.getKey(ALIAS,null);KeyGenerator g=KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES,"AndroidKeyStore");g.init(new KeyGenParameterSpec.Builder(ALIAS,KeyProperties.PURPOSE_ENCRYPT|KeyProperties.PURPOSE_DECRYPT).setBlockModes(KeyProperties.BLOCK_MODE_GCM).setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).setRandomizedEncryptionRequired(true).build());return g.generateKey();}
}
