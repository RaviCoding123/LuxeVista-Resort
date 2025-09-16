package extended.ui.myfoodapp.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

import extended.ui.myfoodapp.R;
import extended.ui.myfoodapp.data.Booking;
import extended.ui.myfoodapp.db.DBHelper;
import extended.ui.myfoodapp.ui.adapters.BookingAdapter;

public class BookingsFragment extends Fragment implements BookingAdapter.OnBookingLongClick {

    private BookingAdapter adapter;
    private DBHelper db;
    private ArrayList<Booking> data;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_bookings, container, false);

        RecyclerView rv = v.findViewById(R.id.rvBookings);
        rv.setLayoutManager(new LinearLayoutManager(getContext()));
        rv.addItemDecoration(new DividerItemDecoration(requireContext(), DividerItemDecoration.VERTICAL));

        db = new DBHelper(requireContext());
        data = db.getAllBookings();

        adapter = new BookingAdapter(data, this);
        rv.setAdapter(adapter);

        return v;
    }


    @Override
    public void onLongClick(Booking b, int position) {
        boolean deleted = db.deleteBooking(b.id);
        if (deleted) {
            adapter.removeAt(position);
            Toast.makeText(getContext(), "Booking deleted", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(getContext(), "Error deleting booking", Toast.LENGTH_SHORT).show();
        }
    }
}
