package com.example.ecommerce.ui.review;

import com.example.ecommerce.ui.common.StateView;
import android.os.Bundle;
import com.example.ecommerce.ui.common.AppNotice;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.example.ecommerce.databinding.FragmentWriteReviewBinding;
import com.example.ecommerce.model.Review;
import com.example.ecommerce.util.Constants;
import com.example.ecommerce.util.Resource;
import com.example.ecommerce.viewmodel.ReviewChangesViewModel;
import com.example.ecommerce.viewmodel.ReviewViewModel;

/**
 * Màn hình viết đánh giá mới hoặc sửa đánh giá cũ.
 *  - Viết mới: cần productId, orderItemId (dòng đơn đã mua).
 *  - Sửa: có thêm reviewId, rating, comment hiện tại.
 */
public class WriteReviewFragment extends Fragment {

    private static final String[] RATING_LABELS = {"", "Rất tệ", "Tệ", "Bình thường", "Tốt", "Rất tốt"};

    private FragmentWriteReviewBinding binding;
    private ReviewViewModel viewModel;

    private String reviewId;      // null nghĩa là đang viết mới
    private String productId;
    private String orderItemId;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentWriteReviewBinding.inflate(inflater, container, false);
        return StateView.protect(this, binding.getRoot());
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        viewModel = new ViewModelProvider(this).get(ReviewViewModel.class);
        readArguments();

        // Sao có thể bấm để chọn
        binding.ratingStars.setStarSize(40);
        binding.ratingStars.setEditable(true, rating -> binding.ratingLabel.setText(RATING_LABELS[rating]));

        for (int i = 0; i < binding.likes.getChildCount(); i++) {
            com.google.android.material.chip.Chip chip =
                    (com.google.android.material.chip.Chip) binding.likes.getChildAt(i);
            chip.setOnClickListener(v -> toggleSuggestion(chip));
        }
        binding.submitButton.setOnClickListener(v -> submit());
        viewModel.getSubmitResult().observe(getViewLifecycleOwner(), this::render);
    }

    /** Đọc dữ liệu màn hình trước truyền sang và hiển thị. */
    private void readArguments() {
        Bundle args = requireArguments();
        reviewId = args.getString(Constants.ARG_REVIEW_ID);
        productId = args.getString(Constants.ARG_PRODUCT_ID);
        orderItemId = args.getString(Constants.ARG_ORDER_ITEM_ID);

        binding.productLine.bind(args.getString(Constants.ARG_IMAGE_URL),
                args.getString(Constants.ARG_PRODUCT_NAME), null, "");

        if (reviewId != null) {
            // Đang sửa: điền sẵn nội dung cũ
            binding.toolbar.setTitle("Sửa đánh giá");
            binding.submitButton.setText("Lưu thay đổi");
            int rating = args.getInt(Constants.ARG_RATING, 0);
            binding.ratingStars.setRating(rating);
            binding.ratingLabel.setText(RATING_LABELS[rating]);
            binding.commentInput.setText(args.getString(Constants.ARG_COMMENT));
        }
    }

    private void toggleSuggestion(com.google.android.material.chip.Chip chip) {
        String phrase = chip.getText() + ".";
        android.text.Editable comment = binding.commentInput.getText();
        String current = comment.toString();
        if (chip.isChecked()) {
            if (current.contains(phrase)) return;
            String extra = (current.isEmpty() ? "" : " ") + phrase;
            if (current.length() + extra.length() > 500) {
                chip.setChecked(false);
                return;
            }
            comment.append(extra);
        } else {
            int index = current.lastIndexOf(phrase);
            if (index >= 0 && (index == 0 || current.charAt(index - 1) == ' ')) {
                int end = index + phrase.length();
                if (index == 0 && current.startsWith(" ", end)) end++;
                comment.delete(Math.max(0, index - 1), end);
            }
        }
    }

    private void submit() {
        int rating = binding.ratingStars.getRating();
        if (rating == 0) {
            binding.errorText.setText("Hãy chọn số sao.");
            binding.errorText.setVisibility(View.VISIBLE);
            return;
        }
        Review.Request request = new Review.Request();
        request.rating = rating;
        request.comment = binding.commentInput.getText().toString().trim();
        if (reviewId == null) {
            // Chỉ khi viết mới mới cần biết sản phẩm và dòng đơn đã mua
            request.productId = productId;
            request.orderItemId = orderItemId;
        }
        ReviewChangesViewModel changes = new ViewModelProvider(requireActivity()).get(ReviewChangesViewModel.class);
        viewModel.submit(reviewId, request, changes::markChanged);
    }

    private void render(Resource<Review> result) {
        if (result == null) {
            return;
        }
        switch (result.status) {
            case LOADING:
                binding.submitButton.setLoading(true);
                binding.errorText.setVisibility(View.GONE);
                break;
            case ERROR:
                binding.submitButton.setLoading(false);
                binding.errorText.setText(result.message);
                binding.errorText.setVisibility(View.VISIBLE);
                viewModel.clearSubmitResult();
                break;
            case SUCCESS:
                binding.submitButton.setLoading(false);
                viewModel.clearSubmitResult();
                AppNotice.success(this, "Đánh giá thành công");
                NavHostFragment.findNavController(this).popBackStack();
                break;
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
