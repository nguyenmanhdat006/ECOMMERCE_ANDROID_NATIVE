package com.example.ecommerce.ui.admin.category;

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
import com.example.ecommerce.databinding.FragmentAdminCategoryListBinding;
import com.example.ecommerce.model.Category;
import com.example.ecommerce.util.Constants;
import com.example.ecommerce.util.Resource;
import com.example.ecommerce.viewmodel.AdminCategoryViewModel;

import java.util.ArrayList;
import java.util.List;

/** Có categoryId thì hiện các loại con. Nếu chưa chọn cha thì hiện toàn bộ danh mục. */
public class AdminCategoryListFragment extends Fragment {

    private FragmentAdminCategoryListBinding binding;
    private AdminCategoryViewModel viewModel;
    private AdminCategoryAdapter adapter;
    @Nullable private String parentCategoryId;
    @Nullable private String parentCategoryName;

    @NonNull
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentAdminCategoryListBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        Bundle args = getArguments();
        parentCategoryId = args == null ? null : args.getString(Constants.ARG_CATEGORY_ID);
        parentCategoryName = args == null ? null : args.getString(Constants.ARG_CATEGORY_NAME);
        viewModel = new ViewModelProvider(this).get(AdminCategoryViewModel.class);

        boolean showTypes = parentCategoryId != null;
        binding.toolbar.setTitle(showTypes ? "Loại danh mục" : "Quản lý danh mục");
        binding.toolbar.setSubtitle(parentCategoryName);
        binding.addBar.setVisibility(Constants.USE_MOCK_DATA ? View.GONE : View.VISIBLE);
        binding.addButton.setText(showTypes ? R.string.admin_category_add_type : R.string.admin_category_add);
        binding.addButton.setOnClickListener(v -> openForm(null));

        adapter = new AdminCategoryAdapter(row -> openForm(row.id), showTypes ? null : this::openTypes);
        binding.categoryList.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.categoryList.setAdapter(adapter);

        if (showTypes) {
            viewModel.getCategory().observe(getViewLifecycleOwner(), this::renderTypes);
        } else {
            viewModel.getCategories().observe(getViewLifecycleOwner(), this::renderCategories);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        // Khi quay về từ form, tải lại để thấy ngay dữ liệu vừa lưu hoặc xóa.
        reload();
    }

    private void reload() {
        if (Constants.USE_MOCK_DATA) {
            binding.stateView.showEmpty("Bật backend thật để quản lý danh mục.");
            return;
        }
        if (parentCategoryId == null) {
            viewModel.loadCategories();
        } else {
            viewModel.loadCategory(parentCategoryId);
        }
    }

    private void renderCategories(Resource<List<Category>> result) {
        if (!showLoadState(result)) {
            return;
        }
        List<AdminCategoryAdapter.Row> rows = new ArrayList<>();
        if (result.data != null) {
            for (Category category : result.data) {
                rows.add(new AdminCategoryAdapter.Row(category.getId(), category.getName(),
                        category.getCode(), category.getDescription()));
            }
        }
        showRows(rows, "Chưa có danh mục nào.");
    }

    private void renderTypes(Resource<Category> result) {
        if (!showLoadState(result)) {
            return;
        }
        if (result.data == null) {
            binding.stateView.showError("Không tìm thấy danh mục cha.", v -> reload());
            return;
        }
        List<AdminCategoryAdapter.Row> rows = new ArrayList<>();
        for (Category.CategoryType type : result.data.getCategoryTypes()) {
            rows.add(new AdminCategoryAdapter.Row(type.id, type.name, type.code, type.description));
        }
        parentCategoryName = result.data.getName();
        binding.toolbar.setSubtitle(parentCategoryName);
        showRows(rows, "Chưa có loại danh mục nào.");
    }

    private boolean showLoadState(Resource<?> result) {
        binding.categoryList.setVisibility(View.GONE);
        switch (result.status) {
            case LOADING:
                binding.stateView.showLoading();
                return false;
            case ERROR:
                binding.stateView.showError(result.message, v -> reload());
                return false;
            default:
                return true;
        }
    }

    private void showRows(List<AdminCategoryAdapter.Row> rows, String emptyMessage) {
        adapter.showRows(rows);
        if (rows.isEmpty()) {
            binding.stateView.showEmpty(emptyMessage);
        } else {
            binding.stateView.hide();
            binding.categoryList.setVisibility(View.VISIBLE);
        }
    }

    private void openTypes(AdminCategoryAdapter.Row row) {
        Bundle args = new Bundle();
        args.putString(Constants.ARG_CATEGORY_ID, row.id);
        args.putString(Constants.ARG_CATEGORY_NAME, row.name);
        NavHostFragment.findNavController(this).navigate(R.id.adminCategoryTypesFragment, args);
    }

    private void openForm(@Nullable String itemId) {
        Bundle args = new Bundle();
        args.putString(Constants.ARG_ADMIN_CATEGORY_ITEM_ID, itemId);
        if (parentCategoryId == null) {
            NavHostFragment.findNavController(this).navigate(R.id.adminCategoryFormFragment, args);
        } else {
            args.putString(Constants.ARG_CATEGORY_ID, parentCategoryId);
            args.putString(Constants.ARG_CATEGORY_NAME, parentCategoryName);
            NavHostFragment.findNavController(this).navigate(R.id.adminCategoryTypeFormFragment, args);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
