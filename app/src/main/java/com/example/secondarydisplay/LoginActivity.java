package com.example.secondarydisplay;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.util.Log;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.inputmethod.InputMethodManager;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;

//import com.example.alphasoft.view.AdminActivity;
//import com.example.alphasoft.view.UserActivity;
import com.example.secondarydisplay.view.UserActivity;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.text.SimpleDateFormat;
import java.util.Date;

public class LoginActivity extends BaseActivity { //implements UARTManager.UARTCallback

    DatabaseHelper db;
    EditText etUsername, etPassword;
    Button btnLogin;
    ImageButton btnCreateNewUser;
    TextView forgotPasswordButton;
    CheckBox checkboxAdmin,checkboxPrimary;
    LinearLayout middleLayout;
    Animation slideLeftAnimation, slideRightAnimation;
    private String adminPassword;// = SecureAdminPreferences.INSTANCE.getAdminPassword(this);
    private FloatingActionButton btnBrightness;
    private View brightnessCard;
    private SeekBar seekBarBrightness;
    private View brightnessOverlay;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        db = new DatabaseHelper(this);
        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        dateTimeTextView = findViewById(R.id.dateTimeTextView);
        btnCreateNewUser = findViewById(R.id.userCreate);
        forgotPasswordButton = findViewById(R.id.forgetPassword);
        checkboxAdmin = findViewById(R.id.checkboxAdmin);
        checkboxPrimary = findViewById(R.id.checkboxprimary);
        middleLayout = findViewById(R.id.middleLayout);
        slideLeftAnimation = AnimationUtils.loadAnimation(this, R.anim.slide_left);
        startUpdatingDateTime(dateTimeTextView);
        brightnessOverlay = findViewById(R.id.brightnessOverlay);
        ImageButton btnTogglePassword = findViewById(R.id.btnTogglePassword);
        adminPassword = SecureAdminPreferences.INSTANCE.getAdminPassword(this); // ✅ Use inside onCreate
//        uartManager = new UARTManager(this);
        /*etUsername.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (hasFocus) {
                    // Start the slide animation when EditText gains focus
                    middleLayout.startAnimation(slideLeftAnimation);
                } else {
                    middleLayout.startAnimation(slideRightAnimation);
                }
            }
        });

        etPassword.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (hasFocus) {
                    middleLayout.startAnimation(slideLeftAnimation);
                } else {
                    middleLayout.startAnimation(slideRightAnimation);
                }
            }
        });*/
        forgotPasswordButton.setOnClickListener(v -> {
            showForgotPasswordDialog();
        });

        // Set up a listener for the checkbox
        checkboxAdmin.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                etUsername.setText("Admin"); // Set username to "Admin"
                etPassword.setText("");
                etUsername.setEnabled(false);
            } else {
                etUsername.setText(""); // Clear the username
                etPassword.setText("");
                etUsername.setEnabled(true);
            }
        });

        // Login Button OnClickListener
        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String username = etUsername.getText().toString();
                String password = etPassword.getText().toString();
                long currentTimeMillis = System.currentTimeMillis();
                Date date = new Date(currentTimeMillis);

                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                String timeStamp = sdf.format(date);


                // Check if admin is logging in
                if (checkboxAdmin.isChecked()) {
                    if (password.equals(adminPassword)) {
                        // Log the admin login
                        boolean isLogged = db.logUserLogin(username, "0",timeStamp); // Log entry with ID as 0

                        if (isLogged) {
                            showPrimaryDeviceConfirmation(() -> {
                                Toast.makeText(LoginActivity.this, "Admin Login Successful", Toast.LENGTH_SHORT).show();
//                            if(checkboxPrimary.isChecked()){
                                //setUart();
//                            };
                            // Redirect to MainActivity
//                            Intent intent = new Intent(LoginActivity.this, AdminActivity.class);
//                            startActivity(intent);
                            etUsername.setText(""); // Clear the username
                            etPassword.setText(""); // Clear the Password
                            checkboxAdmin.setChecked(false);
                            });
                        } else {
                            Toast.makeText(LoginActivity.this, "Error logging admin login", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(LoginActivity.this, "Invalid authenticator password", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    // Call the DatabaseHelper's getUser method to verify user credentials
                    Cursor res = db.getUser(username, password);

                    if (res.getCount() > 0) {
                        res.moveToFirst(); // Move to the first row of the result set
                        @SuppressLint("Range") String userId = res.getString(res.getColumnIndex("ID")); // Get the user ID
                        boolean isLogged = db.logUserLogin(username, userId, timeStamp); // Log the login event

                        if (isLogged) {
                            showPrimaryDeviceConfirmation(() -> {
                                // Store userId in SharedPreferences
                            SharedPreferences sharedPreferences = getSharedPreferences("user_prefs", MODE_PRIVATE);
                            SharedPreferences.Editor editor = sharedPreferences.edit();
                            editor.putString("userId", userId); // Store the user ID
                            editor.apply();

                            Toast.makeText(LoginActivity.this, "Login Successful", Toast.LENGTH_SHORT).show();
                            // Redirect to MainActivity
//                            if(checkboxPrimary.isChecked()){
                                //setUart();
//                            };
                            Intent intent = new Intent(LoginActivity.this, UserActivity.class);
                            startActivity(intent);
                            etUsername.setText(""); // Clear the username
                            etPassword.setText(""); // Clear the Password
                            });
                        } else {
                            Toast.makeText(LoginActivity.this, "Error logging user login", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(LoginActivity.this, "Invalid credentials", Toast.LENGTH_SHORT).show();
//                        etUsername.setText("");
//                        etPassword.setText("");
                    }
                }
            }

        });
        // Set click listener for eye button
        btnTogglePassword.setOnClickListener(v -> {
            if (etPassword.getInputType() == (InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD)) {
                // Show password
                etPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                btnTogglePassword.setImageResource(R.drawable.ic_eye_open); // Change to open eye icon
            } else {
                // Hide password
                etPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                btnTogglePassword.setImageResource(R.drawable.ic_eye_closed); // Change to closed eye icon
            }
            etPassword.setSelection(etPassword.getText().length()); // Move cursor to end
        });
        /*// Create New User Button OnClickListener
        btnCreateNewUser.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(LoginActivity.this, CreateUserActivity.class);
                startActivity(intent);
            }
        });*/

        btnBrightness = findViewById(R.id.btnBrightness);
        brightnessCard = findViewById(R.id.brightnessCard);
        seekBarBrightness = findViewById(R.id.brightnessSeekBar);
        View screenSaver = findViewById(R.id.screensaverButton);

        btnBrightness.setOnClickListener(v -> {
            if (brightnessCard.getVisibility() == View.GONE) {
                showBrightnessCard();
            } else {
                hideBrightnessCard();
            }
        });

        brightnessOverlay.setOnClickListener(v -> {
            hideBrightnessCard();  // Hide when clicking outside
        });
       /* // FAB Click - Show/Hide Brightness Bar
        btnBrightness.setOnClickListener(v -> {
            if (brightnessCard.getVisibility() == View.VISIBLE) {
                // Set the icon for "hidden" state
//                btnBrightness.setImageResource(R.drawable.baseline_radio_button_unchecked_24); // Replace with your off icon
//                brightnessCard.setVisibility(View.GONE);
                showBrightnessCard();
            } else {
                // Set the icon for "visible" state
//                btnBrightness.setImageResource(R.drawable.baseline_radio_button_checked_24); // Replace with your on icon
//                brightnessCard.setVisibility(View.VISIBLE);
                hideBrightnessCard();
            }
        });
        brightnessOverlay.setOnClickListener(v -> {
            hideBrightnessCard(); // Hide when clicking outside
        });*/
        // SeekBar Change Listener - Adjust Brightness in Real-time
        seekBarBrightness.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                WindowManager.LayoutParams layoutParams = getWindow().getAttributes();
                layoutParams.screenBrightness = progress / 255f;
                getWindow().setAttributes(layoutParams);
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        // Screen Saver Click Event
        screenSaver.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_MAIN);
            intent.addCategory(Intent.CATEGORY_DEFAULT);
            intent.setClassName("com.android.systemui", "com.android.systemui.Somnambulator");
            startActivity(intent);
        });

        // Add this after your other button click listeners
        btnCreateNewUser.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showCreateUserDialog();
            }
        });

    }
/*    private void setUart(){
        boolean isOpened = uartManager.open("/dev/ttyS0", 115200);
        if (isOpened) {
            uartManager.send("0001131"); //external-2 internal-1
        } else {
            Log.d("Login Activity", "Error in UART opening");
        }
    }*/
    private void showPrimaryDeviceConfirmation(Runnable onConfirmed) {
        AlertDialog.Builder builder = new AlertDialog.Builder(LoginActivity.this);
        builder.setTitle("Confirmation");
        builder.setMessage("Please confirm that you have logged out from the primary device before continuing.");
        builder.setCancelable(false);
        builder.setPositiveButton("Yes", (dialog, which) -> {
            onConfirmed.run();
        });
        builder.setNegativeButton("No", (dialog, which) -> {
            dialog.dismiss();
        });

        AlertDialog dialog = builder.create();

        dialog.setOnShowListener(d -> {
            TextView messageView = dialog.findViewById(android.R.id.message);
            if (messageView != null) {
                messageView.setTextSize(TypedValue.COMPLEX_UNIT_PX,
                        getResources().getDimension(R.dimen.dialog_text_size));
            }

            Button positiveButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            Button negativeButton = dialog.getButton(AlertDialog.BUTTON_NEGATIVE);

            if (positiveButton != null) {
                positiveButton.setBackgroundColor(Color.TRANSPARENT);
                positiveButton.setTextSize(TypedValue.COMPLEX_UNIT_PX,
                        getResources().getDimension(R.dimen.dialog_button_text_size));
                positiveButton.setTextColor(ContextCompat.getColor(this, R.color.lavendar));
            }

            if (negativeButton != null) {
                negativeButton.setBackgroundColor(Color.TRANSPARENT);
                negativeButton.setTextSize(TypedValue.COMPLEX_UNIT_PX,
                        getResources().getDimension(R.dimen.dialog_button_text_size));
                negativeButton.setTextColor(ContextCompat.getColor(this, android.R.color.holo_red_dark));
            }
        });

        dialog.show();
    }


    // Add this method to your LoginActivity class
    private void showCreateUserDialog() {
        // Create dialog
        AlertDialog.Builder builder = new AlertDialog.Builder(LoginActivity.this);
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_create_user, null);
        builder.setView(dialogView);
        AlertDialog dialog = builder.create();

        // Prevent dialog dismissal when clicking outside
        dialog.setCanceledOnTouchOutside(false);
        dialog.setCancelable(false);

        // Set dialog window properties to make it larger
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));

        // Initialize dialog views
        EditText etNewUsername = dialogView.findViewById(R.id.etNewUsername);
        EditText etNewIdNumber = dialogView.findViewById(R.id.etNewIdNumber);
        EditText etNewPassword = dialogView.findViewById(R.id.etNewPassword);
        EditText etConfirmPassword = dialogView.findViewById(R.id.etConfirmPassword);
        Spinner spinnerRole = dialogView.findViewById(R.id.spinnerRole);
        Button btnCreate = dialogView.findViewById(R.id.btnCreate);
        ImageButton btnCancel = dialogView.findViewById(R.id.btnCloseDialog);
        ImageButton btnToggleNewPassword = dialogView.findViewById(R.id.btnToggleNewPassword);
        ImageButton btnToggleConfirmPassword = dialogView.findViewById(R.id.btnToggleConfirmPassword);

        float buttonTextSize = getResources().getDimension(R.dimen.dialog_text_button) /
                getResources().getDisplayMetrics().scaledDensity;

        // Set up role spinner with adapter - only "User" role is available
        ArrayAdapter<CharSequence> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item,
                new String[]{"User"});
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerRole.setAdapter(adapter);

        // Set "User" as the default selection
        spinnerRole.setSelection(0);

        // Disable the spinner to prevent any changes
        spinnerRole.setEnabled(false);

        // Set up password toggle for new password
        btnToggleNewPassword.setOnClickListener(v -> {
            if (etNewPassword.getInputType() == (InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD)) {
                // Show password
                etNewPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                btnToggleNewPassword.setImageResource(R.drawable.ic_eye_open);
            } else {
                // Hide password
                etNewPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                btnToggleNewPassword.setImageResource(R.drawable.ic_eye_closed);
            }
            etNewPassword.setSelection(etNewPassword.getText().length()); // Move cursor to end
        });

        // Set up password toggle for confirm password
        btnToggleConfirmPassword.setOnClickListener(v -> {
            if (etConfirmPassword.getInputType() == (InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD)) {
                // Show password
                etConfirmPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                btnToggleConfirmPassword.setImageResource(R.drawable.ic_eye_open);
            } else {
                // Hide password
                etConfirmPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                btnToggleConfirmPassword.setImageResource(R.drawable.ic_eye_closed);
            }
            etConfirmPassword.setSelection(etConfirmPassword.getText().length()); // Move cursor to end
        });

        // Set up create button click listener
        btnCreate.setOnClickListener(v -> {
            // Get user input
            String username = etNewUsername.getText().toString().trim();
            String idNumber = etNewIdNumber.getText().toString().trim();
            String password = etNewPassword.getText().toString().trim();
            String confirmPassword = etConfirmPassword.getText().toString().trim();
            String role = "User"; // Fixed role

            // Validate inputs
            if (username.isEmpty() || idNumber.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
                Toast.makeText(LoginActivity.this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            if (password.length() < 4) {
                Toast.makeText(LoginActivity.this, "Password must be at least 4 characters", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!password.equals(confirmPassword)) {
                Toast.makeText(LoginActivity.this, "Passwords do not match", Toast.LENGTH_SHORT).show();
                return;
            }

            // Check if user already exists
            if (db.checkUserExists(username, idNumber)) {
                Toast.makeText(LoginActivity.this, "Username or ID Number already exists", Toast.LENGTH_SHORT).show();
                return;
            }

            AlertDialog confirmationDialog = new AlertDialog.Builder(LoginActivity.this)
                    .setTitle("Confirm User Creation")
                    .setMessage("Are you sure you want to create a new user with the following details?\n\nUsername: " + username + "\nRole: " + role)
                    .setPositiveButton("Yes", (dialogInterface, i) -> {
                        boolean isInserted = db.insertData(username, role, idNumber, password);
                        if (isInserted) {
                            Toast.makeText(LoginActivity.this, "User created successfully", Toast.LENGTH_SHORT).show();
                            dialog.dismiss();  // Dismiss confirmation dialog
                        } else {
                            Toast.makeText(LoginActivity.this, "Error creating user", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .setNegativeButton("No", null)
                    .create();

// Set the listener before showing the dialog
            confirmationDialog.setOnShowListener(dialogInterface -> {
                // Update buttons
                Button positiveButton = confirmationDialog.getButton(AlertDialog.BUTTON_POSITIVE);
                Button negativeButton = confirmationDialog.getButton(AlertDialog.BUTTON_NEGATIVE);

                if (positiveButton != null) {
                    //positiveButton.setTextSize(25f);
                    positiveButton.setTextSize(buttonTextSize);
                    positiveButton.setTextColor(ContextCompat.getColor(LoginActivity.this, R.color.lavendar));
                }

                if (negativeButton != null) {
                    //negativeButton.setTextSize(25f);
                    negativeButton.setTextSize(buttonTextSize);
                    negativeButton.setTextColor(Color.RED);
                }

                // Update message text size
                /*TextView messageView = confirmationDialog.findViewById(android.R.id.message);
                if (messageView != null) {
                    messageView.setTextSize(25f);
                }*/

                TextView messageView = confirmationDialog.findViewById(android.R.id.message);
                if (messageView != null) {
                    float msgSize = getResources().getDimension(R.dimen.dialog_text_message) /
                            getResources().getDisplayMetrics().scaledDensity;
                    messageView.setTextSize(msgSize);
                }

                // Update title text size
                int titleId = LoginActivity.this.getResources().getIdentifier("alertTitle", "id", "android");
                TextView titleView = confirmationDialog.findViewById(titleId);
                if (titleView != null) {
                    titleView.setTextSize(25f);
                }
            });

// Finally, show the dialog
            confirmationDialog.setCancelable(false);
            confirmationDialog.show();


        });

        btnCancel.setOnClickListener(v -> {
            if (!etNewUsername.getText().toString().trim().isEmpty() ||
                    !etNewIdNumber.getText().toString().trim().isEmpty() ||
                    !etNewPassword.getText().toString().trim().isEmpty() ||
                    !etConfirmPassword.getText().toString().trim().isEmpty()) {

                AlertDialog cancelDialog = new AlertDialog.Builder(LoginActivity.this)
                        .setTitle("Cancel Registration")
                        .setMessage("Are you sure you want to cancel? All entered information will be lost.")
                        .setPositiveButton("Yes", (dialogInterface, i) -> dialog.dismiss())
                        .setNegativeButton("No", null)
                        .create();

                cancelDialog.setOnShowListener(dialogInterface -> {
                    // Set text size and color for message
                    TextView messageView = cancelDialog.findViewById(android.R.id.message);
                    if (messageView != null) {
                        messageView.setTextSize(25f);
                    }

                    // Set text size for title
                    int titleId = LoginActivity.this.getResources().getIdentifier("alertTitle", "id", "android");
                    TextView titleView = cancelDialog.findViewById(titleId);
                    if (titleView != null) {
                        titleView.setTextSize(25f);
                    }

                    // Set button styles
                    Button positiveButton = cancelDialog.getButton(AlertDialog.BUTTON_POSITIVE);
                    Button negativeButton = cancelDialog.getButton(AlertDialog.BUTTON_NEGATIVE);

                    if (positiveButton != null) {
                        positiveButton.setTextSize(25f);
                        positiveButton.setTextColor(ContextCompat.getColor(LoginActivity.this, R.color.lavendar));
                    }

                    if (negativeButton != null) {
                        negativeButton.setTextSize(25f);
                        negativeButton.setTextColor(Color.RED);
                    }
                });

                cancelDialog.setCancelable(false);
                cancelDialog.show();

            } else {
                dialog.dismiss(); // No data entered, just close
            }
        });
        // Show dialog
        dialog.show();
    }
    private void showBrightnessCard() {
        brightnessCard.setVisibility(View.VISIBLE);
        brightnessOverlay.setVisibility(View.VISIBLE); // Enable overlay
    }

    private void hideBrightnessCard() {
        brightnessCard.setVisibility(View.GONE);
        brightnessOverlay.setVisibility(View.GONE); // Hide overlay
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            View v = getCurrentFocus();
            if (v != null) {
                int[] location = {0, 0};
                v.getLocationOnScreen(location);
                float x = event.getRawX() + v.getLeft() - location[0];
                float y = event.getRawY() + v.getTop() - location[1];

                if (x < 0 || x > v.getWidth() || y < 0 || y > v.getHeight()) {
                    // Hide the keyboard
                    hideKeyboard();
                }
            }
        }
        return super.dispatchTouchEvent(event);
    }


    private void hideKeyboard() {
        View view = getCurrentFocus(); // Get the currently focused view
        if (view != null) {
            InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
            if (imm != null) {
                imm.hideSoftInputFromWindow(view.getWindowToken(), InputMethodManager.HIDE_NOT_ALWAYS);
            }
        }
    }
    private void showForgotPasswordDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = this.getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_forgot_password, null);
        builder.setView(dialogView);

        // Set dialog title
//        builder.setTitle("Change Password");

        EditText usernameEditText = dialogView.findViewById(R.id.usernameEditText);
        EditText newPasswordEditText = dialogView.findViewById(R.id.newPasswordEditText);
        EditText confirmPasswordEditText = dialogView.findViewById(R.id.confirmPasswordEditText);
        EditText adminPasswordEditText = dialogView.findViewById(R.id.authPasswordEditText);
        Button resetButton = dialogView.findViewById(R.id.resetPasswordButton);
        Button cancelButton = dialogView.findViewById(R.id.cancelButton);


        AlertDialog dialog = builder.create();
        // Prevent dialog from being dismissed by outside touch
        dialog.setCancelable(false);
        dialog.setCanceledOnTouchOutside(false);
        dialog.show();
        DatabaseHelper db = new DatabaseHelper(this);
        final String ADMIN_PASSWORD = adminPassword;//"7thalaforreason";

        resetButton.setOnClickListener(v -> {
            String username = usernameEditText.getText().toString().trim();
            String newPassword = newPasswordEditText.getText().toString();
            String confirmPassword = confirmPasswordEditText.getText().toString();
            String adminPassword = adminPasswordEditText.getText().toString();

            if (username.isEmpty() || newPassword.isEmpty() || confirmPassword.isEmpty() || adminPassword.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!newPassword.equals(confirmPassword)) {
                Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!adminPassword.equals(ADMIN_PASSWORD)) {
                Toast.makeText(this, "Invalid admin password", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!db.UserExists(username)) {
                Toast.makeText(this, "Username does not exist", Toast.LENGTH_SHORT).show();
                return;
            }

            boolean success = db.updatePassword(username, newPassword);
            if (success) {
                Toast.makeText(this, "Password updated successfully", Toast.LENGTH_SHORT).show();
                dialog.dismiss();
            } else {
                Toast.makeText(this, "Failed to update password", Toast.LENGTH_SHORT).show();
            }
        });
        cancelButton.setOnClickListener(v -> dialog.dismiss());
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
    }

/*    @Override
    public void onDataReceived(String data) {

    }*/
}
