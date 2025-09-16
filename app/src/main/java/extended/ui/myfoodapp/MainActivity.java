package extended.ui.myfoodapp;

import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;

import com.google.android.material.navigation.NavigationView;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;

import extended.ui.myfoodapp.databinding.ActivityMainBinding;
import extended.ui.myfoodapp.db.DBHelper;

public class MainActivity extends AppCompatActivity {

    private AppBarConfiguration mAppBarConfiguration;
    private ActivityMainBinding binding;
    private DBHelper dbHelper;

    private static final int PICK_IMAGE_REQUEST = 1;
    private static final String PROFILE_IMAGE_FILE = "profile_image.png";
    private ImageView ivProfile;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.appBarMain.toolbar);

        dbHelper = new DBHelper(this);

        DrawerLayout drawer = binding.drawerLayout;
        NavigationView navigationView = binding.navView;

        // Setup navigation header views
        updateNavHeader(navigationView);

        mAppBarConfiguration = new AppBarConfiguration.Builder(
                R.id.nav_home, R.id.nav_gallery, R.id.nav_services,
                R.id.bookingsFragment)
                .setOpenableLayout(drawer)
                .build();
        NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment_content_main);
        NavigationUI.setupActionBarWithNavController(this, navController, mAppBarConfiguration);
        NavigationUI.setupWithNavController(navigationView, navController);
    }

    private void updateNavHeader(NavigationView navigationView) {
        // Find header views
        View headerView = navigationView.getHeaderView(0);
        ivProfile = headerView.findViewById(R.id.imageView);
        TextView tvName = headerView.findViewById(R.id.textViewName);
        TextView tvEmail = headerView.findViewById(R.id.textViewEmail);

        // Default values
        tvName.setText("Guest");
        tvEmail.setText("");
        ivProfile.setImageResource(R.drawable.default_profile);

        // Load stored profile image
        loadProfileImage();

        // Get user email from intent
        String userEmail = getIntent().getStringExtra("user_email");
        if (userEmail == null) return;

        try (android.database.Cursor cursor = dbHelper.getUserByEmail(userEmail)) {
            if (cursor != null && cursor.moveToFirst()) {
                String fullname = cursor.getString(cursor.getColumnIndexOrThrow("fullname"));
                String email = cursor.getString(cursor.getColumnIndexOrThrow("email"));
                tvName.setText(fullname);
                tvEmail.setText(email);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        // On tap -> pick image
        ivProfile.setOnClickListener(v -> openGallery());

        // On long press -> confirm deletion
        ivProfile.setOnLongClickListener(v -> {
            showDeleteConfirmationDialog();
            return true;
        });
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK);
        intent.setType("image/*");
        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            Uri imageUri = data.getData();
            try {
                InputStream inputStream = getContentResolver().openInputStream(imageUri);
                Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
                ivProfile.setImageBitmap(bitmap);
                saveProfileImage(bitmap);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void saveProfileImage(Bitmap bitmap) {
        try (FileOutputStream fos = openFileOutput(PROFILE_IMAGE_FILE, MODE_PRIVATE)) {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadProfileImage() {
        try {
            File file = new File(getFilesDir(), PROFILE_IMAGE_FILE);
            if (file.exists()) {
                Bitmap bitmap = BitmapFactory.decodeStream(new FileInputStream(file));
                ivProfile.setImageBitmap(bitmap);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void deleteProfileImage() {
        File file = new File(getFilesDir(), PROFILE_IMAGE_FILE);
        if (file.exists()) {
            boolean deleted = file.delete();
            if (deleted) {
                ivProfile.setImageResource(R.drawable.default_profile); // fallback
            }
        }
    }

    private void showDeleteConfirmationDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Profile Image?")
                .setMessage("Are you sure you want to reset your profile picture to the default?")
                .setPositiveButton("Yes", (dialog, which) -> deleteProfileImage())
                .setNegativeButton("No", null)
                .show();
    }

    @Override
    public boolean onCreateOptionsMenu(android.view.Menu menu) {
        getMenuInflater().inflate(R.menu.main, menu);
        return true;
    }

    @Override
    public boolean onSupportNavigateUp() {
        NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment_content_main);
        return NavigationUI.navigateUp(navController, mAppBarConfiguration)
                || super.onSupportNavigateUp();
    }
}
