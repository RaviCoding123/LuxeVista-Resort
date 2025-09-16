package extended.ui.myfoodapp.ui;

import android.app.DatePickerDialog;
import android.content.Context;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.util.Calendar;
import java.util.Locale;

import extended.ui.myfoodapp.R;
import extended.ui.myfoodapp.data.Booking;
import extended.ui.myfoodapp.db.DBHelper;

public class BookingFragment extends Fragment {

    private EditText edtName, edtPhone, edtEmail, edtCheckIn, edtCheckOut, edtGuests, edtNotes;
    private Spinner spnRoomType, spnService;
    private Button btnBook;

    private Context context;
    private DBHelper helper;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_booking, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Initialize views
        edtName = view.findViewById(R.id.edtName);
        edtPhone = view.findViewById(R.id.edtPhone);
        edtEmail = view.findViewById(R.id.edtEmail);
        edtCheckIn = view.findViewById(R.id.edtCheckIn);
        edtCheckOut = view.findViewById(R.id.edtCheckOut);
        edtGuests = view.findViewById(R.id.edtGuests);
        edtNotes = view.findViewById(R.id.edtNotes);
        spnRoomType = view.findViewById(R.id.spnRoomType);
        spnService = view.findViewById(R.id.spnService);
        btnBook = view.findViewById(R.id.btnSave); // Make sure the button ID is correct

        context = requireContext();
        helper = new DBHelper(context);

        // Setup spinners with price
        String[] roomArray = getResources().getStringArray(R.array.room_types);
        String[] serviceArray = getResources().getStringArray(R.array.service_types);

        String[] roomDisplay = new String[roomArray.length];
        for (int i = 0; i < roomArray.length; i++) {
            String[] split = roomArray[i].split("\\|");
            roomDisplay[i] = split[0] + " (LKR " + split[1] + ")";
        }

        String[] serviceDisplay = new String[serviceArray.length];
        for (int i = 0; i < serviceArray.length; i++) {
            String[] split = serviceArray[i].split("\\|");
            serviceDisplay[i] = split[0] + " (LKR " + split[1] + ")";
        }

        spnRoomType.setAdapter(new ArrayAdapter<>(context, android.R.layout.simple_spinner_dropdown_item, roomDisplay));
        spnService.setAdapter(new ArrayAdapter<>(context, android.R.layout.simple_spinner_dropdown_item, serviceDisplay));

        // Date pickers
        edtCheckIn.setOnClickListener(v -> showDatePicker(edtCheckIn));
        edtCheckOut.setOnClickListener(v -> showDatePicker(edtCheckOut));

        // Save booking
        btnBook.setOnClickListener(v -> saveBooking());
    }

    private void showDatePicker(EditText target) {
        Calendar cal = Calendar.getInstance();
        DatePickerDialog dlg = new DatePickerDialog(requireContext(),
                (DatePicker dp, int y, int m, int d) -> {
                    String date = String.format(Locale.US, "%04d-%02d-%02d", y, m + 1, d);
                    target.setText(date);
                },
                cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH));
        dlg.show();
    }

    private void saveBooking() {
        try {
            String name = edtName.getText().toString().trim();
            String phone = edtPhone.getText().toString().trim();
            String email = edtEmail.getText().toString().trim();
            String checkIn = edtCheckIn.getText().toString().trim();
            String checkOut = edtCheckOut.getText().toString().trim();
            String guestsStr = edtGuests.getText().toString().trim();
            String notes = edtNotes.getText().toString().trim();

            if (TextUtils.isEmpty(name) || TextUtils.isEmpty(phone) ||
                    TextUtils.isEmpty(checkIn) || TextUtils.isEmpty(checkOut) ||
                    TextUtils.isEmpty(guestsStr)) {
                Toast.makeText(getContext(), "Please fill all required fields.", Toast.LENGTH_SHORT).show();
                return;
            }

            int guests = Integer.parseInt(guestsStr);

            // Get room type and price
            String[] roomSplit = getResources().getStringArray(R.array.room_types)[spnRoomType.getSelectedItemPosition()].split("\\|");
            String roomType = roomSplit[0];
            int roomPrice = Integer.parseInt(roomSplit[1]);

            // Get service type and price
            String[] serviceSplit = getResources().getStringArray(R.array.service_types)[spnService.getSelectedItemPosition()].split("\\|");
            String serviceType = serviceSplit[0];
            int servicePrice = Integer.parseInt(serviceSplit[1]);

            Booking b = new Booking();
            b.name = name;
            b.phone = phone;
            b.email = email;
            b.roomType = roomType;
            b.roomPrice = roomPrice;
            b.service = serviceType;
            b.servicePrice = servicePrice;
            b.checkIn = checkIn;
            b.checkOut = checkOut;
            b.guests = guests;
            b.notes = notes;

            long id = helper.insertBooking(b);
            if (id > 0) {
                Toast.makeText(context, "Booking saved!", Toast.LENGTH_SHORT).show();
                clearForm();
            } else {
                Toast.makeText(context, "Failed to save booking.", Toast.LENGTH_SHORT).show();
            }

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(getContext(), "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void clearForm() {
        edtName.setText("");
        edtPhone.setText("");
        edtEmail.setText("");
        edtCheckIn.setText("");
        edtCheckOut.setText("");
        edtGuests.setText("");
        edtNotes.setText("");
        spnRoomType.setSelection(0);
        spnService.setSelection(0);
    }
}
