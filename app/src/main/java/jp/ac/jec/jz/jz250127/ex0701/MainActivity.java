package jp.ac.jec.jz.jz250127.ex0701;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.RadioGroup;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.datastore.preferences.core.MutablePreferences;
import androidx.datastore.preferences.core.Preferences;
import androidx.datastore.preferences.core.PreferencesKeys;
import androidx.datastore.preferences.rxjava3.RxPreferenceDataStoreBuilder;
import androidx.datastore.rxjava3.RxDataStore;

import io.reactivex.rxjava3.core.Single;

public class MainActivity extends AppCompatActivity {

    private RxDataStore<Preferences> dataStore;
    private static final Preferences.Key<String> KEY_NAME = PreferencesKeys.stringKey("user_name");
    private static final Preferences.Key<Integer> KEY_DEVICE_ID = PreferencesKeys.intKey("device_id");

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

        dataStore = new RxPreferenceDataStoreBuilder(this, "settings").build();

        EditText etName = findViewById(R.id.etName);
        RadioGroup rgDevice = findViewById(R.id.rgDevice);

        Preferences prefs = dataStore.data().blockingFirst();
        String savedName = prefs.get(KEY_NAME);
        Integer savedDeviceId = prefs.get(KEY_DEVICE_ID);

        if (savedName != null) {
            etName.setText(savedName);
        }
        if (savedDeviceId != null) {
            rgDevice.check(savedDeviceId);
        } else {
            rgDevice.check(R.id.rbAndroid);
        }

        etName.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                String inputName = s.toString();
                dataStore.updateDataAsync(prefsIn -> {
                    MutablePreferences mutablePreferences = prefsIn.toMutablePreferences();
                    mutablePreferences.set(KEY_NAME, inputName);
                    return Single.just(mutablePreferences);
                }).subscribe();
            }
        });

        rgDevice.setOnCheckedChangeListener((group, checkedId) -> {
            dataStore.updateDataAsync(prefsIn -> {
                MutablePreferences mutablePreferences = prefsIn.toMutablePreferences();
                mutablePreferences.set(KEY_DEVICE_ID, checkedId);
                return Single.just(mutablePreferences);
            }).subscribe();
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (dataStore != null) {
            dataStore.dispose();
        }
    }
}
