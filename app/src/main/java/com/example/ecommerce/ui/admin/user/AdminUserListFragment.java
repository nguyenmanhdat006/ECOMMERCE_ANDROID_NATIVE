package com.example.ecommerce.ui.admin.user;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.ecommerce.R;
import com.example.ecommerce.databinding.FragmentAdminUserListBinding;
import com.example.ecommerce.model.User;
import com.example.ecommerce.ui.admin.AdminNav;
import com.example.ecommerce.util.Constants;
import com.example.ecommerce.util.Resource;
import com.example.ecommerce.util.SearchText;
import com.example.ecommerce.viewmodel.AdminUserViewModel;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** B7.1 Danh sách người dùng. */
public class AdminUserListFragment extends Fragment {

    private FragmentAdminUserListBinding binding;
    private AdminUserViewModel viewModel;
    private AdminUserAdapter adapter;
    @Nullable private List<User> loadedUsers;

    @NonNull
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentAdminUserListBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        viewModel = new ViewModelProvider(this).get(AdminUserViewModel.class);
        adapter = new AdminUserAdapter(this::openDetails);
        binding.userList.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.userList.setAdapter(adapter);
        if (Constants.USE_MOCK_DATA) {
            binding.searchHeader.setVisibility(View.GONE);
        } else {
            binding.addButton.setVisibility(View.VISIBLE);
            binding.addButton.setOnClickListener(v ->
                    NavHostFragment.findNavController(this).navigate(R.id.adminUserFormFragment));
        }

        binding.toolbar.setTitle("Người dùng");
        binding.roles.setOnCheckedStateChangeListener((group, ids) -> filterUsers());
        binding.searchHeader.setFilterVisible(false);
        binding.searchHeader.setHint(getText(R.string.admin_user_search_hint));
        binding.searchHeader.setOnQueryChangeListener(query -> filterUsers());
        viewModel.getUsers().observe(getViewLifecycleOwner(), this::renderUsers);
    }

    @Override
    public void onResume() {
        super.onResume();
        // Tải lại khi quay về để hiện người dùng mới hoặc trạng thái vừa thay đổi.
        if (Constants.USE_MOCK_DATA) {
            binding.stateView.showEmpty(getString(R.string.admin_user_requires_backend));
        } else {
            viewModel.loadUsers();
        }
    }

    private void renderUsers(Resource<List<User>> result) {
        loadedUsers = null;
        binding.userList.setVisibility(View.GONE);
        switch (result.status) {
            case LOADING:
                binding.stateView.showLoading();
                break;
            case ERROR:
                if (result.httpStatus == 401) {
                    binding.addButton.setVisibility(View.GONE);
                }
                binding.stateView.showProtectedError(this, result, v -> viewModel.loadUsers());
                break;
            case SUCCESS:
                loadedUsers = result.data == null ? Collections.emptyList() : result.data;
                filterUsers();
                break;
        }
    }

    private void filterUsers() {
        if (loadedUsers == null) {
            return; // Đang tải hoặc đang hiển thị lỗi API.
        }
        String keyword = SearchText.normalize(binding.searchHeader.getQuery());
        List<User> matches = new ArrayList<>();
        for (User user : loadedUsers) {
            boolean shipper = "SHIPPER".equalsIgnoreCase(user.role);
            if (binding.filterAdmin.isChecked() && !user.isAdmin()) continue;
            if (binding.filterShipper.isChecked() && !shipper) continue;
            if (binding.filterCustomer.isChecked() && (user.isAdmin() || shipper)) continue;
            if (SearchText.matches(keyword, user.getFullName(), user.email, user.phoneNumber)) {
                matches.add(user);
            }
        }

        binding.toolbar.setTitle("Người dùng (" + matches.size() + ")");
        adapter.showUsers(matches);
        if (matches.isEmpty()) {
            binding.userList.setVisibility(View.GONE);
            int message = loadedUsers.isEmpty() ? R.string.admin_user_empty : R.string.admin_search_no_results;
            binding.stateView.showEmpty(getString(message));
        } else {
            binding.stateView.hide();
            binding.userList.setVisibility(View.VISIBLE);
        }
    }

    private void openDetails(User user) {
        Bundle args = new Bundle();
        args.putString(Constants.ARG_USER_ID, user.id);
        NavHostFragment.findNavController(this).navigate(R.id.adminUserDetailFragment, args);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
