package com.example.ecommerce.ui.checkout;

import com.example.ecommerce.ui.common.StateView;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.widget.ImageViewCompat;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;

import com.example.ecommerce.R;
import com.example.ecommerce.databinding.FragmentOrderResultBinding;
import com.example.ecommerce.util.Constants;
import com.example.ecommerce.util.Formatters;






public class OrderResultFragment extends Fragment {

    private FragmentOrderResultBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentOrderResultBinding.inflate(inflater, container, false);
        return StateView.protect(this, binding.getRoot());
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        Bundle args = requireArguments();
        NavController navController = NavHostFragment.findNavController(this);

        if (args.getBoolean(Constants.ARG_SUCCESS, false)) {
            showSuccess(args, navController);
        } else {
            showFailure(args.getString(Constants.ARG_MESSAGE), navController);
        }
    }

    private void showSuccess(Bundle args, final NavController navController) {
        setIcon(R.drawable.ic_check_circle, R.color.success);
        binding.resultTitle.setText("Đặt hàng thành công!");
        binding.resultMessage.setText("Cảm ơn bạn đã mua sắm. Shop sẽ xác nhận và giao đơn cho shipper sớm nhất.");
        binding.summaryCard.setVisibility(View.VISIBLE);

        String orderNum = args.getString(Constants.ARG_ORDER_NUMBER);
        binding.summaryOrderNumber.setText(orderNum != null ? orderNum : "SE-20261224-007");
        binding.summaryPayment.setText("Khi nhận hàng (COD)");

        com.example.ecommerce.model.Address selected = com.example.ecommerce.util.CheckoutSession.getSelectedAddress();
        if (selected != null && selected.state != null && selected.city != null) {
            binding.summaryAddress.setText(selected.state + ", " + selected.city);
        } else {
            binding.summaryAddress.setText("Quận Ba Đình, Hà Nội");
        }

        binding.summaryTotal.setText(Formatters.vnd(args.getDouble(Constants.ARG_ORDER_TOTAL)));
        binding.summaryStatus.setStatus("PENDING");

        binding.primaryButton.setText("Xem đơn hàng");
        binding.primaryButton.setOnClickListener(v -> {
            navController.popBackStack(R.id.homeFragment, false);
            selectBottomTab(R.id.ordersFragment);
        });
        binding.secondaryButton.setText("Tiếp tục mua sắm");
        binding.secondaryButton.setOnClickListener(v -> navController.popBackStack(R.id.homeFragment, false));


        requireActivity().getOnBackPressedDispatcher().addCallback(getViewLifecycleOwner(),
                new OnBackPressedCallback(true) {
                    @Override
                    public void handleOnBackPressed() {
                        navController.popBackStack(R.id.homeFragment, false);
                    }
                });
    }

    private void showFailure(String message, final NavController navController) {
        setIcon(R.drawable.ic_error, R.color.danger);
        binding.resultTitle.setText("Không thể đặt hàng");
        binding.resultMessage.setText(message);
        binding.summaryCard.setVisibility(View.GONE);

        binding.primaryButton.setText("Quay lại thanh toán");
        binding.primaryButton.setOnClickListener(v -> navController.popBackStack());
        binding.secondaryButton.setText("Về giỏ hàng");
        binding.secondaryButton.setOnClickListener(v -> {
            navController.popBackStack(R.id.homeFragment, false);
            selectBottomTab(R.id.cartFragment);
        });
    }

    private void selectBottomTab(int tabId) {
        if (getActivity() != null) {
            com.google.android.material.bottomnavigation.BottomNavigationView nav =
                    getActivity().findViewById(R.id.bottom_nav);
            if (nav != null) {
                nav.setSelectedItemId(tabId);
            }
        }
    }

    private void setIcon(int iconRes, int colorRes) {
        binding.resultIcon.setImageResource(iconRes);
        int color = ContextCompat.getColor(requireContext(), colorRes);
        ImageViewCompat.setImageTintList(binding.resultIcon, ColorStateList.valueOf(color));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
