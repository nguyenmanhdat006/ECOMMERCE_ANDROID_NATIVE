package com.example.ecommerce.ui.address;

import com.example.ecommerce.ui.common.StateView;
import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Geocoder;
import android.location.Location;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.location.LocationManagerCompat;
import androidx.core.os.CancellationSignal;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.example.ecommerce.R;
import com.example.ecommerce.ui.common.AppNotice;
import com.example.ecommerce.databinding.FragmentAddressFormBinding;
import com.example.ecommerce.model.Address;
import com.example.ecommerce.ui.common.ConfirmDialog;
import com.example.ecommerce.util.CheckoutSession;
import com.example.ecommerce.util.Constants;
import com.example.ecommerce.util.Resource;
import com.example.ecommerce.viewmodel.AddressViewModel;
import com.google.android.material.textfield.TextInputLayout;
import com.google.gson.Gson;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;







public class AddressFormFragment extends Fragment {

    private static final String[] LOCATION_PERMISSIONS = {
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
    };

    private FragmentAddressFormBinding binding;
    private AddressViewModel viewModel;
    private Address editing;

    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private CancellationSignal locationCancel;


    private final ActivityResultLauncher<String[]> permissionLauncher = registerForActivityResult(
            new ActivityResultContracts.RequestMultiplePermissions(), this::onPermissionResult);

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentAddressFormBinding.inflate(inflater, container, false);
        return StateView.protect(this, binding.getRoot());
    }

    private boolean isCompany = false;

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        viewModel = new ViewModelProvider(this).get(AddressViewModel.class);

        setupTypeToggle();


        String json = (getArguments() == null) ? null : getArguments().getString(Constants.ARG_ADDRESS_JSON);
        if (json != null) {
            editing = new Gson().fromJson(json, Address.class);
            fillFields(editing);
            binding.toolbar.setTitle("Sửa địa chỉ");
        } else {
            binding.toolbar.setTitle("Thêm địa chỉ mới");
        }

        binding.saveButton.setOnClickListener(v -> submit());
        binding.useLocationButton.setOnClickListener(v -> onUseLocationClicked());
        viewModel.getSaveResult().observe(getViewLifecycleOwner(), this::render);
    }

    private void setupTypeToggle() {
        binding.typeHomeButton.setOnClickListener(v -> selectType(false));
        binding.typeCompanyButton.setOnClickListener(v -> selectType(true));
    }

    private void selectType(boolean company) {
        isCompany = company;
        if (company) {
            binding.typeCompanyButton.setStrokeWidth(0);
            binding.typeCompanyButton.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.primary));
            binding.typeCompanyButton.setTextColor(ContextCompat.getColor(requireContext(), R.color.white));

            binding.typeHomeButton.setStrokeWidth((int) (1 * getResources().getDisplayMetrics().density));
            binding.typeHomeButton.setStrokeColor(android.content.res.ColorStateList.valueOf(ContextCompat.getColor(requireContext(), R.color.stroke)));
            binding.typeHomeButton.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.white));
            binding.typeHomeButton.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_primary));
        } else {
            binding.typeHomeButton.setStrokeWidth(0);
            binding.typeHomeButton.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.primary));
            binding.typeHomeButton.setTextColor(ContextCompat.getColor(requireContext(), R.color.white));

            binding.typeCompanyButton.setStrokeWidth((int) (1 * getResources().getDisplayMetrics().density));
            binding.typeCompanyButton.setStrokeColor(android.content.res.ColorStateList.valueOf(ContextCompat.getColor(requireContext(), R.color.stroke)));
            binding.typeCompanyButton.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.white));
            binding.typeCompanyButton.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_primary));
        }
    }

    private void fillFields(Address address) {
        binding.nameInput.setText(address.name);
        binding.phoneInput.setText(address.phoneNumber);
        binding.streetInput.setText(address.street);
        binding.stateInput.setText(address.state);
        binding.cityInput.setText(address.city);
        binding.zipInput.setText(address.zipCode);
        if ("Công ty".equalsIgnoreCase(address.name)) {
            selectType(true);
        } else {
            selectType(false);
        }
    }




    private void onUseLocationClicked() {
        if (hasLocationPermission()) {
            checkLocationEnabled();
        } else {
            permissionLauncher.launch(LOCATION_PERMISSIONS);
        }
    }

    private boolean hasLocationPermission() {
        for (String permission : LOCATION_PERMISSIONS) {
            if (ContextCompat.checkSelfPermission(requireContext(), permission) == PackageManager.PERMISSION_GRANTED) {
                return true;
            }
        }
        return false;
    }

    private void onPermissionResult(Map<String, Boolean> result) {
        if (binding == null) {
            return;
        }
        if (hasLocationPermission()) {
            checkLocationEnabled();
        } else if (shouldShowRequestPermissionRationale(Manifest.permission.ACCESS_FINE_LOCATION)) {

            AppNotice.error(this, getString(R.string.location_permission_denied));
        } else {

            ConfirmDialog.show(requireContext(), getString(R.string.location_permission_title),
                    getString(R.string.location_permission_message), getString(R.string.open_settings), false,
                    () -> startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                            Uri.fromParts("package", requireContext().getPackageName(), null))));
        }
    }


    private void checkLocationEnabled() {
        LocationManager manager = ContextCompat.getSystemService(requireContext(), LocationManager.class);
        if (manager == null || !LocationManagerCompat.isLocationEnabled(manager)) {
            ConfirmDialog.show(requireContext(), getString(R.string.location_off_title),
                    getString(R.string.location_off_message), getString(R.string.open_settings), false,
                    () -> startActivity(new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)));
            return;
        }
        fetchLocation(manager);
    }


    private void fetchLocation(LocationManager manager) {
        setLocating(true);
        List<String> providers = new ArrayList<>();
        for (String provider : new String[]{LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER}) {
            if (manager.isProviderEnabled(provider)) {
                providers.add(provider);
            }
        }
        locationCancel = new CancellationSignal();
        requestFrom(manager, providers, 0);
    }

    @SuppressLint("MissingPermission")
    private void requestFrom(LocationManager manager, List<String> providers, int index) {
        if (index >= providers.size()) {
            Location last = lastKnownLocation(manager, providers);
            if (last != null) {
                reverseGeocode(last);
            } else {
                setLocating(false);
                AppNotice.error(this, getString(R.string.location_failed));
            }
            return;
        }
        LocationManagerCompat.getCurrentLocation(manager, providers.get(index), locationCancel,
                ContextCompat.getMainExecutor(requireContext()), location -> {
                    if (binding == null) {
                        return;
                    }
                    if (location != null) {
                        reverseGeocode(location);
                    } else {
                        requestFrom(manager, providers, index + 1);
                    }
                });
    }

    @SuppressLint("MissingPermission")
    @Nullable
    private Location lastKnownLocation(LocationManager manager, List<String> providers) {
        Location best = null;
        for (String provider : providers) {
            Location location = manager.getLastKnownLocation(provider);
            if (location != null && (best == null || location.getTime() > best.getTime())) {
                best = location;
            }
        }
        return best;
    }


    private void reverseGeocode(Location location) {
        final android.content.Context appContext = requireContext().getApplicationContext();
        final double latitude = location.getLatitude();
        final double longitude = location.getLongitude();
        new Thread(() -> {
            List<android.location.Address> results = null;
            try {
                if (Geocoder.isPresent()) {
                    results = new Geocoder(appContext, new Locale("vi", "VN")).getFromLocation(latitude, longitude, 1);
                }
            } catch (IOException | IllegalArgumentException ignored) {

            }
            final android.location.Address found = (results == null || results.isEmpty()) ? null : results.get(0);
            mainHandler.post(() -> onGeocoded(found));
        }).start();
    }

    private void onGeocoded(@Nullable android.location.Address found) {
        if (binding == null) {
            return;
        }
        setLocating(false);
        if (found == null) {
            AppNotice.error(this, getString(R.string.location_no_address));
            return;
        }

        setIfPresent(binding.streetInput, streetOf(found));
        setIfPresent(binding.stateInput, firstNonEmpty(found.getSubAdminArea(), found.getSubLocality()));
        setIfPresent(binding.cityInput, firstNonEmpty(found.getLocality(), found.getAdminArea()));
        setIfPresent(binding.zipInput, found.getPostalCode());
        binding.streetLayout.setError(null);
        binding.stateLayout.setError(null);
        binding.cityLayout.setError(null);
        binding.zipLayout.setError(null);
        AppNotice.success(this, getString(R.string.location_filled));
    }


    private String streetOf(android.location.Address a) {
        String number = a.getSubThoroughfare() == null ? "" : a.getSubThoroughfare();
        String road = a.getThoroughfare() == null ? "" : a.getThoroughfare();
        String street = (number + " " + road).trim();
        if (street.isEmpty() && a.getMaxAddressLineIndex() >= 0 && a.getAddressLine(0) != null) {
            street = a.getAddressLine(0).split(",")[0].trim();
        }
        return street;
    }

    @Nullable
    private String firstNonEmpty(@Nullable String first, @Nullable String second) {
        if (first != null && !first.trim().isEmpty()) {
            return first.trim();
        }
        return (second != null && !second.trim().isEmpty()) ? second.trim() : null;
    }

    private void setIfPresent(android.widget.EditText input, @Nullable String value) {
        if (value != null && !value.trim().isEmpty()) {
            input.setText(value.trim());
        }
    }


    private void setLocating(boolean locating) {
        binding.useLocationButton.setEnabled(!locating);
        binding.locationText.setText(locating ? R.string.location_loading : R.string.location_use);
    }

    private void toast(String text) {
        if (getView() == null) {
            Toast.makeText(requireContext(), text, Toast.LENGTH_LONG).show();
            return;
        }
        com.google.android.material.snackbar.Snackbar snackbar =
                com.google.android.material.snackbar.Snackbar.make(getView(), text, com.google.android.material.snackbar.Snackbar.LENGTH_LONG);
        View snackbarView = snackbar.getView();
        snackbarView.setBackgroundResource(R.drawable.bg_card);
        snackbarView.setBackgroundTintList(null);
        android.widget.TextView textView = snackbarView.findViewById(com.google.android.material.R.id.snackbar_text);
        if (textView != null) {
            textView.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_primary));
            textView.setTextSize(13);
            textView.setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_location, 0, 0, 0);
            textView.setCompoundDrawablePadding((int) (8 * getResources().getDisplayMetrics().density));
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
                textView.setCompoundDrawableTintList(android.content.res.ColorStateList.valueOf(ContextCompat.getColor(requireContext(), R.color.primary)));
            }
        }
        snackbar.show();
    }



    private void submit() {
        Address address = new Address();
        address.id = (editing == null) ? null : editing.id;
        String typedName = binding.nameInput.getText().toString().trim();
        if (typedName.isEmpty()) {
            typedName = isCompany ? "Công ty" : "Nhà riêng";
        }
        address.name = typedName;
        address.phoneNumber = binding.phoneInput.getText().toString().trim();
        address.street = binding.streetInput.getText().toString().trim();
        address.state = binding.stateInput.getText().toString().trim();
        address.city = binding.cityInput.getText().toString().trim();
        address.zipCode = binding.zipInput.getText().toString().trim();


        boolean valid = true;
        valid &= requireNotEmpty(binding.nameLayout, address.name);
        valid &= requireNotEmpty(binding.phoneLayout, address.phoneNumber);
        valid &= requireNotEmpty(binding.streetLayout, address.street);
        valid &= requireNotEmpty(binding.stateLayout, address.state);
        valid &= requireNotEmpty(binding.cityLayout, address.city);
        if (valid) {
            if (binding.defaultSwitch.isChecked()) {
                CheckoutSession.setSelectedAddress(address);
            }
            viewModel.save(address);
        }
    }


    private boolean requireNotEmpty(TextInputLayout layout, String value) {
        if (value.isEmpty()) {
            layout.setError("Không được để trống");
            return false;
        }
        layout.setError(null);
        return true;
    }

    private void render(Resource<Address> result) {
        if (result == null) {
            return;
        }
        switch (result.status) {
            case LOADING:
                binding.saveButton.setLoading(true);
                binding.errorText.setVisibility(View.GONE);
                break;
            case ERROR:
                binding.saveButton.setLoading(false);
                binding.errorText.setText(result.message);
                binding.errorText.setVisibility(View.VISIBLE);
                viewModel.clearSaveResult();
                break;
            case SUCCESS:
                binding.saveButton.setLoading(false);
                viewModel.clearSaveResult();

                Address selected = CheckoutSession.getSelectedAddress();
                if (editing != null && selected != null && editing.id.equals(selected.id)) {
                    CheckoutSession.setSelectedAddress(result.data);
                }
                NavHostFragment.findNavController(this).popBackStack();
                break;
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (locationCancel != null) {
            locationCancel.cancel();
        }
        binding = null;
    }
}
