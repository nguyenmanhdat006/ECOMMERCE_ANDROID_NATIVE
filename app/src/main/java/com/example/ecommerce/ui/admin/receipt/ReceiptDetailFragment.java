package com.example.ecommerce.ui.admin.receipt;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.example.ecommerce.R;
import com.example.ecommerce.databinding.FragmentReceiptDetailBinding;
import com.example.ecommerce.databinding.ItemReceiptDetailLineBinding;
import com.example.ecommerce.model.Receipt;
import com.example.ecommerce.ui.admin.AdminNav;
import com.example.ecommerce.ui.common.ConfirmDialog;
import com.example.ecommerce.util.Constants;
import com.example.ecommerce.util.Formatters;
import com.example.ecommerce.util.Resource;
import com.example.ecommerce.viewmodel.AdminReceiptViewModel;

// B6.1 Chi tiết phiếu nhập: các dòng, tổng tiền, trạng thái.
// B6.3 Duyệt hoặc hủy phiếu (có hỏi xác nhận); duyệt thì backend cộng số lượng vào tồn kho.
// B6.4 Xóa phiếu (chỉ khi đang chờ duyệt hoặc đã hủy).
// Nút Sửa mở form B6.2 (chỉ sửa được phiếu đang chờ duyệt).
// Thứ tự trong file: dựng màn hình → chuẩn bị giao diện → nhận dữ liệu → người dùng bấm.
public class ReceiptDetailFragment extends Fragment {

    private FragmentReceiptDetailBinding binding;
    private AdminReceiptViewModel viewModel;
    private String receiptId;
    private Receipt currentReceipt;         // phiếu đang hiển thị
    private boolean isDeleting = false;     // thao tác đang chạy là xóa phiếu (xong thì thoát màn hình)

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentReceiptDetailBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        receiptId = requireArguments().getString(Constants.ARG_RECEIPT_ID);
        viewModel = new ViewModelProvider(this).get(AdminReceiptViewModel.class);

        setupButtons();
        viewModel.getReceipt().observe(getViewLifecycleOwner(), resource -> showReceiptResource(resource));
        viewModel.getActionResult().observe(getViewLifecycleOwner(), result -> showActionResult(result));
        // Vừa sửa phiếu ở form: tải lại phiếu và báo cho danh sách cập nhật theo
        AdminNav.onDataChanged(this, R.id.adminReceiptDetailFragment, () -> {
            viewModel.loadReceipt(receiptId);
            AdminNav.markChanged(this);
        });

        viewModel.loadReceipt(receiptId);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private void setupButtons() {
        binding.approveButton.setOnClickListener(v -> confirmApprove());
        binding.editButton.setOnClickListener(v -> openForm());
        binding.cancelButton.setOnClickListener(v -> confirmCancel());
        binding.deleteButton.setOnClickListener(v -> confirmDelete());
    }

    // ---------------------------------------------------------------- hiển thị phiếu

    private void showReceiptResource(Resource<Receipt> resource) {
        switch (resource.status) {
            case LOADING:
                if (binding.scroll.getVisibility() != View.VISIBLE) {
                    binding.stateView.showLoading();
                }
                break;
            case SUCCESS:
                binding.stateView.hide();
                binding.scroll.setVisibility(View.VISIBLE);
                currentReceipt = resource.data;
                showReceipt(currentReceipt);
                break;
            case ERROR:
                binding.scroll.setVisibility(View.GONE);
                binding.stateView.showProtectedError(this, resource, v -> viewModel.loadReceipt(receiptId));
                break;
        }
    }

    private void showReceipt(Receipt receipt) {
        binding.receiptNumber.setText(receipt.receiptNumber);
        binding.receiptDate.setText("Ngày nhập " + Formatters.date(receipt.receiptDate));
        ReceiptAdapter.setStatusBadge(binding.receiptStatus, receipt.status);
        binding.supplierName.setText(receipt.supplierName);
        binding.totalText.setText(Formatters.vnd(receipt.totalAmount));

        boolean hasNotes = receipt.notes != null && !receipt.notes.isEmpty();
        binding.notesGroup.setVisibility(hasNotes ? View.VISIBLE : View.GONE);
        binding.notesText.setText(receipt.notes);

        showLines(receipt);

        // Nút nào được hiện phụ thuộc vào trạng thái phiếu:
        //   Chờ duyệt: Duyệt, Sửa, Hủy, Xóa   |   Đã duyệt: không có nút   |   Đã hủy: chỉ Xóa
        boolean isPending = Receipt.PENDING.equals(receipt.status);
        boolean canDelete = isPending || Receipt.CANCELLED.equals(receipt.status);
        binding.approveButton.setVisibility(isPending ? View.VISIBLE : View.GONE);
        binding.editButton.setVisibility(isPending ? View.VISIBLE : View.GONE);
        binding.cancelButton.setVisibility(isPending ? View.VISIBLE : View.GONE);
        binding.deleteButton.setVisibility(canDelete ? View.VISIBLE : View.GONE);
    }

    // Liệt kê các dòng nhập: tên, biến thể, "số lượng x giá vốn", thành tiền
    private void showLines(Receipt receipt) {
        binding.linesContainer.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(requireContext());
        for (Receipt.Item item : receipt.items) {
            ItemReceiptDetailLineBinding line =
                    ItemReceiptDetailLineBinding.inflate(inflater, binding.linesContainer, false);
            line.lineName.setText(item.productName);
            line.lineVariant.setText(item.variantText());
            line.lineQuantityCost.setText(item.quantity + " × " + Formatters.vnd(item.unitCost));
            line.lineTotal.setText(Formatters.vnd(item.totalCost));
            binding.linesContainer.addView(line.getRoot());
        }
    }

    // ---------------------------------------------------------------- B6.3 duyệt, hủy phiếu

    private void confirmApprove() {
        ConfirmDialog.show(requireContext(), "Duyệt phiếu nhập?",
                "Duyệt xong, số lượng trong phiếu sẽ được cộng vào tồn kho và không thể sửa phiếu nữa.",
                "Duyệt", false, () -> viewModel.changeStatus(currentReceipt, Receipt.APPROVED));
    }

    private void confirmCancel() {
        ConfirmDialog.show(requireContext(), "Hủy phiếu nhập?",
                "Phiếu bị hủy sẽ không cộng vào tồn kho.",
                "Hủy phiếu", true, () -> viewModel.changeStatus(currentReceipt, Receipt.CANCELLED));
    }

    // ---------------------------------------------------------------- B6.4 xóa phiếu

    private void confirmDelete() {
        ConfirmDialog.show(requireContext(), "Xóa phiếu nhập?", "Phiếu nhập này sẽ bị xóa vĩnh viễn.",
                "Xóa", true, () -> {
                    isDeleting = true;
                    viewModel.deleteReceipt(receiptId);
                });
    }

    // ---------------------------------------------------------------- B6.2 sửa phiếu

    private void openForm() {
        Bundle args = new Bundle();
        args.putString(Constants.ARG_RECEIPT_ID, receiptId);
        NavHostFragment.findNavController(this).navigate(R.id.adminReceiptFormFragment, args);
    }

    // ---------------------------------------------------------------- kết quả thao tác

    private void showActionResult(@Nullable Resource<String> result) {
        if (result == null) {
            return;
        }
        switch (result.status) {
            case LOADING:
                setButtonsEnabled(false);
                break;
            case SUCCESS:
                viewModel.clearActionResult();
                Toast.makeText(requireContext(), result.data, Toast.LENGTH_SHORT).show();
                if (isDeleting) {
                    AdminNav.backWithChange(this); // xóa xong: về danh sách và tải lại
                } else {
                    setButtonsEnabled(true);
                    AdminNav.markChanged(this);    // danh sách cập nhật khi quay lại
                    viewModel.loadReceipt(receiptId);
                }
                break;
            case ERROR:
                isDeleting = false;
                viewModel.clearActionResult();
                setButtonsEnabled(true);
                Toast.makeText(requireContext(), result.message, Toast.LENGTH_LONG).show();
                break;
        }
    }

    private void setButtonsEnabled(boolean enabled) {
        binding.approveButton.setEnabled(enabled);
        binding.editButton.setEnabled(enabled);
        binding.cancelButton.setEnabled(enabled);
        binding.deleteButton.setEnabled(enabled);
    }
}