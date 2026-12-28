package com.example.ecommerce.ui.admin.product;

import android.os.Bundle;
import android.content.res.ColorStateList;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.example.ecommerce.R;
import com.example.ecommerce.databinding.FragmentAdminProductFormBinding;
import com.example.ecommerce.model.AdminModels;
import com.example.ecommerce.model.Category;
import com.example.ecommerce.model.Product;
import com.example.ecommerce.model.ProductResource;
import com.example.ecommerce.ui.admin.AdminNav;
import com.example.ecommerce.ui.common.ConfirmDialog;
import com.example.ecommerce.util.Constants;
import com.example.ecommerce.util.ImageUrls;
import com.example.ecommerce.util.Resource;
import com.example.ecommerce.viewmodel.AdminProductViewModel;
import com.bumptech.glide.Glide;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.List;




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
        updateDeleteAction();
    }

    private void setupButtons() {

        int editOnly = isEditing ? View.VISIBLE : View.GONE;
        binding.relatedButtons.setVisibility(editOnly);
        binding.imagePreviewRow.setVisibility(editOnly);
        binding.saveButton.setText(isEditing ? "Lưu thay đổi" : "Lưu sản phẩm");

        binding.imagesButton.setOnClickListener(v -> openScreen(R.id.adminProductImagesFragment));
        binding.variantsButton.setOnClickListener(v -> openScreen(R.id.adminVariantListFragment));
        binding.saveButton.setOnClickListener(v -> save());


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
                setDeleteActionEnabled(false);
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
                    binding.imagePreviewRow.setVisibility(View.VISIBLE);
                    binding.saveButton.setText("Lưu thay đổi");
                    updateDeleteAction();
                    binding.imagesButton.setText("Ảnh (" + created.getProductResources().size() + ")");
                    binding.variantsButton.setText("Biến thể (" + created.getVariants().size() + ")");
                    showImagePreviews(created.getProductResources());
                    AdminNav.markChanged(this);
                    binding.saveButton.setLoading(false);
                    setDeleteActionEnabled(true);
                    Toast.makeText(requireContext(), "Tạo sản phẩm thành công! Bạn có thể thêm ảnh và biến thể ngay bây giờ.", Toast.LENGTH_LONG).show();

                    AdminNav.onDataChanged(this, R.id.adminProductFormFragment, () -> viewModel.reloadProduct(productId));
                } else {
                    Toast.makeText(requireContext(), result.data, Toast.LENGTH_SHORT).show();
                    AdminNav.backWithChange(this);
                }
                break;
            case ERROR:
                viewModel.clearActionResult();
                binding.saveButton.setLoading(false);
                setDeleteActionEnabled(true);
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
        showImagePreviews(product.getProductResources());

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

    private void updateDeleteAction() {
        if (!isEditing) {
            binding.toolbar.hideAction(1);
            return;
        }
        binding.toolbar.setAction(1, R.drawable.ic_delete, "Xóa sản phẩm", v -> confirmDelete());
        View action = binding.toolbar.findViewById(R.id.toolbar_action1);
        if (action instanceof ImageButton) {
            ((ImageButton) action).setImageTintList(
                    ColorStateList.valueOf(requireContext().getColor(R.color.danger)));
            action.setBackgroundResource(R.drawable.bg_circle_button_danger);
        }
    }

    private void setDeleteActionEnabled(boolean enabled) {
        View action = binding.toolbar.findViewById(R.id.toolbar_action1);
        if (action != null) action.setEnabled(enabled);
    }

    private void showImagePreviews(List<ProductResource> images) {
        if (binding == null || !isEditing) return;
        binding.imagePreviewRow.removeAllViews();
        int imageCount = images == null ? 0 : Math.min(3, images.size());
        for (int i = 0; i < imageCount; i++) {
            ProductResource resource = images.get(i);
            ImageView preview = new ImageView(requireContext());
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(dp(64), dp(64));
            params.rightMargin = dp(6);
            preview.setLayoutParams(params);
            preview.setBackgroundResource(R.drawable.bg_image_area);
            preview.setClipToOutline(true);
            preview.setScaleType(ImageView.ScaleType.CENTER_CROP);
            Glide.with(preview).load(ImageUrls.fix(resource.getUrl()))
                    .placeholder(R.drawable.ic_image)
                    .error(R.drawable.ic_image)
                    .into(preview);
            preview.setContentDescription("Ảnh sản phẩm " + (i + 1));
            preview.setOnClickListener(v -> openScreen(R.id.adminProductImagesFragment));
            binding.imagePreviewRow.addView(preview);
        }

        LinearLayout addTile = new LinearLayout(requireContext());
        addTile.setLayoutParams(new LinearLayout.LayoutParams(dp(64), dp(64)));
        addTile.setBackgroundResource(R.drawable.bg_form_image_add);
        addTile.setGravity(Gravity.CENTER);
        addTile.setOrientation(LinearLayout.VERTICAL);
        ImageView addIcon = new ImageView(requireContext());
        addIcon.setImageResource(R.drawable.ic_add);
        addIcon.setImageTintList(ColorStateList.valueOf(requireContext().getColor(R.color.text_secondary)));
        addTile.addView(addIcon, new LinearLayout.LayoutParams(dp(17), dp(17)));
        TextView addLabel = new TextView(requireContext());
        addLabel.setText("Ảnh");
        addLabel.setGravity(Gravity.CENTER);
        addLabel.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        addLabel.setTextColor(requireContext().getColor(R.color.text_secondary));
        addLabel.setTextSize(9);
        addTile.addView(addLabel);
        addTile.setOnClickListener(v -> openScreen(R.id.adminProductImagesFragment));
        binding.imagePreviewRow.addView(addTile);
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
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
