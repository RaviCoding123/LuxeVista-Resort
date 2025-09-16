package extended.ui.myfoodapp.ui.cart;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import extended.ui.myfoodapp.R;

public class CartActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        // Load the BookingCartFragment into this activity
        if (savedInstanceState == null) {
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.cart_fragment_container, new BookingCartFragment())
                    .commit();
        }
    }
}
