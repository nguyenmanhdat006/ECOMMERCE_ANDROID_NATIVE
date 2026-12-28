package com.example.ecommerce.ui.admin.product;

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

import com.bumptech.glide.Glide;
import com.example.ecommerce.R;
import com.example.ecommerce.databinding.FragmentAdminVariantListBinding;
import com.example.ecommerce.model.Product;
import com.example.ecommerce.model.ProductVariant;
import com.example.ecommerce.ui.admin.AdminNav;
import com.example.ecommerce.util.Constants;
import com.example.ecommerce.util.ImageUrls;
import com.example.ecommerce.util.Resource;
import com.example.ecommerce.viewmodel.AdminProductViewModel;

import java.util.List;

// B4.5 Biến thể (Admin): danh sách size, màu, tồn kho của một sản phẩm.
// Bấm một dòng để sửa, nút + để thêm.
// Thứ tự trong file: dựng màn hình → chuẩn bị giao diện → nhận dữ liệu → người dùng bấm.
public class AdminVariantListFragment extends Fragment {

    private FragmentAdminVariantListBinding binding;
    private AdminProductViewModel viewModel;
    private AdminVariantAdapter adapter;
    private String productId;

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

        binding.toolbar.setAction(1, R.drawable.ic_add, "Thêm biến thể", v -> openForm(null));
        adapter = new AdminVariantAdapter(variant -> openForm(variant.getId()));
        binding.variantList.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.variantList.setAdapter(adapter);

        viewModel.getProduct().observe(getViewLifecycleOwner(), resource -> showProduct(resource));
        AdminNav.onDataChanged(this, R.id.adminVariantListFragment, () -> {
            viewModel.reloadProduct(productId); // vừa thêm, sửa, xóa biến thể
            AdminNav.markChanged(this);         // màn Sửa sản phẩm cập nhật số biến thể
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
                showHeader(resource.data);
                showVariants(resource.data.getVariants());
                break;
            case ERROR:
                binding.variantList.setVisibility(View.GONE);
                binding.stateView.showProtectedError(this, resource, v -> viewModel.reloadProduct(productId));
                break;
        }
    }

    // Thẻ đầu: ảnh, tên sản phẩm, số biến thể và tổng tồn kho
    private void showHeader(Product product) {
        int totalStock = 0;
        for (ProductVariant variant : product.getVariants()) {
            totalStock += variant.getStockQuantity();
        }
        binding.headerCard.setVisibility(View.VISIBLE);
        binding.productName.setText(product.getName());
        binding.variantSummary.setText(product.getVariants().size() + " biến thể · Tổng kho " + totalStock);
        Glide.with(binding.productImage)
                .load(ImageUrls.fix(product.getCoverUrl()))
                .placeholder(R.drawable.ic_image)
                .into(binding.productImage);
    }

    private void showVariants(List<ProductVariant> variants) {
        if (variants.isEmpty()) {
            binding.variantList.setVisibility(View.GONE);
            binding.stateView.showEmpty("Sản phẩm chưa có biến thể", R.drawable.ic_apps);
            return;
        }
        binding.stateView.hide();
        binding.variantList.setVisibility(View.VISIBLE);
        adapter.submit(variants);
    }

    // variantId = null nghĩa là thêm biến thể mới
    private void openForm(@Nullable String variantId) {
        Bundle args = new Bundle();
        args.putString(Constants.ARG_PRODUCT_ID, productId);
        if (variantId != null) {
            args.putString(Constants.ARG_VARIANT_ID, variantId);
        }
        NavHostFragment.findNavController(this).navigate(R.id.adminVariantFormFragment, args);
    }
}
