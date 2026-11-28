package com.angelo.streetchamadas;

import android.app.Activity;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends Activity {

    private SQLiteDatabase banco;

    // Blocos de tela
    private LinearLayout telaMenu, telaTurmas, telaAlunos, telaChamada;

    // Componentes da tela de Turmas
    private EditText editTurma;
    private ArrayList<String> turmasLista;
    private ArrayAdapter<String> adapterTurmas;

    // Componentes da tela de Alunos
    private EditText editAluno;
    private Spinner spinnerTurmas;
    private ArrayList<String> turmasNomes;
    private ArrayList<Integer> turmasIds;
    private ArrayList<String> alunosLista;
    private ArrayAdapter<String> adapterAlunos;

    // Componentes da tela de Chamada
    private Spinner spinnerTurmasChamada;
    private ListView listaChamada;
    private ArrayList<Integer> chamadaAlunosIds;
    private ArrayList<String> chamadaAlunosNomes;
    private ArrayList<Boolean> chamadaAlunosPresentes;
    private ArrayAdapter<String> adapterChamada;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        inicializarBanco();
        inicializarComponentes();
        configurarBotoes();
    }

    // ================= INICIALIZAÇÃO =================
    private void inicializarBanco() {
        banco = openOrCreateDatabase("escola_completa.db", MODE_PRIVATE, null);
        banco.execSQL("CREATE TABLE IF NOT EXISTS turmas (id INTEGER PRIMARY KEY AUTOINCREMENT, nome TEXT NOT NULL)");
        banco.execSQL("CREATE TABLE IF NOT EXISTS alunos (id INTEGER PRIMARY KEY AUTOINCREMENT, nome TEXT NOT NULL, turma_id INTEGER)");
        banco.execSQL("CREATE TABLE IF NOT EXISTS presencas (id INTEGER PRIMARY KEY AUTOINCREMENT, aluno_id INTEGER, data TEXT, presente INTEGER)");
    }

    private void inicializarComponentes() {
        telaMenu = findViewById(R.id.telaMenu);
        telaTurmas = findViewById(R.id.telaTurmas);
        telaAlunos = findViewById(R.id.telaAlunos);
        telaChamada = findViewById(R.id.telaChamada);

        // TURMAS
        editTurma = findViewById(R.id.editTurma);
        ListView listaTurmas = findViewById(R.id.listaTurmas);
        turmasLista = new ArrayList<>();
        adapterTurmas = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, turmasLista);
        listaTurmas.setAdapter(adapterTurmas);

        // ALUNOS
        editAluno = findViewById(R.id.editAluno);
        spinnerTurmas = findViewById(R.id.spinnerTurmas);
        ListView listaAlunos = findViewById(R.id.listaAlunos);
        turmasNomes = new ArrayList<>();
        turmasIds = new ArrayList<>();
        alunosLista = new ArrayList<>();
        adapterAlunos = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, alunosLista);
        listaAlunos.setAdapter(adapterAlunos);

        // CHAMADA
        spinnerTurmasChamada = findViewById(R.id.spinnerTurmasChamada);
        listaChamada = findViewById(R.id.listaChamada);
        chamadaAlunosIds = new ArrayList<>();
        chamadaAlunosNomes = new ArrayList<>();
        chamadaAlunosPresentes = new ArrayList<>();
    }

    // ================= NAVEGAÇÃO =================
    private void trocarTela(View telaParaMostrar) {
        telaMenu.setVisibility(View.GONE);
        telaTurmas.setVisibility(View.GONE);
        telaAlunos.setVisibility(View.GONE);
        telaChamada.setVisibility(View.GONE);

        telaParaMostrar.setVisibility(View.VISIBLE);
    }

    @Override
    public void onBackPressed() {
        if (telaMenu.getVisibility() == View.VISIBLE) {
            super.onBackPressed(); // Fecha o app se estiver no menu
        } else {
            trocarTela(telaMenu); // Volta pro menu se estiver em outra tela
        }
    }

    private void configurarBotoes() {
        // Navegação do Menu
        findViewById(R.id.btnAbrirTurmas).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                carregarTurmas();
                trocarTela(telaTurmas);
            }
        });

        findViewById(R.id.btnAbrirAlunos).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                atualizarSpinners();
                carregarAlunos();
                trocarTela(telaAlunos);
            }
        });

        findViewById(R.id.btnAbrirChamada).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                atualizarSpinners();
                trocarTela(telaChamada);
            }
        });

        // Botões de Voltar
        findViewById(R.id.btnVoltarTurmas).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) { trocarTela(telaMenu); }
        });
        
        findViewById(R.id.btnVoltarAlunos).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) { trocarTela(telaMenu); }
        });
        
        findViewById(R.id.btnVoltarChamada).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) { trocarTela(telaMenu); }
        });

        // Ações da Tela de Turmas
        findViewById(R.id.btnSalvarTurma).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) { salvarTurma(); }
        });

        // Ações da Tela de Alunos
        findViewById(R.id.btnSalvarAluno).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) { salvarAluno(); }
        });

        // Ações da Tela de Chamada
        findViewById(R.id.btnCarregarAlunos).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) { carregarChamada(); }
        });
        
        listaChamada.setOnItemClickListener(new android.widget.AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(android.widget.AdapterView<?> parent, View view, int position, long id) {
                chamadaAlunosPresentes.set(position, !chamadaAlunosPresentes.get(position));
                adapterChamada.notifyDataSetChanged();
                salvarPresenca(chamadaAlunosIds.get(position), chamadaAlunosPresentes.get(position));
            }
        });
    }

    // ================= LÓGICA DE TURMAS =================
    private void salvarTurma() {
        String nome = editTurma.getText().toString().trim();
        if (!nome.isEmpty()) {
            banco.execSQL("INSERT INTO turmas (nome) VALUES ('" + nome + "')");
            editTurma.setText("");
            carregarTurmas();
            Toast.makeText(this, "Turma salva!", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Digite o nome da turma", Toast.LENGTH_SHORT).show();
        }
    }

    private void carregarTurmas() {
        turmasLista.clear();
        Cursor cursor = banco.rawQuery("SELECT id, nome FROM turmas", null);
        if (cursor.moveToFirst()) {
            do {
                turmasLista.add(cursor.getInt(0) + " - " + cursor.getString(1));
            } while (cursor.moveToNext());
        }
        cursor.close();
        adapterTurmas.notifyDataSetChanged();
    }

    // ================= LÓGICA DE ALUNOS =================
    private void atualizarSpinners() {
        turmasNomes.clear();
        turmasIds.clear();
        Cursor cursor = banco.rawQuery("SELECT id, nome FROM turmas", null);
        if (cursor.moveToFirst()) {
            do {
                turmasIds.add(cursor.getInt(0));
                turmasNomes.add(cursor.getString(1));
            } while (cursor.moveToNext());
        }
        cursor.close();

        ArrayAdapter<String> adapter1 = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, turmasNomes);
        adapter1.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerTurmas.setAdapter(adapter1);

        ArrayAdapter<String> adapter2 = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, turmasNomes);
        adapter2.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerTurmasChamada.setAdapter(adapter2);
    }

    private void salvarAluno() {
        String nome = editAluno.getText().toString().trim();
        int posicao = spinnerTurmas.getSelectedItemPosition();

        if (!nome.isEmpty() && posicao >= 0) {
            int turmaId = turmasIds.get(posicao);
            banco.execSQL("INSERT INTO alunos (nome, turma_id) VALUES ('" + nome + "', " + turmaId + ")");
            editAluno.setText("");
            carregarAlunos();
            Toast.makeText(this, "Aluno salvo!", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Preencha o nome e escolha uma turma.", Toast.LENGTH_SHORT).show();
        }
    }

    private void carregarAlunos() {
        alunosLista.clear();
        Cursor cursor = banco.rawQuery("SELECT a.nome, t.nome FROM alunos a JOIN turmas t ON a.turma_id = t.id", null);
        if (cursor.moveToFirst()) {
            do {
                alunosLista.add(cursor.getString(0) + " (" + cursor.getString(1) + ")");
            } while (cursor.moveToNext());
        }
        cursor.close();
        adapterAlunos.notifyDataSetChanged();
    }

    // ================= LÓGICA DE CHAMADA =================
    private void carregarChamada() {
        int posicao = spinnerTurmasChamada.getSelectedItemPosition();
        if (posicao < 0) {
            Toast.makeText(this, "Cadastre uma turma primeiro.", Toast.LENGTH_SHORT).show();
            return;
        }

        int turmaId = turmasIds.get(posicao);
        chamadaAlunosIds.clear();
        chamadaAlunosNomes.clear();
        chamadaAlunosPresentes.clear();

        Cursor cursor = banco.rawQuery("SELECT id, nome FROM alunos WHERE turma_id = " + turmaId + " ORDER BY nome", null);
        if (cursor.moveToFirst()) {
            do {
                chamadaAlunosIds.add(cursor.getInt(0));
                chamadaAlunosNomes.add(cursor.getString(1));
                chamadaAlunosPresentes.add(true); // Começa Presente
            } while (cursor.moveToNext());
        }
        cursor.close();

        adapterChamada = new ArrayAdapter<String>(this, android.R.layout.simple_list_item_1, chamadaAlunosNomes) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                TextView text = (TextView) super.getView(position, convertView, parent);
                if (chamadaAlunosPresentes.get(position)) {
                    text.setTextColor(Color.parseColor("#00FF00")); 
                    text.setText(chamadaAlunosNomes.get(position) + " - Presente");
                } else {
                    text.setTextColor(Color.parseColor("#FF0000")); 
                    text.setText(chamadaAlunosNomes.get(position) + " - Ausente");
                }
                return text;
            }
        };
        listaChamada.setAdapter(adapterChamada);
    }

    private void salvarPresenca(int alunoId, boolean presente) {
        String dataHoje = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());
        int valorPresenca = presente ? 1 : 0;

        Cursor cursor = banco.rawQuery("SELECT id FROM presencas WHERE aluno_id = " + alunoId + " AND data = '" + dataHoje + "'", null);
        if (cursor.moveToFirst()) {
            int idPresenca = cursor.getInt(0);
            banco.execSQL("UPDATE presencas SET presente = " + valorPresenca + " WHERE id = " + idPresenca);
        } else {
            banco.execSQL("INSERT INTO presencas (aluno_id, data, presente) VALUES (" + alunoId + ", '" + dataHoje + "', " + valorPresenca + ")");
        }
        cursor.close();
    }
}
