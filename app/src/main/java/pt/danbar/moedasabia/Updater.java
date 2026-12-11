package pt.danbar.moedasabia;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.provider.Settings;
import java.io.*;
import java.net.*;
import java.security.MessageDigest;
import java.util.Arrays;
import javax.net.ssl.HttpsURLConnection;
import org.json.*;

final class Updater {
    private static final String REPO="DanBar1971/Moeda-Sabia";
    private static final String API="https://api.github.com/repos/"+REPO+"/releases/latest";
    private static final String PREFIX="https://github.com/"+REPO+"/releases/download/";
    private static final String APK="Moeda-Sabia.apk";
    private static final long LIMIT=100L*1024*1024;
    private static volatile boolean working=false;
    final MainActivity a;
    Updater(MainActivity a){this.a=a;}
    private File target(){File dir=new File(a.getCacheDir(),"updates");dir.mkdirs();return new File(dir,APK);}
    private void ui(Runnable r){a.runOnUiThread(()->{if(!a.isFinishing()&&!a.isDestroyed())r.run();});}
    private static HttpsURLConnection connect(String address)throws IOException {
        HttpsURLConnection c=(HttpsURLConnection)new URL(address).openConnection();c.setConnectTimeout(15000);c.setReadTimeout(30000);c.setRequestProperty("User-Agent","Moeda-Sabia-Android");c.setRequestProperty("Accept","application/vnd.github+json");return c;
    }
    private static byte[] read(String address,int limit)throws IOException {HttpsURLConnection c=connect(address);try{int code=c.getResponseCode();if(code==404)throw new FileNotFoundException();if(code!=200)throw new IOException("HTTP "+code);try(InputStream in=c.getInputStream();ByteArrayOutputStream out=new ByteArrayOutputStream()){byte[] b=new byte[8192];int n;while((n=in.read(b))!=-1){if(out.size()+n>limit)throw new IOException("Resposta demasiado grande");out.write(b,0,n);}return out.toByteArray();}}finally{c.disconnect();}}
    private static int[] version(String s){if(!s.matches("v?[0-9]{1,6}\\.[0-9]{1,6}\\.[0-9]{1,6}"))throw new IllegalArgumentException("Versão não reconhecida");String[] parts=s.replaceFirst("^v","").split("\\.");return new int[]{Integer.parseInt(parts[0]),Integer.parseInt(parts[1]),Integer.parseInt(parts[2])};}
    private static int compare(String one,String two){int[] x=version(one),y=version(two);for(int i=0;i<3;i++){int c=Integer.compare(x[i],y[i]);if(c!=0)return c;}return 0;}
    void check(){if(working){a.toast("Já está a verificar ou descarregar.");return;}working=true;a.toast("A verificar atualizações no GitHub…");new Thread(()->{try{JSONObject release=new JSONObject(new String(read(API,1024*1024),java.nio.charset.StandardCharsets.UTF_8));String tag=release.getString("tag_name");if(compare(tag,BuildConfig.VERSION_NAME)<=0){ui(()->a.toast("Já tem a versão mais recente."));return;}
        JSONArray assets=release.getJSONArray("assets");String url=null,hash=null;for(int i=0;i<assets.length();i++){JSONObject asset=assets.getJSONObject(i);if(APK.equals(asset.getString("name"))){url=asset.getString("browser_download_url");hash=asset.optString("digest","");}}
        if(url==null||!url.equals(PREFIX+tag+"/"+APK)||hash==null||!hash.matches("sha256:[a-fA-F0-9]{64}"))throw new IOException("Versão sem APK ou hash SHA-256 válido.");final String download=url,expected=hash.substring(7);
        ui(()->new AlertDialog.Builder(a).setTitle("Nova versão disponível: "+tag).setMessage("A atualização mantém as moedas e as fotografias. O Android pedirá confirmação antes de instalar.").setPositiveButton("Atualizar",(d,w)->download(download,expected)).setNegativeButton("Mais tarde",null).show());
        }catch(FileNotFoundException e){ui(()->a.toast("Ainda não há uma versão pública disponível no GitHub."));}catch(Exception e){ui(()->a.toast("Não foi possível verificar: "+e.getMessage()));}finally{working=false;}}).start();}
    private void download(String address,String expected){if(working)return;working=true;a.toast("A descarregar atualização…");new Thread(()->{File dst=target(),tmp=new File(dst.getParentFile(),"update.part");dst.delete();tmp.delete();HttpsURLConnection c=null;try{c=connect(address);c.setRequestProperty("Accept","application/octet-stream");int code=c.getResponseCode();if(code!=200)throw new IOException("HTTP "+code);MessageDigest digest=MessageDigest.getInstance("SHA-256");long total=0;try(InputStream in=c.getInputStream();FileOutputStream out=new FileOutputStream(tmp)){byte[] b=new byte[32768];int n;while((n=in.read(b))!=-1){total+=n;if(total>LIMIT)throw new IOException("APK demasiado grande");digest.update(b,0,n);out.write(b,0,n);}}
        StringBuilder actual=new StringBuilder();for(byte b:digest.digest())actual.append(String.format(java.util.Locale.ROOT,"%02x",b&255));if(!actual.toString().equalsIgnoreCase(expected))throw new IOException("Hash incorreto");if(!tmp.renameTo(dst))throw new IOException("Não foi possível guardar o APK");verify(dst);ui(this::installPending);
        }catch(Exception e){tmp.delete();dst.delete();ui(()->a.toast("Atualização recusada: "+e.getMessage()));}finally{if(c!=null)c.disconnect();working=false;}}).start();}
    private void verify(File apk)throws Exception{PackageManager pm=a.getPackageManager();PackageInfo installed=pm.getPackageInfo(a.getPackageName(),PackageManager.GET_SIGNING_CERTIFICATES);PackageInfo candidate=pm.getPackageArchiveInfo(apk.getAbsolutePath(),PackageManager.GET_SIGNING_CERTIFICATES);if(candidate==null||!a.getPackageName().equals(candidate.packageName)||candidate.getLongVersionCode()<=installed.getLongVersionCode())throw new IOException("Pacote ou versão incompatível");if(candidate.signingInfo==null||installed.signingInfo==null||!Arrays.equals(candidate.signingInfo.getApkContentsSigners(),installed.signingInfo.getApkContentsSigners()))throw new IOException("Assinatura diferente da aplicação instalada");}
    void installPending(){File apk=target();try{verify(apk);if(!a.getPackageManager().canRequestPackageInstalls()){new AlertDialog.Builder(a).setTitle("Permitir atualização").setMessage("Nas definições do Android, permita instalar aplicações desta origem (Moeda Sábia). Depois volte à aplicação.").setPositiveButton("Abrir definições",(d,w)->{try{a.startActivityForResult(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,Uri.parse("package:"+a.getPackageName())),202);}catch(Exception e){a.toast("Abra as definições de instalação do Android.");}}).setNegativeButton("Cancelar",null).show();return;}Intent i=new Intent(Intent.ACTION_VIEW);i.setDataAndType(a.uri(apk),"application/vnd.android.package-archive");i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);a.startActivity(i);}catch(Exception e){a.toast("Não foi possível instalar: "+e.getMessage());}}
}
