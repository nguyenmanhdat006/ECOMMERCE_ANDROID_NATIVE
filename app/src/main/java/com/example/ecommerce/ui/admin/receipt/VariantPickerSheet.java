package com.example.ecommerce.ui.admin.receipt;

import android.app.Dialog;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ecommerce.R;
import com.example.ecommerce.databinding.SheetVariantPickerBinding;
import com.example.ecommerce.model.Product;
import com.example.ecommerce.model.ProductVariant;
import com.example.ecommerce.util.Resource;
import com.example.ecommerce.viewmodel.ProductListViewModel;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import java.util.List;





public class VariantPickerSheet extends BottomSheetDialogFragment {

    public interface Listener {
        void onVariantPicked(Product product, ProductVariant variant);
    }

    private SheetVariantPickerBinding binding;
    private ProductListViewModel viewModel;
    private VariantPickAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = SheetVariantPickerBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        viewModel = new ViewModelProvider(this).get(ProductListViewModel.class);

        setupSearch();
        setupList();
        viewModel.getProducts().observe(getViewLifecycleOwner(), resource -> showProducts(resource));
        viewModel.loadAllForPicker();
    }


    @Override
    public void onStart() {
        super.onStart();
        Dialog dialog = getDialog();
        if (dialog instanceof BottomSheetDialog) {
            BottomSheetDialog sheetDialog = (BottomSheetDialog) dialog;
            View sheet = sheetDialog.findViewById(com.google.android.material.R.id.design_bottom_sheet);
            if (sheet != null) {
                sheet.setBackgroundColor(Color.TRANSPARENT);
                sheet.getLayoutParams().height = (int) (getResources().getDisplayMetrics().heightPixels * 0.85f);
                sheet.requestLayout();
            }
            sheetDialog.getBehavior().setSkipCollapsed(true);
            sheetDialog.getBehavior().setState(BottomSheetBehavior.STATE_EXPANDED);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private void setupSearch() {
        binding.searchHeader.setFilterVisible(false);
        binding.searchHeader.setOnQueryChangeListener(query -> viewModel.setKeyword(query));
    }

    private void setupList() {
        adapter = new VariantPickAdapter((product, variant) -> pick(product, variant));
        final LinearLayoutManager layoutManager = new LinearLayoutManager(requireContext());
        binding.variantList.setLayoutManager(layoutManager);
        binding.variantList.setAdapter(adapter);


        binding.variantList.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                boolean scrollingDown = dy > 0;
                boolean nearEnd = layoutManager.findLastVisibleItemPosition() >= adapter.getItemCount() - 4;
                if (scrollingDown && nearEnd) {
                    viewModel.loadMore();
                }
            }
        });
    }

    private void showProducts(Resource<List<Product>> resource) {
        switch (resource.status) {
            case LOADING:
                if (adapter.getItemCount() == 0) {
                    binding.stateView.showLoading();
                }
                break;
            case SUCCESS:
                adapter.submit(resource.data);
                if (adapter.getItemCount() == 0) {
                    binding.stateView.showEmpty("Chưa có biến thể nào trong hệ thống.\nVui lòng vào Quản lý sản phẩm ➔ Biến thể để thêm Màu & Size trước khi tạo phiếu nhập.", R.drawable.ic_search);
                } else {
                    binding.stateView.hide();
                }
                break;
            case ERROR:
                binding.stateView.showProtectedError(this, resource, v -> viewModel.refresh());
                break;
        }
    }


    private void pick(Product product, ProductVariant variant) {
        Fragment parent = getParentFragment();
        if (parent instanceof Listener) {
            ((Listener) parent).onVariantPicked(product, variant);
        }
        dismiss();
    }
}