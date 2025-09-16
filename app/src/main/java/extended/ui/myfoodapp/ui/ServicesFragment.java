package extended.ui.myfoodapp.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

import extended.ui.myfoodapp.R;
import extended.ui.myfoodapp.data.ServiceItem;
import extended.ui.myfoodapp.ui.adapters.ServiceAdapter;

public class ServicesFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View v = inflater.inflate(R.layout.fragment_services, container, false);

        // Use Android's official RecyclerView here
        RecyclerView rv = v.findViewById(R.id.rvServices);
        rv.setLayoutManager(new GridLayoutManager(getContext(), 2));

        ArrayList<ServiceItem> services = new ArrayList<>();
        services.add(new ServiceItem("Spa", "Relaxing spa treatment", R.drawable.spa));
        services.add(new ServiceItem("Gym", "Full gym access", R.drawable.gym));
        services.add(new ServiceItem("Pool and Water sports", "Infinity pool with sunset views", R.drawable.pool));
        services.add(new ServiceItem("DineMate Restaurant", "Fine dining experience", R.drawable.spa));
        services.add(new ServiceItem("City Tour And Beach Tours", "Captures the beauty of both city landscapes and beach views", R.drawable.wifi));

        ServiceAdapter adapter = new ServiceAdapter(services);
        rv.setAdapter(adapter);

        return v;
    }
}
