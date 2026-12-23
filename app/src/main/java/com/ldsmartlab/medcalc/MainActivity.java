package com.ldsmartlab.medcalc;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {

    private EditText etEdad;
    private Spinner spinnerSexo;
    private EditText etPeso;
    private EditText etTalla;
    private EditText etCreatinina;
    private Button btnCalcular;
    private Button btnLimpiar;
    private TextView tvResultados;

    private String sexoSeleccionado = "Hombre";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etEdad = findViewById(R.id.et_edad);
        spinnerSexo = findViewById(R.id.spinner_sexo);
        etPeso = findViewById(R.id.et_peso);
        etTalla = findViewById(R.id.et_talla);
        etCreatinina = findViewById(R.id.et_creatinina);
        btnCalcular = findViewById(R.id.btn_calcular);
        btnLimpiar = findViewById(R.id.btn_limpiar);
        tvResultados = findViewById(R.id.tv_resultados);

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this,
                R.array.sexo_array,
                android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerSexo.setAdapter(adapter);

        spinnerSexo.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                sexoSeleccionado = parent.getItemAtPosition(position).toString();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        btnCalcular.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calcular();
            }
        });

        btnLimpiar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                limpiar();
            }
        });
    }

    private void calcular() {
        String edadStr = etEdad.getText().toString().trim();
        String pesoStr = etPeso.getText().toString().trim();
        String tallaStr = etTalla.getText().toString().trim();
        String creatininaStr = etCreatinina.getText().toString().trim();

        if (edadStr.isEmpty()) {
            Toast.makeText(this, "La edad es obligatoria", Toast.LENGTH_SHORT).show();
            return;
        }

        int edad;
        try {
            edad = Integer.parseInt(edadStr);
            if (edad <= 0 || edad > 120) {
                Toast.makeText(this, "Edad no válida", Toast.LENGTH_SHORT).show();
                return;
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Edad no válida", Toast.LENGTH_SHORT).show();
            return;
        }

        if (pesoStr.isEmpty() || tallaStr.isEmpty()) {
            Toast.makeText(this, "El peso y la talla son obligatorios", Toast.LENGTH_SHORT).show();
            return;
        }

        double peso;
        double tallaCm;
        try {
            peso = Double.parseDouble(pesoStr);
            tallaCm = Double.parseDouble(tallaStr);
            if (peso <= 0 || tallaCm <= 0) {
                Toast.makeText(this, "Peso y talla deben ser mayores a cero", Toast.LENGTH_SHORT).show();
                return;
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Peso o talla no válidos", Toast.LENGTH_SHORT).show();
            return;
        }

        double tallaM = tallaCm / 100.0;
        double imc = peso / (tallaM * tallaM);
        String clasificacionImc;
        if (imc < 18.5) {
            clasificacionImc = "Bajo peso";
        } else if (imc <= 24.9) {
            clasificacionImc = "Normal";
        } else if (imc <= 29.9) {
            clasificacionImc = "Sobrepeso";
        } else {
            clasificacionImc = "Obesidad";
        }

        double scMosteller = Math.sqrt((tallaCm * peso) / 3600.0);

        double pesoIdeal;
        double tallaPulgadas = tallaCm / 2.54;
        if (sexoSeleccionado.equals("Hombre")) {
            pesoIdeal = 50.0 + 2.3 * (tallaPulgadas - 60.0);
        } else {
            pesoIdeal = 45.5 + 2.3 * (tallaPulgadas - 60.0);
        }

        int fcMax = 220 - edad;

        StringBuilder resultado = new StringBuilder();
        resultado.append("RESULTADOS\n\n");
        resultado.append(String.format("1. IMC: %.2f kg/m² (%s)\n", imc, clasificacionImc));
        resultado.append(String.format("2. Superficie Corporal (Mosteller): %.2f m²\n", scMosteller));
        resultado.append(String.format("3. Peso Ideal (Devine): %.2f kg\n", pesoIdeal));
        resultado.append(String.format("4. Frecuencia Cardíaca Máxima: %d lpm\n", fcMax));

        if (!creatininaStr.isEmpty()) {
            double creatinina;
            try {
                creatinina = Double.parseDouble(creatininaStr);
                if (creatinina <= 0) {
                    Toast.makeText(this, "La creatinina debe ser mayor a cero", Toast.LENGTH_SHORT).show();
                    return;
                }
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Creatinina no válida", Toast.LENGTH_SHORT).show();
                return;
            }

            double aclaramiento = ((140.0 - edad) * peso) / (72.0 * creatinina);
            if (sexoSeleccionado.equals("Mujer")) {
                aclaramiento = aclaramiento * 0.85;
            }

            String interpretacion;
            if (aclaramiento >= 90.0) {
                interpretacion = "Normal (>=90 mL/min)";
            } else if (aclaramiento >= 60.0) {
                interpretacion = "Leve (60-89 mL/min)";
            } else if (aclaramiento >= 30.0) {
                interpretacion = "Moderado (30-59 mL/min)";
            } else if (aclaramiento >= 15.0) {
                interpretacion = "Severo (15-29 mL/min)";
            } else {
                interpretacion = "Fallo renal (<15 mL/min)";
            }

            resultado.append(String.format("5. Aclaramiento Creatinina (Cockcroft-Gault): %.2f mL/min\n", aclaramiento));
            resultado.append("   Interpretación: ").append(interpretacion).append("\n");
        } else {
            resultado.append("5. Aclaramiento Creatinina: no calculado (sin dato de creatinina)\n");
        }

        tvResultados.setText(resultado.toString());
    }

    private void limpiar() {
        etEdad.setText("");
        spinnerSexo.setSelection(0);
        etPeso.setText("");
        etTalla.setText("");
        etCreatinina.setText("");
        tvResultados.setText("");
        sexoSeleccionado = "Hombre";
    }
}
