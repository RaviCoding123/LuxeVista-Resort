package extended.ui.myfoodapp.ui.gallery;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import extended.ui.myfoodapp.R;
import extended.ui.myfoodapp.data.Booking;
import extended.ui.myfoodapp.db.DBHelper;
import extended.ui.myfoodapp.ui.cart.CartActivity;

public class RoomsFragment extends Fragment {

    private DBHelper dbHelper;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_rooms, container, false);
        dbHelper = new DBHelper(requireContext());

        // Deluxe Room Booking
        Button btnBook1 = view.findViewById(R.id.btnBook1);
        btnBook1.setOnClickListener(v -> bookRoom("Deluxe Room"));

        // Suite Room Booking - Not Available
        Button btnBook2 = view.findViewById(R.id.btnBook2);
        btnBook2.setOnClickListener(v ->
                Toast.makeText(getActivity(), "Suite Room is not available.", Toast.LENGTH_SHORT).show()
        );

        // Double Room Booking
        Button btnBook3 = view.findViewById(R.id.btnBook3);
        btnBook3.setOnClickListener(v -> bookRoom("Double Room"));

        // Single Room Booking
        Button btnBook4 = view.findViewById(R.id.btnBook4);
        btnBook4.setOnClickListener(v -> bookRoom("Single Room"));

        // Floating Cart Button
        FloatingActionButton fabCart = view.findViewById(R.id.fabCart);
        fabCart.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), CartActivity.class);
            startActivity(intent);
        });

        return view;
    }

    private void bookRoom(String roomType) {
        Booking booking = new Booking();
        booking.roomType = roomType;
        booking.name = "";       // Set empty or default values for now
        booking.phone = "";
        booking.email = "";
        booking.service = "";
        booking.checkIn = "";
        booking.checkOut = "";
        booking.guests = 1;
        booking.notes = "";

        long result = dbHelper.insertBooking(booking);

        if (result != -1) {
            Toast.makeText(getActivity(), roomType + " booked successfully!", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(getActivity(), "Failed to book " + roomType, Toast.LENGTH_SHORT).show();
        }
    }
}
