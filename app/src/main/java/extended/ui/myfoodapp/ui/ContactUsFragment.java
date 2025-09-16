package extended.ui.myfoodapp.ui;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import extended.ui.myfoodapp.R;
import extended.ui.myfoodapp.db.DBHelper;

public class ContactUsFragment extends Fragment {

    private EditText etName, etEmail, etMessage;
    private Button btnSubmit;
    private DBHelper dbHelper;

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {

        View root = inflater.inflate(R.layout.fragment_contact_us, container, false);

        etName = root.findViewById(R.id.etName);
        etEmail = root.findViewById(R.id.etEmail);
        etMessage = root.findViewById(R.id.etMessage);
        btnSubmit = root.findViewById(R.id.btnSubmit);

        dbHelper = new DBHelper(getContext());

        btnSubmit.setOnClickListener(v -> handleSubmit());

        return root;
    }

    private void handleSubmit() {
        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String message = etMessage.getText().toString().trim();

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(email) || TextUtils.isEmpty(message)) {
            Toast.makeText(getContext(), "Please fill in all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean inserted = dbHelper.insertContactMessage(name, email, message);

        if (inserted) {
            Toast.makeText(getContext(), "Thank you for contacting us!", Toast.LENGTH_LONG).show();
            etName.setText("");
            etEmail.setText("");
            etMessage.setText("");
        } else {
            Toast.makeText(getContext(), "Failed to save message. Try again.", Toast.LENGTH_SHORT).show();
        }
    }
}
