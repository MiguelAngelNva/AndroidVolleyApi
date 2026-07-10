package co.edu.ue.consumoapi;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private ListView listView;
    private RequestQueue queue;
    private ArrayList<String> listaTodos;
    private static String URL_API = "https://jsonplaceholder.typicode.com/todos";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        listView = findViewById(R.id.lvTodos); //conectamos el listView con la vista
        queue = Volley.newRequestQueue(this); //inicializa volley
        listaTodos = new ArrayList<>();

        consumoApi();
    }

    private void consumoApi(){
        //Creamos la petición tipo GET, se crea el ARRAYrequest ya que la respuesta es un array
        //si solo devolviera un objeto, se usaría JsonObjectRequest
        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, URL_API, null, new Response.Listener<JSONArray>(){
            @Override
            //espera un json array
            public void onResponse(JSONArray response){
                listaTodos.clear();
                try {
                    //recorre el json array
                    for (int i = 0; i < response.length(); i++){
                        JSONObject item = response.getJSONObject(i);
                        //extrae los datos del array
                        int id = item.getInt("id");
                        String title = item.getString("title");
                        boolean completed = item.getBoolean("completed");
                        //construye el texto a mostrar con los datos recolectados del array
                        String texto = "ID: " + id + "\nTitulo: " + title + "\nCompletado: " + completed;
                        //se guarda en la lista
                        listaTodos.add(texto);

                    }

                    //mostramos los datos en el listView
                    //el arrayAdapter se encarga de tomar la lista de datos, convertirlo en views y mostrarlas en el listView
                    ArrayAdapter<String> adapter = new ArrayAdapter<>(MainActivity.this, android.R.layout.simple_list_item_1, listaTodos);
                    //hace que el listView empiece a mostrar los datos
                    listView.setAdapter(adapter);
                } catch (JSONException e){
                    Toast.makeText(MainActivity.this, "Error JSON: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                }
                //ArrayList -> datos, ArrayAdapter -> Los prepara, setAdapter -> los conecta, listView -> los muestra.
            }
        }, new Response.ErrorListener(){
            @Override
            public void onErrorResponse(VolleyError error){
                Toast.makeText(MainActivity.this, "Error en la solicitud: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
        //queue es la cola de peticiones , espera solicitudes que seran enviadas a internet
        queue.add(request);
        //mete la peticion en cola -> volley la procesa -> la envia al servidor -> espera respuesta -> llama al onresponse o onErrorResponse
    }
}