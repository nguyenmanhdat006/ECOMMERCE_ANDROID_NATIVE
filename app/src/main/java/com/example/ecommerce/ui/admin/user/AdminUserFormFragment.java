package com.example.ecommerce.ui.admin.user;

import android.os.Bundle;
import android.util.Patterns;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.example.ecommerce.R;
import com.example.ecommerce.databinding.FragmentAdminUserFormBinding;
import com.example.ecommerce.model.AdminModels;
import com.example.ecommerce.model.User;
import com.example.ecommerce.ui.admin.AdminNav;
import com.example.ecommerce.util.Constants;
import com.example.ecommerce.util.Resource;
import com.example.ecommerce.viewmodel.AdminUserViewModel;

/** B7.2 Dùng cùng một form để tạo hoặc sửa người dùng. */
public class AdminUserFormFragment extends Fragment {

    private static final String STATE_FORM_FILLED = "formFilled";

    private FragmentAdminUserFormBinding binding;
    private AdminUserViewModel viewModel;
    @Nullable private String userId;
    private boolean formFilled;

    @NonNull
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentAdminUserFormBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        Bundle args = getArguments();
        userId = args == null ? null : args.getString(Constants.ARG_USER_ID);
        formFilled = savedInstanceState != null && savedInstanceState.getBoolean(STATE_FORM_FILLED);
        viewModel = new ViewModelProvider(this).get(AdminUserViewModel.class);

        boolean editing = userId != null;
        binding.toolbar.setTitle(getString(editing ? R.string.admin_user_edit : R.string.admin_user_add));
        binding.identity.getRoot().setVisibility(editing ? View.VISIBLE : View.GONE);
        binding.accountNote.setVisibility(editing ? View.GONE : View.VISIBLE);

        // Vai trò chỉ được chọn trong hai giá trị mà backend chấp nhận.
        String[] roles = {"USER", "ADMIN"};
        binding.roleInput.setAdapter(new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_dropdown_item_1line, roles));
        binding.roleInput.setText("USER", false);

        binding.saveButton.setOnClickListener(v -> saveUser());
        viewModel.getAction().observe(getViewLifecycleOwner(), this::renderAction);

        if (editing) {
            viewModel.getUser().observe(getViewLifecycleOwner(), this::renderUser);
            if (viewModel.getUser().getValue() == null) {
                viewModel.loadUser(userId);
            }
        } else {
            showForm();
        }
    }

    private void renderUser(Resource<User> result) {
        binding.formContent.setVisibility(View.GONE);
        switch (result.status) {
            case LOADING:
                binding.stateView.showLoading();
                break;
            case ERROR:
                binding.stateView.showProtectedError(this, result, v -> viewModel.loadUser(userId));
                break;
            case SUCCESS:
                if (result.data == null) {
                    binding.stateView.showError(getString(R.string.admin_user_not_found),
                            v -> viewModel.loadUser(userId));
                } else {
                    fillForm(result.data);
                    showForm();
                }
                break;
        }
    }

    private void fillForm(User user) {
        if (formFilled) {
            return;
        }
        String name = user.getFullName();
        if (name == null || name.trim().isEmpty()) name = user.email;
        String display = name == null ? "" : name.trim();
        int start = display.lastIndexOf(' ') + 1;
        binding.identity.initial.setText(display.isEmpty() ? "?" :
                display.substring(start, start + 1).toUpperCase(java.util.Locale.ROOT));
        binding.identity.profileName.setText(display);
        binding.identity.profileRole.setVisibility(View.VISIBLE);
        binding.identity.profileRole.setText(user.isAdmin() ? "Quản trị viên" : "Khách hàng");
        binding.lastNameInput.setText(user.lastName);
        binding.firstNameInput.setText(user.firstName);
        binding.emailInput.setText(user.email);
        binding.phoneInput.setText(user.phoneNumber);
        binding.roleInput.setText(user.isAdmin() ? "ADMIN" : "USER", false);
        binding.enabledSwitch.setChecked(Boolean.TRUE.equals(user.enabled));
        formFilled = true;
    }

    private void showForm() {
        binding.stateView.hide();
        binding.formContent.setVisibility(View.VISIBLE);
    }

    private void saveUser() {
        String email = readText(binding.emailInput.getText());
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.emailLayout.setError(getString(R.string.admin_user_invalid_email));
            binding.emailInput.requestFocus();
            return;
        }
        binding.emailLayout.setError(null);

        AdminModels.UserRequest request = new AdminModels.UserRequest();
        request.lastName = readText(binding.lastNameInput.getText());
        request.firstName = readText(binding.firstNameInput.getText());
        request.email = email;
        request.phoneNumber = readText(binding.phoneInput.getText());
        request.role = "ADMIN".equals(readText(binding.roleInput.getText())) ? "ADMIN" : "USER";
        request.enabled = binding.enabledSwitch.isChecked();
        viewModel.saveUser(userId, request);
    }

    private void renderAction(@Nullable Resource<Void> result) {
        if (result == null) {
            return;
        }
        if (result.httpStatus == 401) {
            binding.formContent.setVisibility(View.GONE);
            binding.stateView.showLoginAgain(this);
            return;
        }
        boolean saving = result.status == Resource.Status.LOADING;
        binding.saveButton.setLoading(saving);
        if (saving) {
            return;
        }
        viewModel.clearAction();
        if (result.status == Resource.Status.SUCCESS) {
            Toast.makeText(requireContext(), R.string.admin_user_saved, Toast.LENGTH_SHORT).show();
            NavHostFragment.findNavController(this).popBackStack();
        } else {
            Toast.makeText(requireContext(), result.message, Toast.LENGTH_LONG).show();
        }
    }

    private String readText(@Nullable CharSequence text) {
        return text == null ? "" : text.toString().trim();
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean(STATE_FORM_FILLED, formFilled);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
