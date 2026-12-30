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
import android.widget.TextView;
import android.widget.LinearLayout;

import com.example.ecommerce.R;
import com.example.ecommerce.databinding.FragmentAdminProductListBinding;
import com.example.ecommerce.model.Product;
import com.example.ecommerce.model.Category;
import com.example.ecommerce.ui.admin.AdminNav;
import com.example.ecommerce.util.Constants;
import com.example.ecommerce.util.Resource;
import com.example.ecommerce.viewmodel.ProductListViewModel;

import java.util.List;
import java.util.ArrayList;




public class AdminProductListFragment extends Fragment {

    private FragmentAdminProductListBinding binding;
    private ProductListViewModel viewModel;
    private AdminProductAdapter adapter;
    private List<Product> allProducts = new ArrayList<>();
    private List<Category> categories = new ArrayList<>();
    private boolean lowStockOnly;
    private String selectedCategoryId;
    private int totalProductCount;
    private int visibleProductCount;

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
        setupFilters();
        observeData();
        AdminNav.onDataChanged(this, R.id.adminProductsFragment, () -> viewModel.refresh());

        viewModel.start(null, null);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private void setupToolbar() {
        binding.toolbar.hideAction(1);

        // Thêm nút "Thêm sản phẩm" vào thanh công cụ
        binding.addProductButton.setOnClickListener(v -> openForm(null));
    }

    private void setupSearch() {
        binding.searchHeader.setFilterVisible(false);
        binding.searchHeader.setHint("Tìm theo tên, thương hiệu");
        binding.searchHeader.setOnQueryChangeListener(query -> viewModel.setKeyword(query));
    }

    private void setupList() {
        adapter = new AdminProductAdapter(product -> openForm(product.getId())); // mở form chỉnh sửa sản phẩm khi bấm vào sản phẩm
        LinearLayoutManager layoutManager = new LinearLayoutManager(requireContext());
        binding.productList.setLayoutManager(layoutManager);
        binding.productList.setAdapter(adapter);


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

    private void setupFilters() {
        viewModel.getCategories().observe(getViewLifecycleOwner(), result -> {
            categories = result == null ? new ArrayList<>() : result;
            buildFilterChips();
        });
    }

    private void observeData() {
        viewModel.getProducts().observe(getViewLifecycleOwner(), resource -> showProducts(resource));
        viewModel.getLoadingMore().observe(getViewLifecycleOwner(),
                loading -> binding.loadMoreProgress.setVisibility(Boolean.TRUE.equals(loading) ? View.VISIBLE : View.GONE));
        viewModel.getTotalItems().observe(getViewLifecycleOwner(), total -> {
            totalProductCount = total == null ? 0 : total;
            updateTitle();
        });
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
                    binding.stateView.showError(resource.message, v -> viewModel.refresh());
                }
                break;
        }
    }

    private void showProductsSuccess(List<Product> products) {
        allProducts = products == null ? new ArrayList<>() : new ArrayList<>(products);
        buildFilterChips();
        showFilteredProducts();
    }

    private void showFilteredProducts() {
        List<Product> visibleProducts = new ArrayList<>();
        for (Product product : allProducts) {
            if (!lowStockOnly || (product.hasStockInfo() && product.getTotalStock() <= 5)) {
                visibleProducts.add(product);
            }
        }
        visibleProductCount = visibleProducts.size();
        updateTitle();
        if (visibleProducts.isEmpty()) {
            binding.productList.setVisibility(View.GONE);
            binding.stateView.showEmpty(lowStockOnly ? "Không có sản phẩm sắp hết hàng." : "Không có sản phẩm nào.");
            return;
        }
        binding.stateView.hide();
        binding.productList.setVisibility(View.VISIBLE);

        // đưa danh sách sản phẩm hiển thị vào adapter
        adapter.submitList(visibleProducts);
    }

    private void buildFilterChips() {
        if (binding == null) return;
        binding.filterChips.removeAllViews();
        addFilterChip("Tất cả", !lowStockOnly && selectedCategoryId == null, () -> {
            boolean hadCategoryFilter = selectedCategoryId != null;
            boolean wasLowStockOnly = lowStockOnly;
            lowStockOnly = false;
            selectedCategoryId = null;
            if (hadCategoryFilter) {
                viewModel.setCategory(null);
            } else if (wasLowStockOnly) {
                showFilteredProducts();
            }
            buildFilterChips();
        });

        int lowStockCount = 0;
        for (Product product : allProducts) {
            if (product.hasStockInfo() && product.getTotalStock() <= 5) lowStockCount++;
        }
        addFilterChip("Sắp hết hàng " + lowStockCount, lowStockOnly, () -> {
            lowStockOnly = true;
            selectedCategoryId = null;
            viewModel.setCategory(null);
            viewModel.loadAllForPicker();
            buildFilterChips();
        });

        for (Category category : categories) {
            if (category == null || category.getId() == null || category.getName() == null
                    || category.getName().trim().isEmpty()) continue;
            String categoryId = category.getId();
            addFilterChip(categoryLabel(category), categoryId.equals(selectedCategoryId), () -> {
                lowStockOnly = false;
                selectedCategoryId = categoryId;
                viewModel.setCategory(categoryId);
                buildFilterChips();
            });
        }
    }

    private String categoryLabel(Category category) {
        String code = category.getCode() == null ? "" : category.getCode().toUpperCase(java.util.Locale.ROOT);
        String name = category.getName();
        String normalizedName = name.toLowerCase(java.util.Locale.ROOT);
        if (code.contains("WOMEN") || normalizedName.contains("nữ")) return "Nữ";
        if (code.equals("MEN") || normalizedName.contains("nam")) return "Nam";
        return name;
    }

    private void addFilterChip(String label, boolean selected, Runnable onClick) {
        TextView chip = new TextView(requireContext());
        chip.setText(label);
        chip.setTextSize(11);
        chip.setSingleLine(true);
        chip.setGravity(android.view.Gravity.CENTER);
        chip.setPadding(dp(12), dp(7), dp(12), dp(7));
        chip.setBackgroundResource(selected ? R.drawable.bg_admin_filter_selected : R.drawable.bg_admin_filter);
        chip.setTextColor(requireContext().getColor(selected ? R.color.white : R.color.text_primary));
        chip.setClickable(true);
        chip.setFocusable(true);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.rightMargin = dp(6);
        chip.setLayoutParams(params);
        chip.setOnClickListener(v -> onClick.run());
        binding.filterChips.addView(chip);
    }

    private void updateTitle() {
        if (binding == null) return;
        int count = lowStockOnly ? visibleProductCount : totalProductCount;
        if (count <= 0) count = allProducts.size();
        binding.toolbar.setTitle("Sản phẩm (" + count + ")");
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }


    private void openForm(@Nullable String productId) {
        Bundle args = new Bundle();
        if (productId != null) {
            args.putString(Constants.ARG_PRODUCT_ID, productId);
        }
        NavHostFragment.findNavController(this).navigate(R.id.adminProductFormFragment, args);
    }
}
