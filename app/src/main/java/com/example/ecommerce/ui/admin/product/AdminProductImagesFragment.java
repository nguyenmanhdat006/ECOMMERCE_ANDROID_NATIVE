package com.example.ecommerce.ui.admin.product;

import android.graphics.Bitmap;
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
import com.example.ecommerce.ui.admin.AdminNav;
import com.example.ecommerce.ui.common.ConfirmDialog;
import com.example.ecommerce.util.Constants;
import com.example.ecommerce.util.Resource;
import com.example.ecommerce.util.UploadFiles;
import com.example.ecommerce.viewmodel.AdminProductViewModel;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import okhttp3.MultipartBody;

// B4.4 Ảnh sản phẩm (Admin): xem ảnh, đặt ảnh chính, xóa ảnh, chọn ảnh để tải lên.
// Thứ tự trong file: dựng màn hình → chuẩn bị giao diện → nhận dữ liệu → người dùng bấm.
public class AdminProductImagesFragment extends Fragment {

    private FragmentAdminProductImagesBinding binding;
    private AdminProductViewModel viewModel;
    private AdminImageAdapter adapter;
    private String productId;

    // Mở thư viện ảnh của máy, cho chọn nhiều ảnh; chọn xong thì gọi onImagesPicked
    private final ActivityResultLauncher<String> imagePicker = registerForActivityResult(
            new ActivityResultContracts.GetMultipleContents(), uris -> onImagesPicked(uris));

    // Mở app máy ảnh; chụp xong nhận về ảnh nhỏ (Bitmap)
    private final ActivityResultLauncher<Void> camera = registerForActivityResult(
            new ActivityResultContracts.TakePicturePreview(), bitmap -> onPhotoTaken(bitmap));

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
        binding.cameraButton.setOnClickListener(v -> camera.launch(null));
        viewModel.getProduct().observe(getViewLifecycleOwner(), resource -> showProduct(resource));
        viewModel.getActionResult().observe(getViewLifecycleOwner(), result -> showActionResult(result));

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
                viewModel.setPrimaryImage(productId, image.getId());
            }

            @Override
            public void onDelete(ProductResource image) {
                confirmDelete(image);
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
                binding.toolbar.setSubtitle(resource.data.getName() + " · "
                        + resource.data.getProductResources().size() + " ảnh");
                break;
            case ERROR:
                binding.imageList.setVisibility(View.GONE);
                binding.stateView.showProtectedError(this, resource, v -> viewModel.reloadProduct(productId));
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

    private void showActionResult(@Nullable Resource<String> result) {
        if (result == null) {
            return;
        }
        switch (result.status) {
            case LOADING:
                binding.uploadButton.setEnabled(false);
                binding.cameraButton.setEnabled(false);
                break;
            case SUCCESS:
                viewModel.clearActionResult();
                binding.uploadButton.setEnabled(true);
                binding.cameraButton.setEnabled(true);
                Toast.makeText(requireContext(), result.data, Toast.LENGTH_SHORT).show();
                AdminNav.markChanged(this); // màn Sửa sản phẩm sẽ cập nhật số ảnh
                break;
            case ERROR:
                viewModel.clearActionResult();
                binding.uploadButton.setEnabled(true);
                binding.cameraButton.setEnabled(true);
                Toast.makeText(requireContext(), result.message, Toast.LENGTH_LONG).show();
                break;
        }
    }

    private void confirmDelete(ProductResource image) {
        ConfirmDialog.show(requireContext(), "Xóa ảnh?", "Ảnh này sẽ bị xóa khỏi sản phẩm.",
                "Xóa", true, () -> viewModel.deleteImage(productId, image.getId()));
    }

    // Lưu ảnh vừa chụp thành file tạm rồi tải lên giống ảnh chọn từ máy
    private void onPhotoTaken(@Nullable Bitmap bitmap) {
        if (bitmap == null) {
            return; // người dùng không chụp
        }
        File file = new File(requireContext().getCacheDir(), "camera-" + System.currentTimeMillis() + ".jpg");
        try (FileOutputStream output = new FileOutputStream(file)) {
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, output);
        } catch (IOException e) {
            Toast.makeText(requireContext(), "Không lưu được ảnh vừa chụp", Toast.LENGTH_SHORT).show();
            return;
        }
        List<Uri> uris = new ArrayList<>();
        uris.add(Uri.fromFile(file));
        onImagesPicked(uris);
    }

    private void onImagesPicked(List<Uri> uris) {
        if (uris == null || uris.isEmpty()) {
            return; // người dùng không chọn ảnh nào
        }
        try {
            List<MultipartBody.Part> files = UploadFiles.fromUris(requireContext(), uris);
            viewModel.uploadImages(productId, files);
        } catch (IOException e) {
            Toast.makeText(requireContext(), "Không đọc được ảnh đã chọn", Toast.LENGTH_SHORT).show();
        }
    }
}
