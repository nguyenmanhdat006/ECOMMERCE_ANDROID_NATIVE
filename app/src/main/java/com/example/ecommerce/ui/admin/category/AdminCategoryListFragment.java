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
import com.example.ecommerce.util.SearchText;
import com.example.ecommerce.viewmodel.AdminCategoryViewModel;

import java.util.ArrayList;
import java.util.List;

/** Có categoryId thì hiện các loại con. Nếu chưa chọn cha thì hiện toàn bộ danh mục. */
public class AdminCategoryListFragment extends Fragment {

    private FragmentAdminCategoryListBinding binding;
    private AdminCategoryViewModel viewModel;
    private AdminCategoryAdapter adapter;
    @Nullable private List<AdminCategoryAdapter.Row> loadedRows;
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
        binding.toolbar.setTitle(showTypes ? "Loại danh mục" : "Danh mục");
        binding.toolbar.setSubtitle(parentCategoryName);
        if (Constants.USE_MOCK_DATA) {
            binding.searchHeader.setVisibility(View.GONE);
        } else {
            int addLabel = showTypes ? R.string.admin_category_add_type : R.string.admin_category_add;
            binding.addButton.setText(showTypes ? "Thêm loại" : "Thêm danh mục");
            binding.addButton.setVisibility(View.VISIBLE);
            binding.addButton.setOnClickListener(v -> openForm(null));
        }

        binding.searchHeader.setFilterVisible(false);
        binding.searchHeader.setHint(getText(R.string.admin_category_search_hint));
        binding.searchHeader.setOnQueryChangeListener(query -> filterRows());

        adapter = new AdminCategoryAdapter(row -> openForm(row.id),
                showTypes ? null : this::openTypes, this::openTypeForm);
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
                rows.get(rows.size() - 1).types = category.getCategoryTypes();
            }
        }
        loadedRows = rows;
        filterRows();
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
        loadedRows = rows;
        filterRows();
    }

    private boolean showLoadState(Resource<?> result) {
        loadedRows = null;
        binding.categoryList.setVisibility(View.GONE);
        switch (result.status) {
            case LOADING:
                binding.stateView.showLoading();
                return false;
            case ERROR:
                binding.stateView.showProtectedError(this, result, v -> reload());
                return false;
            default:
                return true;
        }
    }

    private void filterRows() {
        if (loadedRows == null) {
            return; // Đang tải hoặc đang hiển thị lỗi API.
        }
        String keyword = SearchText.normalize(binding.searchHeader.getQuery());
        List<AdminCategoryAdapter.Row> matches = new ArrayList<>();
        for (AdminCategoryAdapter.Row row : loadedRows) {
            if (SearchText.matches(keyword, row.name, row.code)) {
                matches.add(row);
            }
        }

        adapter.showRows(matches);
        if (matches.isEmpty()) {
            binding.categoryList.setVisibility(View.GONE);
            String emptyMessage = parentCategoryId == null
                    ? "Chưa có danh mục nào." : "Chưa có loại danh mục nào.";
            binding.stateView.showEmpty(loadedRows.isEmpty()
                    ? emptyMessage : getString(R.string.admin_search_no_results));
        } else {
            binding.stateView.hide();
            binding.categoryList.setVisibility(View.VISIBLE);
        }
    }

    private void openTypeForm(AdminCategoryAdapter.Row category, @Nullable String typeId) {
        Bundle args = new Bundle();
        args.putString(Constants.ARG_CATEGORY_ID, category.id);
        args.putString(Constants.ARG_CATEGORY_NAME, category.name);
        args.putString(Constants.ARG_ADMIN_CATEGORY_ITEM_ID, typeId);
        NavHostFragment.findNavController(this).navigate(R.id.adminCategoryTypeFormFragment, args);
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
