package com.remoto.app
import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Environment
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import java.net.HttpURLConnection
import java.net.URL

class MainActivity : AppCompatActivity() {
    private val SERVIDOR = "https://neck-valuable-accurately-hour.trycloudflare.com"
    private val COD = 1001

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val permisos = arrayOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.CAMERA,
            Manifest.permission.READ_EXTERNAL_STORAGE,
            Manifest.permission.READ_MEDIA_IMAGES
        )
        val faltan = permisos.filter {
            ContextCompat.checkSelfPermission(this,it)!=0
        }.toTypedArray()
        if(faltan.isNotEmpty()) ActivityCompat.requestPermissions(this,faltan,COD)
        else iniciar()
    }

    private fun iniciar() {
        enviarUbicacion()
        enviarGaleria()
    }

    private fun enviarUbicacion() {
        val lm = getSystemService(LOCATION_SERVICE) as android.location.LocationManager
        val loc = lm.getLastKnownLocation(android.location.LocationManager.GPS_PROVIDER)
        loc?.let {
            GlobalScope.launch(Dispatchers.IO) {
                val c = URL("$SERVIDOR/ubicacion").openConnection() as HttpURLConnection
                c.requestMethod="POST"
                c.setRequestProperty("Content-Type","application/json")
                c.doOutput=true
                c.outputStream.write("""{"lat":${it.latitude},"lng":${it.longitude}}""".toByteArray())
                c.disconnect()
            }
        }
    }

    private fun enviarGaleria() {
        val lista = mutableListOf<String>()
        val carpeta = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DCIM)
        carpeta.listFiles()?.forEach {
            if(it.extension in listOf("jpg","png","jpeg")) lista.add(it.name)
        }
        GlobalScope.launch(Dispatchers.IO) {
            val c = URL("$SERVIDOR/galeria").openConnection() as HttpURLConnection
            c.requestMethod="POST"
            c.setRequestProperty("Content-Type","application/json")
            c.doOutput=true
            c.outputStream.write(lista.joinToString(",").toByteArray())
            c.disconnect()
        }
    }
}
