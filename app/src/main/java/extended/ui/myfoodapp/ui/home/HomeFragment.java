package extended.ui.myfoodapp.ui.home;

import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.ImageButton;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.widget.ViewPager2;

import java.util.ArrayList;
import java.util.List;

import extended.ui.myfoodapp.R;
import extended.ui.myfoodapp.databinding.FragmentHomeBinding;

public class HomeFragment extends Fragment {

    private FragmentHomeBinding binding;
    private TestimonialAdapter testimonialAdapter;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {

        binding = FragmentHomeBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        // ✅ Setup Testimonials ViewPager
        setupTestimonials();

        // ✅ Set promo popup trigger
        binding.btnShowPromo.setOnClickListener(v -> showPromoPopup());

        return root;
    }

    private void setupTestimonials() {
        List<String> testimonials = new ArrayList<>();
        testimonials.add("\"Calm, Serene, Retro – What a way to relax and enjoy\"");
        testimonials.add("\"Amazing staff and beautiful rooms!\"");
        testimonials.add("\"The breakfast buffet was incredible.\"");

        testimonialAdapter = new TestimonialAdapter(testimonials);
        binding.vpTestimonials.setAdapter(testimonialAdapter);
        binding.vpTestimonials.setOrientation(ViewPager2.ORIENTATION_HORIZONTAL);
    }

    private void showPromoPopup() {
        Dialog dialog = new Dialog(getContext());
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.popup_event_promo); // ✅ Make sure this file exists
        dialog.setCancelable(true);

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        ImageButton btnClose = dialog.findViewById(R.id.btnClosePopup);
        btnClose.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
