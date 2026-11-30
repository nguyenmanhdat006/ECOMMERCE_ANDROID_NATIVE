package com.example.ecommerce.ui.admin.product;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.example.ecommerce.R;
import com.example.ecommerce.databinding.FragmentAdminProductFormBinding;
import com.example.ecommerce.model.Category;
import com.example.ecommerce.model.Product;
import com.example.ecommerce.ui.common.ConfirmDialog;
import com.example.ecommerce.util.Constants;
import com.example.ecommerce.util.Resource;
import com.example.ecommerce.viewmodel.AdminProductViewModel;

import java.util.ArrayList;
import java.util.List;

// B4.2 Thêm, sửa sản phẩm và B4.3 Xóa sản phẩm (Admin).
// Mở không kèm id: thêm mới. Mở kèm id: sửa, có thêm nút Ảnh, Biến thể, Xóa.
// Mới có giao diện: Lưu và Xóa chưa nối API.
// Thứ tự trong file: dựng màn hình → chuẩn bị giao diện → nhận dữ liệu → người dùng bấm.
public class AdminProductFormFragment extends Fragment {

    private FragmentAdminProductFormBinding binding;
    private AdminProductViewModel viewModel;
    @Nullable private String productId;
    private boolean isEditing;
    private List<Category> categories = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentAdminProductFormBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        productId = getArguments() == null ? null : getArguments().getString(Constants.ARG_PRODUCT_ID);
        isEditing = productId != null;
        viewModel = new ViewModelProvider(this).get(AdminProductViewModel.class);

        setupToolbar();
        setupButtons();
        observeData();

        viewModel.loadCategories();
        if (isEditing) {
            viewModel.loadProduct(productId);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private void setupToolbar() {
        if (isEditing) {
            binding.toolbar.setTitle("Sửa sản phẩm");
        } else {
            binding.toolbar.setTitle("Thêm sản phẩm");
        }
    }

    private void setupButtons() {
        // Ảnh, Biến thể, Xóa chỉ có khi sửa sản phẩm đã có
        int editOnly = isEditing ? View.VISIBLE : View.GONE;
        binding.relatedButtons.setVisibility(editOnly);
        binding.deleteButton.setVisibility(editOnly);

        binding.imagesButton.setOnClickListener(v -> openScreen(R.id.adminProductImagesFragment));
        binding.variantsButton.setOnClickListener(v -> openScreen(R.id.adminVariantListFragment));
        binding.saveButton.setOnClickListener(v -> save());
        binding.deleteButton.setOnClickListener(v -> confirmDelete());

        // Chọn danh mục thì đổi danh sách Loại theo danh mục đó
        binding.categoryInput.setOnItemClickListener((parent, item, position, id) -> {
            setTypeOptions(categories.get(position));
            binding.typeInput.setText("", false);
        });
    }

    private void observeData() {
        viewModel.getCategories().observe(getViewLifecycleOwner(), list -> showCategories(list));
        viewModel.getProduct().observe(getViewLifecycleOwner(), resource -> showProduct(resource));
    }

    private void showCategories(List<Category> list) {
        categories = list;
        List<String> names = new ArrayList<>();
        for (Category category : list) {
            names.add(category.getName());
        }
        binding.categoryInput.setAdapter(
                new ArrayAdapter<>(requireContext(), android.R.layout.simple_list_item_1, names));

        // Đang sửa và đã có danh mục: chuẩn bị luôn danh sách Loại
        Category current = findCategory(text(binding.categoryInput));
        if (current != null) {
            setTypeOptions(current);
        }
    }

    private void setTypeOptions(Category category) {
        List<String> names = new ArrayList<>();
        for (Category.CategoryType type : category.getCategoryTypes()) {
            names.add(type.name);
        }
        binding.typeInput.setAdapter(
                new ArrayAdapter<>(requireContext(), android.R.layout.simple_list_item_1, names));
    }

    private void showProduct(Resource<Product> resource) {
        switch (resource.status) {
            case LOADING:
                binding.saveButton.setLoading(true);
                break;
            case SUCCESS:
                binding.saveButton.setLoading(false);
                fillForm(resource.data);
                break;
            case ERROR:
                binding.saveButton.setLoading(false);
                Toast.makeText(requireContext(), resource.message, Toast.LENGTH_SHORT).show();
                break;
        }
    }

    private void fillForm(Product product) {
        binding.nameInput.setText(product.getName());
        binding.priceInput.setText(String.valueOf((long) product.getPrice()));
        binding.brandInput.setText(product.getBrand());
        binding.categoryInput.setText(product.getCategoryName(), false);
        binding.typeInput.setText(product.getCategoryTypeName(), false);
        binding.descriptionInput.setText(product.getDescription());
        binding.newArrivalSwitch.setChecked(product.isNewArrival());

        binding.imagesButton.setText("Ảnh (" + product.getProductResources().size() + ")");
        binding.variantsButton.setText("Biến thể (" + product.getVariants().size() + ")");

        Category current = findCategory(product.getCategoryName());
        if (current != null) {
            setTypeOptions(current);
        }
    }

    @Nullable
    private Category findCategory(String name) {
        for (Category category : categories) {
            if (category.getName().equals(name)) {
                return category;
            }
        }
        return null;
    }

    // Kiểm tra ô bắt buộc. Lưu thật sẽ làm khi nối API.
    private void save() {
        boolean valid = true;

        if (text(binding.nameInput).isEmpty()) {
            binding.nameLayout.setError("Nhập tên sản phẩm");
            valid = false;
        } else {
            binding.nameLayout.setError(null);
        }

        if (text(binding.priceInput).isEmpty()) {
            binding.priceLayout.setError("Nhập giá");
            valid = false;
        } else {
            binding.priceLayout.setError(null);
        }

        if (valid) {
            showNotConnected("Lưu sản phẩm");
        }
    }

    private void confirmDelete() {
        ConfirmDialog.show(requireContext(), "Xóa sản phẩm?",
                "Sản phẩm sẽ bị xóa khỏi cửa hàng.", "Xóa", true,
                () -> showNotConnected("Xóa sản phẩm"));
    }

    private void showNotConnected(String action) {
        Toast.makeText(requireContext(), action + ": chưa nối API", Toast.LENGTH_SHORT).show();
    }

    private void openScreen(int screenId) {
        Bundle args = new Bundle();
        args.putString(Constants.ARG_PRODUCT_ID, productId);
        NavHostFragment.findNavController(this).navigate(screenId, args);
    }

    private String text(EditText input) {
        if (input.getText() == null) {
            return "";
        }
        return input.getText().toString().trim();
    }
}
