package com.example.ecommerce.ui.admin.product;

import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;

import com.example.ecommerce.R;
import com.example.ecommerce.databinding.FragmentAdminProductImagesBinding;
import com.example.ecommerce.model.Product;
import com.example.ecommerce.model.ProductResource;
import com.example.ecommerce.ui.common.ConfirmDialog;
import com.example.ecommerce.util.Constants;
import com.example.ecommerce.util.Resource;
import com.example.ecommerce.viewmodel.AdminProductViewModel;

import java.util.List;

// B4.4 Ảnh sản phẩm (Admin): xem ảnh, đặt ảnh chính, xóa ảnh, chọn ảnh để tải lên.
// Mới có giao diện: đặt chính, xóa, tải lên chưa nối API.
// Thứ tự trong file: dựng màn hình → chuẩn bị giao diện → nhận dữ liệu → người dùng bấm.
public class AdminProductImagesFragment extends Fragment {

    private FragmentAdminProductImagesBinding binding;
    private AdminProductViewModel viewModel;
    private AdminImageAdapter adapter;
    private String productId;

    // Mở thư viện ảnh của máy, cho chọn nhiều ảnh; chọn xong thì gọi onImagesPicked
    private final ActivityResultLauncher<String> imagePicker = registerForActivityResult(
            new ActivityResultContracts.GetMultipleContents(), uris -> onImagesPicked(uris));

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentAdminProductImagesBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        productId = requireArguments().getString(Constants.ARG_PRODUCT_ID);
        viewModel = new ViewModelProvider(this).get(AdminProductViewModel.class);

        setupList();
        binding.uploadButton.setOnClickListener(v -> imagePicker.launch("image/*"));
        viewModel.getProduct().observe(getViewLifecycleOwner(), resource -> showProduct(resource));

        viewModel.loadProduct(productId);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private void setupList() {
        adapter = new AdminImageAdapter(new AdminImageAdapter.Listener() {
            @Override
            public void onSetPrimary(ProductResource image) {
                showNotConnected("Đặt ảnh chính");
            }

            @Override
            public void onDelete(ProductResource image) {
                confirmDelete();
            }
        });
        binding.imageList.setLayoutManager(new GridLayoutManager(requireContext(), 2));
        binding.imageList.setAdapter(adapter);
    }

    private void showProduct(Resource<Product> resource) {
        switch (resource.status) {
            case LOADING:
                binding.imageList.setVisibility(View.GONE);
                binding.stateView.showLoading();
                break;
            case SUCCESS:
                showImages(resource.data.getProductResources());
                break;
            case ERROR:
                binding.imageList.setVisibility(View.GONE);
                binding.stateView.showError(resource.message, v -> viewModel.reloadProduct(productId));
                break;
        }
    }

    private void showImages(List<ProductResource> images) {
        if (images.isEmpty()) {
            binding.imageList.setVisibility(View.GONE);
            binding.stateView.showEmpty("Sản phẩm chưa có ảnh", R.drawable.ic_image);
            return;
        }
        binding.stateView.hide();
        binding.imageList.setVisibility(View.VISIBLE);
        adapter.submit(images);
    }

    private void confirmDelete() {
        ConfirmDialog.show(requireContext(), "Xóa ảnh?", "Ảnh này sẽ bị xóa khỏi sản phẩm.",
                "Xóa", true, () -> showNotConnected("Xóa ảnh"));
    }

    private void onImagesPicked(List<Uri> uris) {
        if (uris == null || uris.isEmpty()) {
            return; // người dùng không chọn ảnh nào
        }
        showNotConnected("Đã chọn " + uris.size() + " ảnh. Tải lên");
    }

    private void showNotConnected(String action) {
        Toast.makeText(requireContext(), action + ": chưa nối API", Toast.LENGTH_SHORT).show();
    }
}
