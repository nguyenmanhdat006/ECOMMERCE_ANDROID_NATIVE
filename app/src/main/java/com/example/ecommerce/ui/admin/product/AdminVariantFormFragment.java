package com.example.ecommerce.ui.admin.product;

import com.example.ecommerce.ui.common.StateView;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.ecommerce.databinding.FragmentAdminVariantFormBinding;
import com.example.ecommerce.model.Product;
import com.example.ecommerce.model.ProductVariant;
import com.example.ecommerce.ui.admin.AdminNav;
import com.example.ecommerce.ui.common.ConfirmDialog;
import com.example.ecommerce.util.Constants;
import com.example.ecommerce.util.Resource;
import com.example.ecommerce.viewmodel.AdminProductViewModel;

// B4.5 Thêm, sửa biến thể (Admin): màu, size, số lượng tồn kho.
// Thứ tự trong file: dựng màn hình → chuẩn bị giao diện → nhận dữ liệu → người dùng bấm.
public class AdminVariantFormFragment extends Fragment {

    private FragmentAdminVariantFormBinding binding;
    private AdminProductViewModel viewModel;
    private String productId;
    @Nullable private String variantId;
    private boolean isEditing;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentAdminVariantFormBinding.inflate(inflater, container, false);
        return StateView.protect(this, binding.getRoot());
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        productId = requireArguments().getString(Constants.ARG_PRODUCT_ID);
        variantId = requireArguments().getString(Constants.ARG_VARIANT_ID);
        isEditing = variantId != null;
        viewModel = new ViewModelProvider(this).get(AdminProductViewModel.class);

        setupScreen();
        viewModel.getActionResult().observe(getViewLifecycleOwner(), result -> showActionResult(result));

        // Sửa: tải sản phẩm để lấy thông tin biến thể đang sửa
        if (isEditing) {
            viewModel.getProduct().observe(getViewLifecycleOwner(), resource -> showProduct(resource));
            viewModel.loadProduct(productId);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private void setupScreen() {
        if (isEditing) {
            binding.toolbar.setTitle("Sửa biến thể");
            binding.deleteButton.setVisibility(View.VISIBLE);
        } else {
            binding.toolbar.setTitle("Thêm biến thể");
            binding.deleteButton.setVisibility(View.GONE);
        }
        binding.saveButton.setOnClickListener(v -> save());
        binding.deleteButton.setOnClickListener(v -> confirmDelete());
    }

    private void showProduct(Resource<Product> resource) {
        if (resource.status == Resource.Status.ERROR) {
            Toast.makeText(requireContext(), resource.message, Toast.LENGTH_SHORT).show();
            return;
        }
        if (resource.status != Resource.Status.SUCCESS) {
            return;
        }
        for (ProductVariant variant : resource.data.getVariants()) {
            if (variant.getId().equals(variantId)) {
                fillForm(variant);
                return;
            }
        }
    }

    private void fillForm(ProductVariant variant) {
        binding.colorInput.setText(variant.getColor());
        binding.sizeInput.setText(variant.getSize());
        binding.stockInput.setText(String.valueOf(variant.getStockQuantity()));
    }

    // Kiểm tra cả 3 ô đều đã nhập rồi gửi lên
    private void save() {
        boolean colorOk = checkRequired(binding.colorInput, binding.colorLayout, "Nhập màu");
        boolean sizeOk = checkRequired(binding.sizeInput, binding.sizeLayout, "Nhập size");
        boolean stockOk = checkRequired(binding.stockInput, binding.stockLayout, "Nhập số lượng");
        if (!colorOk || !sizeOk || !stockOk) {
            return;
        }

        int stock;
        try {
            stock = Integer.parseInt(text(binding.stockInput));
        } catch (NumberFormatException e) {
            binding.stockLayout.setError("Số lượng không hợp lệ");
            return;
        }
        viewModel.saveVariant(productId, variantId, text(binding.colorInput), text(binding.sizeInput), stock);
    }

    private void showActionResult(@Nullable Resource<String> result) {
        if (result == null) {
            return;
        }
        switch (result.status) {
            case LOADING:
                binding.saveButton.setLoading(true);
                binding.deleteButton.setEnabled(false);
                break;
            case SUCCESS:
                viewModel.clearActionResult();
                Toast.makeText(requireContext(), result.data, Toast.LENGTH_SHORT).show();
                AdminNav.backWithChange(this);
                break;
            case ERROR:
                viewModel.clearActionResult();
                binding.saveButton.setLoading(false);
                binding.deleteButton.setEnabled(true);
                Toast.makeText(requireContext(), result.message, Toast.LENGTH_LONG).show();
                break;
        }
    }

    private String text(EditText input) {
        return input.getText() == null ? "" : input.getText().toString().trim();
    }

    private boolean checkRequired(EditText input, com.google.android.material.textfield.TextInputLayout layout,
                                  String error) {
        String value = input.getText() == null ? "" : input.getText().toString().trim();
        if (value.isEmpty()) {
            layout.setError(error);
            return false;
        }
        layout.setError(null);
        return true;
    }

    private void confirmDelete() {
        ConfirmDialog.show(requireContext(), "Xóa biến thể?", "Biến thể này sẽ bị xóa khỏi sản phẩm.",
                "Xóa", true, () -> viewModel.deleteVariant(variantId));
    }
}
