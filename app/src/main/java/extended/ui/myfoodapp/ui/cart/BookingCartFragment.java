package extended.ui.myfoodapp.ui.cart;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.os.Bundle;
import android.view.GestureDetector;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.view.GestureDetectorCompat;
import androidx.fragment.app.Fragment;

import java.util.List;

import extended.ui.myfoodapp.R;
import extended.ui.myfoodapp.data.Booking;
import extended.ui.myfoodapp.db.DBHelper;

public class BookingCartFragment extends Fragment {

    DBHelper dbHelper;
    LinearLayout bookingListLayout;
    TextView tvTotal;
    Button btnPayNow;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_booking_cart, container, false);
        tvTotal = view.findViewById(R.id.tvTotalPrice);
        btnPayNow = view.findViewById(R.id.btnPayNow);
        bookingListLayout = view.findViewById(R.id.bookingListLayout);

        dbHelper = new DBHelper(requireContext());

        loadBookings();

        btnPayNow.setOnClickListener(v -> {
            Toast.makeText(requireContext(), "Payment feature coming soon!", Toast.LENGTH_SHORT).show();
        });

        return view;
    }

    @SuppressLint("ClickableViewAccessibility")
    private void loadBookings() {
        bookingListLayout.removeAllViews(); // Only clear booking list, not the entire layout
        List<Booking> bookings = dbHelper.getAllBookings();
        double total = 0;

        if (bookings.isEmpty()) {
            TextView emptyView = new TextView(requireContext());
            emptyView.setText("No bookings found.");
            emptyView.setTextSize(16);
            bookingListLayout.addView(emptyView);

            tvTotal.setText("");
            btnPayNow.setVisibility(View.GONE);
            return;
        }

        for (Booking b : bookings) {
            double price = getPriceForRoomType(b.roomType);
            total += price;

            TextView tv = new TextView(requireContext());
            tv.setText("Room: " + b.roomType + " | Price: $" + price);
            tv.setTextSize(16);
            tv.setPadding(0, 10, 0, 10);

            GestureDetectorCompat gestureDetector = new GestureDetectorCompat(requireContext(),
                    new GestureDetector.SimpleOnGestureListener() {
                        @Override
                        public boolean onDoubleTap(MotionEvent e) {
                            showDeleteConfirmation(b.id);
                            return true;
                        }
                    });

            tv.setOnTouchListener((v, event) -> {
                gestureDetector.onTouchEvent(event);
                return true;
            });

            bookingListLayout.addView(tv);
        }

        tvTotal.setText("Total: $" + total);
        btnPayNow.setVisibility(View.VISIBLE);
    }

    private void showDeleteConfirmation(long bookingId) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Delete Booking")
                .setMessage("Do you want to delete this booking?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    boolean success = dbHelper.deleteBooking(bookingId);
                    if (success) {
                        Toast.makeText(requireContext(), "Booking deleted.", Toast.LENGTH_SHORT).show();
                        loadBookings(); // Refresh after deletion
                    } else {
                        Toast.makeText(requireContext(), "Failed to delete booking.", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("No", null)
                .show();
    }

    private double getPriceForRoomType(String roomType) {
        switch (roomType) {
            case "Deluxe Room": return 120;
            case "Suite Room": return 200;
            case "Double Room": return 100;
            case "Single Room": return 80;
            default: return 0;
        }
    }
}
