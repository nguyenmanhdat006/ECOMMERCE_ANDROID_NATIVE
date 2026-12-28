package com.example.ecommerce.ui.shipper;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.PopupMenu;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.ecommerce.R;
import com.example.ecommerce.databinding.DialogDeliveryFailBinding;
import com.example.ecommerce.databinding.FragmentShipperDeliveringBinding;
import com.example.ecommerce.databinding.ItemShipperGoodsBinding;
import com.example.ecommerce.model.ShipperOrder;
import com.example.ecommerce.ui.common.ConfirmDialog;
import com.example.ecommerce.util.Formatters;
import com.example.ecommerce.util.Resource;
import com.example.ecommerce.viewmodel.ShipperViewModel;
import com.google.android.material.chip.Chip;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.List;

// A2 Tab "Đang giao": đơn shipper đã nhận, đang cầm đi giao.
// Có nhiều đơn thì bấm mã đơn ở góc phải để đổi đơn đang xem.
// Thứ tự trong file: dựng màn hình → chuẩn bị giao diện → nhận dữ liệu → người dùng bấm.
public class ShipperDeliveringFragment extends Fragment {

    private FragmentShipperDeliveringBinding binding;
    private ShipperViewModel viewModel;

    private List<ShipperOrder> orders;
    private String selectedId = null; // mã đơn đang xem (null = đơn đầu tiên)

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentShipperDeliveringBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        // Dùng chung ViewModel với các tab khác (do ShipperHomeFragment tạo)
        viewModel = new ViewModelProvider(requireParentFragment()).get(ShipperViewModel.class);

        setupButtons();
        observeData();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    // ---------------------------------------------------------------- chuẩn bị giao diện

    private void setupButtons() {
        binding.swipeRefresh.setOnRefreshListener(() -> viewModel.loadAll());
        binding.orderSwitch.setOnClickListener(v -> showOrderPicker());
        binding.callButton.setOnClickListener(v -> callCustomer());
        binding.directionButton.setOnClickListener(v -> openMap());
        binding.successButton.setOnClickListener(v -> confirmSuccess());
        binding.failButton.setOnClickListener(v -> askFailReason());
    }

    private void observeData() {
        viewModel.getDelivering().observe(getViewLifecycleOwner(), list -> showOrders(list));
        viewModel.getDeliverResult().observe(getViewLifecycleOwner(), result -> showDeliverResult(result));
    }

    // ---------------------------------------------------------------- nhận dữ liệu

    private void showOrders(@Nullable List<ShipperOrder> list) {
        binding.swipeRefresh.setRefreshing(false);
        if (list == null) {
            binding.stateView.showLoading(); // chưa tải xong lần đầu
            return;
        }
        orders = list;
        binding.countText.setText("(" + list.size() + ")");

        if (list.isEmpty()) {
            binding.content.setVisibility(View.GONE);
            binding.actionBar.setVisibility(View.GONE);
            binding.orderSwitch.setVisibility(View.GONE);
            binding.stateView.showEmpty("Bạn chưa có đơn nào đang giao. Sang tab Chờ nhận để nhận đơn.",
                    R.drawable.ic_truck);
            return;
        }
        binding.stateView.hide();
        binding.content.setVisibility(View.VISIBLE);
        binding.actionBar.setVisibility(View.VISIBLE);
        showOrder(findSelected());
    }

    // Đơn đang xem; nếu đơn đó vừa giao xong (không còn trong danh sách) thì lấy đơn đầu
    private ShipperOrder findSelected() {
        for (ShipperOrder order : orders) {
            if (order.id.equals(selectedId)) {
                return order;
            }
        }
        selectedId = orders.get(0).id;
        return orders.get(0);
    }

    private void showOrder(ShipperOrder order) {
        // Mã đơn ở góc phải; có từ 2 đơn trở lên thì thêm "▾" để biết bấm được
        binding.orderSwitch.setVisibility(View.VISIBLE);
        if (orders.size() > 1) {
            binding.orderSwitch.setText(order.orderNumber + "  ▾");
        } else {
            binding.orderSwitch.setText(order.orderNumber);
        }

        binding.mapLabel.setText(ShipperText.shortAddress(order));
        binding.customerInitial.setText(ShipperText.initial(order.customerName));
        binding.customerName.setText(order.customerName);
        binding.customerPhone.setText(ShipperText.phone(order.customerPhone));
        binding.addressText.setText(ShipperText.fullAddress(order));

        if (order.notes != null && !order.notes.trim().isEmpty()) {
            binding.customerNote.setText("Ghi chú: " + order.notes.trim());
            binding.customerNote.setVisibility(View.VISIBLE);
        } else {
            binding.customerNote.setVisibility(View.GONE);
        }

        showGoods(order);
        showAmountToCollect(order);
    }

    // Mỗi món một dòng: "Áo sơ mi caro · Xanh · M"   x1
    private void showGoods(ShipperOrder order) {
        binding.goodsTitle.setText("Hàng cần giao (" + order.itemCount + " món)");
        binding.goodsList.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(requireContext());
        for (int i = 0; i < order.items.size(); i++) {
            ShipperOrder.Item item = order.items.get(i);
            ItemShipperGoodsBinding row = ItemShipperGoodsBinding.inflate(inflater, binding.goodsList, false);
            if (i == 0) {
                row.goodsDivider.setVisibility(View.GONE);
            }
            row.goodsName.setText(item.productName + " · " + item.color + " · " + item.size);
            row.goodsQuantity.setText("x" + item.quantity);
            binding.goodsList.addView(row.getRoot());
        }
    }

    // COD chưa trả: phải thu tổng tiền. Đã trả online: thu 0 đ
    private void showAmountToCollect(ShipperOrder order) {
        if (order.amountToCollect > 0) {
            binding.collectLabel.setText("THU CỦA KHÁCH (COD)");
        } else {
            binding.collectLabel.setText("KHÁCH ĐÃ THANH TOÁN, KHÔNG THU TIỀN");
        }
        binding.collectAmount.setText(Formatters.vnd(order.amountToCollect));
    }

    private void showDeliverResult(@Nullable Resource<String> result) {
        if (result == null) {
            return;
        }
        boolean loading = result.status == Resource.Status.LOADING;
        binding.successButton.setEnabled(!loading);
        binding.failButton.setEnabled(!loading);

        if (result.status == Resource.Status.SUCCESS) {
            Toast.makeText(requireContext(), result.data, Toast.LENGTH_SHORT).show();
            viewModel.clearDeliverResult();
        } else if (result.status == Resource.Status.ERROR) {
            Toast.makeText(requireContext(), result.message, Toast.LENGTH_LONG).show();
            viewModel.clearDeliverResult();
        }
    }

    // ---------------------------------------------------------------- người dùng bấm

    // Có nhiều đơn đang giao: hiện danh sách mã đơn để chọn
    private void showOrderPicker() {
        if (orders == null || orders.size() < 2) {
            return;
        }
        PopupMenu menu = new PopupMenu(requireContext(), binding.orderSwitch);
        for (int i = 0; i < orders.size(); i++) {
            ShipperOrder order = orders.get(i);
            menu.getMenu().add(0, i, i, order.orderNumber + " · " + ShipperText.district(order));
        }
        menu.setOnMenuItemClickListener(item -> {
            ShipperOrder chosen = orders.get(item.getItemId());
            selectedId = chosen.id;
            showOrder(chosen);
            binding.content.scrollTo(0, 0);
            return true;
        });
        menu.show();
    }

    // Mở màn quay số của điện thoại (không gọi luôn, nên không cần quyền CALL_PHONE)
    private void callCustomer() {
        ShipperOrder order = findSelected();
        Intent intent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + order.customerPhone));
        startActivity(intent);
    }

    // Mở Google Maps (hoặc app bản đồ khác) tìm theo địa chỉ giao
    private void openMap() {
        ShipperOrder order = findSelected();
        Uri uri = Uri.parse("geo:0,0?q=" + Uri.encode(ShipperText.fullAddress(order)));
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, uri));
        } catch (ActivityNotFoundException e) {
            Toast.makeText(requireContext(), "Máy chưa có ứng dụng bản đồ", Toast.LENGTH_SHORT).show();
        }
    }

    private void confirmSuccess() {
        ShipperOrder order = findSelected();
        String message;
        if (order.amountToCollect > 0) {
            message = "Bạn đã giao hàng và thu đủ " + Formatters.vnd(order.amountToCollect) + " của khách?";
        } else {
            message = "Bạn đã giao hàng cho khách? Đơn này khách đã thanh toán, không thu tiền.";
        }
        ConfirmDialog.show(requireContext(), "Giao thành công " + order.orderNumber, message,
                "Xác nhận", false, () -> viewModel.deliver(order, true, null));
    }

    // Hỏi lý do: bấm chip để chọn nhanh, hoặc tự nhập vào ô
    private void askFailReason() {
        ShipperOrder order = findSelected();
        DialogDeliveryFailBinding form = DialogDeliveryFailBinding.inflate(getLayoutInflater());

        form.reasonGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (!checkedIds.isEmpty()) {
                Chip chip = group.findViewById(checkedIds.get(0));
                form.reasonInput.setText(chip.getText());
                form.reasonLayout.setError(null); // đã có lý do thì bỏ dòng báo lỗi
            }
        });

        AlertDialog dialog = new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Khách không nhận " + order.orderNumber)
                .setView(form.getRoot())
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton("Báo không nhận", null) // gắn listener sau để kiểm tra lý do
                .create();
        dialog.show();

        // Ghi đè nút để chưa nhập lý do thì không đóng hộp thoại
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String reason = "";
            if (form.reasonInput.getText() != null) {
                reason = form.reasonInput.getText().toString().trim();
            }
            if (reason.isEmpty()) {
                form.reasonLayout.setError("Chọn hoặc nhập lý do");
                return;
            }
            viewModel.deliver(order, false, reason);
            dialog.dismiss();
        });
    }
}
