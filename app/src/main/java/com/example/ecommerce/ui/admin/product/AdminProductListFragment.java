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
import androidx.recyclerview.widget.RecyclerView;

import com.example.ecommerce.R;
import com.example.ecommerce.databinding.FragmentAdminProductListBinding;
import com.example.ecommerce.model.Category;
import com.example.ecommerce.model.Product;
import com.example.ecommerce.ui.admin.AdminNav;
import com.example.ecommerce.util.Constants;
import com.example.ecommerce.util.Resource;
import com.example.ecommerce.viewmodel.ProductListViewModel;
import com.google.android.material.chip.Chip;

import java.util.ArrayList;
import java.util.List;

// B4.1 Danh sách sản phẩm (Admin): tìm kiếm, cuộn tải thêm, bấm một dòng để sửa, nút + để thêm.
// Dùng lại ProductListViewModel của Trang chủ.
// Thứ tự trong file: dựng màn hình → chuẩn bị giao diện → nhận dữ liệu → người dùng bấm.
public class AdminProductListFragment extends Fragment {

    private FragmentAdminProductListBinding binding;
    private ProductListViewModel viewModel;
    private static final int LOW_STOCK = 5;       // tồn kho từ 5 trở xuống coi là sắp hết
    private List<Product> loadedProducts = new ArrayList<>();
    private boolean onlyLowStock = false;
    private AdminProductAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentAdminProductListBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        viewModel = new ViewModelProvider(this).get(ProductListViewModel.class);

        setupToolbar();
        setupSearch();
        setupList();
        observeData();
        AdminNav.onDataChanged(this, R.id.adminProductsFragment, () -> viewModel.refresh()); // vừa thêm, sửa, xóa ở màn sau

        viewModel.start(null, null);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private void setupToolbar() {
        binding.addButton.setOnClickListener(v -> openForm(null));
    }

    private void setupSearch() {
        binding.searchHeader.setFilterVisible(false);
        binding.searchHeader.setHint("Tìm theo tên, thương hiệu");
        binding.searchHeader.setOnQueryChangeListener(query -> viewModel.setKeyword(query));
    }

    private void setupList() {
        adapter = new AdminProductAdapter(product -> openForm(product.getId()));
        LinearLayoutManager layoutManager = new LinearLayoutManager(requireContext());
        binding.productList.setLayoutManager(layoutManager);
        binding.productList.setAdapter(adapter);

        // Cuộn gần tới cuối thì tải thêm
        binding.productList.addOnScrollListener(new RecyclerView.OnScrollListener() {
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

    private void observeData() {
        viewModel.getProducts().observe(getViewLifecycleOwner(), resource -> showProducts(resource));
        viewModel.getCategories().observe(getViewLifecycleOwner(), categories -> showFilterChips(categories));
        viewModel.getLoadingMore().observe(getViewLifecycleOwner(),
                loading -> binding.loadMoreProgress.setVisibility(Boolean.TRUE.equals(loading) ? View.VISIBLE : View.GONE));
    }

    private void showProducts(Resource<List<Product>> resource) {
        switch (resource.status) {
            case LOADING:
                if (adapter.getItemCount() == 0) {
                    binding.productList.setVisibility(View.GONE);
                    binding.stateView.showLoading();
                }
                break;
            case SUCCESS:
                showProductsSuccess(resource.data);
                break;
            case ERROR:
                if (adapter.getItemCount() == 0) {
                    binding.productList.setVisibility(View.GONE);
                    binding.stateView.showProtectedError(this, resource, v -> viewModel.refresh());
                }
                break;
        }
    }

    private void showProductsSuccess(List<Product> products) {
        if (products == null || products.isEmpty()) {
            binding.productList.setVisibility(View.GONE);
            binding.stateView.showEmpty("Không có sản phẩm nào");
            return;
        }
        binding.stateView.hide();
        binding.productList.setVisibility(View.VISIBLE);
        loadedProducts = products;
        showFilteredProducts();

        int total = Math.max(viewModel.getTotalItems(), products.size());
        binding.toolbar.setTitle("Sản phẩm (" + total + ")");
    }

    // Chip "Sắp hết hàng" lọc ngay trên danh sách đã tải; chip danh mục thì gọi lại API qua setCategory
    private void showFilteredProducts() {
        if (!onlyLowStock) {
            adapter.submitList(loadedProducts);
            return;
        }
        List<Product> lowStock = new ArrayList<>();
        for (Product product : loadedProducts) {
            if (product.hasStockInfo() && product.getTotalStock() <= LOW_STOCK) {
                lowStock.add(product);
            }
        }
        adapter.submitList(lowStock);
    }

    private void showFilterChips(List<Category> categories) {
        binding.filterChips.removeAllViews();
        String selectedCategory = viewModel.getFilter().categoryId;

        Chip all = makeChip("Tất cả", !onlyLowStock && selectedCategory == null);
        all.setOnClickListener(v -> {
            onlyLowStock = false;
            viewModel.setCategory(null);
        });
        binding.filterChips.addView(all);

        Chip lowStock = makeChip("Sắp hết hàng", onlyLowStock);
        lowStock.setOnClickListener(v -> {
            onlyLowStock = true;
            viewModel.setCategory(null);
            showFilteredProducts();
        });
        binding.filterChips.addView(lowStock);

        for (Category category : categories) {
            Chip chip = makeChip(category.getName(), !onlyLowStock && category.getId().equals(selectedCategory));
            chip.setOnClickListener(v -> {
                onlyLowStock = false;
                viewModel.setCategory(category.getId());
            });
            binding.filterChips.addView(chip);
        }
    }

    private Chip makeChip(String text, boolean checked) {
        Chip chip = (Chip) LayoutInflater.from(requireContext())
                .inflate(R.layout.item_filter_chip, binding.filterChips, false);
        chip.setText(text);
        chip.setChecked(checked);
        return chip;
    }

    // productId = null nghĩa là thêm sản phẩm mới
    private void openForm(@Nullable String productId) {
        Bundle args = new Bundle();
        if (productId != null) {
            args.putString(Constants.ARG_PRODUCT_ID, productId);
        }
        NavHostFragment.findNavController(this).navigate(R.id.adminProductFormFragment, args);
    }
}
