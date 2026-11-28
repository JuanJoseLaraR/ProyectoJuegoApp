package com.actividad.proyectojuego;

// Muestra la portada y el botón para entrar al juego.
import android.os.Bundle;
import android.content.Intent;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public final class PortadaActivity extends AppCompatActivity {
    // Prepara la pantalla o los recursos al abrirse.
    @Override public void onCreate(Bundle b){super.onCreate(b);
        PantallaPortada pantalla=new PantallaPortada(this,false);
        Button entrar=new Button(this);entrar.setText("ENTRAR AL LABORATORIO");pantalla.pie.addView(entrar);
        entrar.setOnClickListener(v->{entrar.setEnabled(false);AudioJuego.efecto("seleccion");startActivity(new Intent(this,InicioActivity.class));finish();});
    }
}
