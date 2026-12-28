package com.example.ecommerce.ui.home;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.PopupMenu;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.widget.NestedScrollView;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ecommerce.R;
import com.example.ecommerce.databinding.FragmentHomeBinding;
import com.example.ecommerce.model.CartItem;
import com.example.ecommerce.model.Category;
import com.example.ecommerce.model.Product;
import com.example.ecommerce.model.User;
import com.example.ecommerce.ui.product.ProductAdapter;
import com.example.ecommerce.util.Constants;
import com.example.ecommerce.util.Resource;
import com.example.ecommerce.util.SessionManager;
import com.example.ecommerce.viewmodel.CartViewModel;
import com.example.ecommerce.viewmodel.ProductListViewModel;
import com.example.ecommerce.viewmodel.ReviewChangesViewModel;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.List;

// Thứ tự: dựng màn hình → chuẩn bị giao diện → nhận dữ liệu → người dùng bấm.
public class HomeFragment extends Fragment {

    private static final int LOAD_MORE_DISTANCE = 400;

    private FragmentHomeBinding binding;
    private ProductListViewModel productViewModel;
    private CartViewModel cartViewModel;
    private ProductAdapter productAdapter;
    private CategoryAdapter categoryAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        ViewModelProvider provider = new ViewModelProvider(this);
        productViewModel = provider.get(ProductListViewModel.class);
        cartViewModel = provider.get(CartViewModel.class);

        SessionManager.expired().observe(getViewLifecycleOwner(), expired -> {
            if (expired) {
                showUserName();
                binding.cartButton.setCount(0);
            }
        });
        setupProductList();
        setupCategoryList();
        setupButtons();
        setupRefreshAndLoadMore();
        observeData();

        productViewModel.start(null, null);
        new ViewModelProvider(requireActivity()).get(ReviewChangesViewModel.class).getRevision()
                .observe(getViewLifecycleOwner(), productViewModel::refreshReviewRatings);
    }

    @Override
    public void onResume() {
        super.onResume();
        showUserName();

        if (SessionManager.isLoggedIn()) {
            cartViewModel.reloadQuietly();
        } else {
            binding.cartButton.setCount(0);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private void setupProductList() {
        productAdapter = new ProductAdapter(product -> openProductDetail(product));

        binding.productList.setLayoutManager(new GridLayoutManager(requireContext(), 2));
        binding.productList.setAdapter(productAdapter);
    }

    private void setupCategoryList() {
        categoryAdapter = new CategoryAdapter(categoryId -> productViewModel.setCategory(categoryId));

        LinearLayoutManager horizontal =
                new LinearLayoutManager(requireContext(), RecyclerView.HORIZONTAL, false);
        binding.categoryList.setLayoutManager(horizontal);
        binding.categoryList.setAdapter(categoryAdapter);
    }

    private void setupButtons() {
        binding.searchBox.setOnClickListener(v -> openScreen(R.id.searchFragment));
        binding.sortButton.setOnClickListener(v -> showSortMenu());

        binding.cartButton.setOnClickListener(v -> openCartTab());
        binding.seeAllCategories.setOnClickListener(v -> openScreen(R.id.categoryFragment));
        binding.banner.bannerButton.setOnClickListener(v -> scrollToProducts());
    }
    // Kéo để tải lại, cuộn để tải thêm
    private void setupRefreshAndLoadMore() {
        binding.swipeRefresh.setOnRefreshListener(() -> productViewModel.refresh());

        binding.scroll.setOnScrollChangeListener(new NestedScrollView.OnScrollChangeListener() {
            @Override
            public void onScrollChange(@NonNull NestedScrollView scrollView, int scrollX, int scrollY,
                                       int oldScrollX, int oldScrollY) {
                boolean scrollingDown = scrollY > oldScrollY;
                if (scrollingDown && isNearBottom(scrollView, scrollY)) {
                    productViewModel.loadMore();
                }
            }
        });
    }

    private boolean isNearBottom(NestedScrollView scrollView, int scrollY) {
        View content = scrollView.getChildAt(0);
        if (content == null) {
            return false;
        }
        int distanceToBottom = content.getMeasuredHeight() - scrollView.getMeasuredHeight() - scrollY;
        return distanceToBottom < LOAD_MORE_DISTANCE;
    }

    private void observeData() {
        productViewModel.getProducts().observe(getViewLifecycleOwner(), resource -> showProducts(resource));
        productViewModel.getCategories().observe(getViewLifecycleOwner(), list -> showCategories(list));
        productViewModel.getLoadingMore().observe(getViewLifecycleOwner(), loading -> showLoadingMore(loading));
        cartViewModel.getCart().observe(getViewLifecycleOwner(), resource -> showCartCount(resource));
    }

    private void showProducts(Resource<List<Product>> resource) {
        switch (resource.status) {
            case LOADING:
                showProductsLoading();
                break;
            case SUCCESS:
                showProductsSuccess(resource.data);
                break;
            case ERROR:
                showProductsError(resource.message);
                break;
        }
    }

    private void showProductsLoading() {
        binding.productList.setVisibility(View.GONE);
        if (!binding.swipeRefresh.isRefreshing()) {
            binding.stateView.showLoading();
        }
    }

    private void showProductsSuccess(List<Product> products) {
        binding.swipeRefresh.setRefreshing(false);

        if (products == null || products.isEmpty()) {
            binding.productList.setVisibility(View.GONE);
            binding.stateView.showEmpty(getString(R.string.empty_products));
            return;
        }

        binding.stateView.hide();
        binding.productList.setVisibility(View.VISIBLE);
        productAdapter.submitList(products);
    }

    private void showProductsError(String message) {
        binding.swipeRefresh.setRefreshing(false);
        binding.productList.setVisibility(View.GONE);
        binding.stateView.showError(message, v -> productViewModel.refresh());
    }

    private void showCategories(List<Category> categories) {
        String selectedId = productViewModel.getFilter().categoryId;
        categoryAdapter.submit(categories, selectedId);
    }

    private void showLoadingMore(boolean loading) {
        if (loading) {
            binding.loadMoreProgress.setVisibility(View.VISIBLE);
        } else {
            binding.loadMoreProgress.setVisibility(View.GONE);
        }
    }

    private void showCartCount(Resource<List<CartItem>> resource) {
        if (resource == null || resource.status != Resource.Status.SUCCESS) {
            return;
        }
        if (resource.data == null) {
            binding.cartButton.setCount(0);
        } else {
            binding.cartButton.setCount(resource.data.size());
        }
    }

    private void showUserName() {
        User user = SessionManager.getUser();
        String name;
        if (user == null) {
            name = getString(R.string.guest_name);
        } else {
            name = user.getFullName();
        }
        binding.userName.setText(name);
        binding.avatar.setText(firstLetterOfLastWord(name));
    }

    // "Nguyễn Lan" → "L"
    private String firstLetterOfLastWord(String name) {
        if (name == null || name.trim().isEmpty()) {
            return "?";
        }
        String[] words = name.trim().split(" ");
        String lastWord = words[words.length - 1];
        return lastWord.substring(0, 1).toUpperCase();
    }

    private void scrollToProducts() {
        binding.scroll.smoothScrollTo(0, binding.sectionTitle.getTop());
    }

    private void showSortMenu() {
        PopupMenu popup = new PopupMenu(requireContext(), binding.sortButton);
        popup.getMenuInflater().inflate(R.menu.menu_sort, popup.getMenu());
        popup.setOnMenuItemClickListener(item -> onSortSelected(item));
        popup.show();
    }

    private boolean onSortSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.sort_name) {
            productViewModel.setSort("name", "asc");
        } else if (id == R.id.sort_price_asc) {
            productViewModel.setSort("price", "asc");
        } else if (id == R.id.sort_price_desc) {
            productViewModel.setSort("price", "desc");
        } else if (id == R.id.sort_rating) {
            productViewModel.setSort("rating", "desc");
        }
        return true;
    }

    private void openScreen(int screenId) {
        NavHostFragment.findNavController(this).navigate(screenId);
    }

    private void openCartTab() {
        BottomNavigationView bottomNav = requireActivity().findViewById(R.id.bottom_nav);
        if (bottomNav != null) {
            bottomNav.setSelectedItemId(R.id.cartFragment);
        }
    }

    private void openProductDetail(Product product) {
        Bundle args = new Bundle();
        args.putString(Constants.ARG_PRODUCT_ID, product.getId());
        NavHostFragment.findNavController(this).navigate(R.id.productDetailFragment, args);
    }
}
