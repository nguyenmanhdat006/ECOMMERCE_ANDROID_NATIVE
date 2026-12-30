package com.example.ecommerce.ui.search;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.FragmentManager;

import com.example.ecommerce.databinding.SheetFilterBinding;
import com.example.ecommerce.model.ProductFilter;
import com.example.ecommerce.R;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.chip.Chip;
import com.google.gson.Gson;

import java.util.List;

public class FilterBottomSheet extends BottomSheetDialogFragment {


    // Màn nào muốn nhận bộ lọc thì implements cái này
    public interface Listener {
        void onFilterApplied(ProductFilter filter);
    }

    private static final String ARG_FILTER_JSON = "filterJson";
    private static final Gson GSON = new Gson();

    private SheetFilterBinding binding;


    // Mở bảng lọc, mang theo bộ lọc đang dùng
    public static void show(FragmentManager fragmentManager, ProductFilter current) {
        FilterBottomSheet sheet = new FilterBottomSheet();
        Bundle args = new Bundle();
        args.putString(ARG_FILTER_JSON, GSON.toJson(current));
        sheet.setArguments(args);
        sheet.show(fragmentManager, "filter");
    }

    // Tạo giao diện từ sheet_filter.xml
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = SheetFilterBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    // Điền lựa chọn cũ, gắn sự kiện cho các nút
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        ProductFilter current = GSON.fromJson(requireArguments().getString(ARG_FILTER_JSON), ProductFilter.class);
        fillFields(current);

        binding.clearButton.setOnClickListener(v -> fillFields(new ProductFilter()));
        // Bấm nút Áp dụng thì lấy dữ liệu từ các trường nhập liệu và gọi lại phương thức onFilterApplied của Listener
        binding.applyButton.setOnClickListener(v -> apply());
        binding.closeButton.setOnClickListener(v -> dismiss());
        setupPriceSlider();
        setupBrandChips();
    }

    private static final float SLIDER_MAX = 2000000f;


    // Kéo thanh trượt thì điền số vào 2 ô giá
    private void setupPriceSlider() {
        binding.priceSlider.addOnChangeListener((slider, value, fromUser) -> {
            if (!fromUser) {
                return;
            }
            List<Float> values = slider.getValues();
            float min = values.get(0);
            float max = values.get(1);
            if (min <= 0) {
                binding.minPriceInput.setText("");
            } else {
                binding.minPriceInput.setText(String.valueOf((long) min));
            }
            if (max >= SLIDER_MAX) {
                binding.maxPriceInput.setText("");
            } else {
                binding.maxPriceInput.setText(String.valueOf((long) max));
            }
        });
    }


    // Đặt thanh trượt theo giá đã lọc trước đó
    private void showPriceOnSlider(ProductFilter filter) {
        float min = 0;
        float max = SLIDER_MAX;
        if (filter.minPrice != null) {
            min = Math.min(SLIDER_MAX, filter.minPrice.floatValue());
        }
        if (filter.maxPrice != null) {
            max = Math.min(SLIDER_MAX, filter.maxPrice.floatValue());
        }
        if (max < min) {
            max = min;
        }
        float step = 50000f;
        min = Math.round(min / step) * step;
        max = Math.round(max / step) * step;
        binding.priceSlider.setValues(min, max);
    }


    // Bấm nút thương hiệu thì điền tên vào ô nhập
    private void setupBrandChips() {
        binding.brandGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) {
                binding.brandInput.setText("");
                return;
            }
            Chip chip = group.findViewById(checkedIds.get(0));
            binding.brandInput.setText(chip.getText());
        });
    }


    // Tô sáng nút thương hiệu đã chọn trước đó
    private void showBrandChip(String brand) {
        binding.brandGroup.clearCheck();
        if (brand != null) {
            for (int i = 0; i < binding.brandGroup.getChildCount(); i++) {
                Chip chip = (Chip) binding.brandGroup.getChildAt(i);
                if (chip.getText().toString().equalsIgnoreCase(brand)) {
                    chip.setChecked(true);
                }
            }
        }
        binding.brandInput.setText(brand == null ? "" : brand);
    }


    // Điền bộ lọc lên các ô (nút Đặt lại cũng dùng hàm này)
    private void fillFields(ProductFilter filter) {
        binding.minPriceInput.setText(filter.minPrice == null ? "" : String.valueOf(filter.minPrice.longValue()));
        binding.maxPriceInput.setText(filter.maxPrice == null ? "" : String.valueOf(filter.maxPrice.longValue()));
        binding.brandInput.setText(filter.brand == null ? "" : filter.brand);
        binding.onlyNewSwitch.setChecked(filter.onlyNew);

        showPriceOnSlider(filter);
        showBrandChip(filter.brand);

        if (filter.minRating == null) {
            binding.ratingGroup.check(R.id.rating_any);
        } else if (filter.minRating >= 5) {
            binding.ratingGroup.check(R.id.rating_5);
        } else if (filter.minRating >= 4) {
            binding.ratingGroup.check(R.id.rating_4);
        } else {
            binding.ratingGroup.check(R.id.rating_3);
        }
    }


    // Lấy dữ liệu từ các trường nhập liệu và gọi lại phương thức onFilterApplied của Listener
    private void apply() {
        ProductFilter result = new ProductFilter();
        result.minPrice = parseNumber(binding.minPriceInput.getText().toString());
        result.maxPrice = parseNumber(binding.maxPriceInput.getText().toString());
        String brand = binding.brandInput.getText().toString().trim();
        result.brand = brand.isEmpty() ? null : brand;
        result.onlyNew = binding.onlyNewSwitch.isChecked();

        int checkedId = binding.ratingGroup.getCheckedChipId();
        if (checkedId == R.id.rating_5) {
            result.minRating = 5.0;
        } else if (checkedId == R.id.rating_4) {
            result.minRating = 4.0;
        } else if (checkedId == R.id.rating_3) {
            result.minRating = 3.0;
        }


        // Gọi lại phương thức onFilterApplied của search fragment: 139
        if (getParentFragment() instanceof Listener) {
            ((Listener) getParentFragment()).onFilterApplied(result);
        }
        dismiss();
    }


    // Đổi chữ thành số, ô trống thì trả null
    private Double parseNumber(String text) {
        try {
            return Double.parseDouble(text.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    // Đóng bảng thì bỏ binding
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
