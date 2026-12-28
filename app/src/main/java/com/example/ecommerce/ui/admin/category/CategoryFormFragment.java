package com.example.ecommerce.ui.admin.category;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.example.ecommerce.R;
import com.example.ecommerce.databinding.FragmentAdminCategoryFormBinding;
import com.example.ecommerce.model.Category;
import com.example.ecommerce.ui.common.ConfirmDialog;
import com.example.ecommerce.util.Constants;
import com.example.ecommerce.util.Resource;
import com.example.ecommerce.viewmodel.AdminCategoryViewModel;

/** Form dùng chung vì danh mục và loại con đều có tên, mã và mô tả. */
public class CategoryFormFragment extends Fragment {

    private static final String STATE_FORM_FILLED = "formFilled";

    private FragmentAdminCategoryFormBinding binding;
    private AdminCategoryViewModel viewModel;
    @Nullable private String parentCategoryId;
    @Nullable private String itemId;
    private boolean formFilled;

    @NonNull
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentAdminCategoryFormBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        Bundle args = requireArguments();
        parentCategoryId = args.getString(Constants.ARG_CATEGORY_ID);
        itemId = args.getString(Constants.ARG_ADMIN_CATEGORY_ITEM_ID);
        formFilled = savedInstanceState != null && savedInstanceState.getBoolean(STATE_FORM_FILLED);
        viewModel = new ViewModelProvider(this).get(AdminCategoryViewModel.class);

        boolean editing = itemId != null;
        boolean editingType = parentCategoryId != null;
        String itemName = editingType ? "loại danh mục" : "danh mục";
        binding.toolbar.setTitle((editing ? "Sửa " : "Thêm ") + itemName);

        // Loại danh mục thuộc danh mục cha đã chọn từ màn danh sách.
        binding.parentCategoryLayout.setVisibility(editingType ? View.VISIBLE : View.GONE);
        if (editingType) {
            binding.parentCategoryInput.setText(args.getString(Constants.ARG_CATEGORY_NAME, "—"));
        }
        binding.nameLayout.setHint(getText(editingType
                ? R.string.admin_category_type_name : R.string.admin_category_name));
        binding.saveButton.setText(getText(editingType
                ? R.string.admin_category_save_type : R.string.admin_category_save));
        binding.deleteButton.setText(editingType
                ? R.string.admin_category_delete_type : R.string.admin_category_delete);

        binding.saveButton.setOnClickListener(v -> save());
        binding.deleteButton.setVisibility(editing ? View.VISIBLE : View.GONE);
        binding.deleteButton.setOnClickListener(v -> confirmDelete());
        viewModel.getActionResult().observe(getViewLifecycleOwner(), this::renderAction);

        if (!editing) {
            showForm();
        } else if (editingType) {
            viewModel.getCategoryType().observe(getViewLifecycleOwner(), this::renderType);
            if (viewModel.getCategoryType().getValue() == null) {
                loadItem();
            }
        } else {
            viewModel.getCategory().observe(getViewLifecycleOwner(), this::renderCategory);
            if (viewModel.getCategory().getValue() == null) {
                loadItem();
            }
        }
    }

    private void loadItem() {
        if (parentCategoryId == null) {
            viewModel.loadCategory(itemId);
        } else {
            viewModel.loadCategoryType(itemId);
        }
    }

    private void renderCategory(Resource<Category> result) {
        if (showLoadState(result) && result.data != null) {
            fillForm(result.data.getName(), result.data.getCode(), result.data.getDescription());
        }
    }

    private void renderType(Resource<Category.CategoryType> result) {
        if (showLoadState(result) && result.data != null) {
            fillForm(result.data.name, result.data.code, result.data.description);
        }
    }

    private boolean showLoadState(Resource<?> result) {
        binding.formContent.setVisibility(View.GONE);
        switch (result.status) {
            case LOADING:
                binding.stateView.showLoading();
                return false;
            case ERROR:
                binding.stateView.showProtectedError(this, result, v -> loadItem());
                return false;
            default:
                if (result.data == null) {
                    binding.stateView.showError("Không tìm thấy dữ liệu cần sửa.", v -> loadItem());
                    return false;
                }
                showForm();
                return true;
        }
    }

    private void fillForm(String name, String code, String description) {
        if (formFilled) {
            return;
        }
        binding.nameInput.setText(name);
        binding.codeInput.setText(code);
        binding.descriptionInput.setText(description);
        formFilled = true;
    }

    private void showForm() {
        binding.stateView.hide();
        binding.formContent.setVisibility(View.VISIBLE);
    }

    private void save() {
        String name = text(binding.nameInput.getText());
        String code = text(binding.codeInput.getText());
        String description = text(binding.descriptionInput.getText());
        boolean needsDescription = parentCategoryId == null && description.isEmpty();

        binding.nameLayout.setError(name.isEmpty() ? "Nhập tên." : null);
        binding.codeLayout.setError(code.isEmpty() ? "Nhập mã." : null);
        binding.descriptionLayout.setError(needsDescription ? "Nhập mô tả." : null);
        if (name.isEmpty() || code.isEmpty() || needsDescription) {
            return;
        }

        if (parentCategoryId == null) {
            viewModel.saveCategory(itemId, name, code, description);
        } else {
            viewModel.saveCategoryType(itemId, parentCategoryId, name, code, description);
        }
    }

    private void confirmDelete() {
        if (parentCategoryId == null) {
            ConfirmDialog.show(requireContext(), "Xóa danh mục?",
                    "Thao tác này xóa danh mục và các loại con nếu dữ liệu không còn được sử dụng.",
                    "Xóa", true, () -> viewModel.deleteCategory(itemId));
        } else {
            ConfirmDialog.show(requireContext(), "Xóa loại danh mục?",
                    "Loại này sẽ bị xóa nếu không còn sản phẩm sử dụng.",
                    "Xóa", true, () -> viewModel.deleteCategoryType(itemId));
        }
    }

    private void renderAction(@Nullable Resource<String> result) {
        if (result == null) {
            return;
        }
        boolean saving = result.status == Resource.Status.LOADING;
        binding.saveButton.setLoading(saving);
        binding.deleteButton.setEnabled(!saving);
        if (saving) {
            return;
        }
        viewModel.clearActionResult();
        if (result.status == Resource.Status.SUCCESS) {
            Toast.makeText(requireContext(), result.data, Toast.LENGTH_SHORT).show();
            NavHostFragment.findNavController(this).popBackStack();
        } else {
            Toast.makeText(requireContext(), result.message, Toast.LENGTH_LONG).show();
        }
    }

    private String text(@Nullable CharSequence value) {
        return value == null ? "" : value.toString().trim();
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
