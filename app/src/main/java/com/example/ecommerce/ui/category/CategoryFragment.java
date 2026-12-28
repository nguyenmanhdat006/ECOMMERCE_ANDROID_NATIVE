package com.example.ecommerce.ui.category;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.ecommerce.R;
import com.example.ecommerce.databinding.FragmentCategoryBinding;
import com.example.ecommerce.model.Category;
import com.example.ecommerce.util.Constants;
import com.example.ecommerce.util.Resource;
import com.example.ecommerce.viewmodel.CategoryViewModel;

import java.util.ArrayList;
import java.util.List;

// Cột trái: các danh mục. Bên phải: banner của danh mục đang chọn + lưới loại sản phẩm.
public class CategoryFragment extends Fragment {

    private FragmentCategoryBinding binding;
    private CategoryViewModel viewModel;
    private CategoryRailAdapter railAdapter;
    private CategoryCardAdapter typeAdapter;
    private final List<Category> categories = new ArrayList<>();
    private int selectedPosition = 0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentCategoryBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        viewModel = new ViewModelProvider(this).get(CategoryViewModel.class);

        railAdapter = new CategoryRailAdapter(position -> showSelected(position));
        binding.categoryList.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.categoryList.setAdapter(railAdapter);

        typeAdapter = new CategoryCardAdapter(type -> openType(type));
        binding.typeList.setLayoutManager(new GridLayoutManager(requireContext(), 2));
        binding.typeList.setAdapter(typeAdapter);

        binding.seeAllButton.setOnClickListener(v -> openCategory(categories.get(selectedPosition)));

        viewModel.getCategories().observe(getViewLifecycleOwner(), result -> render(result));
        if (viewModel.getCategories().getValue() == null) {
            viewModel.load();
        }
    }

    private void render(Resource<List<Category>> result) {
        switch (result.status) {
            case LOADING:
                binding.content.setVisibility(View.GONE);
                binding.stateView.showLoading();
                break;
            case SUCCESS:
                if (result.data == null || result.data.isEmpty()) {
                    binding.content.setVisibility(View.GONE);
                    binding.stateView.showEmpty("Chưa có danh mục nào.", R.drawable.ic_apps);
                } else {
                    binding.stateView.hide();
                    binding.content.setVisibility(View.VISIBLE);
                    categories.clear();
                    categories.addAll(result.data);
                    if (selectedPosition >= categories.size()) {
                        selectedPosition = 0;
                    }
                    railAdapter.submit(categories, selectedPosition);
                    showSelected(selectedPosition);
                }
                break;
            case ERROR:
                binding.content.setVisibility(View.GONE);
                binding.stateView.showError(result.message, v -> viewModel.load());
                break;
        }
    }

    // Đổ banner và lưới loại sản phẩm của danh mục ở vị trí position
    private void showSelected(int position) {
        selectedPosition = position;
        Category category = categories.get(position);
        List<Category.CategoryType> types = category.getCategoryTypes();

        binding.selectedName.setText(category.getName());
        binding.selectedInfo.setText(types.size() + " loại sản phẩm");
        typeAdapter.submit(types);
    }

    /** Mở màn Tìm kiếm đã lọc sẵn theo danh mục được chọn. */
    private void openCategory(Category category) {
        Bundle args = new Bundle();
        args.putString(Constants.ARG_CATEGORY_ID, category.getId());
        args.putString(Constants.ARG_CATEGORY_NAME, category.getName());
        NavHostFragment.findNavController(this).navigate(R.id.searchFragment, args);
    }

    /** Bấm một loại: mở Tìm kiếm trong danh mục đó, từ khoá là tên loại (vd "Áo thun"). */
    private void openType(Category.CategoryType type) {
        Category category = categories.get(selectedPosition);
        Bundle args = new Bundle();
        args.putString(Constants.ARG_CATEGORY_ID, category.getId());
        args.putString(Constants.ARG_CATEGORY_NAME, category.getName());
        args.putString(Constants.ARG_KEYWORD, type.name);
        NavHostFragment.findNavController(this).navigate(R.id.searchFragment, args);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
