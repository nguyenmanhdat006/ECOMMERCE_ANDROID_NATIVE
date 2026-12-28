package com.example.ecommerce.ui.admin.product;

import com.example.ecommerce.ui.common.StateView;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.bumptech.glide.Glide;
import com.example.ecommerce.R;
import com.example.ecommerce.databinding.FragmentAdminProductFormBinding;
import com.example.ecommerce.model.AdminModels;
import com.example.ecommerce.model.Category;
import com.example.ecommerce.model.Product;
import com.example.ecommerce.model.ProductResource;
import com.example.ecommerce.model.ProductVariant;
import com.example.ecommerce.ui.admin.AdminNav;
import com.example.ecommerce.ui.common.ConfirmDialog;
import com.example.ecommerce.util.Constants;
import com.example.ecommerce.util.ImageUrls;
import com.example.ecommerce.util.Resource;
import com.example.ecommerce.viewmodel.AdminProductViewModel;
import com.google.android.material.imageview.ShapeableImageView;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.List;

// B4.2 Thêm, sửa sản phẩm và B4.3 Xóa sản phẩm (Admin).
// Mở không kèm id: thêm mới. Mở kèm id: sửa, có thêm nút Ảnh, Biến thể, Xóa.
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
        return StateView.protect(this, binding.getRoot());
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
        binding.imageStripScroll.setVisibility(editOnly);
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
        viewModel.getActionResult().observe(getViewLifecycleOwner(), result -> showActionResult(result));
        if (isEditing) {
            // Vừa sửa ảnh hoặc biến thể ở màn sau: tải lại để cập nhật số lượng trên nút
            AdminNav.onDataChanged(this, R.id.adminProductFormFragment, () -> viewModel.reloadProduct(productId));
        }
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
                Resource<Product> prodRes = viewModel.getProduct().getValue();
                if (!isEditing && prodRes != null && prodRes.data != null) {
                    Product created = prodRes.data;
                    productId = created.getId();
                    isEditing = true;
                    binding.toolbar.setTitle("Sửa sản phẩm");
                    binding.relatedButtons.setVisibility(View.VISIBLE);
                    binding.imageStripScroll.setVisibility(View.VISIBLE);
                    binding.deleteButton.setVisibility(View.VISIBLE);
                    showImageStrip(created);
                    showVariantSummary(created);
                    AdminNav.markChanged(this);
                    binding.saveButton.setLoading(false);
                    binding.deleteButton.setEnabled(true);
                    Toast.makeText(requireContext(), "Tạo sản phẩm thành công! Bạn có thể thêm ảnh và biến thể ngay bây giờ.", Toast.LENGTH_LONG).show();
                    // Lắng nghe sự kiện thêm/sửa/xóa ảnh hoặc biến thể ở màn con để tải lại số lượng nút
                    AdminNav.onDataChanged(this, R.id.adminProductFormFragment, () -> viewModel.reloadProduct(productId));
                } else {
                    Toast.makeText(requireContext(), result.data, Toast.LENGTH_SHORT).show();
                    AdminNav.backWithChange(this);
                }
                break;
            case ERROR:
                viewModel.clearActionResult();
                binding.saveButton.setLoading(false);
                binding.deleteButton.setEnabled(true);
                Toast.makeText(requireContext(), result.message, Toast.LENGTH_LONG).show();
                break;
        }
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

        showImageStrip(product);
        showVariantSummary(product);

        Category current = findCategory(product.getCategoryName());
        if (current != null) {
            setTypeOptions(current);
        }
    }

    // Dãy ảnh nhỏ ở đầu form; ảnh bìa có viền xanh. Bấm ảnh nào cũng mở màn Ảnh sản phẩm
    private void showImageStrip(Product product) {
        binding.imageStrip.removeAllViews();
        int size = (int) (72 * getResources().getDisplayMetrics().density);
        int gap = (int) (8 * getResources().getDisplayMetrics().density);
        for (ProductResource image : product.getProductResources()) {
            ShapeableImageView thumb = new ShapeableImageView(requireContext());
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(size, size);
            params.setMarginEnd(gap);
            thumb.setLayoutParams(params);
            thumb.setScaleType(ImageView.ScaleType.CENTER_CROP);
            thumb.setShapeAppearanceModel(thumb.getShapeAppearanceModel().toBuilder()
                    .setAllCornerSizes(14 * getResources().getDisplayMetrics().density).build());
            thumb.setBackgroundResource(R.drawable.bg_image_area);
            if (image.isPrimary()) {
                thumb.setStrokeColor(ContextCompat.getColorStateList(requireContext(), R.color.primary));
                thumb.setStrokeWidth(2 * getResources().getDisplayMetrics().density);
                thumb.setPadding(gap / 4, gap / 4, gap / 4, gap / 4);
            }
            Glide.with(thumb).load(ImageUrls.fix(image.getUrl())).placeholder(R.drawable.ic_image).into(thumb);
            thumb.setOnClickListener(v -> openScreen(R.id.adminProductImagesFragment));
            binding.imageStrip.addView(thumb);
        }
    }

    // "8 biến thể · 52 cái"
    private void showVariantSummary(Product product) {
        int stock = 0;
        for (ProductVariant variant : product.getVariants()) {
            stock += variant.getStockQuantity();
        }
        binding.variantsSummary.setText(product.getVariants().size() + " biến thể · " + stock + " cái");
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

    // Kiểm tra các ô bắt buộc rồi gửi lên
    private void save() {
        Category category = findCategory(text(binding.categoryInput));
        Category.CategoryType type = findType(category, text(binding.typeInput));

        boolean nameOk = showError(binding.nameLayout, text(binding.nameInput).isEmpty(), "Nhập tên sản phẩm");
        boolean priceOk = showError(binding.priceLayout, text(binding.priceInput).isEmpty(), "Nhập giá");
        boolean brandOk = showError(binding.brandLayout, text(binding.brandInput).isEmpty(), "Nhập thương hiệu");
        boolean categoryOk = showError(binding.categoryLayout, category == null, "Chọn danh mục");
        boolean typeOk = showError(binding.typeLayout, type == null, "Chọn loại");
        if (!nameOk || !priceOk || !brandOk || !categoryOk || !typeOk) {
            return;
        }

        AdminModels.ProductRequest request = new AdminModels.ProductRequest();
        request.name = text(binding.nameInput);
        request.price = Double.parseDouble(text(binding.priceInput));
        request.brand = text(binding.brandInput);
        request.description = text(binding.descriptionInput);
        request.newArrival = binding.newArrivalSwitch.isChecked();
        request.categoryId = category.getId();
        request.categoryTypeId = type.id;
        viewModel.saveProduct(productId, request);
    }

    // hasError = true thì hiện lỗi dưới ô và trả về false
    private boolean showError(TextInputLayout layout, boolean hasError, String message) {
        layout.setError(hasError ? message : null);
        return !hasError;
    }

    @Nullable
    private Category.CategoryType findType(@Nullable Category category, String name) {
        if (category == null) {
            return null;
        }
        for (Category.CategoryType type : category.getCategoryTypes()) {
            if (type.name.equals(name)) {
                return type;
            }
        }
        return null;
    }

    private void confirmDelete() {
        ConfirmDialog.show(requireContext(), "Xóa sản phẩm?",
                "Sản phẩm sẽ bị xóa khỏi cửa hàng.", "Xóa", true,
                () -> viewModel.deleteProduct(productId));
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
