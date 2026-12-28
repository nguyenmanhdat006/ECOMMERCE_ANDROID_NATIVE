package com.example.ecommerce.ui.admin.product;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.bumptech.glide.Glide;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;

import com.example.ecommerce.R;
import com.example.ecommerce.databinding.FragmentAdminVariantListBinding;
import com.example.ecommerce.databinding.SheetAdminVariantAddBinding;
import com.example.ecommerce.model.Product;
import com.example.ecommerce.model.ProductVariant;
import com.example.ecommerce.ui.admin.AdminNav;
import com.example.ecommerce.util.Constants;
import com.example.ecommerce.util.Formatters;
import com.example.ecommerce.util.ImageUrls;
import com.example.ecommerce.util.Resource;
import com.example.ecommerce.viewmodel.AdminProductViewModel;

import java.util.List;




public class AdminVariantListFragment extends Fragment {

    private FragmentAdminVariantListBinding binding;
    private AdminProductViewModel viewModel;
    private AdminVariantAdapter adapter;
    private String productId;
    private Product currentProduct;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentAdminVariantListBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        productId = requireArguments().getString(Constants.ARG_PRODUCT_ID);
        viewModel = new ViewModelProvider(this).get(AdminProductViewModel.class);

        adapter = new AdminVariantAdapter(variant -> openForm(variant.getId()));
        binding.variantList.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.variantList.setAdapter(adapter);
        binding.addVariantButton.setOnClickListener(v -> showAddVariantSheet());

        viewModel.getProduct().observe(getViewLifecycleOwner(), resource -> showProduct(resource));
        viewModel.getActionResult().observe(getViewLifecycleOwner(), this::showAddResult);
        AdminNav.onDataChanged(this, R.id.adminVariantListFragment, () -> {
            viewModel.reloadProduct(productId);
            AdminNav.markChanged(this);
        });
        viewModel.loadProduct(productId);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private void showProduct(Resource<Product> resource) {
        switch (resource.status) {
            case LOADING:
                binding.variantList.setVisibility(View.GONE);
                binding.stateView.showLoading();
                break;
            case SUCCESS:
                currentProduct = resource.data;
                binding.toolbar.setSubtitle(null);
                binding.productName.setText(currentProduct.getName());
                int totalStock = 0;
                for (ProductVariant variant : currentProduct.getVariants()) {
                    totalStock += variant.getStockQuantity();
                }
                binding.productSummaryInfo.setText(currentProduct.getVariants().size() + " biến thể · Tổng kho " + totalStock);
                Glide.with(binding.productImage)
                        .load(ImageUrls.fix(currentProduct.getCoverUrl()))
                        .placeholder(R.drawable.ic_image)
                        .error(R.drawable.ic_image)
                        .into(binding.productImage);
                showVariants(currentProduct.getVariants());
                break;
            case ERROR:
                binding.variantList.setVisibility(View.GONE);
                binding.stateView.showError(resource.message, v -> viewModel.reloadProduct(productId));
                break;
        }
    }

    private void showVariants(List<ProductVariant> variants) {
        if (variants.isEmpty()) {
            binding.variantList.setVisibility(View.GONE);
            binding.stateView.showEmpty("Sản phẩm chưa có biến thể", R.drawable.ic_apps);
            return;
        }
        binding.stateView.hide();
        binding.variantList.setVisibility(View.VISIBLE);
        adapter.submit(variants, currentProduct == null ? 0 : currentProduct.getPrice());
    }

    private void showAddVariantSheet() {
        if (currentProduct == null) return;
        BottomSheetDialog dialog = new BottomSheetDialog(requireContext());
        SheetAdminVariantAddBinding sheet = SheetAdminVariantAddBinding.inflate(getLayoutInflater());
        sheet.productPriceInput.setText(Formatters.vnd(currentProduct.getPrice()));
        dialog.setContentView(sheet.getRoot());
        dialog.setOnShowListener(ignored -> {
            View bottomSheet = dialog.findViewById(com.google.android.material.R.id.design_bottom_sheet);
            if (bottomSheet != null) {
                BottomSheetBehavior<View> behavior = BottomSheetBehavior.from(bottomSheet);
                behavior.setState(BottomSheetBehavior.STATE_EXPANDED);
                behavior.setSkipCollapsed(true);
            }
        });
        sheet.cancelButton.setOnClickListener(v -> dialog.dismiss());
        sheet.addButton.setOnClickListener(v -> {
            String color = text(sheet.colorInput);
            String size = text(sheet.sizeInput);
            String stockText = text(sheet.stockInput);
            boolean colorValid = setError(sheet.colorLayout, color.isEmpty(), "Nhập màu");
            boolean sizeValid = setError(sheet.sizeLayout, size.isEmpty(), "Nhập size");
            boolean stockValid = setError(sheet.stockLayout, stockText.isEmpty(), "Nhập tồn kho ban đầu");
            if (!colorValid || !sizeValid || !stockValid) return;
            int stock;
            try {
                stock = Integer.parseInt(stockText);
                if (stock < 0) throw new NumberFormatException();
            } catch (NumberFormatException e) {
                sheet.stockLayout.setError("Số lượng không hợp lệ");
                return;
            }
            dialog.dismiss();
            viewModel.saveVariant(productId, null, color, size, stock);
        });
        dialog.show();
    }

    private void showAddResult(@Nullable Resource<String> result) {
        if (result == null) return;
        switch (result.status) {
            case LOADING:
                binding.addVariantButton.setEnabled(false);
                break;
            case SUCCESS:
                viewModel.clearActionResult();
                binding.addVariantButton.setEnabled(true);
                Toast.makeText(requireContext(), result.data, Toast.LENGTH_SHORT).show();
                viewModel.reloadProduct(productId);
                AdminNav.markChanged(this);
                break;
            case ERROR:
                viewModel.clearActionResult();
                binding.addVariantButton.setEnabled(true);
                Toast.makeText(requireContext(), result.message, Toast.LENGTH_LONG).show();
                break;
        }
    }

    private String text(android.widget.EditText input) {
        return input.getText() == null ? "" : input.getText().toString().trim();
    }

    private boolean setError(com.google.android.material.textfield.TextInputLayout layout,
                             boolean invalid, String message) {
        layout.setError(invalid ? message : null);
        return !invalid;
    }


    private void openForm(@Nullable String variantId) {
        Bundle args = new Bundle();
        args.putString(Constants.ARG_PRODUCT_ID, productId);
        if (variantId != null) {
            args.putString(Constants.ARG_VARIANT_ID, variantId);
        }
        NavHostFragment.findNavController(this).navigate(R.id.adminVariantFormFragment, args);
    }
}
