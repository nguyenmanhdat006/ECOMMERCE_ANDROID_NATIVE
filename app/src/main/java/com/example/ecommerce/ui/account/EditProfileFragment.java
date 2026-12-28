package com.example.ecommerce.ui.account;

import com.example.ecommerce.ui.common.StateView;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavOptions;
import androidx.navigation.fragment.NavHostFragment;

import com.example.ecommerce.R;
import com.example.ecommerce.ui.common.AppNotice;
import com.example.ecommerce.databinding.FragmentEditProfileBinding;
import com.example.ecommerce.model.AuthModels;
import com.example.ecommerce.model.User;
import com.example.ecommerce.util.Resource;
import com.example.ecommerce.util.SessionManager;
import com.example.ecommerce.viewmodel.ProfileViewModel;

public class EditProfileFragment extends Fragment {
    private FragmentEditProfileBinding binding;
    private ProfileViewModel viewModel;

    @NonNull
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentEditProfileBinding.inflate(inflater, container, false);
        return StateView.protect(this, binding.getRoot());
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        User user = SessionManager.getUser();
        if (user == null || !SessionManager.isLoggedIn()) {
            if (!Boolean.TRUE.equals(SessionManager.expired().getValue())) {
                NavHostFragment.findNavController(this).popBackStack();
            }
            return;
        }
        viewModel = new ViewModelProvider(this).get(ProfileViewModel.class);
        String name = user.getFullName();
        binding.identity.profileName.setText(name);
        binding.identity.profileRole.setVisibility(user.isAdmin() ? View.VISIBLE : View.GONE);
        String display = name == null ? "" : name.trim();
        int start = display.lastIndexOf(' ') + 1;
        binding.identity.initial.setText(display.isEmpty() ? "?" : display.substring(start, start + 1).toUpperCase(java.util.Locale.ROOT));
        binding.emailValue.setText(user.email);
        binding.lastNameInput.setText(user.lastName);
        binding.firstNameInput.setText(user.firstName);
        binding.phoneInput.setText(user.phoneNumber);
        binding.cancelButton.setOnClickListener(v -> NavHostFragment.findNavController(this).popBackStack());
        binding.saveButton.setOnClickListener(v -> save());
        viewModel.getSaveResult().observe(getViewLifecycleOwner(), this::render);
    }

    private void save() {
        AuthModels.ProfileRequest request = new AuthModels.ProfileRequest();
        request.firstName = binding.firstNameInput.getText().toString().trim();
        request.lastName = binding.lastNameInput.getText().toString().trim();
        request.phoneNumber = binding.phoneInput.getText().toString().replaceAll("[ .()-]", "");

        binding.firstNameLayout.setError(null);
        binding.phoneLayout.setError(null);
        if (request.firstName.isEmpty() && request.lastName.isEmpty()) {
            binding.firstNameLayout.setError(getString(R.string.profile_name_required));
            binding.firstNameInput.requestFocus();
            return;
        }
        if (!request.phoneNumber.isEmpty() && !request.phoneNumber.matches("\\+?[0-9]{9,15}")) {
            binding.phoneLayout.setError(getString(R.string.profile_phone_invalid));
            binding.phoneInput.requestFocus();
            return;
        }
        viewModel.save(request);
    }

    private void render(Resource<Void> result) {
        boolean saving = result.status == Resource.Status.LOADING;
        binding.saveButton.setLoading(saving);
        binding.cancelButton.setEnabled(!saving);
        binding.firstNameLayout.setEnabled(!saving);
        binding.lastNameLayout.setEnabled(!saving);
        binding.phoneLayout.setEnabled(!saving);
        binding.errorText.setVisibility(View.GONE);
        if (result.status == Resource.Status.SUCCESS) {
            AppNotice.success(this, getString(R.string.profile_saved));
            NavHostFragment.findNavController(this).popBackStack();
        } else if (result.status == Resource.Status.ERROR) {
            binding.errorText.setVisibility(View.VISIBLE);
            if (result.httpStatus == 401) {
                binding.errorText.setText(R.string.profile_login_required);
                binding.saveButton.setText(getString(R.string.login_again));
                binding.saveButton.setOnClickListener(v -> loginAgain());
            } else {
                binding.errorText.setText(result.message);
            }
        }
    }

    private void loginAgain() {
        NavOptions options = new NavOptions.Builder().setPopUpTo(R.id.accountInfoFragment, true).build();
        NavHostFragment.findNavController(this).navigate(R.id.loginFragment, null, options);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
