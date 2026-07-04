package com.example.pr20_23101_zh;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.FirebaseApp;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class MainActivity extends AppCompatActivity {

    private EditText editLastName, editFirstName, editMiddleName, editEmail, editAge, editCity;
    private Button btnSave, btnRead;
    private TextView textResult;

    private DatabaseReference myDataBase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        FirebaseApp.initializeApp(this);

        setContentView(R.layout.activity_main);

        setContentView(R.layout.activity_main);

        initViews();

        String USER_KEY = "Users";
        myDataBase = FirebaseDatabase.getInstance().getReference(USER_KEY);

        btnSave.setOnClickListener(v -> saveUserToDatabase());

        btnRead.setOnClickListener(v -> readLastUserFromDatabase());
    }

    private void initViews() {
        editLastName = findViewById(R.id.editLastName);
        editFirstName = findViewById(R.id.editFirstName);
        editMiddleName = findViewById(R.id.editMiddleName);
        editEmail = findViewById(R.id.editEmail);
        editAge = findViewById(R.id.editAge);
        editCity = findViewById(R.id.editCity);

        btnSave = findViewById(R.id.btnSave);
        btnRead = findViewById(R.id.btnRead);

        textResult = findViewById(R.id.textResult);
    }

    private void saveUserToDatabase() {
        String lastName = editLastName.getText().toString().trim();
        String firstName = editFirstName.getText().toString().trim();
        String middleName = editMiddleName.getText().toString().trim();
        String email = editEmail.getText().toString().trim();
        String ageStr = editAge.getText().toString().trim();
        String city = editCity.getText().toString().trim();

        if (lastName.isEmpty() || firstName.isEmpty()) {
            Toast.makeText(this, "Фамилия и Имя обязательны!", Toast.LENGTH_SHORT).show();
            return;
        }

        int age = 0;
        if (!ageStr.isEmpty()) {
            try {
                age = Integer.parseInt(ageStr);
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Неверный формат возраста", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        User newUser = new User(lastName, firstName, middleName, email, age, city);

        myDataBase.push().setValue(newUser)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(MainActivity.this, "Данные сохранены!", Toast.LENGTH_SHORT).show();
                    clearFields();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(MainActivity.this, "Ошибка: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    Log.e("Firebase", "Ошибка записи", e);
                });
    }

    private void readLastUserFromDatabase() {
        myDataBase.orderByKey().limitToLast(1)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                        if (dataSnapshot.exists()) {
                            for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                                User user = snapshot.getValue(User.class);
                                if (user != null) {
                                    String result = "Последняя запись:\n\n" +
                                            "Фамилия: " + user.lastName + "\n" +
                                            "Имя: " + user.firstName + "\n" +
                                            "Отчество: " + user.middleName + "\n" +
                                            "Email: " + user.email + "\n" +
                                            "Возраст: " + user.age + "\n" +
                                            "Город: " + user.city;
                                    textResult.setText(result);
                                } else {
                                    textResult.setText("Ошибка чтения данных");
                                }
                            }
                        } else {
                            textResult.setText("База данных пуста");
                        }
                    }

                    @SuppressLint("SetTextI18n")
                    @Override
                    public void onCancelled(@NonNull DatabaseError databaseError) {
                        textResult.setText("Ошибка: " + databaseError.getMessage());
                        Log.e("Firebase", "Ошибка чтения", databaseError.toException());
                    }
                });
    }

    private void clearFields() {
        editLastName.setText("");
        editFirstName.setText("");
        editMiddleName.setText("");
        editEmail.setText("");
        editAge.setText("");
        editCity.setText("");
    }

    public static class User {
        public String lastName;
        public String firstName;
        public String middleName;
        public String email;
        public int age;
        public String city;

        public User() {
        }

        public User(String lastName, String firstName, String middleName, String email, int age, String city) {
            this.lastName = lastName;
            this.firstName = firstName;
            this.middleName = middleName;
            this.email = email;
            this.age = age;
            this.city = city;
        }
    }
}