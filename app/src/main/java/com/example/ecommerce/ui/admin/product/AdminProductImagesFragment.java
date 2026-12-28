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
import androidx.core.content.FileProvider;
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

import java.io.IOException;
import java.io.File;
import java.util.Collections;
import java.util.List;

import okhttp3.MultipartBody;



public class AdminProductImagesFragment extends Fragment {

    private FragmentAdminProductImagesBinding binding;
    private AdminProductViewModel viewModel;
    private AdminImageAdapter adapter;
    private String productId;
    private Uri cameraOutputUri;
    private File cameraOutputFile;


    private final ActivityResultLauncher<String> imagePicker = registerForActivityResult(
            new ActivityResultContracts.GetMultipleContents(), uris -> onImagesPicked(uris));

    private final ActivityResultLauncher<Uri> cameraCapture = registerForActivityResult(
            new ActivityResultContracts.TakePicture(), success -> {
                if (Boolean.TRUE.equals(success) && cameraOutputUri != null) {
                    onImagesPicked(Collections.singletonList(cameraOutputUri));
                } else {
                    deleteCameraOutput();
                }
            });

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
        binding.cameraButton.setOnClickListener(v -> openCamera());
        binding.pickerButton.setOnClickListener(v -> imagePicker.launch("image/*"));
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
                Product product = resource.data;
                List<ProductResource> images = product.getProductResources();
                binding.toolbar.setSubtitle(product.getName() + " · " + images.size() + "/8 ảnh");
                showImages(images);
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

    private void showActionResult(@Nullable Resource<String> result) {
        if (result == null) {
            return;
        }
        switch (result.status) {
            case LOADING:
                binding.cameraButton.setEnabled(false);
                binding.pickerButton.setEnabled(false);
                break;
            case SUCCESS:
                viewModel.clearActionResult();
                binding.cameraButton.setEnabled(true);
                binding.pickerButton.setEnabled(true);
                Toast.makeText(requireContext(), result.data, Toast.LENGTH_SHORT).show();
                AdminNav.markChanged(this);
                break;
            case ERROR:
                viewModel.clearActionResult();
                binding.cameraButton.setEnabled(true);
                binding.pickerButton.setEnabled(true);
                Toast.makeText(requireContext(), result.message, Toast.LENGTH_LONG).show();
                break;
        }
    }

    private void confirmDelete(ProductResource image) {
        ConfirmDialog.show(requireContext(), "Xóa ảnh?", "Ảnh này sẽ bị xóa khỏi sản phẩm.",
                "Xóa", true, () -> viewModel.deleteImage(productId, image.getId()));
    }

    private void onImagesPicked(List<Uri> uris) {
        if (uris == null || uris.isEmpty()) {
            return;
        }
        try {
            List<MultipartBody.Part> files = UploadFiles.fromUris(requireContext(), uris);
            deleteCameraOutput();
            viewModel.uploadImages(productId, files);
        } catch (IOException e) {
            deleteCameraOutput();
            Toast.makeText(requireContext(), "Không đọc được ảnh đã chọn", Toast.LENGTH_SHORT).show();
        }
    }

    private void openCamera() {
        try {
            File cameraDir = new File(requireContext().getCacheDir(), "camera");
            if (!cameraDir.exists() && !cameraDir.mkdirs()) {
                throw new IOException("Không thể tạo thư mục ảnh tạm");
            }
            cameraOutputFile = File.createTempFile("product-", ".jpg", cameraDir);
            cameraOutputUri = FileProvider.getUriForFile(requireContext(),
                    requireContext().getPackageName() + ".fileprovider", cameraOutputFile);
            cameraCapture.launch(cameraOutputUri);
        } catch (Exception e) {
            deleteCameraOutput();
            Toast.makeText(requireContext(), "Không mở được camera", Toast.LENGTH_SHORT).show();
        }
    }

    private void deleteCameraOutput() {
        if (cameraOutputFile != null && cameraOutputFile.exists()) {
            cameraOutputFile.delete();
        }
        cameraOutputFile = null;
        cameraOutputUri = null;
    }
}
