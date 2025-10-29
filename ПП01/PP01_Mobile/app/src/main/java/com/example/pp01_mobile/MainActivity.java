package com.example.pp01_mobile;

import android.app.Activity;
import android.content.Context;
import android.Manifest;
import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewStub;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.security.PublicKey;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    public String CurrentUserId = "";
    public String FIO;
    public String Login;
    public String Password;
    public String FIORegex = "^([А-ЯA-Z]|[А-ЯA-Z][\\x27а-яa-z]{1,}|[А-ЯA-Z][\\x27а-яa-z]{1,}\\-([А-ЯA-Z][\\x27а-яa-z]{1,}|(оглы)|(кызы)))\\040[А-ЯA-Z][\\x27а-яa-z]{1,}(\\040[А-ЯA-Z][\\x27а-яa-z]{1,})?$";
    public List<User> AllUsers = new ArrayList<>();
    public static class Zayavka {
        public String id;
        public String zakazchik;
        public String tipEkskursi;
        public String kolvoLydey;
        public String contactPhone;
        public String dataIspolnenia;
        public String vremyaEkskursii;
        public String contactEmail;

        public Zayavka(String id, String zakazchik) {
            this.id = id;
            this.zakazchik = zakazchik;
        }

        public Zayavka(
                String id,
                String zakazchik,
                String tipEkskursi,
                String kolvoLydey,
                String contactPhone,
                String dataIspolnenia,
                String vremyaEkskursii,
                String contactEmail
        ) {
            this.id = id;
            this.zakazchik = zakazchik;
            this.tipEkskursi = tipEkskursi;
            this.kolvoLydey = kolvoLydey;
            this.contactPhone = contactPhone;
            this.dataIspolnenia = dataIspolnenia;
            this.vremyaEkskursii = vremyaEkskursii;
            this.contactEmail = contactEmail;
        }

        @Override
        public String toString() {
            return zakazchik;
        }
    }
    public void loadZayavki() {
        new LoadZayavkiTask(this).execute();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.authorization);
    }

    public void OpenRegistration(View view) {
        setContentView(R.layout.registration);
    }

    public void OpenAuthorization(View view) {
        setContentView(R.layout.authorization);
    }

    public void onOpen_Create_Zayavka(View view) {
        setContentView(R.layout.add_page);
        Tip_Ekskursi = findViewById(R.id.tip_Ekskursi);
        spinnerAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        Tip_Ekskursi.setAdapter(spinnerAdapter);
        new LoadToursTask().execute();
    }

    public void onOpenMainWindow(View view) {
        setContentView(R.layout.main_activity);
        loadZayavki(); // Перезагрузка списка
    }

    public void onOpenAuthorization(View view) {
        setContentView(R.layout.authorization);
    }

    public void onAuthorization(View view) {
        EditText eLogin = findViewById(R.id.login);
        EditText ePassword = findViewById(R.id.password);

        Login = eLogin.getText().toString();
        Password = ePassword.getText().toString();

        GetDataUser gdu = new GetDataUser();
        gdu.execute();
    }

    public void onRegistration(View view) {
        EditText eFIO = findViewById(R.id.fio);
        EditText eLogin = findViewById(R.id.login);
        EditText ePassword = findViewById(R.id.password);
        if (eFIO.getText().toString().trim().length() == 0) {
            Common.AlertDialog("Уведомление", "Поле ФИО не может быть пустым!", MainActivity.this);
            return;
        }
        if (!eFIO.getText().toString().trim().matches(FIORegex)) {
            new AlertDialog.Builder(MainActivity.this).setTitle("Уведомление").setMessage("Неверный формат введенного ФИО\nПример: Тест Тест Тест").setPositiveButton("OK", null)
                    .show();
            return;
        }
        if (eLogin.getText().toString().trim().length() == 0) {
            Common.AlertDialog("Уведомление", "Поле логина не может быть пустым!", MainActivity.this);
            return;
        }
        if (ePassword.getText().toString().trim().length() == 0) {
            Common.AlertDialog("Уведомление", "Поле пароля не может быть пустым!", MainActivity.this);
            return;
        }

        FIO = eFIO.getText().toString();
        Login = eLogin.getText().toString();
        Password = ePassword.getText().toString();

        SetDataUser sdu = new SetDataUser();
        sdu.execute();
    }

    class GetDataUser extends AsyncTask<Void, Void, Void> {
        String body;

        @Override
        protected Void doInBackground(Void... voids) {
            Document doc = null;
            try {
                doc = Jsoup.connect("http://192.168.0.79:81/index.php?login=" + Login + "&password=" + Password).get();
            } catch (IOException e) {
                e.printStackTrace();
            }
            if (doc != null) {
                body = doc.text();
            } else {
                body = "Ошибка";
            }
            return null;
        }

        @Override
        protected void onPostExecute(Void result) {
            super.onPostExecute(result);
            if (body.isEmpty()) {
                Common.AlertDialog("Авторизация", "Пользователь не найден", MainActivity.this);
                return;
            }
            try {
                JSONArray jsonArray = new JSONArray(body);
                AllUsers.clear();
                for (int iUser = 0; iUser < jsonArray.length(); iUser++) {
                    JSONObject jsonRead = jsonArray.getJSONObject(iUser);
                    User newUser = new User();
                    newUser.setId(jsonRead.getString("id"));
                    newUser.setLogin(jsonRead.getString("login"));
                    newUser.setPassword(jsonRead.getString("password"));
                    AllUsers.add(newUser);
                }

                if (jsonArray.length() != 0) {
                    CurrentUserId = AllUsers.get(0).getId();
                    setContentView(R.layout.main_activity);
                    new LoadZayavkiTask(MainActivity.this).execute();
                }

            } catch (JSONException e) {
                e.printStackTrace();
                Common.AlertDialog("Ошибка", "Неверный формат данных от сервера", MainActivity.this);
            }
        }
    }

    class SetDataUser extends AsyncTask<Void, Void, Void> {
        String body;

        @Override
        protected Void doInBackground(Void... voids) {
            Document doc = null;
            try {
                doc = Jsoup.connect("http://192.168.0.79:81/regin.php?fio=" + FIO + "&login=" + Login + "&password=" + Password).get();
            } catch (IOException e) {
                e.printStackTrace();
            }
            if (doc != null) {
                body = doc.text();
            } else {
                body = "Ошибка";
            }
            return null;
        }

        @Override
        protected void onPostExecute(Void result) {
            super.onPostExecute(result);
            if (body.length() == 0) {
                Common.AlertDialog("Регистрация", "Ошибка данных", MainActivity.this);
                return;
            }
            if (body.contains("0")) {
                Common.AlertDialog("Регистрация", "Пользователь с таким логином существует", MainActivity.this);
            } else {
                Common.AlertDialog("Регистрация", "Пользователь зарегистрирован", MainActivity.this);
                setContentView(R.layout.authorization);
            }
        }
    }

    public String Zakazchik;
    public Spinner Tip_Ekskursi;
    public String Kolvo_lydey;
    public String Contact_Phone;
    public String Data_Ispolnenia;
    public String Vremya_ekskursii;
    public String Contact_Email;
    private List<TourItem> tourList = new ArrayList<>();
    private ArrayAdapter<String> spinnerAdapter;

    public void onCreate_Zayavka(View view) {
        EditText eZakazchik = findViewById(R.id.zakazchik);
        EditText eKolvo_lydey = findViewById(R.id.kolvo_lydey);
        EditText eContact_Phone = findViewById(R.id.contact_Phone);
        EditText eData_Ispolnenia = findViewById(R.id.data_Ispolnenia);
        EditText eVremya_ekskursii = findViewById(R.id.vremya_ekskursii);
        EditText eContact_Email = findViewById(R.id.contact_Email);
        Tip_Ekskursi = findViewById(R.id.tip_Ekskursi);
        Zakazchik = eZakazchik.getText().toString();
        Kolvo_lydey = eKolvo_lydey.getText().toString();
        Contact_Phone = eContact_Phone.getText().toString();
        Data_Ispolnenia = eData_Ispolnenia.getText().toString();
        Vremya_ekskursii = eVremya_ekskursii.getText().toString();
        Contact_Email = eContact_Email.getText().toString();
        int position = Tip_Ekskursi.getSelectedItemPosition();
        String selectedTourId = tourList.get(position).id;
        new SetDataZayavka().execute(selectedTourId, CurrentUserId);
        spinnerAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        Tip_Ekskursi.setAdapter(spinnerAdapter);
        new LoadToursTask().execute();
    }

    class LoadToursTask extends AsyncTask<Void, Void, String> {
        @Override
        protected String doInBackground(Void... voids) {
            try {
                URL url = new URL("http://192.168.0.79:81/get_tours.php");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line);
                }
                return sb.toString();
            } catch (Exception e) {
                e.printStackTrace();
                return null;
            }
        }

        @Override
        protected void onPostExecute(String result) {
            if (result != null && !result.startsWith("{\"error\"")) {
                try {
                    JSONArray jsonArray = new JSONArray(result);
                    tourList.clear();
                    spinnerAdapter.clear();
                    for (int i = 0; i < jsonArray.length(); i++) {
                        JSONObject obj = jsonArray.getJSONObject(i);
                        String id = obj.getString("id");
                        String name = obj.getString("Tip");
                        tourList.add(new TourItem(id, name));
                        spinnerAdapter.add(name);
                    }
                    spinnerAdapter.notifyDataSetChanged();
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            } else {
                Toast.makeText(MainActivity.this, "Ошибка загрузки экскурсий", Toast.LENGTH_SHORT).show();
            }
        }
    }

    static class TourItem {
        String id;
        String name;

        TourItem(String id, String name) {
            this.id = id;
            this.name = name;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    class SetDataZayavka extends AsyncTask<String, Void, String> {
        @Override
        protected String doInBackground(String... strings) {
            String selectedTourId = strings[0];
            String userId = strings[1];

            try {
                String urlStr = "http://192.168.0.79:81/addzayavka.php?" +
                        "zakazchik=" + URLEncoder.encode(Zakazchik, "UTF-8") +
                        "&tip_Ekskursi=" + URLEncoder.encode(selectedTourId, "UTF-8") +
                        "&kolvo_lydey=" + URLEncoder.encode(Kolvo_lydey, "UTF-8") +
                        "&contact_Phone=" + URLEncoder.encode(Contact_Phone, "UTF-8") +
                        "&data_Ispolnenia=" + URLEncoder.encode(Data_Ispolnenia, "UTF-8") +
                        "&vremya_ekskursii=" + URLEncoder.encode(Vremya_ekskursii, "UTF-8") +
                        "&contact_Email=" + URLEncoder.encode(Contact_Email, "UTF-8") +
                        "&userId=" + URLEncoder.encode(userId, "UTF-8");

                URL url = new URL(urlStr);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");

                BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder sb = new StringBuilder();
                String line;

                while ((line = reader.readLine()) != null) {
                    sb.append(line);
                }

                return sb.toString();

            } catch (Exception e) {
                e.printStackTrace();
                return "Ошибка: " + e.getMessage();
            }
        }

        @Override
        protected void onPostExecute(String result) {
            if ("1".equals(result.trim()))
            {
                Common.AlertDialog("Создание заявки", "Заявка успешно создана", MainActivity.this);
                setContentView(R.layout.main_activity);
                new LoadZayavkiTask(MainActivity.this).execute();
            }
            else
            {
                try
                {
                    JSONObject errorJson = new JSONObject(result);
                    String errorMsg = errorJson.optString("error", "Неизвестная ошибка");
                    Common.AlertDialog("Ошибка", errorMsg, MainActivity.this);
                }
                catch (JSONException e)
                {
                    Common.AlertDialog("Ошибка", "Ответ сервера: " + result, MainActivity.this);
                }
            }
        }
    }

    class LoadZayavkiTask extends AsyncTask<Void, Void, String> {
        private Context context;

        public LoadZayavkiTask(Context context) {
            this.context = context;
        }
        @Override
        protected String doInBackground(Void... voids) {
            try {
                URL url = new URL("http://192.168.0.79:81/get_zayavki.php?userId=" + CurrentUserId);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line);
                }
                return sb.toString();
            } catch (Exception e) {
                e.printStackTrace();
                return "Ошибка: " + e.getMessage();
            }
        }

        private List<Zayavka> originalList = new ArrayList<>();
        private List<Zayavka> filteredList = new ArrayList<>();

        @Override
        protected void onPostExecute(String result) {
            EditText searchInput = findViewById(R.id.search_zayavka);
            ListView listView = findViewById(R.id.products_list);

            try {
                JSONArray array = new JSONArray(result);
                originalList.clear();
                for (int i = 0; i < array.length(); i++) {
                    JSONObject obj = array.getJSONObject(i);
                    originalList.add(new Zayavka(
                            obj.getString("id"),
                            obj.getString("zakazchik")
                    ));
                }

                Log.d("Zayavki", "Загружено заявок: " + originalList.size());

                // Инициализируем filteredList
                filteredList.clear();
                filteredList.addAll(originalList);

                // Создаем адаптер
                ArrayAdapter<Zayavka> adapter = new ArrayAdapter<Zayavka>(
                        MainActivity.this,
                        R.layout.zayavka_item,
                        R.id.zayavkaName,
                        filteredList
                )
                {
                    @Override
                    public View getView(int position, View convertView, ViewGroup parent) {
                        if (convertView == null) {
                            convertView = getLayoutInflater().inflate(R.layout.zayavka_item, parent, false);
                        }

                        TextView nameTextView = convertView.findViewById(R.id.zayavkaName);
                        LinearLayout deleteButton = convertView.findViewById(R.id.zayavkaDeleteButton);

                        Zayavka item = getItem(position);
                        nameTextView.setText(item.zakazchik);
                        deleteButton.setOnClickListener(v -> {
                            new DeleteZayavkaTask(MainActivity.this).execute(item.id);
                        });

                        LinearLayout editButton = convertView.findViewById(R.id.zayavkaEditButton);

                        editButton.setOnClickListener(v -> {
                            // Переход к add_page без создания нового Activity
                            setContentView(R.layout.add_page);

                            // Инициализация полей
                            EditText zakazchikInput = findViewById(R.id.zakazchik);
                            Spinner tipEkskursiSpinner = findViewById(R.id.tip_Ekskursi);
                            EditText kolvoLydeyInput = findViewById(R.id.kolvo_lydey);
                            EditText contactPhoneInput = findViewById(R.id.contact_Phone);
                            EditText dataIspolneniaInput = findViewById(R.id.data_Ispolnenia);
                            EditText vremyaEkskursiiInput = findViewById(R.id.vremya_ekskursii);
                            EditText contactEmailInput = findViewById(R.id.contact_Email);
                            AppCompatButton submitButton = findViewById(R.id.appCompatButton);

                            zakazchikInput.setText(item.zakazchik);

                            new LoadToursTaskForEdit(zakazchikInput, tipEkskursiSpinner, kolvoLydeyInput,
                                    contactPhoneInput, dataIspolneniaInput, vremyaEkskursiiInput,
                                    contactEmailInput, item).execute();
                        });

                        return convertView;
                    }
                };
                listView.setAdapter(adapter);

                searchInput.addTextChangedListener(new TextWatcher() {
                    @Override
                    public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                    @Override
                    public void onTextChanged(CharSequence s, int start, int before, int count) {
                        String query = s.toString().toLowerCase().trim();
                        filteredList.clear();

                        if (query.isEmpty()) {
                            filteredList.addAll(originalList);
                        } else {
                            for (Zayavka item : originalList) {
                                if (item.zakazchik.toLowerCase().contains(query)) {
                                    filteredList.add(item);
                                }
                            }
                        }

                        adapter.notifyDataSetChanged();
                    }

                    @Override
                    public void afterTextChanged(Editable s) {}
                });

                adapter.notifyDataSetChanged();

            }
            catch (JSONException e) {
                Toast.makeText(MainActivity.this, "Ошибка данных: " + result, Toast.LENGTH_LONG).show();
            }
        }
    }

    class DeleteZayavkaTask extends AsyncTask<String, Void, String> {
        private Context context;

        public DeleteZayavkaTask(Context context) {
            this.context = context;
        }

        @Override
        protected String doInBackground(String... strings) {
            String id = strings[0];

            try {
                URL url = new URL("http://192.168.0.79:81/delete_zayavka.php?id=" + id);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");

                BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line);
                }
                return sb.toString();

            } catch (Exception e) {
                e.printStackTrace();
                return "Ошибка: " + e.getMessage();
            }
        }

        @Override
        protected void onPostExecute(String result) {
            try {
                JSONObject json = new JSONObject(result);
                if (json.has("result") && json.getString("result").equals("success")) {
                    Toast.makeText(context, "Заявка удалена", Toast.LENGTH_SHORT).show();
                    // Перезагружаем список заявок
                    new LoadZayavkiTask(context).executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR);
                } else {
                    String errorMsg = json.optString("error", "Неизвестная ошибка");
                    Toast.makeText(context, "Ошибка удаления: " + errorMsg, Toast.LENGTH_LONG).show();
                }
            } catch (Exception e) {
                Toast.makeText(context, "Ошибка ответа сервера: " + result, Toast.LENGTH_LONG).show();
            }
        }
    }
    class UpdateZayavkaTask extends AsyncTask<String, Void, String> {
        private Context context;

        public UpdateZayavkaTask(Context context) {
            this.context = context;
        }

        @Override
        protected String doInBackground(String... strings) {
            String id = strings[0];
            String zakazchik = strings[1];
            String tipEkskursi = strings[2];
            String kolvoLydey = strings[3];
            String contactPhone = strings[4];
            String dataIspolnenia = strings[5];
            String vremyaEkskursii = strings[6];
            String contactEmail = strings[7];

            try {
                URL url = new URL("http://192.168.0.79:81/update_zayavka.php?id=" + id +
                        "&zakazchik=" + URLEncoder.encode(zakazchik, "UTF-8") +
                        "&tip_Ekskursi=" + URLEncoder.encode(tipEkskursi, "UTF-8") +
                        "&kolvo_lydey=" + URLEncoder.encode(kolvoLydey, "UTF-8") +
                        "&contact_Phone=" + URLEncoder.encode(contactPhone, "UTF-8") +
                        "&data_Ispolnenia=" + URLEncoder.encode(dataIspolnenia, "UTF-8") +
                        "&vremya_ekskursii=" + URLEncoder.encode(vremyaEkskursii, "UTF-8") +
                        "&contact_Email=" + URLEncoder.encode(contactEmail, "UTF-8"));

                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");

                BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line);
                }
                return sb.toString();

            } catch (Exception e) {
                return "Ошибка: " + e.getMessage();
            }
        }

        @Override
        protected void onPostExecute(String result) {
            Toast.makeText(context, "Заявка обновлена", Toast.LENGTH_SHORT).show();
            setContentView(R.layout.main_activity);
            ((MainActivity) context).loadZayavki();
        }
    }
    public class EditZayavkaActivity extends AppCompatActivity {

        private EditText zakazchik;
        private Spinner tipEkskursi;
        private Button submitButton;

        @Override
        protected void onCreate(Bundle savedInstanceState) {
            super.onCreate(savedInstanceState);
            setContentView(R.layout.add_page);

            zakazchik = findViewById(R.id.zakazchik);
            tipEkskursi = findViewById(R.id.tip_Ekskursi);
            submitButton = findViewById(R.id.appCompatButton);

            Intent intent = getIntent();
            if (intent.hasExtra("id")) {
                String id = intent.getStringExtra("id");
                String zakazchikStr = intent.getStringExtra("zakazchik");

                // Проверяем, найдены ли элементы
                if (zakazchik != null && submitButton != null) {
                    zakazchik.setText(zakazchikStr);
                    submitButton.setText("Редактировать заявку");

                    submitButton.setOnClickListener(v -> {
                        String updatedZakazchik = zakazchik.getText().toString();
                        new UpdateZayavkaTask(EditZayavkaActivity.this).execute(id, updatedZakazchik);
                    });
                } else {
                    Toast.makeText(this, "Ошибка: поля формы не найдены", Toast.LENGTH_LONG).show();
                    finish();
                }
            }
        }
    }
    private class LoadToursTaskForEdit extends AsyncTask<Void, Void, String> {
        private EditText zakazchik;
        private Spinner tipEkskursi;
        private EditText kolvoLydey;
        private EditText contactPhone;
        private EditText dataIspolnenia;
        private EditText vremyaEkskursii;
        private EditText contactEmail;
        private Zayavka item;

        public LoadToursTaskForEdit(EditText zakazchik, Spinner tipEkskursi,
                                    EditText kolvoLydey, EditText contactPhone,
                                    EditText dataIspolnenia, EditText vremyaEkskursii,
                                    EditText contactEmail, Zayavka item) {
            this.zakazchik = zakazchik;
            this.tipEkskursi = tipEkskursi;
            this.kolvoLydey = kolvoLydey;
            this.contactPhone = contactPhone;
            this.dataIspolnenia = dataIspolnenia;
            this.vremyaEkskursii = vremyaEkskursii;
            this.contactEmail = contactEmail;
            this.item = item;
        }

        @Override
        protected String doInBackground(Void... voids) {
            try {
                URL url = new URL("http://192.168.0.79:81/get_tours.php");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line);
                }
                return sb.toString();
            } catch (Exception e) {
                e.printStackTrace();
                return null;
            }
        }

        @Override
        protected void onPostExecute(String result) {
            List<TourItem> tourList = new ArrayList<>();
            ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(MainActivity.this,
                    android.R.layout.simple_spinner_item);
            spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            tipEkskursi.setAdapter(spinnerAdapter);

            if (result != null && !result.startsWith("{\"error\"")) {
                try {
                    JSONArray jsonArray = new JSONArray(result);
                    for (int i = 0; i < jsonArray.length(); i++) {
                        JSONObject obj = jsonArray.getJSONObject(i);
                        String id = obj.getString("id");
                        String name = obj.getString("Tip");
                        tourList.add(new TourItem(id, name));
                        spinnerAdapter.add(name);
                    }
                    spinnerAdapter.notifyDataSetChanged();

                    new GetZayavkaDataTask(tourList, spinnerAdapter, tipEkskursi,
                            zakazchik, kolvoLydey, contactPhone,
                            dataIspolnenia, vremyaEkskursii, contactEmail, item).execute(item.id);
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            } else {
                Toast.makeText(MainActivity.this, "Ошибка загрузки экскурсий", Toast.LENGTH_SHORT).show();
            }
        }
    }
    private class GetZayavkaDataTask extends AsyncTask<String, Void, String> {
        private List<TourItem> tourList;
        private ArrayAdapter<String> spinnerAdapter;
        private Spinner tipEkskursi;
        private EditText zakazchik;
        private EditText kolvoLydey;
        private EditText contactPhone;
        private EditText dataIspolnenia;
        private EditText vremyaEkskursii;
        private EditText contactEmail;
        private Zayavka item;

        public GetZayavkaDataTask(List<TourItem> tourList, ArrayAdapter<String> spinnerAdapter,
                                  Spinner tipEkskursi, EditText zakazchik, EditText kolvoLydey,
                                  EditText contactPhone, EditText dataIspolnenia,
                                  EditText vremyaEkskursii, EditText contactEmail, Zayavka item) {
            this.tourList = tourList;
            this.spinnerAdapter = spinnerAdapter;
            this.tipEkskursi = tipEkskursi;
            this.zakazchik = zakazchik;
            this.kolvoLydey = kolvoLydey;
            this.contactPhone = contactPhone;
            this.dataIspolnenia = dataIspolnenia;
            this.vremyaEkskursii = vremyaEkskursii;
            this.contactEmail = contactEmail;
            this.item = item;
        }

        @Override
        protected String doInBackground(String... strings) {
            String id = strings[0];
            try {
                URL url = new URL("http://192.168.0.79:81/get_zayavka_by_id.php?id=" + id);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line);
                }
                return sb.toString();
            } catch (Exception e) {
                e.printStackTrace();
                return null;
            }
        }

        @Override
        protected void onPostExecute(String result) {
            try {
                JSONObject json = new JSONObject(result);
                String tipId = json.getString("tip_Ekskursi");
                String kolvo = json.getString("kolvo_lydey");
                String phone = json.getString("contact_Phone");
                String date = json.getString("data_Ispolnenia");
                String time = json.getString("vremya_ekskursii");
                String email = json.getString("contact_Email");

                // Заполняем поля
                kolvoLydey.setText(kolvo);
                contactPhone.setText(phone);
                dataIspolnenia.setText(date);
                vremyaEkskursii.setText(time);
                contactEmail.setText(email);

                // Устанавливаем правильный элемент спиннера
                for (int i = 0; i < tourList.size(); i++) {
                    if (tourList.get(i).id.equals(tipId)) {
                        tipEkskursi.setSelection(i);
                        break;
                    }
                }

                // Меняем текст кнопки и действие
                AppCompatButton submitButton = findViewById(R.id.appCompatButton);
                submitButton.setText("Редактировать заявку");
                submitButton.setOnClickListener(v -> {
                    String updatedTipId = tourList.get(tipEkskursi.getSelectedItemPosition()).id;
                    new UpdateZayavkaTask(MainActivity.this).execute(
                            item.id,
                            zakazchik.getText().toString(),
                            updatedTipId,
                            kolvoLydey.getText().toString(),
                            contactPhone.getText().toString(),
                            dataIspolnenia.getText().toString(),
                            vremyaEkskursii.getText().toString(),
                            contactEmail.getText().toString()
                    );
                });

            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
    }
}