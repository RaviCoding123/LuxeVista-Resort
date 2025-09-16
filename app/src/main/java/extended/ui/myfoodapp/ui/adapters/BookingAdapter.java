package extended.ui.myfoodapp.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import extended.ui.myfoodapp.R;
import extended.ui.myfoodapp.data.Booking;

import java.util.ArrayList;

public class BookingAdapter extends RecyclerView.Adapter<BookingAdapter.VH> {

    public interface OnBookingLongClick {
        void onLongClick(Booking b, int position);
    }

    private final ArrayList<Booking> data;
    private final OnBookingLongClick listener;

    public BookingAdapter(ArrayList<Booking> data, OnBookingLongClick listener) {
        this.data = data;
        this.listener = listener;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_booking, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        Booking b = data.get(position);

        // Handle nulls gracefully
        String guest = b.name != null ? b.name : "";
        String phone = b.phone != null ? b.phone : "";
        holder.txtGuest.setText(guest + (phone.isEmpty() ? "" : " • " + phone));

        String roomType = b.roomType != null ? b.roomType : "";
        int roomPrice = b.roomPrice;

        String service = b.service != null ? b.service : "";
        int servicePrice = b.servicePrice;

        int guestsCount = b.guests;
        holder.txtMeta.setText("Room: " + roomType + " (LKR " + roomPrice + ")" +
                "   |   Service: " + service + " (LKR " + servicePrice + ")" +
                "   |   Guests: " + guestsCount);

        String checkIn = b.checkIn != null ? b.checkIn : "";
        String checkOut = b.checkOut != null ? b.checkOut : "";
        holder.txtDates.setText("Dates: " + checkIn + " → " + checkOut);

        if (b.notes != null && !b.notes.isEmpty()) {
            holder.txtNotes.setVisibility(View.VISIBLE);
            holder.txtNotes.setText("Notes: " + b.notes);
        } else {
            holder.txtNotes.setVisibility(View.GONE);
        }

        holder.itemView.setOnLongClickListener(v -> {
            if (listener != null) {
                listener.onLongClick(b, holder.getAdapterPosition());
            }
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return data != null ? data.size() : 0;
    }

    public void removeAt(int position) {
        if (position >= 0 && position < data.size()) {
            data.remove(position);
            notifyItemRemoved(position);
        }
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView txtGuest, txtMeta, txtDates, txtNotes;

        public VH(@NonNull View v) {
            super(v);
            txtGuest = v.findViewById(R.id.txtGuest);
            txtMeta = v.findViewById(R.id.txtMeta);
            txtDates = v.findViewById(R.id.txtDates);
            txtNotes = v.findViewById(R.id.txtNotes);

        }
    }
}
